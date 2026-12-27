#!/bin/bash
set -eu
i=$1
d=$PWD/B$i.3
root=$PWD
cp=$(printf '%s:' "$PWD"/deps/*.jar "$PWD"/besu-23.4.1/lib/*.jar)
mkdir -p "$d/crypto/algorithms/src/main/resources"
cp="$d/classes:$d/crypto/algorithms/src/main/resources:$cp$d/tools/liboqs/liboqs-java-0.3.0.jar"
if [[ $2 == build ]]; then
 mapfile -t src < <(find "$d"/{besu,crypto/algorithms,ethereum/core}/src/test/java "$d"/{crypto/services,ethereum/core}/src/test-support/java "$d"/testutil/src/main/java -name '*.java')
 java -jar ecj-3.38.0.jar -17 -nowarn -proc:none -cp "$cp" -d "$d/alltests" "${src[@]}"
 exit
fi
export LD_LIBRARY_PATH="$PWD"
cd "$d/$2"
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
{ echo 'pqc-signature-algorithm="SLH_DSA_PURE_SHA2_128F"'; cat src/test/resources/everything_config.toml; } > "$tmp/everything_config.toml"
for extra in "" "$tmp:"; do
 echo "B$i.3 overlay=${extra:+sim}"
 status=0
"$root"/j17/bin/java -Xmx768m -XX:ActiveProcessorCount=4 -javaagent:"$root"/deps/byte-buddy-agent-1.14.4.jar -cp "${extra}src/test/resources:src/main/resources:$d/testutil/src/main/resources:$d/config/src/test/resources:$d/alltests:$d/config/src/test-support/resources:$d/ethereum/core/src/test-support/resources:$cp" org.junit.platform.console.ConsoleLauncher execute --disable-ansi-colors --fail-if-no-tests --details=summary -m org.hyperledger.besu.cli.BesuCommandTest#tomlThatConfiguresEverythingExceptPermissioningToml || status=$?
 echo "status=$status"
done
