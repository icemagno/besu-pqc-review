# Experimento estrutural B0 / B1 / B2: o AAAC no Hyperledger Besu

Este repositório contém o experimento que compara duas formas de introduzir assinaturas pós-quânticas
no Hyperledger Besu 23.4.1:

- **B1, integração direta:** o núcleo do Besu conhece e chama a primitiva criptográfica;
- **B2, integração orientada pelo AAAC** (Arcabouço Arquitetural para Agilidade Criptográfica): o núcleo
  conhece apenas interfaces.

Em cada cenário foram avaliadas a introdução de ML-DSA-44, a troca para Falcon-512 e a [segunda troca para SLH-DSA-SHA2-128f](docs/SLH_DSA.md). Na segunda troca, B1 reeditou três arquivos originais do Besu e B2, nenhum. Os registros da campanha inicial até Falcon foram preservados. A segunda etapa usou JUnit diretamente no sandbox.

> **Este experimento mede arquitetura, não funcionalidade.** A pergunta é *quanto do código do Besu
> precisa ser alterado, e onde*, para introduzir e depois trocar um algoritmo de assinatura, em cada
> forma de integração. Não se mede se o Besu passa a operar como uma blockchain pós-quântica, nem o
> desempenho dos algoritmos.

Repositório: https://github.com/icemagno/besu-pqc-review

---

## 1. O que é medido e o que não é

A missão que originou o experimento define o objetivo assim: *"O artigo não quer provar que conseguimos
migrar o Besu para PQC. O artigo quer provar que o AAAC reduz o esforço de evolução criptográfica. A
validação do artigo é arquitetural, e não funcional."*

| Medido (variáveis dependentes) | **Não** medido |
|---|---|
| Arquivos afetados (criados e preexistentes modificados) | Desempenho (tempo de geração de chaves, assinatura e verificação) |
| Linhas inseridas, removidas e modificadas, brutas e de código efetivo | Segurança das implementações |
| Arquivos preexistentes do Besu reeditados | Participação da assinatura PQC no consenso (IBFT2) |
| Chamadas diretas à liboqs, no total e fora do módulo criptográfico | Produção de blocos assinados por validadores em rede |
| Pontos de produção que dependem do algoritmo concreto | Interoperabilidade entre nós e sincronização |
| Módulos Gradle afetados; testes criados e modificados | Esforço humano (horas) e risco de regressão |

Todas as métricas são **superfície textual de alteração de código**, obtidas por `git diff` entre
commits. Elas indicam acoplamento e localização das mudanças, não esforço nem qualidade.

## 2. Por que a criptografia é real, se a validação é arquitetural

A missão permitia implementações não funcionais ("Pode até devolver assinatura fictícia"). A primeira
versão deste experimento (repositório `icemagno/besu-pqc`, commit `2d78a62`, preservado sem alteração)
usou essa permissão. Isso deixou duas falhas metodológicas: os dois cenários não eram funcionalmente
equivalentes, e parte do código medido nunca era executado.

Nesta versão, as operações criptográficas são **reais** em ambos os cenários (liboqs 0.15.0 via
liboqs-java 0.3.0, JNI). A criptografia real não é o objeto da medição. Ela serve para garantir que:

1. **B1 e B2 fazem a mesma coisa.** As diferenças de `git diff` refletem só a organização arquitetural,
   e não diferenças de funcionalidade.
2. **O código medido é executado.** Ele é exercitado por testes que geram chaves, assinam, verificam e
   rejeitam assinaturas adulteradas.
3. **As particularidades de cada algoritmo aparecem no código.** Por exemplo, o Falcon-512 tem
   assinatura de tamanho variável (até 752 bytes) e o ML-DSA-44 de tamanho fixo (2420 bytes). Essa
   diferença é justamente o que a troca de algoritmo obriga a adaptar.

## 3. Condições do experimento

### 3.1 Base

- **Hyperledger Besu 23.4.1.** O commit da tag `upstream-23.4.1` tem árvore Git idêntica (hash de
  árvore `6c8dbeece50357ad233c5b920564c2781b5daf0d`) à do commit oficial
  `4563ebbcec8a32d031e862c57734c3569e0f37a6`.
- **`B0`** = Besu 23.4.1 + infraestrutura do experimento (configuração de nó em `run/`, ferramentas em
  `tools/`, especificação). **Nenhuma alteração em código Java.**

### 3.2 Requisitos comuns, fixados antes de qualquer implementação

Os requisitos R1 a R7 estão em [`docs/ESPECIFICACAO_EXPERIMENTO.md`](docs/ESPECIFICACAO_EXPERIMENTO.md).
Esse arquivo faz parte do commit `B0`, anterior a todo código de B1 e B2. Os dois cenários cumprem
exatamente os mesmos requisitos:

| ID | Requisito (idêntico em B1 e B2) |
|---|---|
| R1 | Opção de CLI `--pqc-signature-algorithm=<nome>` (vazia = desligado) |
| R2 | Geração de chaves, assinatura e verificação via liboqs |
| R3 | Mensagem assinada: `keccak256(parentHash ‖ stateRoot ‖ transactionsRoot ‖ receiptsRoot ‖ number)` (32 bytes) |
| R4 | Evidência no sufixo do `extraData`: `assinatura ‖ chavePública ‖ tamanhoAssinatura (2 bytes)` |
| R5 | Verificação no `BlockHeaderValidator`, depois das regras existentes. Com o recurso desligado, comportamento idêntico ao B0 |
| R6 | Testes unitários com criptografia real, incluindo rejeição de assinatura adulterada |
| R7 | A troca ML-DSA-44 → Falcon-512 não apaga a implementação anterior |

### 3.3 Variável independente: a forma de integração

| | B1: integração direta | B2: integração via AAAC |
|---|---|---|
| Classe do algoritmo | `MLDSASigner` / `FalconSigner` / `SlhDsaSigner`, concretas | `MLDSAProvider` / `FalconProvider` / `SlhDsaProvider`, que implementam `PqcSignatureProvider` |
| liboqs | importada e chamada também no núcleo (`BlockHeaderValidator`) | importada somente dentro dos providers |
| Seleção do algoritmo | `if` específico na CLI e flag específica na `SignatureAlgorithmFactory` | `PqcProviderRegistry`: `ServiceLoader` e política `capacidades ∩ política` |
| Tamanhos da evidência | constantes do algoritmo usadas no núcleo | declarados pelo provider e tratados pelo `PqcEvidenceCodec` |
| Algoritmo clássico | — | `ECDSAProvider`, que expõe o ECDSA do Besu pela mesma interface (exigência da missão) |

O desenho do B1 segue a orientação da missão ("adicionar chamadas diretas da liboqs", "importar liboqs
diretamente em classes do núcleo", "criar ifs específicos"). O B2 materializa os quatro padrões do AAAC:
Cryptographic Abstraction Boundary, Crypto-SPI, Cryptographic Artifact Adapter e Evolutionary
Compatibility.

**Regras de simetria:** mesma opção de CLI, mesma mensagem, mesmo formato de evidência, mesmo ponto de
validação, e o gancho no `BlockHeaderValidator` acrescentado como uma única expressão nos dois
cenários. Não houve reformatação de código existente: ela produziria linhas alteradas sem relação com a
arquitetura.

### 3.4 Estados versionados como commits

| Tag | Branch | Commit | Conteúdo |
|---|---|---|---|
| `upstream-23.4.1` | `main` | — | snapshot do Besu 23.4.1 oficial |
| `B0` | `main` | `0877308` | base + infraestrutura, sem alteração Java |
| `B1.1` | `b1-integracao-direta` | `2733774` | B0 + ML-DSA-44 por integração direta |
| `B1.2` | `b1-integracao-direta` | `90cde57` | B1.1 + troca para Falcon-512 |
| `B2.1` | `b2-integracao-aaac` | `604a6d3` | B0 + ML-DSA-44 via AAAC (ramo independente do B1) |
| `B2.2` | `b2-integracao-aaac` | `f95ef34` | B2.1 + troca para Falcon-512 |
| `B1.3` | `slh-b1.3` | `20b407d` | Troca direta para SLH-DSA |
| `B2.3` | `slh-b2.3` | `77086c7` | SLH-DSA via AAAC |

Os hashes completos estão em
[`evidencia_git_diff_final/00_tabela_hashes.md`](evidencia_git_diff_final/00_tabela_hashes.md).
Depois de congelados os sete estados, o código não foi mais alterado: só se mediu. Ferramentas,
documentos e evidências foram acrescentados depois, apenas no branch `main`, e não entram em nenhuma
comparação.

### 3.5 Ambiente

| Item | Versão |
|---|---|
| Compilação | JDK Temurin 17.0.19; Gradle 7.6 (wrapper do Besu) |
| Testes | contêiner `besu-pqc/liboqs-toolchain:0.15.0` (Ubuntu 24.04, OpenJDK 17), clone limpo do commit da tag |
| Criptografia | liboqs 0.15.0 e liboqs-java 0.3.0, compiladas em `tools/liboqs/Dockerfile` |
| Host | Windows 11 Pro; Docker Desktop 29.6.2 (WSL2, Linux x86_64) |

Como o experimento não mede tempo, o hardware não influencia os resultados.

## 4. Procedimento

1. Criar o `B0` a partir do Besu 23.4.1 e provar a procedência pelo hash de árvore.
2. Escrever a especificação (R1 a R7) e incluí-la no `B0`.
3. Implementar `B1.1` a partir do `B0` e, em seguida, `B1.2` a partir do `B1.1`.
4. Implementar `B2.1` a partir do `B0`, em ramo independente do B1, e, em seguida, `B2.2` a partir do
   `B2.1`.
5. Em cada estado: compilar, rodar os testes e criar a tag.
6. Na campanha inicial, congelar os cinco estados e coletar as métricas entre commits (`git diff <A>..<B>`), seguindo os
   Passos 1 a 7 da Orientação de Coleta.

Comparações:

| Comparação | O que mede |
|---|---|
| `B0 → B1.1` × `B0 → B2.1` | custo da integração inicial (ML-DSA-44) |
| `B1.1 → B1.2` × `B2.1 → B2.2` | custo da evolução (troca para Falcon-512), **o teste central de agilidade** |
| `B1.2 → B1.3` × `B2.2 → B2.3` | [segunda troca, para SLH-DSA-SHA2-128f](docs/SLH_DSA.md) |

O registro cronológico completo (comandos, problemas, decisões) está em
[`docs/DIARIO_DE_EXECUCAO.md`](docs/DIARIO_DE_EXECUCAO.md).

## 5. Definição das métricas

| Métrica | Definição |
|---|---|
| Arquivos afetados | arquivos no `git diff --name-status` (A = criado, M = modificado); total e somente `*.java` |
| Linhas modificadas | inserções + remoções (`git diff --numstat`) |
| Só produção | apenas `*/src/main/*.java` (exclui testes) |
| Linhas de código efetivo | linhas inseridas e removidas de produção, sem comentários (inclusive Javadoc e cabeçalho de licença), linhas em branco, `import` e `package` (`tools/contar_codigo_efetivo.py`) |
| Arquivos preexistentes do Besu reeditados | arquivos Java de produção que já existiam no Besu 23.4.1 e foram modificados |
| Chamadas diretas à liboqs | pontos de chamada da API `org.openquantumsafe.Signature` (construtor, `generate_keypair`, `sign`, `verify`) em código de produção; total e **fora do módulo `crypto:algorithms`** |
| Pontos dependentes do algoritmo | arquivos Java de produção, exceto a própria classe do algoritmo, que citam o algoritmo pelo nome ou pela classe no código (comentários não contam) |
| Testes modificados / criados | arquivos de teste preexistentes alterados / arquivos de teste novos |

Fórmula de redução, conforme o Guia de coleta: `1 − (B2 / B1)`. Valores negativos indicam que o B2
exigiu mais que o B1. A coleta é feita por `tools/coletar_evidencias.py`.

## 6. Resultados

### 6.1 Integração inicial (B0 → ML-DSA-44)

| Métrica | B1.1 | B2.1 |
|---|---|---|
| Arquivos Java afetados (criados / modificados) | 6 (3 / 3) | 11 (9 / 2) |
| Linhas Java modificadas | 299 | 761 |
| Só produção: arquivos / linhas | 4 / 148 | 7 / 490 |
| Só produção: linhas de código efetivo | 79 | 208 |
| Arquivos preexistentes do Besu modificados | 3 | 2 |
| Chamadas diretas à liboqs (total / fora de `crypto:algorithms`) | 5 / 2 | 5 / 0 |
| Pontos de produção dependentes de ML-DSA-44 | 3 | 0 |
| Testes criados | 2 | 4 |

Na integração inicial, o AAAC **afeta mais** arquivos e linhas. As 129 linhas efetivas a mais do B2.1
têm duas origens: 45 vêm do adaptador ECDSA, uma funcionalidade que o B1 não tem; as outras 84 vêm da
estrutura do framework (interface, registro e codec) e da redistribuição de funções entre arquivos. A
estrutura é um **custo fixo de adoção**: ela não muda na troca de algoritmo. A decomposição por papel
está na seção 3.3 de [`docs/RESULTADO_FINAL_COMPARATIVO.md`](docs/RESULTADO_FINAL_COMPARATIVO.md).

### 6.2 Troca ML-DSA-44 → Falcon-512 (teste central de agilidade)

| Métrica | B1.1 → B1.2 | B2.1 → B2.2 | Redução |
|---|---|---|---|
| **Arquivos preexistentes do Besu reeditados** | **3** | **0** | **100%** |
| Arquivos Java afetados | 6 | 3 | 50,0% |
| Linhas Java modificadas | 189 | 167 | 11,6% |
| Só produção: arquivos | 4 | 1 | 75,0% |
| Só produção: linhas modificadas | 115 | 71 | 38,3% |
| Só produção: linhas de código efetivo | 66 | 40 | 39,4% |
| Pontos de produção dependentes de Falcon-512 | 3 | 0 | 100% |
| Chamadas diretas à liboqs após a troca (total / fora de `crypto:algorithms`) | 8 / 2 | 10 / 0 | — |
| Testes modificados / criados | 1 / 1 | 1 / 1 | — |

No B1, a troca reabriu `BesuCommand`, `SignatureAlgorithmFactory` e `BlockHeaderValidator`, e a regra de
extração da evidência no núcleo teve de ser reescrita para a assinatura de tamanho variável. No B2, a
troca se resumiu, no código de produção, a uma classe nova (`FalconProvider`) e a uma linha no arquivo
de registro SPI. Interface, registro e codec não mudaram. O total de chamadas à liboqs é maior no
B2.2 (10 contra 8) porque cada provider carrega a própria verificação: 5 chamadas por provider. No B1.2,
cada classe de algoritmo tem 3 chamadas (as duas classes permanecem, conforme R7), e a verificação fica
uma única vez no núcleo, com 2 chamadas no `BlockHeaderValidator`.

### 6.3 Leitura

- **Sustenta-se:** com o AAAC, a evolução criptográfica fica confinada à fronteira: 0 arquivos
  preexistentes do Besu reeditados contra 3, e nenhuma chamada à liboqs fora do módulo criptográfico.
- **Não se sustenta:** que o AAAC reduza linhas ou arquivos na integração inicial.
- **Não medido:** quando o custo fixo do framework se paga. Com uma única troca, o acumulado de código
  efetivo de produção (integração + troca) é 145 no B1 e 248 no B2 (203 sem o adaptador ECDSA). Com a segunda troca, os totais sobem para 211 e 288, respectivamente, incluindo o adaptador ECDSA.

### 6.4 Segunda substituição

Na passagem de Falcon-512 para SLH-DSA-SHA2-128f foram alterados 4 e 1 arquivos Java de produção em B1 e B2. Contando também o registro SPI, foram 4 e 2 arquivos. As alterações totalizaram 115 e 72 linhas de produção, respectivamente. Veja a [análise e os resultados JUnit](docs/SLH_DSA.md).

## 7. Verificações de funcionamento

[Segunda troca e limites dos testes](docs/SLH_DSA.md). Os testes Docker abaixo pertencem à campanha anterior.

Estas verificações confirmam que o código medido compila, executa e não quebra o Besu. Elas não são
métricas do experimento.

**Suítes completas de testes do Besu** nos três módulos alterados (Linux, liboqs 0.15.0):

| Estado | `crypto:algorithms` | `ethereum:core` | `besu` |
|---|---|---|---|
| B0 | 116, 0 falhas | 937, 0 falhas | 713, 1 falha (a) |
| B1.1 | 120, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B1.2 | 124, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.1 | 129, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.2 | 133, 0 falhas | 945, 0 falhas | 713, 2 falhas (a, b) |

- (a) `BesuCommandTest.posBlockCreationMaxTimeOutOfAllowedRange` falha também no B0. A causa é o
  ambiente: o contêiner não usa locale UTF-8. Com `LC_ALL=C.UTF-8`, o B0 passa 348/348 no
  `BesuCommandTest`.
- (b) `BesuCommandTest.tomlThatConfiguresEverythingExceptPermissioningToml` falha em B1 e B2. O Besu exige
  que toda opção de CLI conste no recurso de teste `everything_config.toml`, e a opção nova não foi
  incluída. É uma regressão real, **idêntica nos dois cenários**, registrada e não corrigida para não
  alterar os estados congelados.
- Em `ethereum:core`, 122 testes aparecem como ignorados em todos os estados, inclusive no B0.

**Nós com a configuração do projeto** (`run/`: IBFT2, 4 validadores, chainId 8658). Os cinco estados
sobem e respondem por RPC. A opção PQC é aceita ou recusada na partida, conforme o estado:

| Estado | Aceita | Recusa (testado) |
|---|---|---|
| B0 | — (opção desconhecida) | ML-DSA-44 |
| B1.1 | ML-DSA-44 | Falcon-512 |
| B1.2 | Falcon-512 | ML-DSA-44 |
| B2.1 | ML-DSA-44 (e ECDSA-secp256k1) | Falcon-512: `not admissible (admissible: [ECDSA-secp256k1, ML-DSA-44])` |
| B2.2 | Falcon-512, ML-DSA-44, ECDSA-secp256k1 | SLH-DSA |

Os casos aceitos testados foram B1.1 e B2.1 com ML-DSA-44, B1.2 e B2.2 com Falcon-512, e B2.2 com
ML-DSA-44 e ECDSA-secp256k1. O ECDSA no B2.1 aparece na lista de admissíveis, mas não foi iniciado.

**Sonda criptográfica** (`tools/sonda/Sonda.java`), sobre a distribuição compilada do B2.2:

- ML-DSA-44 e Falcon-512 assinam e verificam de verdade, e rejeitam assinatura adulterada.
- Isso vale no ambiente com a liboqs nativa. A imagem de execução do nó não a contém (ver limitação 2).

## 8. Limitações

1. **A evidência PQC não participa do consenso** e nenhum validador a produz em operação. Isso segue a
   missão ("Não precisa participar do consenso"). Com o recurso desligado, que é o padrão, o nó funciona
   como o Besu original.
2. **A criptografia é exercitada nos testes e na sonda, não no nó em execução.** A imagem do nó
   (`run/Dockerfile`, a mesma desde o B0) não inclui a `liboqs.so.9`. Nela, o nó sobe e aceita a opção,
   mas qualquer operação PQC falha com `UnsatisfiedLinkError`. Como só um dos 4 validadores roda,
   nenhum bloco é produzido, e a validação da evidência em operação não foi exercitada. A limitação vale
   igualmente para B1 e B2.
3. **O formato da evidência é próprio do experimento** (sufixo do `extraData`) e não é compatível com o
   `extraData` do IBFT2 numa rede real.
4. **A comparação mede um desenho acoplado contra um desenho AAAC.** Outra integração direta, feita de
   outra forma, produziria outros números.
5. **As métricas são de superfície textual.** Não medem esforço, complexidade cognitiva nem risco.
6. **Desempenho não foi medido.** Os tempos de execução dos algoritmos estão fora do escopo deste
   repositório.

## 9. Reprodução

Os comandos abaixo usam `sh`. No Git Bash (Windows), prefixe os `docker run` com `MSYS_NO_PATHCONV=1` e
use `$(pwd -W)` no lugar de `$PWD`.

```sh
# 1. toolchain (liboqs 0.15.0 + liboqs-java 0.3.0 + JDK 17)
docker build -t besu-pqc/liboqs-toolchain:0.15.0 tools/liboqs

# 2. testes de um estado, sobre um clone limpo do commit da tag
docker run --rm -v "$PWD:/repo:ro" -v besu-pqc-gradle:/root/.gradle \
  besu-pqc/liboqs-toolchain:0.15.0 sh /repo/tools/run-tests.sh B2.2 \
  --continue :crypto:algorithms:test :ethereum:core:test :besu:test

# 3. métricas (a partir do branch main)
python tools/coletar_com_slh.py reproducao      # Passos 1–7 da Orientação de Coleta
python tools/contar_com_slh.py   # linhas brutas e de código efetivo

# 4. diff de qualquer comparação, diretamente
git diff --stat B1.1 B1.2
git diff --stat B2.1 B2.2

# 5. nó com a configuração do projeto, a partir de um checkout da tag
./gradlew installDist -x checkSpdxHeader -x compileSolidity -x checkLicenses --dependency-verification=off
docker build -f run/Dockerfile -t besu-pqc:B2.2 .
sh tools/verificar_no.sh B2.2 --pqc-signature-algorithm=Falcon-512
```

O `-x checkLicenses` é necessário em B1 e B2 porque o jar local da liboqs-java não declara licença. O
`-x checkSpdxHeader` e o `-x compileSolidity` são usados em todos os estados, inclusive no B0.

## 10. Conteúdo do repositório

| Caminho | Conteúdo |
|---|---|
| [`docs/ESPECIFICACAO_EXPERIMENTO.md`](docs/ESPECIFICACAO_EXPERIMENTO.md) | requisitos R1 a R7, padrões e métricas, escritos antes do código |
| [`docs/RESULTADO_FINAL_COMPARATIVO.md`](docs/RESULTADO_FINAL_COMPARATIVO.md) | resultados, decomposição do custo inicial e comparação com a versão anterior |
| [`docs/DIARIO_DE_EXECUCAO.md`](docs/DIARIO_DE_EXECUCAO.md) | registro cronológico completo |
| [`evidencia_git_diff_final/`](evidencia_git_diff_final/00_LEIAME.md) | saídas `git diff`, planilha Arquivo / Motivo, logs de teste e verificação dos nós |
| `tools/` | toolchain da liboqs, scripts de teste, coleta, contagem, verificação do nó e sonda |
| `run/` | configuração do nó (genesis IBFT2, `config.toml`, chave de teste) e Dockerfile |

O restante é o código-fonte do Hyperledger Besu 23.4.1 (licença Apache 2.0). O README original do Besu
continua nas tags (`git show B0:README.md`).

## 11. Relação com a versão anterior

A primeira versão do experimento está no repositório `icemagno/besu-pqc` (commit `2d78a62`) e foi
preservada sem alteração. Ela usava implementações sem criptografia, código que não era invocado, um B2
que não implementava os padrões do AAAC e pastas irmãs em vez de commits. Os números daquela versão não
devem ser usados. A comparação entre os números antigos e os novos está em
[`docs/RESULTADO_FINAL_COMPARATIVO.md`](docs/RESULTADO_FINAL_COMPARATIVO.md), e os motivos da refação,
na seção 0 do diário.
