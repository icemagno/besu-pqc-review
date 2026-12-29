# Avaliação estrutural do AAAC no Hyperledger Besu

O experimento avalia em que medida o Arcabouço Arquitetural para Agilidade Criptográfica (AAAC) limita a
propagação de alterações no código do Hyperledger Besu durante substituições sucessivas de primitivas
criptográficas. A comparação abrange a integração direta (B1) e a integração por meio de provedores
configuráveis (B2).

Em cada abordagem, foram medidas a introdução do ML-DSA-44, a troca para Falcon-512 e a troca para
SLH-DSA-SHA2-128f. Nas duas trocas, a integração direta reeditou três arquivos preexistentes do Besu, e a
integração pelo AAAC não reeditou nenhum. Na integração inicial, o AAAC exigiu mais arquivos e mais linhas.

Repositório: https://github.com/icemagno/besu-pqc-review

**Sumário:** [1. Objetivo](#1-objetivo) · [2. Escopo](#2-escopo) · [3. Abordagens comparadas](#3-abordagens-comparadas) ·
[4. Ambiente](#4-ambiente) · [5. Estados versionados](#5-estados-versionados) · [6. Procedimento](#6-procedimento) ·
[7. Métricas](#7-métricas) · [8. Resultados](#8-resultados) ·
[9. Verificações de funcionamento](#9-verificações-de-funcionamento) · [10. Limitações](#10-limitações) ·
[11. Reprodução](#11-reprodução) · [12. Conteúdo do repositório](#12-conteúdo-do-repositório) ·
[13. Etapas da pesquisa](#13-etapas-da-pesquisa)

---

## 1. Objetivo

O experimento responde a uma pergunta de natureza arquitetural: quanto do código do Besu precisa ser
alterado, e em que pontos, para introduzir e depois trocar um algoritmo de assinatura pós-quântica em cada
forma de integração?

A hipótese avaliada é que o AAAC confina a evolução criptográfica a uma fronteira de extensão e, assim,
evita a reedição de arquivos preexistentes do Besu a cada troca. A migração funcional do Besu para uma
blockchain pós-quântica não faz parte do objetivo.

## 2. Escopo

| Medido (variáveis dependentes) | **Não** medido |
|---|---|
| Arquivos afetados (criados e preexistentes modificados) | Desempenho (tempo de geração de chaves, assinatura e verificação) |
| Linhas inseridas, removidas e modificadas, brutas e de código efetivo | Segurança das implementações |
| Arquivos preexistentes do Besu reeditados | Participação da assinatura PQC no consenso (IBFT2) |
| Chamadas diretas à liboqs, no total e fora do módulo criptográfico | Produção de blocos assinados por validadores em rede |
| Pontos de produção que dependem do algoritmo concreto | Interoperabilidade entre nós e sincronização |
| Módulos Gradle afetados; testes criados e modificados | Esforço humano (horas) e risco de regressão |

As métricas descrevem a **superfície textual de alteração do código**, obtida por `git diff` entre commits.
Elas indicam acoplamento e localização das mudanças. Não medem esforço nem qualidade.

### Papel da criptografia real

Os dois cenários executam operações criptográficas reais por meio da liboqs 0.15.0 e da liboqs-java 0.3.0
(JNI). Essas operações não são objeto de medição. Elas atendem a três condições de validade:

1. **Equivalência funcional.** B1 e B2 cumprem os mesmos requisitos. As diferenças de `git diff` decorrem
   da organização arquitetural e do adaptador ECDSA, presente apenas no B2 (seção 8.1).
2. **Execução do código medido.** Os testes geram chaves, assinam, verificam e rejeitam mensagens
   adulteradas e chaves de outro par.
3. **Exposição das particularidades de cada algoritmo.** O Falcon-512 produz assinaturas de tamanho variável
   (até 752 bytes), o ML-DSA-44 produz assinaturas de 2420 bytes e o SLH-DSA-SHA2-128f, de 17.088 bytes. A
   troca de algoritmo obriga o código a acomodar essas diferenças.

## 3. Abordagens comparadas

### 3.1 Requisitos comuns

Os requisitos R1 a R7 foram fixados antes da implementação e constam da
[especificação do experimento](docs/ESPECIFICACAO_EXPERIMENTO.md). A versão original desse documento integra
o commit `B0` (`git show B0:docs/ESPECIFICACAO_EXPERIMENTO.md`); a versão atual inclui a extensão para
SLH-DSA.

| ID | Requisito (idêntico em B1 e B2) |
|---|---|
| R1 | Opção de CLI `--pqc-signature-algorithm=<nome>` (vazia = desligado) |
| R2 | Geração de chaves, assinatura e verificação via liboqs |
| R3 | Mensagem assinada: `keccak256(parentHash ‖ stateRoot ‖ transactionsRoot ‖ receiptsRoot ‖ number)` (32 bytes) |
| R4 | Evidência no sufixo do `extraData`: `assinatura ‖ chavePública ‖ tamanhoAssinatura (2 bytes)` |
| R5 | Verificação no `BlockHeaderValidator`, depois das regras existentes. Com o recurso desligado, comportamento idêntico ao B0 |
| R6 | Testes unitários com criptografia real, incluindo rejeição de mensagem adulterada |
| R7 | A troca ML-DSA-44 → Falcon-512 não apaga a implementação anterior. A extensão aplica a mesma regra à troca para SLH-DSA |

### 3.2 Variável independente: a forma de integração

| | B1: integração direta | B2: integração pelo AAAC |
|---|---|---|
| Classe do algoritmo | `MLDSASigner` / `FalconSigner` / `SlhDsaSigner`, concretas | `MLDSAProvider` / `FalconProvider` / `SlhDsaProvider`, que implementam `PqcSignatureProvider` |
| liboqs | importada e chamada também no núcleo (`BlockHeaderValidator`) | importada somente nos provedores |
| Seleção do algoritmo | `if` específico na CLI e sinalizador específico na `SignatureAlgorithmFactory` | `PqcProviderRegistry`: `ServiceLoader` e política `capacidades ∩ política` |
| Tamanhos da evidência | constantes do algoritmo usadas no núcleo | declarados pelo provedor e tratados pelo `PqcEvidenceCodec` |
| Algoritmo clássico | — | `ECDSAProvider`, que expõe o ECDSA do Besu pela mesma interface |

O B1 representa um desenho acoplado definido previamente: chamadas diretas à liboqs, importação da
biblioteca em classes do núcleo e condicionais específicas por algoritmo. O B2 materializa os quatro padrões
do AAAC: Cryptographic Abstraction Boundary, Crypto-SPI, Cryptographic Artifact Adapter e Evolutionary
Compatibility. A [especificação](docs/ESPECIFICACAO_EXPERIMENTO.md) registra a procedência das duas
decisões.

**Regras de simetria.** Os cenários compartilham a opção de CLI, a mensagem assinada, o formato da evidência
e o ponto de validação. Em ambos, o acréscimo ao fluxo do `BlockHeaderValidator` é uma única expressão. O
código preexistente não foi reformatado, pois isso produziria linhas alteradas sem relação com a arquitetura.

## 4. Ambiente

As duas campanhas deste repositório usaram ambientes de execução distintos.

| Item | Estados até Falcon-512 (10/12/2026) | Extensão para SLH-DSA (27/12/2026) |
|---|---|---|
| Sistema | Contêiner `besu-pqc/liboqs-toolchain:0.15.0` (Ubuntu 24.04), em Docker Desktop 29.6.2 (WSL2, Linux x86_64) sobre Windows 11 Pro | Ambiente isolado (*sandbox*) Linux x86_64, sem Docker |
| Java | JDK Temurin 17.0.19 na compilação em Windows; OpenJDK 17 no contêiner | JRE 17 na execução; Java 21 para iniciar o compilador ECJ |
| Compilação | Gradle 7.6 (*wrapper* do Besu) | Eclipse ECJ 3.38.0, com as classes alteradas sobrepostas aos JARs do Besu 23.4.1 |
| Testes | Gradle, sobre clone limpo do commit da tag | JUnit Platform Console 1.10.2 |
| Criptografia | liboqs 0.15.0 e liboqs-java 0.3.0, compiladas por `tools/liboqs/Dockerfile` | liboqs 0.15.0 (biblioteca local) e liboqs-java 0.3.0 |

As métricas estruturais dependem apenas dos commits comparados. O hardware não interfere nesses valores.

## 5. Estados versionados

| Tag | Branch | Commit | Conteúdo |
|---|---|---|---|
| `upstream-23.4.1` | `main` | — | *snapshot* do Besu 23.4.1 oficial |
| `B0` | `main` | `0877308` | base + infraestrutura, sem alteração Java |
| `B1.1` | `b1-integracao-direta` | `2733774` | B0 + ML-DSA-44 por integração direta |
| `B1.2` | `b1-integracao-direta` | `90cde57` | B1.1 + troca para Falcon-512 |
| `B1.3` | `slh-b1.3` | `20b407d` | B1.2 + troca para SLH-DSA-SHA2-128f |
| `B2.1` | `b2-integracao-aaac` | `604a6d3` | B0 + ML-DSA-44 pelo AAAC (ramo independente do B1) |
| `B2.2` | `b2-integracao-aaac` | `f95ef34` | B2.1 + troca para Falcon-512 |
| `B2.3` | `slh-b2.3` | `77086c7` | B2.2 + troca para SLH-DSA-SHA2-128f |

A [tabela de hashes](evidencia_git_diff_final/00_tabela_hashes.md) apresenta os identificadores completos de
commit e de árvore.

**Procedência da base.** O commit da tag `upstream-23.4.1` tem árvore Git idêntica (hash
`6c8dbeece50357ad233c5b920564c2781b5daf0d`) à do commit oficial
`4563ebbcec8a32d031e862c57734c3569e0f37a6`. O `B0` acrescenta a essa base a configuração de nó em `run/`, as
ferramentas em `tools/` e a especificação, sem alterar código Java.

**Congelamento.** O código dos sete estados permanece inalterado desde a criação das respectivas tags.
Ferramentas, documentos e evidências posteriores ficam no branch `main` e não entram nas comparações.

## 6. Procedimento

1. O `B0` foi criado a partir do Besu 23.4.1, com procedência comprovada pelo hash de árvore.
2. A especificação (R1 a R7) foi redigida e incluída no `B0`.
3. O `B1.1` foi implementado a partir do `B0`, e o `B1.2`, a partir do `B1.1`.
4. O `B2.1` foi implementado a partir do `B0`, em ramo independente do B1, e o `B2.2`, a partir do `B2.1`.
5. Cada estado foi compilado, testado e identificado por uma tag.
6. As métricas foram coletadas entre commits (`git diff <A>..<B>`), conforme os Passos 1 a 7 da Orientação de
   Coleta, o protocolo adotado na pesquisa.
7. Na extensão, o `B1.3` foi derivado do `B1.2`, e o `B2.3`, do `B2.2`. A coleta incorporou as duas novas
   comparações.

| Comparação | Aspecto medido |
|---|---|
| `B0 → B1.1` × `B0 → B2.1` | custo da integração inicial (ML-DSA-44) |
| `B1.1 → B1.2` × `B2.1 → B2.2` | custo da primeira troca (Falcon-512) |
| `B1.2 → B1.3` × `B2.2 → B2.3` | custo da segunda troca ([SLH-DSA-SHA2-128f](docs/SLH_DSA.md)) |

O [diário de execução](docs/DIARIO_DE_EXECUCAO.md) registra comandos, problemas e decisões em ordem
cronológica.

## 7. Métricas

| Métrica | Definição |
|---|---|
| Arquivos afetados | arquivos no `git diff --name-status` (A = criado, M = modificado); total e somente `*.java` |
| Linhas modificadas | inserções + remoções (`git diff --numstat`) |
| Só produção | apenas `*/src/main/*.java`; exclui os testes e o arquivo de registro SPI |
| Linhas de código efetivo | linhas inseridas e removidas de produção, sem comentários (inclusive Javadoc e cabeçalho de licença), linhas em branco, `import` e `package` ([`tools/contar_com_slh.py`](tools/contar_com_slh.py)) |
| Arquivos preexistentes do Besu reeditados | arquivos Java de produção que já existiam no Besu 23.4.1 e foram modificados |
| Chamadas diretas à liboqs | pontos de chamada da API `org.openquantumsafe.Signature` (construtor, `generate_keypair`, `sign`, `verify`) em código de produção; total e **fora do módulo `crypto:algorithms`** |
| Pontos dependentes do algoritmo | arquivos Java de produção, exceto a própria classe do algoritmo, que citam o algoritmo pelo nome ou pela classe no código (comentários não contam) |
| Testes modificados / criados | arquivos de teste preexistentes alterados / arquivos de teste novos |

A redução relativa é `1 − (B2 / B1)`. Valores negativos indicam que o B2 exigiu mais que o B1. A coleta é
feita por [`tools/coletar_com_slh.py`](tools/coletar_com_slh.py).

Três definições admitem mais de uma leitura, e a contagem de linhas efetivas apresenta divergência em relação
ao critério declarado. O documento de [observações metodológicas](docs/OBSERVACOES_METODOLOGICAS.md) descreve
esses pontos e seus efeitos.

## 8. Resultados

Fontes: [resumo das comparações](evidencia_git_diff_final/07_resumo_final.md),
[métricas por estado](evidencia_git_diff_final/08_metricas_experimentais.md),
[classificação dos arquivos](evidencia_git_diff_final/06_classificacao_arquivos.md) e
[contagem de código efetivo](evidencia_git_diff_final/11_codigo_efetivo_producao.txt).

### 8.1 Integração inicial (B0 → ML-DSA-44)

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

Na integração inicial, o AAAC **afeta mais** arquivos e linhas. As 129 linhas efetivas adicionais do B2.1
têm duas origens. O adaptador ECDSA, funcionalidade ausente no B1, responde por 45. As outras 84 decorrem da
estrutura do arcabouço (interface, registro e codec) e da redistribuição de funções entre arquivos. A
estrutura constitui um **custo fixo de adoção**, pois não muda nas trocas de algoritmo. A seção 3.3 do
[comparativo de resultados](docs/RESULTADO_FINAL_COMPARATIVO.md#33-composição-do-custo-do-aaac-na-integração-inicial)
decompõe esse custo por papel.

### 8.2 Primeira troca: ML-DSA-44 → Falcon-512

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

No B1, a troca reabriu `BesuCommand`, `SignatureAlgorithmFactory` e `BlockHeaderValidator`. A regra de
extração da evidência no núcleo foi reescrita para acomodar a assinatura de tamanho variável.

No B2, a troca acrescentou ao código de produção uma classe (`FalconProvider`) e uma linha no arquivo de
registro SPI. A interface, o registro de provedores e o codec não mudaram.

O total de chamadas à liboqs é maior no B2.2 (10 contra 8) porque cada provedor contém a própria verificação e
soma 5 chamadas. No B1.2, cada classe de algoritmo tem 3 chamadas, as duas classes permanecem (R7) e a
verificação ocorre uma única vez no núcleo, com 2 chamadas no `BlockHeaderValidator`.

### 8.3 Segunda troca: Falcon-512 → SLH-DSA-SHA2-128f

| Métrica | B1.2 → B1.3 | B2.2 → B2.3 | Redução |
|---|---|---|---|
| **Arquivos preexistentes do Besu reeditados** | **3** | **0** | **100,00%** |
| Só produção: arquivos Java | 4 | 1 | 75,00% |
| Só produção: linhas Java modificadas | 115 | 71 | 38,26% |
| Só produção: linhas de código efetivo | 66 | 40 | 39,39% |
| Produção com registro SPI: arquivos | 4 | 2 | 50,00% |
| Produção com registro SPI: linhas | 115 | 72 | 37,39% |

O [relatório da extensão](docs/SLH_DSA.md) apresenta a tabela completa, a análise e as verificações.

### 8.4 Síntese

- **Resultado sustentado pelos dados.** Nas duas trocas, o AAAC confinou a evolução criptográfica à fronteira
  de extensão: nenhum arquivo preexistente do Besu foi reeditado, contra três na integração direta, e nenhuma
  chamada à liboqs ocorreu fora do módulo criptográfico.
- **Resultado não sustentado pelos dados.** O AAAC não reduziu linhas nem arquivos na integração inicial.
- **Custo acumulado.** Após a primeira troca, o código efetivo de produção modificado soma 145 linhas no B1 e
  248 no B2 (203 sem o adaptador ECDSA). Após a segunda, soma 211 e 288, incluído o adaptador ECDSA. Segundo
  essa métrica, o custo inicial do AAAC não foi compensado nas trocas medidas.

## 9. Verificações de funcionamento

As verificações desta seção confirmam que o código medido compila e executa. Também expõem as regressões
encontradas. Elas não integram as métricas do experimento.

### 9.1 Suítes Gradle dos estados até Falcon-512

Suítes completas dos três módulos alterados (Linux, liboqs 0.15.0). O primeiro número de cada célula é o total
de testes registrados, incluídos os ignorados.

| Estado | `crypto:algorithms` | `ethereum:core` | `besu` |
|---|---|---|---|
| B0 | 116, 0 falhas | 937, 0 falhas | 713, 1 falha (a) |
| B1.1 | 120, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B1.2 | 124, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.1 | 129, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.2 | 133, 0 falhas | 945, 0 falhas | 713, 2 falhas (a, b) |

- (a) `BesuCommandTest.posBlockCreationMaxTimeOutOfAllowedRange` falha também no B0. A causa é o ambiente: o
  contêiner não usa *locale* UTF-8. Com `LC_ALL=C.UTF-8`, o B0 passa em 348 de 348 testes do `BesuCommandTest`.
- (b) `BesuCommandTest.tomlThatConfiguresEverythingExceptPermissioningToml` falha em B1 e B2. O Besu exige que
  toda opção de CLI conste no recurso de teste `everything_config.toml`, e a nova opção não foi incluída.
  Trata-se de uma regressão real, **idêntica nos dois cenários**. Ela foi registrada e não corrigida para
  preservar os estados congelados.
- Em `ethereum:core`, 122 testes aparecem como ignorados em todos os estados, inclusive no B0.

### 9.2 Suítes JUnit da extensão para SLH-DSA

Execução direta pelo JUnit Platform Console. O denominador exclui os testes ignorados, ao contrário da tabela
anterior.

| Módulo | B1.3 aprovados / executados | B2.3 aprovados / executados | Ignorados B1 / B2 |
|---|---|---|---|
| `crypto:algorithms` | 128 / 128 | 137 / 137 | 0 / 0 |
| `ethereum:core` | 819 / 819 | 827 / 827 | 122 / 122 |
| `besu` | 699 / 700 | 699 / 700 | 0 / 0 |

A falha em `besu` é a regressão (b). O [relatório da extensão](docs/SLH_DSA.md#validação-funcional) detalha a
seleção dos testes e as diferenças em relação à execução Gradle.

### 9.3 Inicialização dos nós

Nos cinco estados até Falcon-512, um nó foi iniciado com a configuração do projeto (`run/`: IBFT2,
4 validadores, chainId 8658) e respondeu por RPC. A opção PQC foi aceita ou recusada na partida conforme o
estado:

| Estado | Aceita | Recusa (testado) |
|---|---|---|
| B0 | — (opção desconhecida) | ML-DSA-44 |
| B1.1 | ML-DSA-44 | Falcon-512 |
| B1.2 | Falcon-512 | ML-DSA-44 |
| B2.1 | ML-DSA-44 (e ECDSA-secp256k1) | Falcon-512: `not admissible (admissible: [ECDSA-secp256k1, ML-DSA-44])` |
| B2.2 | Falcon-512, ML-DSA-44, ECDSA-secp256k1 | SLH-DSA |

Foram iniciados B1.1 e B2.1 com ML-DSA-44, B1.2 e B2.2 com Falcon-512, e B2.2 com ML-DSA-44 e
ECDSA-secp256k1. No B2.1, o ECDSA consta da lista de algoritmos admissíveis, mas não foi iniciado.

Na extensão, B1.3 e B2.3 foram iniciados com `SLH_DSA_PURE_SHA2_128F`, identificador do SLH-DSA-SHA2-128f na
liboqs, e responderam por RPC com altura zero. **Nenhuma das execuções produziu blocos.** Os registros estão em
[`evidencia_git_diff_final/verificacao_nos/`](evidencia_git_diff_final/verificacao_nos/).

### 9.4 Sonda criptográfica

A [sonda](tools/sonda/Sonda.java) executa cada provedor sobre a distribuição compilada. No
[B2.2](evidencia_git_diff_final/verificacao_nos/12_sonda_pqc_B2.2.txt), ML-DSA-44 e Falcon-512 aceitaram a
assinatura válida e rejeitaram a adulterada. No
[B2.3](evidencia_git_diff_final/verificacao_nos/12_sonda_pqc_B2.3.txt), o resultado abrange também o SLH-DSA.
As execuções ocorreram em ambiente com a liboqs nativa, ausente da imagem de execução do nó (limitação 2).

## 10. Limitações

1. **A evidência PQC não participa do consenso**, e nenhum validador a produz em operação. Essa delimitação
   consta da especificação. Com o recurso desligado, que é o padrão, o fluxo de validação é o do Besu original.
2. **A criptografia foi exercitada nos testes e na sonda, e não no nó em execução.** A imagem do nó
   (`run/Dockerfile`, a mesma desde o B0) não inclui a `liboqs.so.9`. Nela, o nó inicia e aceita a opção, mas
   qualquer operação PQC falha com `UnsatisfiedLinkError`. Como apenas um dos 4 validadores é executado,
   nenhum bloco é produzido, e a validação da evidência em operação não foi exercitada. A limitação atinge
   igualmente B1 e B2.
3. **O formato da evidência é próprio do experimento** (sufixo do `extraData`) e incompatível com o
   `extraData` do IBFT2 em uma rede real.
4. **A comparação contrapõe um desenho acoplado a um desenho AAAC.** Os dois foram definidos no âmbito da
   própria pesquisa. Outra integração direta produziria outros números.
5. **As métricas são de superfície textual.** Não medem esforço, complexidade cognitiva nem risco.
6. **O desempenho não foi medido.** Os tempos de execução dos algoritmos estão fora do escopo deste
   repositório.
7. **As duas campanhas usaram procedimentos de teste distintos.** Os estados até Falcon-512 foram testados com
   Gradle. B1.3 e B2.3 foram compilados com ECJ e testados com JUnit Console, o que não constitui reprodução
   integral da compilação Gradle.

As [observações metodológicas](docs/OBSERVACOES_METODOLOGICAS.md) reúnem as divergências submetidas à avaliação
dos autores.

## 11. Reprodução

Os comandos usam `sh` e partem da raiz de um clone completo, com as tags. No Git Bash (Windows), prefixe os
`docker run` com `MSYS_NO_PATHCONV=1` e use `$(pwd -W)` no lugar de `$PWD`.

### 11.1 Métricas estruturais

Requisitos: Git e Python 3. O resultado independe do ambiente de compilação.

```sh
# coleta dos Passos 1 a 7, gravada em reproducao/ sem alterar as evidências versionadas
python tools/coletar_com_slh.py reproducao

# linhas brutas e de código efetivo
python tools/contar_com_slh.py

# diff de qualquer comparação
git diff --stat B1.1 B1.2
git diff --stat B2.1 B2.2
```

### 11.2 Testes e nós dos estados até Falcon-512

```sh
# 1. toolchain (liboqs 0.15.0 + liboqs-java 0.3.0 + JDK 17)
docker build -t besu-pqc/liboqs-toolchain:0.15.0 tools/liboqs

# 2. testes de um estado, sobre um clone limpo do commit da tag
docker run --rm -v "$PWD:/repo:ro" -v besu-pqc-gradle:/root/.gradle \
  besu-pqc/liboqs-toolchain:0.15.0 sh /repo/tools/run-tests.sh B2.2 \
  --continue :crypto:algorithms:test :ethereum:core:test :besu:test

# 3. nó com a configuração do projeto, a partir de um checkout da tag
./gradlew installDist -x checkSpdxHeader -x compileSolidity -x checkLicenses --dependency-verification=off
docker build -f run/Dockerfile -t besu-pqc:B2.2 .

# 4. verificação do nó, a partir do branch main
sh tools/verificar_no.sh B2.2 --pqc-signature-algorithm=Falcon-512
```

A opção `-x checkLicenses` é necessária em B1 e B2 porque o JAR local da liboqs-java não declara licença. As
opções `-x checkSpdxHeader` e `-x compileSolidity` foram usadas em todos os estados, inclusive no B0.

### 11.3 Testes e nós da extensão para SLH-DSA

O procedimento com ECJ e JUnit Console está descrito em [`tools/slh_dsa/README.md`](tools/slh_dsa/README.md).

## 12. Conteúdo do repositório

| Caminho | Conteúdo |
|---|---|
| [`docs/ESPECIFICACAO_EXPERIMENTO.md`](docs/ESPECIFICACAO_EXPERIMENTO.md) | requisitos R1 a R7, padrões, estados e métricas |
| [`docs/RESULTADO_FINAL_COMPARATIVO.md`](docs/RESULTADO_FINAL_COMPARATIVO.md) | resultados até Falcon-512, decomposição do custo inicial e comparação com a campanha original |
| [`docs/SLH_DSA.md`](docs/SLH_DSA.md) | resultados e verificações da extensão para SLH-DSA |
| [`docs/OBSERVACOES_METODOLOGICAS.md`](docs/OBSERVACOES_METODOLOGICAS.md) | divergências e ambiguidades submetidas à avaliação dos autores |
| [`docs/DIARIO_DE_EXECUCAO.md`](docs/DIARIO_DE_EXECUCAO.md) | registro cronológico |
| [`evidencia_git_diff_final/`](evidencia_git_diff_final/00_LEIAME.md) | saídas `git diff`, planilha Arquivo / Motivo, registros de teste e verificação dos nós |
| [`tools/`](tools/) | *toolchain* da liboqs, scripts de teste, coleta, contagem, verificação do nó e sonda |
| [`run/`](run/) | configuração do nó (gênese IBFT2, `config.toml`, chave de teste) e Dockerfile |

Os demais arquivos pertencem ao código-fonte do Hyperledger Besu 23.4.1 (licença [Apache 2.0](LICENSE)). O
README original do Besu está disponível nas tags (`git show B0:README.md`).

## 13. Etapas da pesquisa

| Etapa | Registro | Conteúdo |
|---|---|---|
| Campanha original | repositório [`icemagno/besu-pqc`](https://github.com/icemagno/besu-pqc), commit `2d78a62` | primeira versão, preservada sem alteração |
| Revisão (10/12/2026) | `B0` a `B1.2` e `B2.1` a `B2.2` | reimplementação completa, com criptografia real e estados versionados como commits |
| Extensão (27/12/2026) | `B1.3` e `B2.3` | segunda troca, para SLH-DSA-SHA2-128f |

A campanha original usou implementações sem criptografia, continha código que não era invocado, não
materializava os padrões do AAAC no B2 e comparava diretórios em vez de commits. Por isso, seus números não
devem ser usados. O [comparativo de resultados](docs/RESULTADO_FINAL_COMPARATIVO.md) confronta os valores das
duas campanhas, e a seção 0 do [diário](docs/DIARIO_DE_EXECUCAO.md) apresenta os motivos da revisão.
