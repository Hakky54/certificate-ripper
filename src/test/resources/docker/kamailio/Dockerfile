FROM debian:bookworm-slim
RUN mkdir -p /tls && chmod 755 /tls
RUN apt-get update && apt-get install -y --no-install-recommends kamailio kamailio-tls-modules && rm -rf /var/lib/apt/lists/*
CMD ["kamailio", "-DD", "-E", "-f", "/tls/kamailio.cfg"]
