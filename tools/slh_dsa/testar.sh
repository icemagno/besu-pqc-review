#!/bin/bash
set -euo pipefail
i=$1
d=B$i.3
mkdir -p "$d/classes"
cp=$(printf '%s:' deps/*.jar besu-23.4.1/lib/*.jar)
cp="$cp$d/tools/liboqs/liboqs-java-0.3.0.jar"
mapfile -t src < <(git -C "$d" diff --name-only B0 HEAD -- '*.java' |sed "s@^@$d/@")
src+=("$(find "$d/ethereum/core/src" -name BlockHeaderTestFixture.java |head -1)")
java -jar ecj-3.38.0.jar -17 -nowarn -proc:none -cp "$cp" -d "$d/classes" "${src[@]}"
exp=()
for f in "${src[@]}";do
 if [[ "$f" == *Test.java ]];then exp+=(-c "$(sed -n 's/^package \(.*\);/\1/p' "$f").$(basename "$f" .java)");fi
done
export LD_LIBRARY_PATH="$PWD"
j17/bin/java -javaagent:deps/byte-buddy-agent-1.14.4.jar -cp "$d/classes:$d/crypto/algorithms/src/main/resources:$cp" org.junit.platform.console.ConsoleLauncher execute --disable-ansi-colors --fail-if-no-tests --details=tree "${exp[@]}"
