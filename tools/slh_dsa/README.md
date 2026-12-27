# Reprodução da segunda troca no sandbox

Ambiente Linux x86_64, JRE 17 para execução (diretório j17), Java 21 para iniciar ECJ 3.38.0 com destino 17. Os scripts trabalham na raiz de uma pasta descartável. A instalação Docker da campanha anterior não é necessária. Para repetir:

1. Em um clone completo, exporte a raiz do clone em REPO e crie uma pasta de trabalho vazia. Copie o conteúdo desta pasta tools/slh_dsa para lá e execute os comandos abaixo dentro da pasta de trabalho.
2. Extraia a [distribuição 23.4.1](https://hyperledger.jfrog.io/hyperledger/besu-binaries/besu/23.4.1/besu-23.4.1.tar.gz) em besu-23.4.1, com os JARs no subdiretório lib. SHA-256 do arquivo usado: `49d3a7a069cae307497093d834f873ce7804a46dd59207d5e8321459532d318e`. Disponibilize j17/bin/java. Como alternativa à obtenção manual, após clonar as tags no passo 4, execute `bash obter_dependencias.sh` para obter a distribuição e os JARs. Obtenha do Maven Central os JARs de artefatos.sha256 nos caminhos indicados. O binding JNI acompanha o código do experimento.
3. Disponibilize liboqs.so.9 na pasta de trabalho, versão 0.15.0, com ML-DSA-44, Falcon-512 e SLH_DSA_PURE_SHA2_128F habilitados. A execução usou a biblioteca local do sandbox, ligada a partir da versão estática. SHA-256 local: `bb0122844bb49962155da364db26882dedb4be24dd93cf39da7dbd3a9e00176e`. Compilações independentes podem gerar arquivos distintos.
4. Execute cada comando em Bash. A compilação sobrepõe as classes Java de produção alteradas desde B0 aos JARs do Besu, incluindo BesuCommand, BlockHeaderValidator e o registro SPI de B2. Os testes usam BlockHeaderTestFixture do repositório. Os módulos são executados em processos separados. Os arquivos com nomes *Test.java e *Tests.java são selecionados no diretório de teste de cada módulo. A seleção focada cobre os testes modificados desde B0 e se sobrepõe às suítes ampliadas.

```bash
for i in 1 2; do
  git clone --branch B$i.3 "$REPO" B$i.3
done
sha256sum -c artefatos.sha256
for i in 1 2; do
  bash testar.sh "$i" || exit 1
  bash suites.sh "$i" build || exit 1
  for m in crypto/algorithms ethereum/core besu; do
    if [[ $m == besu && $i == 1 ]]; then
      bash dividir.sh 1 besu cli > B1.3-cli.log 2>&1
      bash dividir.sh 1 besu outros > B1.3-outros.log 2>&1
      continue
    fi
    bash suites.sh "$i" "$m" >"B$i.3-${m##*/}.log" 2>&1
    echo "$i $m status=$?"
  done
  bash node.sh "$i"
done
cp="B2.3/classes:B2.3/crypto/algorithms/src/main/resources:B2.3/tools/liboqs/liboqs-java-0.3.0.jar:besu-23.4.1/lib/*"
j17/bin/java -version
java -jar ecj-3.38.0.jar -17 -proc:none -cp "${cp%:*}:besu-23.4.1/lib/tuweni-bytes-2.3.1.jar" Sonda.java
LD_LIBRARY_PATH="$PWD" j17/bin/java -cp ".:$cp" Sonda
```

A execução com 768 MiB esgotou o heap. Os scripts de suíte usam 2 GiB. Para B1.3, a classe BesuCommandTest e as demais classes do cliente foram separadas em dois processos. Os nós usam chaves temporárias e portas locais 18541 e 18542, sem pares. Para conferir os diffs na raiz do clone de main, execute `python3 tools/coletar_com_slh.py reproducao` e `python3 tools/contar_com_slh.py` em clone completo com as sete tags. As planilhas de motivos, os logs e os relatórios editoriais são evidências separadas da coleta automática.

Para confirmar o diagnóstico de configuração, após compilar, execute `bash toml.sh 1 besu` e `bash toml.sh 2 besu`. Cada comando roda o mesmo teste duas vezes, primeiro com o recurso da tag e depois com uma cópia temporária que lista a opção PQC.
