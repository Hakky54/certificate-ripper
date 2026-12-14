daemonize = false
pidfile = "/tmp/prosody.pid"
modules_enabled = { "roster"; "saslauth"; "tls"; "disco"; }
allow_registration = false
c2s_require_encryption = true
legacy_ssl_ports = { 5223 }
ssl = { key = "/tls/server.key"; certificate = "/tls/server.crt"; }
VirtualHost "localhost"
