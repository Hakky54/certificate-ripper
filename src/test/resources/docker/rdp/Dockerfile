FROM debian:bookworm-slim

RUN apt-get update \
    && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends xrdp openssl \
    && rm -rf /var/lib/apt/lists/* \
    && openssl req -x509 -newkey rsa:2048 -nodes -days 3650 \
        -keyout /etc/xrdp/rdp-test.key -out /etc/xrdp/rdp-test.crt -subj "/CN=certificate-ripper-rdp-test" \
    && sed -i \
        -e 's/^security_layer=.*/security_layer=tls/' \
        -e 's|^certificate=.*|certificate=/etc/xrdp/rdp-test.crt|' \
        -e 's|^key_file=.*|key_file=/etc/xrdp/rdp-test.key|' \
        /etc/xrdp/xrdp.ini \
    && mkdir -p /run/xrdp

EXPOSE 3389
CMD ["xrdp", "--nodaemon"]
