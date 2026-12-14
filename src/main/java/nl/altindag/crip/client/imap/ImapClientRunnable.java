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
package nl.altindag.crip.client.imap;

import nl.altindag.crip.client.base.MailClientRunnable;
import nl.altindag.ssl.model.ClientConfig;
import org.apache.commons.net.SocketClient;
import org.apache.commons.net.imap.AuthenticatingIMAPClient;

public final class ImapClientRunnable extends MailClientRunnable {

    private static final ImapClientRunnable INSTANCE = new ImapClientRunnable();

    @Override
    public SocketClient getClient(ClientConfig clientConfig) {
        return new AuthenticatingIMAPClient(true, clientConfig.getSslFactory().getSslContext());
    }

    public static ImapClientRunnable getInstance() {
        return INSTANCE;
    }

}
