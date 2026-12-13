FROM debian:bookworm-slim
RUN mkdir -p /tls && chmod 755 /tls
RUN apt-get update && (DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends inn2 || true) \
    && printf 'domain: example.com\ntlscertfile: /tls/server.crt\ntlskeyfile: /etc/news/key.pem\n' >> /etc/news/inn.conf \
    && sed -i 's/hosts: .*/hosts: "*"/' /etc/news/readers.conf \
    && DEBIAN_FRONTEND=noninteractive dpkg --configure -a; rm -rf /var/lib/apt/lists/*
CMD ["sh", "-c", "install -o news -g news -m 600 /tls/server.key /etc/news/key.pem && mkdir -p /run/news && chown news:news /run/news && su news -s /bin/sh -c /usr/lib/news/bin/rc.news; exec su news -s /bin/sh -c '/usr/lib/news/bin/nnrpd -D -S -p 563 -i 0.0.0.0 && sleep infinity'"]
