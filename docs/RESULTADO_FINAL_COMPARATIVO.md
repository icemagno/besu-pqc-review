# Resultado final do experimento estrutural: dados antigos × dados novos

**Experimento:** integração direta (B1) × integração orientada pelo AAAC (B2) no Hyperledger Besu 23.4.1.
Introdução de ML-DSA-44 e troca para Falcon-512.
**Data:** 10/12/2026.
**Adendo de 27/12/2026.** [Segunda troca, resultados e evidências](SLH_DSA.md). A comparação histórica abaixo permanece identificada pela data original.

**Escopo da campanha inicial:** apenas o experimento estrutural (métricas `git diff`). SLH-DSA e desempenho (Tabelas 1 e 2
do manuscrito) não fazem parte da missão e não foram medidos aqui.

---

## 1. Resumo

O experimento foi refeito do zero, com implementação real e simétrica nos dois cenários. O resultado
central se mantém: **na troca de algoritmo, o AAAC não reabre nenhum arquivo do núcleo do Besu (0
contra 3 na integração direta)**. Os percentuais do manuscrito, porém, **não se mantêm**:

- na **integração inicial**, o AAAC afeta **mais** arquivos e linhas que a integração direta (11 arquivos
  Java e 760 linhas adicionadas, contra 6 e 298). A diferença não indica ineficiência do framework: ela vem do
  adaptador ECDSA, que é uma funcionalidade a mais, e da estrutura do próprio framework, um custo fixo de
  adoção que não se repete na troca (decomposição na seção 3.3);
- na **troca para Falcon**, a redução de linhas cai de **97,3%** para **11,6%** (todos os `*.java`) ou
  **38,3%** (só código de produção), e a de arquivos cai de **75%** para **50%** (todos os `*.java`) ou
  **75%** (só produção).

Os números antigos vinham de uma implementação sem criptografia, com código nunca chamado, e de um B2
que, na troca, só alterava uma string. Os detalhes estão nas seções 4 e 5.

---

## 2. Fontes

| | Dados antigos | Dados novos |
|---|---|---|
| Repositório | `icemagno/besu-pqc`, commit `2d78a62` (pastas `b0-baseline`, `b1-direct-integration`, `b02-aaac-integration`) | `icemagno/besu-pqc-review` (pasta local `besu-pqc-v2`), tags `B0`, `B1.1`, `B1.2`, `B2.1`, `B2.2` |
| Números | `RESULTADOS_FINAIS_MISSAO.md`; Tabela 3 do manuscrito; `evidencia_git_diff_final/` antiga | `evidencia_git_diff_final/07_resumo_final.md` e `08_metricas_missao.md` (geradas por `tools/coletar_evidencias.py`) |
| Forma de comparação | diretórios irmãos (B0→B2.1 = 3.607 arquivos Java no diff) | commits (`git diff <tag>..<tag>`), como pede a Orientação de Coleta |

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
³ O B2 novo implementa os mesmos pontos de entrada do B1 (opção de CLI e ponto de validação), mas eles
só falam com interfaces.
⁴ Linhas adicionadas e removidas, sem comentários (inclusive Javadoc e cabeçalho de licença), linhas em
branco, `import` e `package`. Contagem gerada por `tools/contar_codigo_efetivo.py`; saída em
`evidencia_git_diff_final/11_codigo_efetivo_producao.txt`.

Valores negativos indicam que o AAAC exigiu **mais** que a integração direta.

### 3.2 Troca ML-DSA-44 → Falcon-512 (teste central de agilidade)

| Métrica | Antigo B1 | Antigo B2 | Antigo: redução | **Novo B1** | **Novo B2** | **Novo: redução** |
|---|---|---|---|---|---|---|
| Arquivos Java afetados | 4 | 1 | 75,0% | **6** | **3** | **50,0%** |
| Linhas modificadas (Java) | 74 | 2 | 97,3% | **189** | **167** | **11,6%** |
| Só produção: arquivos | 4 | 1 | 75,0% | **4** | **1** | **75,0%** |
| Só produção: linhas modificadas | 74 | 2 | 97,3% | **115** | **71** | **38,3%** |
| Só produção: linhas de código efetivo⁴ | não medido | não medido | — | **66** | **40** | **39,4%** |
| **Arquivos do núcleo reeditados** | 3 | 0 | 100% | **3** | **0** | **100%** |
| Testes modificados | 0 | 0 | — | **1** | **1** | — |
| Testes criados | 0 | 0 | — | **1** | **1** | — |
| Pontos de produção dependentes de Falcon-512 (depois da troca) | não medido | não medido | — | **3** | **0** | **100%** |

Arquivos do núcleo reeditados no B1 (antigo e novo): `BesuCommand.java`, `SignatureAlgorithmFactory.java`
e o validador de cabeçalho (`MainnetBlockHeaderValidator.java` no antigo, `BlockHeaderValidator.java`
no novo). No B2 novo, a troca é: `FalconProvider.java` (novo), +1 linha no registro SPI e o teste do
validador parametrizado para os dois algoritmos.

### 3.3 De onde vem o custo maior do AAAC na integração inicial

A contagem bruta de linhas não separa o que cada linha faz. Abaixo, o código de produção de B0→B1.1 e
de B0→B2.1 é dividido pelo papel de cada arquivo, em linhas de código efetivo (nota 4).

| Papel | B1.1 (integração direta) | B2.1 (AAAC) |
|---|---|---|
| Ponto de entrada na CLI (`BesuCommand`) | 14 | 14 |
| Ponto de validação no núcleo (`BlockHeaderValidator`) | 38: gancho, mensagem, extração da evidência e chamada à liboqs | 23: gancho, mensagem e delegação ao provider |
| Estado de ativação | 10 (`SignatureAlgorithmFactory`) | fica no registro (linha abaixo) |
| Classe do algoritmo ML-DSA-44 | 17 (`MLDSASigner`: gerar chave e assinar) | 40 (`MLDSAProvider`: gerar chave, assinar, verificar e declarar tamanhos) |
| Estrutura do framework | — | 86: interface 12; registro 37 (descoberta por SPI, capacidades, política, ativação); codec 37 (extração genérica e codificação) |
| Adaptador ECDSA (`ECDSAProvider`) | — | 45 |
| **Total** | **79** | **208** |

As 129 linhas efetivas a mais do B2.1 têm duas origens:

1. **Funcionalidade a mais: 45 linhas (35%).** O adaptador ECDSA expõe o ECDSA do Besu pela mesma
   fronteira. A missão o exige (`Signer` ← `MLDSAProvider`/`FalconProvider`/`ECDSAProvider`), mas o B1 não
   tem nada equivalente.
2. **Estrutura do framework e redistribuição de funções: as 84 restantes.** Sem o adaptador ECDSA, o
   B2.1 tem 163 linhas contra 79. A estrutura reorganiza funções que o B1 também tem: o estado de
   ativação vai para o registro, a extração da evidência vai para o codec e a verificação sai do núcleo
   para o provider. Isso explica parte da diferença de tamanho entre o `MLDSAProvider` (40) e o
   `MLDSASigner` (17); o resto vem dos métodos que declaram os tamanhos e da implementação da interface. Ela também acrescenta o que o
   B1 não tem: descoberta de providers por SPI, política de admissibilidade (capacidades ∩ política),
   faixa de tamanho da assinatura (mínimo e máximo) declarada por provider e codificador da evidência.
   Não é possível atribuir cada linha a "função equivalente" ou "função nova" sem um critério arbitrário,
   por isso a tabela não faz essa divisão.

A estrutura é um **custo fixo de adoção**. Ela é paga na integração inicial e não se repete na troca: de
B2.1 para B2.2, nenhuma linha de interface, registro ou codec mudou. No código de produção, só entrou o
`FalconProvider`, mais 1 linha no arquivo de registro SPI.

A contagem bruta amplia a diferença (148 × 490) mais que a efetiva (79 × 208), porque cada arquivo Java
novo traz um cabeçalho de licença de 14 linhas e Javadoc, no padrão do código do Besu. O B1.1 cria 1
arquivo Java de produção; o B2.1, 5. Só os cabeçalhos somam 14 linhas no B1.1 e 70 no B2.1.

**O que os dados não autorizam afirmar:**

- que o AAAC reduz linhas ou arquivos na integração inicial. Não reduz, nem na contagem bruta nem na
  efetiva;
- que o custo inicial já se pagou. Com a única troca medida, o acumulado de produção (inicial + troca),
  em linhas efetivas, é 145 no B1 e 248 no B2 (203 sem o adaptador ECDSA). Com a segunda troca medida em 27/12, os totais chegam a 211 e 288, incluindo o adaptador ECDSA.

O que já se paga na primeira troca é o **isolamento do núcleo**: 0 arquivos preexistentes do Besu
reeditados, contra 3.

---

## 4. Por que os números mudaram

| Aspecto | Antigo | Novo |
|---|---|---|
| Criptografia | nenhuma: `verify` retornava `signature.size() >= 64` e `sign` devolvia bytes zerados | real: liboqs 0.15.0 via liboqs-java (JNI); assinaturas válidas aceitas, adulteradas rejeitadas |
| Código adicionado ao Besu | não era chamado (`validatePqcBlockHeader`, `verifyPqcEvidence`, `getDirectFalconSigner`); flag de CLI nunca lida | executado: a flag `--pqc-signature-algorithm` ativa o algoritmo e o ponto de validação roda no fluxo do `BlockHeaderValidator` |
| Equivalência funcional B1 × B2 | não: o B1 tinha CLI, fábrica e validador; o B2, só um provider vazio sem chamador | sim: requisitos R1–R7 idênticos, fixados antes da implementação (`docs/ESPECIFICACAO_EXPERIMENTO.md`) |
| Padrões AAAC no B2 | ausentes (sem interface, sem SPI, sem adaptador, sem política) | os 4: `PqcSignatureProvider`, registro `ServiceLoader`, `PqcEvidenceCodec`, `PqcProviderRegistry` (capacidades ∩ política) |
| Troca no B2 | 1 string (`"ML-DSA-44"` → `"Falcon-512"`) | provider novo (`FalconProvider.java`), como previsto na missão |
| Artefato Falcon (assinatura de tamanho variável, até 752 bytes) | ignorado (só uma constante) | tratado: no B1, a regra de extração do núcleo teve de ser reescrita; no B2, o provider declara os tamanhos e o codec não muda |
| Testes | nenhum | 2 a 4 arquivos de teste por estado; suítes completas do Besu nos 3 módulos alterados, com uma regressão idêntica em B1 e B2 (seção 7) |
| Versionamento | pastas irmãs; sem tags; sem tabela de hashes | 5 tags; B0 com árvore idêntica ao commit oficial do Besu 23.4.1 (`4563ebb`) |

Em resumo: o B2 antigo era pequeno porque não fazia nada, e a troca dele era mínima porque não havia
artefato a adaptar. Com os dois cenários cumprindo os mesmos requisitos, a estrutura do framework e o
adaptador ECDSA aparecem na integração inicial (seção 3.3), e a troca no B2 passa a exigir uma classe nova
de verdade.

---

## 5. Afirmações do manuscrito: o que se sustenta

| Afirmação (ML-DSA-44 → Falcon-512) | Situação com os dados novos |
|---|---|
| A integração direta reabre componentes do núcleo a cada troca; o AAAC não | **Sustenta-se** (3 × 0) |
| O AAAC confina a decisão criptográfica a um ponto de extensão | **Sustenta-se**: 1 arquivo de produção novo + 1 linha de registro |
| O AAAC elimina chamadas à biblioteca PQC no núcleo | **Sustenta-se** (2 × 0) |
| Redução de 75,0% nos arquivos afetados na troca | **Só em produção** (4 × 1). Com testes, 50,0% |
| Redução de 97,3% na superfície textual da troca | **Não se sustenta**: 11,6% (todos os `*.java`) ou 38,3% (produção) |
| Na integração inicial, o AAAC afeta menos arquivos (−50%) e linhas (−29,5%) | **Não se sustenta**: o AAAC afeta mais (11 × 6 arquivos; 760 × 298 linhas; 208 × 79 linhas efetivas de produção). A diferença é o adaptador ECDSA mais o custo fixo da estrutura (seção 3.3) |
| Segunda evolução Falcon-512 → SLH-DSA-SHA2-128f (95,5%) | Valor antigo sem suporte. [A nova medição](SLH_DSA.md) registra redução de 38,26% nas linhas Java brutas de produção |

O próprio manuscrito já diz que "interfaces, adaptadores e pontos de extensão possuem custo próprio"
(seção 7.3). Os dados novos confirmam isso de forma quantitativa.

---

## 6. Limitações do experimento novo

1. A evidência PQC **não participa do consenso** e não é produzida pelos validadores em operação (missão:
   "não precisa participar do consenso"). Com o recurso desligado, que é o padrão, o nó funciona normalmente.
2. A criptografia é real, mas exercitada nos **testes unitários** e numa sonda sobre a distribuição
   compilada, ambos em Linux com a liboqs nativa. A imagem de execução do nó (`run/Dockerfile`, a mesma
   desde o B0) não inclui a `liboqs.so.9`. Nela, o nó sobe com a configuração do projeto e aceita a opção
   `--pqc-signature-algorithm` em todos os estados B1/B2. Mas qualquer operação PQC falha com
   `UnsatisfiedLinkError`, e por isso a verificação de evidência em operação não foi exercitada.
   Isso vale igualmente para B1 e B2 (`evidencia_git_diff_final/verificacao_nos/`).
3. A evidência vai no sufixo do `extraData`, em formato próprio do experimento.
4. A comparação mede **um** desenho acoplado plausível (o da missão: liboqs importada no núcleo, `if`s por
   algoritmo) contra **um** desenho AAAC.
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

Suítes completas de testes do Besu nos três módulos alterados (Linux, liboqs 0.15.0):

| Estado | `crypto:algorithms` | `ethereum:core` | `besu` |
|---|---|---|---|
| B0 | 116, 0 falhas | 937, 0 falhas (c) | 713, 1 falha (a) |
| B1.1 | 120, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B1.2 | 124, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.1 | 129, 0 falhas | 941, 0 falhas | 713, 2 falhas (a, b) |
| B2.2 | 133, 0 falhas | 945, 0 falhas | 713, 2 falhas (a, b) |

(a) `BesuCommandTest.posBlockCreationMaxTimeOutOfAllowedRange`: falha também no B0, que é o Besu sem
alteração. O teste espera o caractere "≤" na saída e recebe "?", porque o contêiner não usa locale UTF-8.
É uma falha do ambiente, não do código. Confirmado: com `LC_ALL=C.UTF-8`, o `BesuCommandTest` do B0 passa
348/348 (`evidencia_git_diff_final/testes/BesuCommandTest_B0_LC_ALL_C.UTF-8.txt`).
(b) `BesuCommandTest.tomlThatConfiguresEverythingExceptPermissioningToml`: o Besu exige que toda opção de
CLI conste no arquivo de teste `everything_config.toml`, e a opção nova `--pqc-signature-algorithm` não
foi incluída. É uma regressão real, idêntica em B1 e B2. Os estados congelados não foram alterados.
(c) Em `ethereum:core`, 122 testes aparecem como ignorados em todos os estados, inclusive no B0 (Besu sem
alteração). O número não muda entre os estados.

Verificação dos nós com a configuração do projeto (`run/`, IBFT2, chainId 8658; `tools/verificar_no.sh`):
os 5 estados sobem sem a opção e respondem por RPC (`besu/v23.4.1`, chainId `0x21d2`). B1.1 e B2.1 sobem
com ML-DSA-44; B1.2 e B2.2 com Falcon-512; B2.2 também com ML-DSA-44 e ECDSA-secp256k1. Os valores não
suportados são recusados na partida: B1.1 com Falcon-512, B1.2 com ML-DSA-44, B2.1 com Falcon-512
("not admissible"), B2.2 com SLH-DSA, e o B0 não conhece a opção. Ver a limitação 2.

Instruções no `README.md`.
O registro completo de execução está em `docs/DIARIO_DE_EXECUCAO.md`.
