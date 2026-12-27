#!/bin/bash
# Em diretório novo com os dois clones das tags, executar com Bash, curl e sha256sum.
set -euo pipefail
mkdir -p deps
maven=https://repo.maven.apache.org/maven2
for spec in org/junit/platform/junit-platform-console-standalone/1.10.2 org/assertj/assertj-core/3.24.2 org/mockito/mockito-core/5.3.1 net/bytebuddy/byte-buddy/1.14.4 net/bytebuddy/byte-buddy-agent/1.14.4 org/objenesis/objenesis/3.3 org/mockito/mockito-junit-jupiter/5.3.1 org/awaitility/awaitility/4.2.0 org/hamcrest/hamcrest/2.2 org/testcontainers/testcontainers/1.18.0 com/google/auto/service/auto-service-annotations/1.0.1 org/apache/commons/commons-text/1.10.0 com/github/docker-java/docker-java-api/3.3.0; do
 n=${spec%/*}
 jar=${n##*/}-${spec##*/}.jar
 curl --fail --show-error -L "$maven/$spec/$jar" -o "deps/$jar"
done
curl -fSL "$maven/org/eclipse/jdt/ecj/3.38.0/ecj-3.38.0.jar" -o ecj-3.38.0.jar
sha256sum -c artefatos.sha256
curl -fSL https://hyperledger.jfrog.io/hyperledger/besu-binaries/besu/23.4.1/besu-23.4.1.tar.gz -o besu-23.4.1.tar.gz
echo '49d3a7a069cae307497093d834f873ce7804a46dd59207d5e8321459532d318e  besu-23.4.1.tar.gz' | sha256sum -c -
tar xzf besu-23.4.1.tar.gz
