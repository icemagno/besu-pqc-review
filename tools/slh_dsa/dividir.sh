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
args=()
while IFS= read -r f;do if [[ $f == */BesuCommandTest.java ]]; then continue; fi; f=${f#src/test/java/}; f=${f%.java}; args+=(-c "${f//\//.}"); done < <(find src/test/java -name '*Test.java' -o -name '*Tests.java'|sort)
if [[ $3 == cli ]];then args=(-c org.hyperledger.besu.cli.BesuCommandTest);fi
"$root"/j17/bin/java -Xmx2g -XX:ActiveProcessorCount=4 -javaagent:"$root"/deps/byte-buddy-agent-1.14.4.jar -cp "src/test/resources:src/main/resources:$d/testutil/src/main/resources:$d/config/src/test/resources:$d/alltests:$d/config/src/test-support/resources:$d/ethereum/core/src/test-support/resources:$cp" org.junit.platform.console.ConsoleLauncher execute --disable-ansi-colors --fail-if-no-tests --details=summary "${args[@]}"
