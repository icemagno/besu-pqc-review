# Diário de Execução — Experimento Estrutural B0 / B1 / B2 (refeito)

Registro cronológico de tudo o que foi feito, com comandos, resultados, problemas e decisões. Ele
substitui, para este experimento, a `memoria_do_projeto.md` do repositório original.

- **Responsável pela execução:** Carlos Magno, com assistência do Claude (Anthropic) no Claude Code.
- **Máquina:** Windows 11 Pro; JDK Temurin 17.0.19; Docker Desktop 29.6.2 (WSL2, motor Linux x86_64, 12 CPUs).
- **Repositório original (preservado, sem alteração):** `c:\Magno\Projetos\besu-pqc`, GitHub
  `icemagno/besu-pqc`, último commit `2d78a62`.
- **Repositório deste experimento:** `c:\Magno\Projetos\besu-pqc-v2`.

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
