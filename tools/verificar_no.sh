#!/bin/sh
# Sobe o no Besu de um estado (imagem besu-pqc:<estado>) com a configuracao do projeto (run/),
# espera o RPC responder, consulta chainId/versao/bloco e encerra.
# Uso: sh tools/verificar_no.sh <estado> [argumentos extras do besu]
# Ex.: sh tools/verificar_no.sh B1.1 --pqc-signature-algorithm=ML-DSA-44
ESTADO="$1"; shift
# No Git Bash (Windows), impede que caminhos como /etc/besu/... sejam convertidos para C:/...
export MSYS_NO_PATHCONV=1
NOME="verif-$(echo "$ESTADO" | tr -d .)"
PORTA=18545
docker rm -f "$NOME" >/dev/null 2>&1
docker run -d --name "$NOME" -p $PORTA:8545 "besu-pqc:$ESTADO" \
  --config-file=/etc/besu/config.toml --genesis-file=/etc/besu/genesis.json --data-path=/data \
  --node-private-key-file=/etc/besu/key \
  --permissions-nodes-config-file=/etc/besu/permissions_config.toml \
  --permissions-accounts-config-file=/etc/besu/permissions_config.toml "$@" >/dev/null || exit 2

rpc() {
  curl -s -m 5 -X POST -H 'Content-Type: application/json' \
    --data "{\"jsonrpc\":\"2.0\",\"method\":\"$1\",\"params\":[],\"id\":1}" "http://127.0.0.1:$PORTA"
}

OK=0
for i in $(seq 1 60); do
  if rpc eth_chainId | grep -q result; then OK=1; break; fi
  if [ -z "$(docker ps -q -f name="^$NOME$")" ]; then break; fi
  sleep 2
done

echo "== estado: $ESTADO  argumentos extras: ${*:-(nenhum)}"
if [ $OK = 1 ]; then
  echo "web3_clientVersion: $(rpc web3_clientVersion)"
  echo "eth_chainId:        $(rpc eth_chainId)"
  echo "net_version:        $(rpc net_version)"
  echo "eth_blockNumber:    $(rpc eth_blockNumber)"
  echo "RESULTADO: no em execucao e RPC respondendo"
else
  echo "RESULTADO: FALHA (RPC nao respondeu)"
fi
echo "-- log do no (trechos):"
docker logs "$NOME" 2>&1 | grep -E -i "Starting Besu|genesis|chainId|ibft|JSON-RPC service started|ERROR|Exception|pqc|admissible|oqs|UnsatisfiedLink" | head -15
docker rm -f "$NOME" >/dev/null 2>&1
[ $OK = 1 ]
