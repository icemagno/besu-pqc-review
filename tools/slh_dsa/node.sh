#!/bin/bash
set -eu
i=$1
d=B$i.3
port=1854$i
tmp=$(mktemp -d)
export LD_LIBRARY_PATH="$PWD"
j17/bin/java -XX:ActiveProcessorCount=3 -Xmx768m -cp "$d/classes:$d/crypto/algorithms/src/main/resources:$d/tools/liboqs/*:besu-23.4.1/lib/*" org.hyperledger.besu.Besu --genesis-file="$d/run/genesis.json" --data-path="$tmp" --p2p-enabled=false --rpc-http-enabled --rpc-http-host=127.0.0.1 --rpc-http-port="$port" --network-id=8658 --sync-mode=FULL --pqc-signature-algorithm=SLH_DSA_PURE_SHA2_128F > "node$i.log" 2>&1 &
pid=$!
trap 'kill "$pid" 2>/dev/null || true; wait "$pid" || true; rm -rf "$tmp"' EXIT
rpc(){ curl --noproxy '*' -fsS -m 4 -H 'Content-Type: application/json' --data "{\"jsonrpc\":\"2.0\",\"method\":\"$1\",\"params\":[],\"id\":1}" "http://127.0.0.1:$port"; }
for n in {1..60};do
 kill -0 "$pid" || exit 1
 if rpc eth_chainId 2>/dev/null|grep -q 'result';then
 for m in web3_clientVersion eth_chainId net_version eth_blockNumber;do echo "$m $(rpc "$m")";done
 exit 0
 fi
 sleep 1
done
exit 1
