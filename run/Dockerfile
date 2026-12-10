FROM eclipse-temurin:17-jre-jammy

LABEL maintainer="Besu PQC Project"
LABEL description="Hyperledger Besu Besu PQC (estado do experimento conforme tag Git)"

# Instalar utilitarios uteis
RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /opt/besu

# Copiar a distribuicao compilada do Besu (relativo a raiz do projeto)
COPY build/install/besu/ /opt/besu/

# Copiar os arquivos de configuracao da pasta run-b0
COPY run/ /etc/besu/

# Expor portas RPC, WS, Prometheus e P2P
EXPOSE 8545 8546 9545 30303 30303/udp

# Diretorio de persistencia de dados do no
VOLUME ["/data"]

# Executar o no Besu com as configuracoes de run/
ENTRYPOINT ["/opt/besu/bin/besu"]
CMD [ \
  "--config-file=/etc/besu/config.toml", \
  "--genesis-file=/etc/besu/genesis.json", \
  "--data-path=/data", \
  "--node-private-key-file=/etc/besu/key", \
  "--permissions-nodes-config-file=/etc/besu/permissions_config.toml", \
  "--permissions-accounts-config-file=/etc/besu/permissions_config.toml" \
]
