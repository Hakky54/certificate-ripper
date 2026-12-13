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

import nl.altindag.crip.client.CertificateRipperClient;
import nl.altindag.crip.model.ClientConfig;
import nl.altindag.crip.model.CertificateHolder;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.Container;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.images.builder.ImageFromDockerfile;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class RdpClientRunnableIT {

    @Test
    void shouldExtractCertificateFromRdpServer() throws Exception {
        ImageFromDockerfile image = new ImageFromDockerfile()
                .withFileFromClasspath("Dockerfile", "docker/rdp/Dockerfile");

        try (GenericContainer<?> container = new GenericContainer<>(image)
                .withExposedPorts(3389)
                .withStartupTimeout(Duration.ofMinutes(5))) {
            container.start();

            Container.ExecResult result = container.execInContainer("cat", "/etc/xrdp/rdp-test.crt");
            assertThat(result.getExitCode()).as("reading the server certificate").isZero();
            X509Certificate expected = (X509Certificate) CertificateFactory.getInstance("X.509")
                    .generateCertificate(new ByteArrayInputStream(result.getStdout().getBytes(StandardCharsets.US_ASCII)));

            String url = "rdp://%s:%d".formatted(container.getHost(), container.getMappedPort(3389));
            ClientConfig config = new ClientConfig();
            config.getUrls().add(url);

            CertificateHolder holder = new CertificateRipperClient(config).getCertificateHolder();
            assertThat(holder.getUrlsToCertificates()).containsOnlyKeys(url);
            assertThat(holder.getUrlsToCertificates().get(url)).containsExactly(expected);
        }
    }

}
