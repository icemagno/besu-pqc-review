# Resultados do experimento estrutural: campanha original e revisão

**Experimento:** integração direta (B1) × integração orientada pelo AAAC (B2) no Hyperledger Besu 23.4.1, com
introdução de ML-DSA-44 e troca para Falcon-512.
**Data da comparação:** 10/12/2026.
**Adendo de 27/12/2026:** [segunda troca, resultados e evidências](SLH_DSA.md).

Este documento confronta duas etapas da pesquisa. Nas tabelas, **Antigo** designa a campanha original
(`icemagno/besu-pqc`), e **Novo**, a revisão que reimplementou o experimento neste repositório. A extensão para
SLH-DSA é posterior à comparação e aparece apenas nos trechos que a mencionam.

**Escopo:** métricas estruturais obtidas por `git diff`. O desempenho (Tabelas 1 e 2 do manuscrito) não foi
medido.

---

## 1. Resumo

A revisão reimplementou o experimento com criptografia real e requisitos comuns aos dois cenários. O resultado
central se mantém: **na troca de algoritmo, o AAAC não reedita nenhum arquivo preexistente do Besu, contra três
na integração direta**. Os percentuais do manuscrito, porém, **não se mantêm**:

- na **integração inicial**, o AAAC afeta **mais** arquivos e linhas que a integração direta (11 arquivos Java e
  760 linhas adicionadas, contra 6 e 298). A diferença decorre do adaptador ECDSA, funcionalidade adicional, e da
  estrutura do framework, custo fixo de adoção que não se repete na troca (seção 3.3);
- na **troca para Falcon-512**, a redução de linhas passa de **97,3%** para **11,6%** (todos os `*.java`) ou
  **38,3%** (só código de produção). A redução de arquivos passa de **75%** para **50%** (todos os `*.java`) ou
  permanece em **75%** (só produção).

Os números da campanha original provinham de uma implementação sem criptografia, com código não invocado, na qual
a troca do B2 alterava apenas uma cadeia de caracteres. As seções 4 e 5 detalham as diferenças.

---

## 2. Fontes

| | Dados antigos | Dados novos |
|---|---|---|
| Repositório | `icemagno/besu-pqc`, commit `2d78a62` (pastas `b0-baseline`, `b1-direct-integration`, `b02-aaac-integration`) | `icemagno/besu-pqc-review` (pasta local `besu-pqc-v2`), tags `B0`, `B1.1`, `B1.2`, `B2.1`, `B2.2` |
| Números | `RESULTADOS_FINAIS_MISSAO.md`; Tabela 3 do manuscrito; `evidencia_git_diff_final/` antiga | [`07_resumo_final.md`](../evidencia_git_diff_final/07_resumo_final.md) e [`08_metricas_experimentais.md`](../evidencia_git_diff_final/08_metricas_experimentais.md) (coleta inicial por `tools/coletar_evidencias.py`; versão atual por `tools/coletar_com_slh.py`) |
| Forma de comparação | diretórios irmãos (B0→B2.1 = 3.607 arquivos Java no diff) | commits (`git diff <tag>..<tag>`), conforme a Orientação de Coleta |

---

## 3. Comparativo numérico

### 3.1 Integração inicial (B0 → ML-DSA-44)

| Métrica | Antigo B1 | Antigo B2 | Antigo: redução | **Novo B1** | **Novo B2** | **Novo: redução** |
|---|---|---|---|---|---|---|
| Arquivos Java afetados | 4 | 2 | 50,0% | **6** | **11** | **−83,3%** |
| Linhas adicionadas (Java) | 88 | 62¹ | 29,5% | **298** | **760** | **−155,0%** |
| Arquivos preexistentes modificados | 3 | 1 | 66,7% | **3** | **2** | **33,3%** |
| Só produção: arquivos / linhas | 4 / 88 | 2 / 62 | — | **4 / 148** | **7 / 490** | — |
| Só produção: linhas de código efetivo⁴ | não medido | não medido | — | **79** | **208** | — |
| Testes criados | 0 | 0 | — | **2** | **4** | — |
| Chamadas diretas à liboqs (total / no núcleo) | "8"² / — | 0 / — | — | **5 / 2** | **5 / 0** | — |
| Pontos de produção dependentes de ML-DSA (fora da classe do algoritmo) | não medido | não medido | — | **3** | **0** | **100%** |
| Módulos afetados | 3 | 1 | — | **3** | **3**³ | — |

¹ O manuscrito usa 62 (58 de `AAACProvider` + 4 de `BesuProvider`, somados à mão); o
`RESULTADOS_FINAIS_MISSAO.md` usa 45. O diff antigo B0→B2.1 não reproduz nenhum dos dois porque
compara diretórios.

² O código antigo não importava nem chamava a liboqs. A palavra só aparecia em logs e comentários.

³ O B2 novo implementa os mesmos pontos de entrada do B1 (opção de CLI e ponto de validação), que dependem
somente de interfaces.

⁴ Linhas adicionadas e removidas, sem comentários (inclusive Javadoc e cabeçalho de licença), linhas em
branco, `import` e `package`. Contagem gerada por `tools/contar_codigo_efetivo.py`; saída em
`evidencia_git_diff_final/11_codigo_efetivo_producao.txt`.

Valores negativos indicam que o AAAC exigiu **mais** que a integração direta.

### 3.2 Troca ML-DSA-44 → Falcon-512

| Métrica | Antigo B1 | Antigo B2 | Antigo: redução | **Novo B1** | **Novo B2** | **Novo: redução** |
|---|---|---|---|---|---|---|
| Arquivos Java afetados | 4 | 1 | 75,0% | **6** | **3** | **50,0%** |
| Linhas modificadas (Java) | 74 | 2 | 97,3% | **189** | **167** | **11,6%** |
| Só produção: arquivos | 4 | 1 | 75,0% | **4** | **1** | **75,0%** |
| Só produção: linhas modificadas | 74 | 2 | 97,3% | **115** | **71** | **38,3%** |
| Só produção: linhas de código efetivo⁴ | não medido | não medido | — | **66** | **40** | **39,4%** |
| **Arquivos preexistentes do Besu reeditados** | 3 | 0 | 100% | **3** | **0** | **100%** |
| Testes modificados | 0 | 0 | — | **1** | **1** | — |
| Testes criados | 0 | 0 | — | **1** | **1** | — |
| Pontos de produção dependentes de Falcon-512 (depois da troca) | não medido | não medido | — | **3** | **0** | **100%** |

Arquivos preexistentes reeditados no B1 (antigo e novo): `BesuCommand.java`, `SignatureAlgorithmFactory.java`
e o validador de cabeçalho (`MainnetBlockHeaderValidator.java` no antigo, `BlockHeaderValidator.java`
no novo). No B2 novo, a troca compreende o arquivo `FalconProvider.java` (criado), uma linha no registro SPI, o
teste do novo provedor e a parametrização do teste do validador para os dois algoritmos.

### 3.3 Composição do custo do AAAC na integração inicial

A contagem bruta não distingue a função das linhas. A tabela divide o código de produção de B0→B1.1 e de
B0→B2.1 pelo papel de cada arquivo, em linhas de código efetivo (nota 4).

| Papel | B1.1 (integração direta) | B2.1 (AAAC) |
|---|---|---|
| Ponto de entrada na CLI (`BesuCommand`) | 14 | 14 |
| Ponto de validação no núcleo (`BlockHeaderValidator`) | 38: gancho, mensagem, extração da evidência e chamada à liboqs | 23: gancho, mensagem e delegação ao provider |
| Estado de ativação | 10 (`SignatureAlgorithmFactory`) | incluído no registro de provedores (estrutura do framework) |
| Classe do algoritmo ML-DSA-44 | 17 (`MLDSASigner`: gerar chave e assinar) | 40 (`MLDSAProvider`: gerar chave, assinar, verificar e declarar tamanhos) |
| Estrutura do framework | — | 86: interface 12; registro 37 (descoberta por SPI, capacidades, política, ativação); codec 37 (extração genérica e codificação) |
| Adaptador ECDSA (`ECDSAProvider`) | — | 45 |
| **Total** | **79** | **208** |

As 129 linhas efetivas adicionais do B2.1 têm duas origens:

1. **Funcionalidade adicional: 45 linhas (35%).** O adaptador ECDSA expõe o ECDSA do Besu pela mesma
   fronteira. O documento de definição do experimento o prevê (`Signer` ←
   `MLDSAProvider`/`FalconProvider`/`ECDSAProvider`), mas o B1 não tem componente equivalente.
2. **Estrutura do framework e redistribuição de funções: as 84 restantes.** Sem o adaptador ECDSA, o
   B2.1 tem 163 linhas contra 79. A estrutura reorganiza funções que o B1 também tem: o estado de
   ativação vai para o registro, a extração da evidência vai para o codec e a verificação sai do núcleo
   para o provider. Isso explica parte da diferença de tamanho entre o `MLDSAProvider` (40) e o
   `MLDSASigner` (17). O restante decorre dos métodos que declaram os tamanhos e da implementação da interface.
   A estrutura também acrescenta funções ausentes no B1: descoberta de providers por SPI,
   política de admissibilidade (capacidades ∩ política),
   faixa de tamanho da assinatura (mínimo e máximo) declarada por provider e codificador da evidência.
   A atribuição de cada linha a "função equivalente" ou "função nova" exigiria um critério arbitrário; por isso,
   a tabela não apresenta essa divisão.

A estrutura é um **custo fixo de adoção**. Ele incide na integração inicial e não se repete na troca: de B2.1
para B2.2, nenhuma linha de interface, registro de provedores ou codec mudou. O código de produção recebeu apenas
o `FalconProvider` e uma linha no arquivo de registro SPI.

A contagem bruta amplia a diferença (148 × 490) mais que a efetiva (79 × 208), porque cada arquivo Java
novo traz um cabeçalho de licença de 14 linhas e Javadoc, no padrão do código do Besu. O B1.1 cria 1
arquivo Java de produção; o B2.1, 5. Só os cabeçalhos somam 14 linhas no B1.1 e 70 no B2.1.

**Limites da interpretação.** Os dados não autorizam afirmar:

- que o AAAC reduz linhas ou arquivos na integração inicial, seja na contagem bruta, seja na efetiva;
- que o custo inicial foi compensado. Após a primeira troca, o acumulado de produção (inicial + troca), em
  linhas efetivas, é 145 no B1 e 248 no B2 (203 sem o adaptador ECDSA). Após a segunda, medida em 27/12/2026, os
  totais chegam a 211 e 288, incluído o adaptador ECDSA.

O benefício observado desde a primeira troca é o **isolamento do código preexistente**: nenhum arquivo do Besu
reeditado, contra 3.

---

## 4. Causas das diferenças entre as campanhas

| Aspecto | Antigo | Novo |
|---|---|---|
| Criptografia | nenhuma: `verify` retornava `signature.size() >= 64` e `sign` devolvia bytes zerados | real: liboqs 0.15.0 via liboqs-java (JNI); assinaturas válidas aceitas, adulteradas rejeitadas |
| Código adicionado ao Besu | não era chamado (`validatePqcBlockHeader`, `verifyPqcEvidence`, `getDirectFalconSigner`); flag de CLI nunca lida | executado: a flag `--pqc-signature-algorithm` ativa o algoritmo e o ponto de validação roda no fluxo do `BlockHeaderValidator` |
| Equivalência funcional B1 × B2 | não: o B1 tinha CLI, fábrica e validador; o B2, só um provider vazio sem chamador | sim: requisitos R1–R7 idênticos, fixados antes da implementação (`docs/ESPECIFICACAO_EXPERIMENTO.md`) |
| Padrões AAAC no B2 | ausentes (sem interface, sem SPI, sem adaptador, sem política) | os 4: `PqcSignatureProvider`, registro `ServiceLoader`, `PqcEvidenceCodec`, `PqcProviderRegistry` (capacidades ∩ política) |
| Troca no B2 | 1 string (`"ML-DSA-44"` → `"Falcon-512"`) | provider novo (`FalconProvider.java`), conforme o documento de definição |
| Artefato Falcon (assinatura de tamanho variável, até 752 bytes) | ignorado (só uma constante) | tratado: no B1, a regra de extração do núcleo foi reescrita; no B2, o provider declara os tamanhos e o codec não muda |
| Testes | nenhum | 2 a 4 arquivos de teste por estado; suítes completas do Besu nos 3 módulos alterados, com uma regressão idêntica em B1 e B2 (seção 7) |
| Versionamento | pastas irmãs; sem tags; sem tabela de hashes | 5 tags; B0 com árvore idêntica ao commit oficial do Besu 23.4.1 (`4563ebb`) |

O B2 da campanha original era pequeno porque não executava operações criptográficas, e sua troca era mínima
porque não havia artefato a adaptar. Quando os dois cenários cumprem os mesmos requisitos, a estrutura do
framework e o adaptador ECDSA aparecem na integração inicial (seção 3.3), e a troca no B2 exige uma nova classe
funcional.

---

## 5. Situação das afirmações do manuscrito

| Afirmação (ML-DSA-44 → Falcon-512) | Situação com os dados novos |
|---|---|
| A integração direta reabre componentes do núcleo a cada troca; o AAAC não | **Sustenta-se** (3 × 0) |
| O AAAC confina a decisão criptográfica a um ponto de extensão | **Sustenta-se**: 1 arquivo de produção novo + 1 linha de registro |
| O AAAC elimina chamadas à biblioteca PQC no núcleo | **Sustenta-se** (2 × 0) |
| Redução de 75,0% nos arquivos afetados na troca | **Só em produção** (4 × 1). Com testes, 50,0% |
| Redução de 97,3% na superfície textual da troca | **Não se sustenta**: 11,6% (todos os `*.java`) ou 38,3% (produção) |
| Na integração inicial, o AAAC afeta menos arquivos (−50%) e linhas (−29,5%) | **Não se sustenta**: o AAAC afeta mais (11 × 6 arquivos; 760 × 298 linhas; 208 × 79 linhas efetivas de produção). A diferença decorre do adaptador ECDSA, da estrutura do framework e da redistribuição de funções (seção 3.3) |
| Segunda evolução Falcon-512 → SLH-DSA-SHA2-128f (95,5%) | Valor antigo sem suporte. [A nova medição](SLH_DSA.md) registra redução de 38,26% nas linhas Java brutas de produção |

O manuscrito reconhece que "interfaces, adaptadores e pontos de extensão possuem custo próprio" (seção 7.3). Os
dados da revisão quantificam esse custo.

---

## 6. Limitações da revisão

1. A evidência PQC **não participa do consenso** e não é produzida pelos validadores em operação, conforme o
   documento de definição ("não precisa participar do consenso"). Com o recurso
   desligado, que é o padrão, o nó funciona normalmente.
2. A criptografia é real, mas exercitada nos **testes unitários** e numa sonda sobre a distribuição
   compilada, ambos em Linux com a liboqs nativa. A imagem de execução do nó (`run/Dockerfile`, a mesma
   desde o B0) não inclui a `liboqs.so.9`. Nela, o nó inicia com a configuração do projeto e aceita a opção
   `--pqc-signature-algorithm` nos estados B1.1 a B1.2 e B2.1 a B2.2. Qualquer operação PQC, porém, falha com
   `UnsatisfiedLinkError`; por isso, a verificação de evidência em operação não foi exercitada.
   Isso vale igualmente para B1 e B2 (`evidencia_git_diff_final/verificacao_nos/`).
3. A evidência vai no sufixo do `extraData`, em formato próprio do experimento.
4. A comparação mede **um** desenho acoplado plausível (o do documento de definição: liboqs importada no
   núcleo e condicionais por algoritmo) contra **um** desenho AAAC.
5. As métricas são de superfície textual, não de esforço nem de risco de regressão.

---

## 7. Reprodução

| Estado | Commit |
|---|---|
| B0 | `0877308e21e790c3265ed1599ea122abd98d8674` |
| B1.1 | `27337746beb6f29e60e6787fc01f4c9e5600d751` |
| B1.2 | `90cde5701f42d068c42e27eb454e80a68f8bb153` |
| B2.1 | `604a6d3e84f073c6463bc855d6656186866bd99a` |
| B2.2 | `f95ef34828422d35c5d9467b605a958b6a51eba4` |

Os estados B1.3 e B2.3 constam da [tabela de hashes](../evidencia_git_diff_final/00_tabela_hashes.md).

Suítes completas de testes do Besu nos três módulos alterados (Linux, liboqs 0.15.0):

| Estado | `crypto:algorithms` | `ethereum:core` | `besu` |
|---|---|---|---|
| B0 | 116, 0 falhas | 937, 0 falhas (c) | 713, 1 falha (a) |
| B1.1 | 120, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B1.2 | 124, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.1 | 129, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.2 | 133, 0 falhas | 945, 0 falhas | 713, 2 falhas (a, b) |

- (a) `BesuCommandTest.posBlockCreationMaxTimeOutOfAllowedRange`: falha também no B0, que é o Besu sem
  alteração. O teste espera o caractere "≤" na saída e recebe "?", porque o contêiner não usa locale UTF-8. A
  falha é do ambiente, e não do código: com `LC_ALL=C.UTF-8`, o `BesuCommandTest` do B0 passa 348/348
  (`evidencia_git_diff_final/testes/BesuCommandTest_B0_LC_ALL_C.UTF-8.txt`).
- (b) `BesuCommandTest.tomlThatConfiguresEverythingExceptPermissioningToml`: o Besu exige que toda opção de
  CLI conste no arquivo de teste `everything_config.toml`, e a nova opção `--pqc-signature-algorithm` não foi
  incluída. Trata-se de regressão real, idêntica em B1 e B2. Os estados congelados não foram alterados.
- (c) Em `ethereum:core`, 122 testes aparecem como ignorados em todos os estados, inclusive no B0 (Besu sem
  alteração). O número não muda entre os estados.

Verificação dos nós com a configuração do projeto (`run/`, IBFT2, chainId 8658; `tools/verificar_no.sh`):
os cinco estados iniciam sem a opção e respondem por RPC (`besu/v23.4.1`, chainId `0x21d2`). B1.1 e B2.1 iniciam
com ML-DSA-44; B1.2 e B2.2 com Falcon-512; B2.2 também com ML-DSA-44 e ECDSA-secp256k1. Os valores não
suportados são recusados na partida: B1.1 com Falcon-512, B1.2 com ML-DSA-44, B2.1 com Falcon-512
("not admissible"), B2.2 com SLH-DSA, e o B0 não conhece a opção. Ver a limitação 2.

As instruções de reprodução constam do [README](../README.md#11-reprodução), e o registro completo de execução, do
[diário](DIARIO_DE_EXECUCAO.md). As divergências de contagem e de definição estão reunidas nas
[observações metodológicas](OBSERVACOES_METODOLOGICAS.md).
