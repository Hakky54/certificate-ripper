/*
 * Copyright 2021 Thunderberry.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package nl.altindag.crip.client.rdp;

import nl.altindag.ssl.model.ClientConfig;
import nl.altindag.ssl.util.ClientRunnable;
import nl.altindag.sude.Logger;
import nl.altindag.sude.LoggerFactory;

import javax.net.ssl.SSLSocket;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.time.Duration;

/**
 * <a href="https://learn.microsoft.com/en-us/openspecs/windows_protocols/ms-rdpbcgr/18a27ef9-6f9a-4501-b000-94b1fe3c2c10">RDP - X.224 connection request</a>
 */
public final class RdpClientRunnable implements ClientRunnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(RdpClientRunnable.class);
    private static final RdpClientRunnable INSTANCE = new RdpClientRunnable();

    private static final int DEFAULT_PORT = 3389;
    private static final int X224_CONNECTION_CONFIRM = 0xD0;
    private static final int NEGOTIATION_RESPONSE = 0x02;

    // TPKT header + X.224 connection request + RDP negotiation request which asks for TLS
    private static final byte[] CONNECTION_REQUEST = {
            0x03, 0x00, 0x00, 0x13,
            0x0E, (byte) 0xE0, 0x00, 0x00, 0x00, 0x00, 0x00,
            0x01, 0x00, 0x08, 0x00, 0x01, 0x00, 0x00, 0x00
    };

    @Override
    public void run(ClientConfig clientConfig, URI uri) {
        int port = uri.getPort() == -1 ? DEFAULT_PORT : uri.getPort();
        int timeout = clientConfig.getTimeout()
                .map(Duration::toMillis)
                .map(Long::intValue)
                .orElse(0);

        try (Socket socket = clientConfig.getProxy().map(Socket::new).orElseGet(Socket::new)) {
            socket.setSoTimeout(timeout);
            socket.connect(new InetSocketAddress(uri.getHost(), port), timeout);

            boolean tlsAccepted;
            try(OutputStream out = socket.getOutputStream();
                DataInputStream in = new DataInputStream(socket.getInputStream())) {

                out.write(CONNECTION_REQUEST);
                out.flush();

                byte[] header = new byte[4];
                in.readFully(header);
                int length = ((header[2] & 0xFF) << 8) | (header[3] & 0xFF);
                if (length < 12) {
                    LOGGER.debug("Received an invalid RDP response.");
                    return;
                }

                byte[] body = new byte[length - 4];
                in.readFully(body);

                tlsAccepted = body.length > 1
                        && (body[1] & 0xFF) == X224_CONNECTION_CONFIRM
                        && body.length > 7
                        && (body[7] & 0xFF) == NEGOTIATION_RESPONSE;
            }

            if (!tlsAccepted) {
                LOGGER.debug("The server does not support TLS or refuses to connect.");
                return;
            }

            try (SSLSocket sslSocket = (SSLSocket) clientConfig.getSslFactory().getSslSocketFactory().createSocket(socket, uri.getHost(), port, true)) {
                sslSocket.startHandshake();
            }
        } catch (IOException e) {
            LOGGER.debug(String.format("Could not connect to %s:%d", uri.getHost(), port), e);
        }
    }

    public static RdpClientRunnable getInstance() {
        return INSTANCE;
    }

}
