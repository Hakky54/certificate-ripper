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
package nl.altindag.crip.client.base;

import nl.altindag.ssl.model.ClientConfig;
import nl.altindag.ssl.util.ClientRunnable;
import nl.altindag.sude.Logger;
import nl.altindag.sude.LoggerFactory;

import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.time.Duration;

public final class SSLSocketClientRunnable implements ClientRunnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(SSLSocketClientRunnable.class);

    private static final ClientRunnable LDAPS = new SSLSocketClientRunnable(636);
    private static final ClientRunnable REDIS = new SSLSocketClientRunnable(6379);
    private static final ClientRunnable MQTTS = new SSLSocketClientRunnable(8883);
    private static final ClientRunnable AMQPS = new SSLSocketClientRunnable(5671);
    private static final ClientRunnable NNTPS = new SSLSocketClientRunnable(563);
    private static final ClientRunnable IRCS = new SSLSocketClientRunnable(6697);
    private static final ClientRunnable SIPS = new SSLSocketClientRunnable(5061);
    private static final ClientRunnable XMPPS = new SSLSocketClientRunnable(5223);
    private static final ClientRunnable MONGODB = new SSLSocketClientRunnable(27017);

    private final int defaultPort;

    private SSLSocketClientRunnable(int defaultPort) {
        this.defaultPort = defaultPort;
    }

    @Override
    public void run(ClientConfig clientConfig, URI uri) {
        int port = uri.getPort() == -1 ? defaultPort : uri.getPort();
        int timeout = clientConfig.getTimeout()
                .map(Duration::toMillis)
                .map(Long::intValue)
                .orElse(0);

        try (Socket socket = clientConfig.getProxy().map(Socket::new).orElseGet(Socket::new)) {
            socket.setSoTimeout(timeout);
            socket.connect(new InetSocketAddress(uri.getHost(), port), timeout);

            try (SSLSocket sslSocket = (SSLSocket) clientConfig.getSslFactory().getSslSocketFactory().createSocket(socket, uri.getHost(), port, true)) {
                sslSocket.startHandshake();
            }
        } catch (IOException e) {
            LOGGER.debug(String.format("Could not connect to %s:%d", uri.getHost(), port), e);
        }
    }

    public static ClientRunnable getLdapsInstance() {
        return LDAPS;
    }

    public static ClientRunnable getRedisInstance() {
        return REDIS;
    }

    public static ClientRunnable getMqttsInstance() {
        return MQTTS;
    }

    public static ClientRunnable getAmqpsInstance() {
        return AMQPS;
    }

    public static ClientRunnable getNntpsInstance() {
        return NNTPS;
    }

    public static ClientRunnable getIrcsInstance() {
        return IRCS;
    }

    public static ClientRunnable getSipsInstance() {
        return SIPS;
    }

    public static ClientRunnable getXmppsInstance() {
        return XMPPS;
    }

    public static ClientRunnable getMongodbInstance() {
        return MONGODB;
    }

}
