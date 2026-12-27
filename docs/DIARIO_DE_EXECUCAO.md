# Diário de Execução — Experimento Estrutural B0 / B1 / B2 (refeito)

Registro cronológico de tudo o que foi feito, com comandos, resultados, problemas e decisões. Ele
substitui, para este experimento, a `memoria_do_projeto.md` do repositório original.

- **Responsável pela execução:** Carlos Magno, com assistência do Claude (Anthropic) no Claude Code.
- **Máquina:** Windows 11 Pro; JDK Temurin 17.0.19; Docker Desktop 29.6.2 (WSL2, motor Linux x86_64, 12 CPUs).
- **Repositório original (preservado, sem alteração):** `c:\Magno\Projetos\besu-pqc`, GitHub
  `icemagno/besu-pqc`, último commit `2d78a62`.
- **Repositório deste experimento:** `c:\Magno\Projetos\besu-pqc-v2` (local), publicado como GitHub
  `icemagno/besu-pqc-review` (https://github.com/icemagno/besu-pqc-review).

---

## 0. Motivação para refazer (2026-12-09/10)

Uma auditoria do repositório original, feita a partir do parecer do revisor (`novas/diretivas.txt`,
itens 1 e 3), encontrou:

1. `MLDSASigner`, `FalconSigner` e `AAACProvider` não executavam criptografia. `verify` retornava
   `signature.size() >= 64` e `sign` devolvia um vetor de bytes zerados. Não havia nenhum import da
   liboqs; a palavra "liboqs" só aparecia em logs e comentários.
2. Os métodos adicionados (`validatePqcBlockHeader`, `verifyPqcEvidence`, `getDirectFalconSigner`) e a
   flag `--pqc-direct-algorithm` nunca eram chamados ou lidos (código morto).
3. O B2 não seguia a missão: não havia interface `Signer`, nem `MLDSAProvider`/`FalconProvider`/
   `ECDSAProvider`, nem ponto de chamada no Besu. A troca B2.1→B2.2 era apenas uma string alterada.
4. B0, B1 e B2 eram pastas irmãs, não commits derivados. O diff B0→B2.1 resultava em 5.417 arquivos,
   violando o Passo 2 e o Passo 3 da `Orientacao_Coleta_Git_Diff_AAAC.pdf`.
5. Não havia tags nem tabela de hashes; os números de B2.1 divergiam (45 vs 62 linhas).
6. A métrica "chamadas diretas à liboqs" (8) não correspondia a nenhuma chamada existente no código.
7. A métrica "testes modificados" não era medida: não existia nenhum teste.

**Decisão:** refazer tudo do zero, seguindo a missão e os documentos de planejamento, com estados
versionados como commits. O repositório original fica preservado como registro.

**Fora do escopo (não pedido pela missão nem pelos markdowns):** SLH-DSA e medições de desempenho.

---

## 1. Verificação do ambiente original (2026-12-09)

| Item | Resultado |
|---|---|
| JDK 17.0.19 e JDK 21.0.11 (Temurin) | instalados; o build usa o 17 (o Gradle 7.6 do Besu 23.4.1 não suporta o 21) |
| Gradle 7.6 | em cache (`~/.gradle/wrapper/dists/gradle-7.6-bin`) |
| Compilação do B2 original (`:crypto:algorithms:compileJava`) | `BUILD SUCCESSFUL in 49s` |
| Docker Desktop | estava parado; iniciado; motor 29.6.2 ativo |
| Imagens `besu:b0-baseline`, `besu:b1-direct-integration`, `besu:b2-aaac-integration` | existentes; `--version` → `besu/v23.4.1/linux-x86_64/openjdk-java-17` |
| WSL | apenas a distro `docker-desktop` (a `Ubuntu-24.04` citada na memória original não está instalada) |

---

## 2. B0 — base do Besu com procedência verificável (2026-12-10)

### 2.1 Clone do upstream

```
git ls-remote https://github.com/hyperledger/besu refs/tags/23.4.1 refs/tags/23.4.1^{}
  -> 4563ebbcec8a32d031e862c57734c3569e0f37a6  (commit "Release 23.4.1 (#5501)")
git clone --depth 1 --branch 23.4.1 https://github.com/hyperledger/besu besu-pqc-v2
```

Comparação com o `b0-baseline` original (`diff -rq`, ignorando `build/`, `.gradle`, `.git`): o original
diferia do upstream apenas em `build.gradle`, `.dockerignore` e nas pastas `run-b0/` e `data/`.
Nenhum arquivo Java estava alterado.

### 2.2 Snapshot com árvore idêntica ao upstream

Clones rasos (`--depth 1`) dão problema de push para outro remoto. Por isso o repositório foi recriado
(`git init`) com um commit inicial que é snapshot da tag 23.4.1. Para provar a procedência, o hash da
**árvore** Git desse commit tem de ser igual ao da árvore do commit upstream.

Problemas encontrados até a igualdade:

1. **Bits de execução perdidos no Windows** em 10 arquivos (`gradlew`, `gradlew.bat`, `docker/test.sh`,
   scripts `bench-*.sh` etc.). Solução: `git update-index --chmod=+x` nesses arquivos.
2. **Submódulo ausente.** O upstream registra
   `ethereum/referencetests/src/reference-test/external-resources` como submódulo (gitlink
   `04f338a6e673a6b4d906ec9d6d2bc939309357a5`). Solução:
   `git update-index --add --cacheinfo 160000,04f338a6...,<caminho>`.

Resultado:

```
arvore upstream (4563ebb^{tree}): 6c8dbeece50357ad233c5b920564c2781b5daf0d
arvore do commit inicial:         6c8dbeece50357ad233c5b920564c2781b5daf0d   (idênticas)
```

Tag: `upstream-23.4.1`. Para verificar: `git rev-parse upstream-23.4.1^{tree}` e comparar com
`git rev-parse 4563ebb^{tree}` num clone do Besu oficial.

### 2.3 Infraestrutura (sem alteração em código Java)

| Arquivo | Motivo |
|---|---|
| `build.gradle` | plugin `com.github.hierynomus.license` `0.16.1-fix` → `0.16.1`; o repositório do `-fix` está offline (mesma correção do Registro 06 da memória original) |
| `.dockerignore` | permite copiar `build/install/besu` para a imagem (igual ao original) |
| `run/` | configuração do nó IBFT2 (cópia de `run-b0/`) e scripts Docker. Pasta **única e genérica** para todos os estados, para não aparecer nos diffs B1/B2 |
| `tools/liboqs/Dockerfile` | toolchain Ubuntu 24.04: liboqs 0.15.0 (C, compartilhada) + liboqs-java 0.3.0 (JNI), OpenJDK 17, Maven, python3 |
| `tools/liboqs/liboqs-java-0.3.0.jar` | jar do binding gerado pela toolchain (dependência de compilação) |
| `tools/run-tests.sh` | executa tarefas Gradle sobre um **clone limpo de um commit/tag exato**, em Linux, com a liboqs disponível |

Comandos sempre usados no build (os mesmos da memória original):
`--dependency-verification=off -x checkSpdxHeader -x compileSolidity`.

Problema na toolchain: a primeira compilação da liboqs-java falhou com `fatal error: jni.h: No such file`.
Solução: `ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` antes do `mvn package`.

### 2.4 Verificação da criptografia real (smoke test, fora do repositório)

Programa Java mínimo dentro da toolchain (`javac`/`java` com `-Djava.library.path=/out/native`):

```
ML-DSA-44  pk=1312 sig=2420 verify=true adulterada=false
Falcon-512 pk=897  sig=657  verify=true adulterada=false
```

### 2.5 Compilação e testes do B0

- Windows: `gradlew installDist ...` → `besu --version` = `besu/v23.4.1/windows-x86_64/openjdk-java-17`.
- Windows, `:crypto:algorithms:test`: 116 testes, **4 falhas**, todas em `SECP256R1Test`
  (`NoClassDefFoundError: BesuNativeEC`). A biblioteca nativa `secp256r1` do besu-native não tem
  versão para Windows. É limitação do ambiente; o código não tem alteração.
- Linux (contêiner da toolchain, clone limpo do commit `bd1a461`), `:crypto:algorithms:test`:
  **116 testes, 0 falhas, 0 erros**.

Decisão: todos os testes oficiais do experimento rodam em Linux via `tools/run-tests.sh`, sempre
sobre o commit exato que está sendo medido.

### 2.6 Especificação do experimento

`docs/ESPECIFICACAO_EXPERIMENTO.md` foi escrito **antes** de qualquer código B1/B2 e entra no
commit `B0`. Ele fixa os requisitos comuns R1–R7, a variável independente (organização
arquitetural), os estados, as tags e as métricas. Aprovado pelo responsável em 2026-12-10.

---

## 3. B1.1 — integração direta ML-DSA-44 (2026-12-10)

Branch `b1-integracao-direta`, a partir da tag `B0`. Tag `B1.1` = commit `2733774`.

### 3.1 O que foi implementado (requisitos R1–R6 da especificação)

| Arquivo | Tipo | Conteúdo |
|---|---|---|
| `crypto/algorithms/build.gradle` | M | `api files(".../liboqs-java-0.3.0.jar")`; `api` para que o núcleo (`ethereum/core`) também enxergue a liboqs, porque a missão pede o import direto da liboqs no núcleo |
| `crypto/.../MLDSASigner.java` | A | classe concreta: gera o par de chaves e assina via `org.openquantumsafe.Signature`; constantes fixas de ML-DSA-44 (1312 / 2420 bytes) |
| `crypto/.../SignatureAlgorithmFactory.java` | M | flag estática `mlDsaEnabled` com `enableMlDsa()`, `disableMlDsa()` e `isMlDsaEnabled()` (específicos de ML-DSA) |
| `ethereum/core/.../BlockHeaderValidator.java` | M | **núcleo importa `org.openquantumsafe.Signature`** e `MLDSASigner`; depois das regras existentes, `&& (!isMlDsaEnabled() \|\| validateMlDsaEvidence(header))`; `pqcEvidenceMessage()` (R3); extração da evidência com tamanhos de ML-DSA fixos (R4); verificação chamando a liboqs diretamente |
| `besu/.../BesuCommand.java` | M | opção `--pqc-signature-algorithm`; em `instantiateSignatureAlgorithmFactory()`, `if ("ML-DSA-44".equals(...)) enableMlDsa(); else if (!vazio) erro` |
| `crypto/.../MLDSASignerTest.java` | A (teste) | tamanhos; verificação real via liboqs; rejeição de mensagem adulterada e de chave de outro par |
| `ethereum/core/.../BlockHeaderValidatorPqcTest.java` | A (teste) | cabeçalho com evidência válida aceito; evidência de outro bloco rejeitada; sem evidência rejeitado; com PQC desligado, aceito |

### 3.2 Decisões tomadas durante a implementação

1. **Verificação no núcleo, não no `MLDSASigner`.** A primeira versão tinha `MLDSASigner.verify()`.
   Como a missão pede "importar liboqs diretamente em classes do núcleo", a verificação foi movida para o
   `BlockHeaderValidator`, que chama a liboqs. O `verify` do `MLDSASigner` foi removido para não deixar
   código sem uso.
2. **Diff mínimo no código existente.** A primeira versão do gancho reformatava o `return rules.stream()...`
   em uma variável, gerando 8 linhas de ruído. Ela foi reescrita para alterar **uma única linha** do
   código original (`});` → `}) && (...)`). O mesmo critério vale para o B2.
3. **ErrorProne (`-Werror`)**: `String.getBytes()` sem charset (`DefaultCharset`) quebrou a compilação dos
   testes. Corrigido com `getBytes(UTF_8)`.

### 3.3 Verificações

- Compilação completa (Windows, JDK 17): `compileJava` OK; `installDist` OK.
- `besu --help` lista `--pqc-signature-algorithm=<STRING>`.
- `besu --network=dev --pqc-signature-algorithm=FOO` → `Unsupported --pqc-signature-algorithm: FOO (supported: ML-DSA-44)`.
- `besu --network=dev --pqc-signature-algorithm=ML-DSA-44` → `Starting Besu` (nó sobe; encerrado após 40 s).
  O aviso `win32-x86-64/eth_arithmetic.dll not found` é do Besu em Windows e também ocorre no B0.
- Testes em Linux, sobre o commit exato `27337746beb6f29e60e6787fc01f4c9e5600d751`:
  ```
  run-tests.sh HEAD :crypto:algorithms:test :ethereum:core:test --tests 'org.hyperledger.besu.ethereum.mainnet.*'
  crypto/algorithms: testes=120 falhas=0 erros=0   (116 do B0 + 4 novos)
  ethereum/core (pacote mainnet): testes=355 falhas=0 erros=0
  ```

### 3.4 `git diff B0..B1.1` (prévia; a medição oficial é feita no final)

```
7 files changed, 299 insertions(+), 1 deletion(-)
15  0  besu/.../cli/BesuCommand.java                         M
 1  0  crypto/algorithms/build.gradle                        M
60  0  crypto/.../MLDSASigner.java                           A
20  0  crypto/.../SignatureAlgorithmFactory.java             M
60  0  crypto/.../MLDSASignerTest.java                       A (teste)
52  1  ethereum/core/.../BlockHeaderValidator.java           M
91  0  ethereum/core/.../BlockHeaderValidatorPqcTest.java    A (teste)
```

### 3.5 Limitação registrada

A imagem Docker de execução (`run/Dockerfile`, base `eclipse-temurin:17-jre-jammy`) não inclui a
liboqs nativa. Com o PQC desligado (padrão), o nó funciona normalmente. Ligar o PQC em produção
exigiria a biblioteca nativa e um produtor de evidências; isso está fora do escopo da missão ("não
precisa participar do consenso"). A criptografia real é exercitada pelos testes em Linux.

---

## 4. B1.2 — troca ML-DSA-44 → Falcon-512 na integração direta (2026-12-10)

Tag `B1.2` = commit `90cde57`, filho de `B1.1`.

### 4.1 Consulta prévia à liboqs (`Signature.print_details()`)

```
ML-DSA-44   pk=1312  sk=2560  assinatura máx.=2420 (fixa)
Falcon-512  pk=897   sk=1281  assinatura máx.=752  (variável; ~655-660 na prática)
```

Como a assinatura Falcon tem tamanho variável, a regra de extração da evidência no núcleo teve de ser
**reescrita**, e não só renomeada: em vez de exigir o tamanho exato, verifica `1..752`.

### 4.2 O que foi alterado (como faria um desenvolvedor na integração direta)

| Arquivo | Tipo | Alteração |
|---|---|---|
| `crypto/.../FalconSigner.java` | A | classe concreta nova para Falcon-512 (liboqs) |
| `crypto/.../SignatureAlgorithmFactory.java` | M | `mlDsaEnabled` / `enableMlDsa` / `disableMlDsa` / `isMlDsaEnabled` → equivalentes Falcon |
| `ethereum/core/.../BlockHeaderValidator.java` | M | import `MLDSASigner` → `FalconSigner`; gancho → `isFalconEnabled()`/`validateFalconEvidence`; regra de tamanho reescrita (variável); nome do algoritmo e logs |
| `besu/.../BesuCommand.java` | M | `if ("ML-DSA-44")` → `if ("Falcon-512")`, `enableFalcon()`; descrição e mensagem de erro |
| `crypto/.../FalconSignerTest.java` | A (teste) | espelho do `MLDSASignerTest` |
| `ethereum/core/.../BlockHeaderValidatorPqcTest.java` | **M (teste existente modificado)** | passa a usar `FalconSigner` e `enableFalcon()/disableFalcon()`, porque o núcleo só suporta um algoritmo |

Regra R7: `MLDSASigner.java` e `MLDSASignerTest.java` **não foram apagados**. No B1 eles deixam de ser
usados pelo núcleo, pois a integração direta só comporta o algoritmo fixo no código.

### 4.3 Verificações

- Compilação completa e `installDist` OK (Windows).
- `--pqc-signature-algorithm=ML-DSA-44` → `Unsupported ... (supported: Falcon-512)`: o ML-DSA deixou de ser
  selecionável.
- `--pqc-signature-algorithm=Falcon-512` → `Starting Besu`.
- Testes em Linux, commit `90cde5701f42d068c42e27eb454e80a68f8bb153`:
  ```
  crypto/algorithms: testes=124 falhas=0 erros=0   (120 + 4 FalconSignerTest)
  ethereum/core (pacote mainnet): testes=355 falhas=0 erros=0
  ```

### 4.4 `git diff B1.1..B1.2` (prévia)

```
6 files changed, 155 insertions(+), 34 deletions(-)
 4   4  besu/.../cli/BesuCommand.java                         M
60   0  crypto/.../FalconSigner.java                          A
11  11  crypto/.../SignatureAlgorithmFactory.java             M
60   0  crypto/.../FalconSignerTest.java                      A (teste)
13  12  ethereum/core/.../BlockHeaderValidator.java           M
 7   7  ethereum/core/.../BlockHeaderValidatorPqcTest.java    M (teste)
```

---

## 5. B2.1 — integração ML-DSA-44 via AAAC (2026-12-10)

Branch `b2-integracao-aaac`, a partir da **mesma** tag `B0` do B1 (o B2 não herda nada do B1).
Tag `B2.1` = commit `604a6d3`.

### 5.1 O que foi implementado: mesmos requisitos R1–R6 do B1, organizados pelos 4 padrões

| Arquivo | Tipo | Padrão AAAC / papel |
|---|---|---|
| `crypto/.../aaac/PqcSignatureProvider.java` | A | **Cryptographic Abstraction Boundary**: interface (nome, tamanhos dos artefatos, `newSigner()`, `verify()`) e `Signer` aninhado |
| `crypto/.../aaac/MLDSAProvider.java` | A | implementação ML-DSA-44; único arquivo do B2.1 que importa a liboqs |
| `crypto/.../aaac/ECDSAProvider.java` | A | adaptador do ECDSA secp256k1 já existente no Besu (pedido no diagrama da missão: `Signer ← MLDSAProvider / FalconProvider / ECDSAProvider`) |
| `crypto/.../aaac/PqcProviderRegistry.java` | A | **Crypto-SPI** (descoberta por `ServiceLoader`) + **Evolutionary Compatibility** (só ativa algoritmos em `capacidades ∩ política`; `setPolicy`, `admissible`) |
| `crypto/.../aaac/PqcEvidenceCodec.java` | A | **Cryptographic Artifact Adapter**: codifica/decodifica a evidência com os tamanhos declarados pelo provider |
| `crypto/src/main/resources/META-INF/services/...PqcSignatureProvider` | A | registro SPI (`ECDSAProvider`, `MLDSAProvider`) |
| `crypto/algorithms/build.gradle` | M | a mesma linha de dependência do B1 |
| `ethereum/core/.../BlockHeaderValidator.java` | M | o mesmo ponto do B1, com o gancho também em **uma única linha** (`&& PqcProviderRegistry.active().map(p -> validatePqcEvidence(p, header)).orElse(true)`); `pqcEvidenceMessage()` idêntico ao B1; **não importa liboqs nem cita algoritmo** |
| `besu/.../BesuCommand.java` | M | a mesma opção `--pqc-signature-algorithm`; delega para `PqcProviderRegistry.activate(nome)`, sem `if` por algoritmo |
| testes: `MLDSAProviderTest`, `ECDSAProviderTest`, `PqcProviderRegistryTest` (crypto), `BlockHeaderValidatorPqcTest` (core) | A | equivalentes aos testes do B1, mais os testes do registro e da política |

### 5.2 Decisões e problemas

1. **Nomes conforme a especificação congelada no B0.** A primeira versão da interface chamava-se
   `SignerProvider` (nome do `implementation_plan.md`). Foi renomeada para `PqcSignatureProvider`, o nome
   fixado em `docs/ESPECIFICACAO_EXPERIMENTO.md`, antes do commit.
2. **Código sem uso removido antes do commit**: o método `PqcProviderRegistry.provider(String)` não tinha
   chamador.
3. **Política (`setPolicy`)**: só é exercitada pelos testes, já que o R1 prevê apenas a seleção por
   CLI. No B1, `disableMlDsa()` também só é usado em teste. A situação é simétrica.
4. **ECDSA**: o `verify(data, ...)` do Besu aplica keccak por padrão. O adaptador usa o pré-processador
   identidade porque a mensagem já é um hash de 32 bytes.

### 5.3 Verificações

- Compilação e `installDist` OK.
- `--pqc-signature-algorithm=Falcon-512` → `Algorithm Falcon-512 is not admissible (admissible: [ECDSA-secp256k1, ML-DSA-44])`.
  Isso também mostra que o `ServiceLoader` encontra os providers na distribuição empacotada.
- `--pqc-signature-algorithm=ML-DSA-44` → `Starting Besu`.
- Testes em Linux, commit `604a6d3e84f073c6463bc855d6656186866bd99a`: crypto **129/129**; ethereum.mainnet **355/355**.

---

## 6. B2.2 — troca ML-DSA-44 → Falcon-512 via AAAC (2026-12-10)

Tag `B2.2` = commit `f95ef34`, filho de `B2.1`.

| Arquivo | Tipo | Alteração |
|---|---|---|
| `crypto/.../aaac/FalconProvider.java` | A | provider novo (897 bytes de chave; assinatura de 1 a 752 bytes) |
| `META-INF/services/...PqcSignatureProvider` | M | +1 linha de registro |
| `crypto/.../aaac/FalconProviderTest.java` | A (teste) | espelho do `MLDSAProviderTest` |
| `ethereum/core/.../BlockHeaderValidatorPqcTest.java` | **M (teste existente modificado)** | parametrizado para rodar com `ML-DSA-44` **e** `Falcon-512` |

**Nenhum arquivo de produção do núcleo foi tocado.** `BlockHeaderValidator`, `BesuCommand`,
`PqcEvidenceCodec` e `PqcProviderRegistry` ficaram inalterados. Selecionar o Falcon é só configuração
(`--pqc-signature-algorithm=Falcon-512`). Pela regra R7, o ML-DSA continua disponível (coexistência).

**Decisão sobre o teste do validador:** no B1.2, o teste do ponto de validação passou a exercitar o
Falcon, inclusive a assinatura de tamanho variável no codec. Para o B2.2 comprovar a mesma coisa, o teste
equivalente foi parametrizado com os dois algoritmos. Por isso ele conta como "teste modificado" também no
B2 (1 = 1). Não criar esse teste teria favorecido o B2 na métrica, à custa de cobertura.

Verificações: `FOO` → `not admissible (admissible: [ECDSA-secp256k1, Falcon-512, ML-DSA-44])`;
`Falcon-512` e `ML-DSA-44` → `Starting Besu`. Testes em Linux, commit
`f95ef34828422d35c5d9467b605a958b6a51eba4`: crypto **133/133**; ethereum.mainnet **359/359** (os 4
testes do validador passam a rodar 2 vezes cada).

---

## 7. Congelamento e coleta (2026-12-10)

### 7.1 Limpeza do repositório antes da coleta

A busca no upstream feita para comparar as árvores (seção 2.2) tinha trazido a tag `23.4.1` e deixado o
arquivo `.git/shallow` (commit `4563ebb` "grafted"). Foram removidos (`git tag -d 23.4.1`,
`rm .git/shallow`, `git reflog expire --expire=now --all`, `git gc --prune=now`). Depois disso:
8 commits, `git fsck` sem erros. Nenhum commit do experimento foi alterado.

### 7.2 Ferramenta de coleta

`tools/coletar_evidencias.py` implementa os Passos 1–7 da `Orientacao_Coleta_Git_Diff_AAAC.pdf`, sempre
entre tags, e acrescenta as métricas da missão. Definições adotadas:

- **Arquivos do core reeditados**: arquivos Java de produção que já existiam no Besu 23.4.1 upstream e
  foram modificados.
- **Chamadas diretas à liboqs**: pontos de chamada da API `org.openquantumsafe.Signature` (construtor,
  `generate_keypair`, `sign`, `verify`) em código de produção, no total e no núcleo (fora do
  `crypto:algorithms`).
- **Pontos dependentes do algoritmo**: arquivos Java de produção, exceto a própria classe do algoritmo,
  que citam o algoritmo no código.
  *Ajuste feito durante a coleta:* a primeira versão contava menções em comentários e marcava a interface
  `PqcSignatureProvider` como dependente de ML-DSA só por causa do Javadoc (`e.g. "ML-DSA-44"`). A
  definição passou a ignorar comentários; literais de texto continuam contando. A regra vale igual nos
  dois cenários, e no B1 a contagem não mudou (3), porque as referências lá estão no código.
- Primeira versão lenta (abria milhares de arquivos com `git show`): substituída por `git grep`, de
  aproximadamente 5 min para aproximadamente 5 s.

### 7.3 Testes de cada estado congelado

Executados em sequência com `tools/run-tests.sh <tag> :crypto:algorithms:test :ethereum:core:test --tests 'org.hyperledger.besu.ethereum.mainnet.*'`,
em Linux (toolchain Ubuntu 24.04, liboqs 0.15.0), cada um sobre um clone limpo da tag. Logs completos em
`evidencia_git_diff_final/testes/`.

| Estado | Commit testado | crypto:algorithms | ethereum:core (pacote mainnet) |
|---|---|---|---|
| B0 | `0877308e21e790c3265ed1599ea122abd98d8674` | 116/116 | 351/351 |
| B1.1 | `27337746beb6f29e60e6787fc01f4c9e5600d751` | 120/120 | 355/355 |
| B1.2 | `90cde5701f42d068c42e27eb454e80a68f8bb153` | 124/124 | 355/355 |
| B2.1 | `604a6d3e84f073c6463bc855d6656186866bd99a` | 129/129 | 355/355 |
| B2.2 | `f95ef34828422d35c5d9467b605a958b6a51eba4` | 133/133 | 359/359 |

Nenhuma falha, nenhum erro e nenhum teste ignorado. Os testes preexistentes do Besu nos dois módulos
alterados continuam passando em todos os estados, ou seja, nenhuma regressão foi introduzida.

---

## 8. Resultados (2026-12-10)

Fonte: `evidencia_git_diff_final/07_resumo_final.md` e `08_metricas_missao.md`.

### 8.1 Tabela do Passo 7 (somente `*.java`)

| Comparação | Java afetados | Criados | Existentes modificados | Inserções | Remoções | Linhas modificadas | Core reeditados |
|---|---|---|---|---|---|---|---|
| B0 → B1.1 | 6 | 3 | 3 | 298 | 1 | 299 | 3 |
| B1.1 → B1.2 | 6 | 2 | 4 | 155 | 34 | 189 | 3 |
| B0 → B2.1 | 11 | 9 | 2 | 760 | 1 | 761 | 2 |
| B2.1 → B2.2 | 3 | 2 | 1 | 149 | 18 | 167 | **0** |

Recorte de produção (sem testes): B1.1→B1.2 = 4 arquivos / 115 linhas; B2.1→B2.2 = 1 arquivo / 71 linhas.
Testes modificados na troca: 1 em cada cenário.

### 8.2 Leitura dos resultados

1. **Integração inicial: o AAAC afeta mais arquivos e linhas, por razões identificáveis.** São 11 arquivos
   Java e 761 linhas, contra 6 e 299 (−83% e −155% pelas fórmulas do Guia). Só na produção, em linhas de
   código efetivo (sem comentários, Javadoc, cabeçalho de licença, linhas em branco, `import` e
   `package`; `tools/contar_codigo_efetivo.py`), são 208 contra 79. As 129 linhas a mais se dividem em:
   - **45 do adaptador ECDSA**, uma funcionalidade a mais que a missão exige e que o B1 não tem;
   - **84 da estrutura do framework** (interface, registro e codec) **e da redistribuição de funções entre
     arquivos**. A estrutura reorganiza funções que o B1 também tem (estado de ativação, extração da
     evidência) e acrescenta descoberta por SPI, política de admissibilidade, faixa de tamanhos por
     provider e codificador. A tabela por papel está em `docs/RESULTADO_FINAL_COMPARATIVO.md`, seção 3.3.

   A estrutura é custo fixo de adoção: não muda na troca (B2.1→B2.2 não toca em interface, registro nem
   codec). Não é ineficiência, mas o dado também não autoriza dizer que o AAAC reduz linhas na integração
   inicial, como fazia a Tabela 3 do manuscrito, nem que o custo já se pagou. O acumulado efetivo
   (inicial + troca) é 145 no B1 e 248 no B2 (203 sem o ECDSA), e não há segunda troca medida.
2. **Evolução: o AAAC isola o núcleo.** Na troca para Falcon, o B1 reeditou os 3 arquivos de produção
   preexistentes do Besu (`BesuCommand`, `SignatureAlgorithmFactory`, `BlockHeaderValidator`). O B2 não
   reeditou nenhum (redução de 100%) e mudou 1 arquivo de produção (`FalconProvider`, novo) mais 1 linha
   de registro SPI.
3. **Liboqs no núcleo:** o B1 tem 2 pontos de chamada da liboqs no `BlockHeaderValidator` (núcleo); o B2,
   zero. Pontos de produção dependentes do algoritmo fora da classe do algoritmo: B1 = 3 em cada estado;
   B2 = 0.
4. **A superfície textual não cai na proporção do manuscrito.** Considerando todos os `*.java`, a troca
   custou 189 linhas no B1 e 167 no B2 (redução de 11,6%). Só na produção, 115 contra 71 (38,3%); em código
   efetivo de produção, 66 contra 40 (39,4%). Os 97,3% do manuscrito vinham da troca de uma string num stub vazio.

**Conclusão para o artigo:** a hipótese central (a evolução fica confinada à fronteira, sem reabrir o
núcleo) se sustenta com implementação real e simétrica. Não se sustenta a afirmação de que a integração
inicial afeta menos linhas e arquivos: o AAAC afeta mais, e a diferença se explica pelo adaptador ECDSA e
pelo custo fixo da estrutura do framework (item 1).

---

## 9. Limitações (para declarar ao revisor)

1. A evidência PQC **não participa do consenso** e nenhum validador a produz em operação. O nó funciona
   normalmente com o recurso desligado, que é o padrão. Isso segue a missão ("não precisa participar do
   consenso").
2. A criptografia é real (liboqs 0.15.0 via JNI), mas exercitada **apenas nos testes unitários** e numa
   sonda sobre a distribuição compilada, em Linux com a liboqs nativa. A imagem de execução do nó
   (`run/Dockerfile`) não inclui a `liboqs.so.9`: o nó sobe e aceita a opção, mas qualquer operação PQC
   falha com `UnsatisfiedLinkError` (seção 10.3). Vale igualmente para B1 e B2.
3. A **mensagem assinada** (R3) é um hash de 32 bytes de campos do cabeçalho, sem o `extraData`. A
   evidência vai no sufixo do `extraData` (R4), formato próprio do experimento e incompatível com o
   `extraData` do IBFT2 se fosse ligado em rede.
4. O B1 segue a orientação da missão de acoplar diretamente (liboqs importada no núcleo, `if`s
   específicos). Outro desenvolvedor poderia integrar diretamente de outra forma: a comparação mede **um**
   desenho acoplado plausível contra **um** desenho AAAC.
5. As métricas são de superfície textual (`git diff`), não de esforço ou de risco.
6. **Desempenho não foi medido** neste experimento (fora da missão). As Tabelas 1 e 2 do manuscrito vêm de
   outro trabalho.

---

## 10. Pendências da parte de implementação: testes funcionais, nós e planilha (2026-12-10)

A missão pede, para cada estado: compilar, executar, confirmar que funciona e "rodar nossos testes
funcionais", e, para o B1, uma planilha "Arquivo | Motivo". Nenhum teste funcional foi entregue pela
coordenação. Por decisão do responsável pela implementação, os **testes funcionais são as suítes de
testes do próprio Besu** nos três módulos alterados pelo experimento (`crypto:algorithms`,
`ethereum:core`, `besu`). Nenhum estado congelado (tags) foi alterado nesta etapa. As ferramentas e os
documentos novos ficam só no `main`.

### 10.1 Suítes completas de testes do Besu

Comando, em cada estado (clone limpo do commit da tag, Linux, liboqs 0.15.0):

```
MSYS_NO_PATHCONV=1 docker run --rm -v "$(pwd -W):/repo:ro" -v besu-pqc-gradle:/root/.gradle \
  besu-pqc/liboqs-toolchain:0.15.0 sh /repo/tools/run-tests.sh <tag> \
  --continue :crypto:algorithms:test :ethereum:core:test :besu:test
```

| Estado | `crypto:algorithms` | `ethereum:core` | `besu` |
|---|---|---|---|
| B0 | 116, 0 falhas | 937, 0 falhas, 122 ignorados | 713, 1 falha (a) |
| B1.1 | 120, 0 falhas | 941, 0 falhas, 122 ignorados | 713, 2 falhas (a, b) |
| B1.2 | 124, 0 falhas | 941, 0 falhas, 122 ignorados | 713, 2 falhas (a, b) |
| B2.1 | 129, 0 falhas | 941, 0 falhas, 122 ignorados | 713, 2 falhas (a, b) |
| B2.2 | 133, 0 falhas | 945, 0 falhas, 122 ignorados | 713, 2 falhas (a, b) |

Para identificar as falhas, o `tools/run-tests.sh` passou a listar o nome e a mensagem de cada caso que
falha. Depois o `BesuCommandTest` foi rodado isoladamente em B0, B1.1 e B2.2:

- **(a) `posBlockCreationMaxTimeOutOfAllowedRange`.** Falha também no B0, que é o Besu sem alteração. O
  teste espera "≤" na mensagem e recebe "?". Hipótese: locale do contêiner sem UTF-8. **Confirmada:** com
  `-e LC_ALL=C.UTF-8 -e LANG=C.UTF-8`, o `BesuCommandTest` do B0 passa 348/348. É uma falha do ambiente.
- **(b) `tomlThatConfiguresEverythingExceptPermissioningToml`.** Falha em B1.1, B1.2, B2.1 e B2.2 com
  `Expecting empty but was: ["--pqc-signature-algorithm"]`. O Besu exige que toda opção de CLI conste no
  recurso de teste `besu/src/test/resources/everything_config.toml`. A opção nova não foi incluída. É uma
  **regressão real e idêntica nos dois cenários**. A correção seria 1 linha nesse arquivo em B1.1 e B2.1,
  mas os estados estão congelados, então ela fica registrada e não foi aplicada. Como é igual nos dois
  cenários, não altera a comparação.

Os 122 testes ignorados de `ethereum:core` são os mesmos em todos os estados, inclusive no B0.

Arquivos: `evidencia_git_diff_final/testes/testes_completos_<tag>.txt`, `testes_completos_resumo.txt`,
`BesuCommandTest_<tag>.txt`, `BesuCommandTest_B0_LC_ALL_C.UTF-8.txt`.

### 10.2 Nós com a configuração do projeto (`run/`)

Imagens: em cada estado, `installDist` numa worktree do commit da tag
(`c:\Magno\Projetos\besu-pqc-v2-wt\<tag>`), depois `docker build -f run/Dockerfile -t besu-pqc:<tag> .`.

Ocorrências:

1. A primeira tentativa de `installDist` em B1/B2 falhou na tarefa `checkLicenses`: o jar local
   `liboqs-java-0.3.0.jar` não declara licença (`No license found`). É uma checagem de empacotamento, não
   de código. O build foi refeito com `-x checkLicenses`, como já se fazia com `-x checkSpdxHeader`. O B0
   não depende do jar.
2. A primeira rodada de verificação falhou em todos os estados, inclusive no B0, que antes tinha passado.
   A causa foi o Git Bash convertendo `/etc/besu/...` em caminho do Windows nos argumentos do
   `docker run`. Correção no `tools/verificar_no.sh`: `export MSYS_NO_PATHCONV=1`. O filtro de log
   também passou a mostrar linhas de PQC e liboqs.

Resultados (`tools/verificar_no.sh <tag> [--pqc-signature-algorithm=<alg>]`; porta 18545):

| Estado | Opção | Resultado |
|---|---|---|
| B0, B1.1, B1.2, B2.1, B2.2 | nenhuma | sobe; `besu/v23.4.1/linux-x86_64/openjdk-java-17`, chainId `0x21d2`, net 8658, bloco 0 |
| B1.1 | ML-DSA-44 | sobe, RPC responde |
| B1.2 | Falcon-512 | sobe, RPC responde |
| B2.1 | ML-DSA-44 | sobe, RPC responde |
| B2.2 | Falcon-512 / ML-DSA-44 / ECDSA-secp256k1 | sobe, RPC responde (os três) |
| B1.1 | Falcon-512 | recusado: `Unsupported --pqc-signature-algorithm: Falcon-512 (supported: ML-DSA-44)` |
| B1.2 | ML-DSA-44 | recusado: `Unsupported ... ML-DSA-44 (supported: Falcon-512)` |
| B2.1 | Falcon-512 | recusado: `Algorithm Falcon-512 is not admissible (admissible: [ECDSA-secp256k1, ML-DSA-44])` |
| B2.2 | SLH-DSA | recusado: `... not admissible (admissible: [ECDSA-secp256k1, Falcon-512, ML-DSA-44])` |
| B0 | ML-DSA-44 | recusado: `Unknown option` |

A rede tem 4 validadores IBFT2 e só um nó roda, então nenhum bloco é produzido (bloco 0). Isso confirma
partida, leitura da opção e configuração, mas não exercita a validação da evidência em operação.

Arquivos: `evidencia_git_diff_final/verificacao_nos/10_verificacao_nos.txt` e
`10_verificacao_nos_negativos.txt`. Linhas de log de depuração do RPC e de carga de bibliotecas nativas
opcionais do Besu (`JsonRpcExecutor`, `NativeLibrary`) foram filtradas.

### 10.3 Sonda: a criptografia na distribuição compilada e na imagem do nó

Como nenhum bloco é produzido, foi escrita uma sonda (`tools/sonda/Sonda.java`). Compilada contra a
distribuição do B2.2, ela ativa cada provider pelo `PqcProviderRegistry`, gera chave, assina, verifica e
tenta verificar uma assinatura adulterada.

- Toolchain com a liboqs nativa (`LD_LIBRARY_PATH=/out/native`): ML-DSA-44 (pk 1312, sig 2420) e
  Falcon-512 (pk 897, sig ~656) dão `valida=true adulterada=false`.
- Imagem do nó `besu-pqc:B2.2`: `UnsatisfiedLinkError: ... liboqs-jni.so: liboqs.so.9: cannot open shared
  object file`. O jar traz a `liboqs-jni.so`, mas ela depende da `liboqs.so.9`, que o `run/Dockerfile`
  (congelado desde o B0) não instala. As imagens do B1 usam o mesmo jar e a mesma base, então a limitação
  vale igualmente para os dois cenários. Não foi corrigida para não alterar os estados congelados.

Arquivo: `evidencia_git_diff_final/verificacao_nos/12_sonda_pqc_B2.2.txt`.

### 10.4 Planilha Arquivo | Motivo

`evidencia_git_diff_final/09_planilha_arquivo_motivo.md` e `.csv` (separador `;`, UTF-8 com BOM, para
Excel): uma linha por arquivo alterado nas 4 comparações. A lista confere exatamente com
`git diff --name-only` em cada comparação.

### 10.5 Código efetivo

`tools/contar_codigo_efetivo.py` conta, no código de produção, as linhas brutas e as de código efetivo
(sem comentários, Javadoc, cabeçalho de licença, linhas em branco, `import` e `package`). A saída está em
`evidencia_git_diff_final/11_codigo_efetivo_producao.txt` e alimenta a seção 8.2 e a seção 3.3 de
`docs/RESULTADO_FINAL_COMPARATIVO.md`.

Correções de leitura feitas nesta etapa, antes de qualquer envio:

- Uma conta feita durante a análise, que dizia que, com a mesma função, o B2 escreve menos (124 × 148),
  **estava errada**. O `BlockHeaderValidator` do B2 é menor porque a extração da evidência foi para o
  codec. A conta foi descartada e não entrou em nenhum documento.
- Um valor de código efetivo da troca dito durante a análise (62 × 40) não se reproduz. O valor da
  ferramenta é **66 × 40**.
- O comparativo dizia "testes do Besu sem regressão". Isso foi corrigido com os resultados de 10.1.

## 27/12/2026 — extensão para SLH-DSA-SHA2-128f

Foram gerados dois commits locais a partir das tags Falcon. Os diffs 05 e 06 complementam as quatro comparações anteriores. O Gradle 7.6 não resolveu o plugin Spotless 6.12.0. Compilamos as classes alteradas com ECJ sobre os JARs do Besu 23.4.1. O Mockito exigiu o agente Byte Buddy e a execução ampliada exigiu os recursos de testutil. Os resultados após os ajustes estão no [relatório da etapa](SLH_DSA.md). Os registros anteriores descrevem a campanha original.
