# Reprodução da extensão para SLH-DSA (B1.3 e B2.3)

Este roteiro repete a compilação, os testes, a inicialização dos nós e a sonda dos estados B1.3 e B2.3. Os resultados estão no [relatório da extensão](../../docs/SLH_DSA.md).

## Requisitos

- Linux x86_64, Bash, Git, curl e sha256sum.
- JRE 17 para a execução, no diretório `j17` da pasta de trabalho (`j17/bin/java`).
- Java 21 no `PATH`, para iniciar o ECJ 3.38.0 com destino 17.
- `liboqs.so.9`, versão 0.15.0, na pasta de trabalho, com ML-DSA-44, Falcon-512 e SLH_DSA_PURE_SHA2_128F habilitados.

A execução original usou uma biblioteca local, ligada a partir da versão estática, com SHA-256 `bb0122844bb49962155da364db26882dedb4be24dd93cf39da7dbd3a9e00176e`. Compilações independentes podem gerar arquivos distintos. O *binding* JNI acompanha o código do experimento. A instalação Docker usada nos estados até Falcon-512 não é necessária.

## Procedimento

1. Em um clone completo, com as tags, exporte a raiz do clone em `REPO`. Crie uma pasta de trabalho vazia e descartável, copie para ela o conteúdo de `tools/slh_dsa` e execute nela os comandos seguintes, em Bash.

2. Clone os dois estados:

```bash
for i in 1 2; do
  git clone --branch B$i.3 "$REPO" B$i.3
done
```

3. Obtenha a distribuição do Besu e os JARs com `bash obter_dependencias.sh`. Para a obtenção manual, extraia a [distribuição 23.4.1](https://hyperledger.jfrog.io/hyperledger/besu-binaries/besu/23.4.1/besu-23.4.1.tar.gz) em `besu-23.4.1`, com os JARs no subdiretório `lib`, e baixe do Maven Central os JARs listados em `artefatos.sha256`, nos caminhos indicados. SHA-256 da distribuição usada: `49d3a7a069cae307497093d834f873ce7804a46dd59207d5e8321459532d318e`.

4. Compile, teste, inicie os nós e execute a sonda:

```bash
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

## Execução dos testes

A compilação sobrepõe aos JARs do Besu as classes Java alteradas desde B0, incluindo `BesuCommand` e `BlockHeaderValidator`, e o registro SPI de B2. Os testes usam o `BlockHeaderTestFixture` do repositório.

O script `testar.sh` executa a seleção focada, que cobre os testes modificados desde B0. Os scripts `suites.sh` e `dividir.sh` selecionam os arquivos `*Test.java` e `*Tests.java` no diretório de teste de cada módulo, com um processo por módulo. A seleção focada se sobrepõe às suítes ampliadas.

A execução com 768 MiB esgotou o *heap*. Por isso, os scripts de suíte usam 2 GiB. Em B1.3, a classe `BesuCommandTest` e as demais classes do cliente foram separadas em dois processos.

Os nós usam chaves temporárias e as portas locais 18541 e 18542, sem pares. Nenhum bloco é produzido.

## Diagnóstico da opção de CLI

A suíte `besu` contém uma falha conhecida, causada pela ausência da opção PQC em `everything_config.toml`. Para confirmar o diagnóstico, após a compilação, execute `bash toml.sh 1 besu` e `bash toml.sh 2 besu`. Cada comando executa o mesmo teste duas vezes: primeiro com o recurso da tag e depois com uma cópia temporária que lista a opção.

## Conferência das métricas

Na raiz de um clone completo da `main`, com as sete tags, execute `python3 tools/coletar_com_slh.py reproducao` e `python3 tools/contar_com_slh.py`. A planilha de motivos, os registros de execução e os relatórios em `docs/` não são produzidos pela coleta automática.
