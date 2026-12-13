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

import nl.altindag.console.ConsoleCaptor;
import nl.altindag.crip.CertificateRipper;
import nl.altindag.crip.request.Request;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.images.builder.ImageFromDockerfile;
import org.testcontainers.utility.MountableFile;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Starts the actual server application of each protocol with a TLS listener and
 * verifies that the certificate of the server is extracted.
 */
class SSLSocketClientRunnableIT {

    private static final Duration STARTUP_TIMEOUT = Duration.ofMinutes(5);

    @Test
    void shouldPrintCertificatesFromLdaps() {
        try (GenericContainer<?> container = new GenericContainer<>("osixia/openldap:1.5.0")
                .withCopyFileToContainer(certificate(), "/container/service/slapd/assets/certs/ldap.crt")
                .withCopyFileToContainer(certificate(), "/container/service/slapd/assets/certs/ca.crt")
                .withCopyFileToContainer(privateKey(), "/container/service/slapd/assets/certs/ldap.key")
                .withEnv("LDAP_TLS_CRT_FILENAME", "ldap.crt")
                .withEnv("LDAP_TLS_KEY_FILENAME", "ldap.key")
                .withEnv("LDAP_TLS_CA_CRT_FILENAME", "ca.crt")
                .withEnv("LDAP_TLS_VERIFY_CLIENT", "never")
                .withExposedPorts(636)) {
            start(container);
            assertCertificatesArePrinted("ldaps", container, 636);
        }
    }

    @Test
    void shouldPrintCertificatesFromRedis() {
        try (GenericContainer<?> container = new GenericContainer<>("redis:7-alpine")
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withExposedPorts(6379)
                .withCommand("redis-server", "--port", "0", "--tls-port", "6379",
                        "--tls-cert-file", "/tls/server.crt",
                        "--tls-key-file", "/tls/server.key",
                        "--tls-ca-cert-file", "/tls/server.crt",
                        "--tls-auth-clients", "no")) {
            start(container);
            assertCertificatesArePrinted("rediss", container, 6379);
        }
    }

    @Test
    void shouldPrintCertificatesFromMqtts() {
        try (GenericContainer<?> container = new GenericContainer<>("eclipse-mosquitto:2")
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withCopyFileToContainer(resource("docker/mosquitto.conf"), "/mosquitto/config/mosquitto.conf")
                .withExposedPorts(8883)) {
            start(container);
            assertCertificatesArePrinted("mqtts", container, 8883);
        }
    }

    @Test
    void shouldPrintCertificatesFromAmqps() {
        try (GenericContainer<?> container = new GenericContainer<>("rabbitmq:3")
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withCopyFileToContainer(resource("docker/rabbitmq.conf"), "/etc/rabbitmq/rabbitmq.conf")
                .withExposedPorts(5671)) {
            start(container);
            assertCertificatesArePrinted("amqps", container, 5671);
        }
    }

    @Test
    void shouldPrintCertificatesFromNntps() {
        ImageFromDockerfile image = new ImageFromDockerfile()
                .withFileFromClasspath("Dockerfile", "docker/inn/Dockerfile");

        try (GenericContainer<?> container = new GenericContainer<>(image)
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withExposedPorts(563)) {
            start(container);
            assertCertificatesArePrinted("nntps", container, 563);
        }
    }

    @Test
    void shouldPrintCertificatesFromIrcs() {
        try (GenericContainer<?> container = new GenericContainer<>("linuxserver/ngircd:latest")
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withCopyFileToContainer(resource("docker/ngircd.conf"), "/config/ngircd.conf")
                .withExposedPorts(6697)) {
            start(container);
            assertCertificatesArePrinted("ircs", container, 6697);
        }
    }

    @Test
    void shouldPrintCertificatesFromSips() {
        ImageFromDockerfile image = new ImageFromDockerfile()
                .withFileFromClasspath("Dockerfile", "docker/kamailio/Dockerfile");

        try (GenericContainer<?> container = new GenericContainer<>(image)
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withCopyFileToContainer(resource("docker/kamailio/kamailio.cfg"), "/tls/kamailio.cfg")
                .withCopyFileToContainer(resource("docker/kamailio/kamailio-tls.cfg"), "/tls/kamailio-tls.cfg")
                .withExposedPorts(5061)) {
            start(container);
            assertCertificatesArePrinted("sips", container, 5061);
        }
    }

    @Test
    void shouldPrintCertificatesFromXmpps() {
        try (GenericContainer<?> container = new GenericContainer<>("prosody/prosody:latest")
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withCopyFileToContainer(privateKey(), "/tls/server.key")
                .withCopyFileToContainer(resource("docker/prosody.cfg.lua"), "/etc/prosody/prosody.cfg.lua")
                .withExposedPorts(5223)) {
            start(container);
            assertCertificatesArePrinted("xmpps", container, 5223);
        }
    }

    @Test
    void shouldPrintCertificatesFromMongoDb() {
        try (GenericContainer<?> container = new GenericContainer<>("mongo:7")
                .withCopyFileToContainer(resource("docker/server.pem"), "/tls/server.pem")
                .withCopyFileToContainer(certificate(), "/tls/server.crt")
                .withExposedPorts(27017)
                .withCommand("mongod", "--bind_ip_all", "--tlsMode", "requireTLS",
                        "--tlsCertificateKeyFile", "/tls/server.pem",
                        "--tlsCAFile", "/tls/server.crt",
                        "--tlsAllowConnectionsWithoutCertificates")) {
            start(container);
            assertCertificatesArePrinted("mongodb", container, 27017);
        }
    }

    private static void start(GenericContainer<?> container) {
        container.withStartupTimeout(STARTUP_TIMEOUT).start();
    }

    private static MountableFile certificate() {
        return resource("docker/server.crt");
    }

    private static MountableFile privateKey() {
        return resource("docker/server.key");
    }

    private static MountableFile resource(String path) {
        return MountableFile.forClasspathResource(path, 0644);
    }

    private static void assertCertificatesArePrinted(String scheme, GenericContainer<?> container, int port) {
        String url = "%s://%s:%d".formatted(scheme, container.getHost(), container.getMappedPort(port));

        try (ConsoleCaptor consoleCaptor = new ConsoleCaptor()) {
            Request request = CertificateRipper.print(url).build();

            Awaitility.await()
                    .atMost(60, TimeUnit.SECONDS)
                    .pollInterval(2, TimeUnit.SECONDS)
                    .untilAsserted(() -> {
                        request.run();
                        String output = String.join(System.lineSeparator(), consoleCaptor.getStandardOutput());
                        assertThat(output).containsPattern("\\* [1-9]+: " + Pattern.quote(url));
                        assertThat(output).contains("[cn=localhost]");
                    });
        }
    }

}
