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
package nl.altindag.crip.client.pop3;

import nl.altindag.crip.client.base.MailClientRunnable;
import nl.altindag.ssl.model.ClientConfig;
import org.apache.commons.net.SocketClient;
import org.apache.commons.net.pop3.POP3SClient;

public final class Pop3ClientRunnable extends MailClientRunnable {

    private static final Pop3ClientRunnable INSTANCE = new Pop3ClientRunnable();

    @Override
    public SocketClient getClient(ClientConfig clientConfig) {
        return new POP3SClient(true, clientConfig.getSslFactory().getSslContext());
    }

    public static Pop3ClientRunnable getInstance() {
        return INSTANCE;
    }

}
