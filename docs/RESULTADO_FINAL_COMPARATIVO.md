# Resultado final do experimento estrutural: dados antigos × dados novos

**Experimento:** integração direta (B1) × integração orientada pelo AAAC (B2) no Hyperledger Besu 23.4.1.
Introdução de ML-DSA-44 e troca para Falcon-512.
**Data:** 10/12/2026.
**Escopo:** apenas o experimento estrutural (métricas `git diff`). SLH-DSA e desempenho (Tabelas 1 e 2
do manuscrito) não fazem parte da missão e não foram medidos aqui.

---

## 1. Resumo

O experimento foi refeito do zero, com implementação real e simétrica nos dois cenários. O resultado
central se mantém: **na troca de algoritmo, o AAAC não reabre nenhum arquivo do núcleo do Besu (0
contra 3 na integração direta)**. Os percentuais do manuscrito, porém, **não se mantêm**:

- na **integração inicial**, o AAAC passa a custar **mais** que a integração direta (11 arquivos Java e
  760 linhas adicionadas, contra 6 e 298);
- na **troca para Falcon**, a redução de linhas cai de **97,3%** para **11,6%** (todos os `*.java`) ou
  **38,3%** (só código de produção), e a de arquivos cai de **75%** para **50%** (todos os `*.java`) ou
  **75%** (só produção).

Os números antigos vinham de uma implementação sem criptografia, com código nunca chamado, e de um B2
que, na troca, só alterava uma string. Os detalhes estão nas seções 4 e 5.

---

## 2. Fontes

| | Dados antigos | Dados novos |
|---|---|---|
| Repositório | `icemagno/besu-pqc`, commit `2d78a62` (pastas `b0-baseline`, `b1-direct-integration`, `b02-aaac-integration`) | `besu-pqc-v2`, tags `B0`, `B1.1`, `B1.2`, `B2.1`, `B2.2` |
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

Valores negativos indicam que o AAAC exigiu **mais** que a integração direta.

### 3.2 Troca ML-DSA-44 → Falcon-512 (teste central de agilidade)

| Métrica | Antigo B1 | Antigo B2 | Antigo: redução | **Novo B1** | **Novo B2** | **Novo: redução** |
|---|---|---|---|---|---|---|
| Arquivos Java afetados | 4 | 1 | 75,0% | **6** | **3** | **50,0%** |
| Linhas modificadas (Java) | 74 | 2 | 97,3% | **189** | **167** | **11,6%** |
| Só produção: arquivos | 4 | 1 | 75,0% | **4** | **1** | **75,0%** |
| Só produção: linhas modificadas | 74 | 2 | 97,3% | **115** | **71** | **38,3%** |
| **Arquivos do núcleo reeditados** | 3 | 0 | 100% | **3** | **0** | **100%** |
| Testes modificados | 0 | 0 | — | **1** | **1** | — |
| Testes criados | 0 | 0 | — | **1** | **1** | — |
| Pontos de produção dependentes de Falcon-512 (depois da troca) | não medido | não medido | — | **3** | **0** | **100%** |

Arquivos do núcleo reeditados no B1 (antigo e novo): `BesuCommand.java`, `SignatureAlgorithmFactory.java`
e o validador de cabeçalho (`MainnetBlockHeaderValidator.java` no antigo, `BlockHeaderValidator.java`
no novo). No B2 novo, a troca é: `FalconProvider.java` (novo), +1 linha no registro SPI e o teste do
validador parametrizado para os dois algoritmos.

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
| Testes | nenhum | 2 a 4 arquivos de teste por estado; testes do Besu nos módulos alterados sem regressão |
| Versionamento | pastas irmãs; sem tags; sem tabela de hashes | 5 tags; B0 com árvore idêntica ao commit oficial do Besu 23.4.1 (`4563ebb`) |

Em resumo: o B2 antigo era pequeno porque não fazia nada, e a troca dele era mínima porque não havia
artefato a adaptar. Com os dois cenários fazendo a mesma coisa, o custo das abstrações aparece na
integração inicial, e a troca no B2 passa a exigir uma classe nova de verdade.

---

## 5. Afirmações do manuscrito: o que se sustenta

| Afirmação (ML-DSA-44 → Falcon-512) | Situação com os dados novos |
|---|---|
| A integração direta reabre componentes do núcleo a cada troca; o AAAC não | **Sustenta-se** (3 × 0) |
| O AAAC confina a decisão criptográfica a um ponto de extensão | **Sustenta-se**: 1 arquivo de produção novo + 1 linha de registro |
| O AAAC elimina chamadas à biblioteca PQC no núcleo | **Sustenta-se** (2 × 0) |
| Redução de 75,0% nos arquivos afetados na troca | **Só em produção** (4 × 1). Com testes, 50,0% |
| Redução de 97,3% na superfície textual da troca | **Não se sustenta**: 11,6% (todos os `*.java`) ou 38,3% (produção) |
| Na integração inicial, o AAAC afeta menos arquivos (−50%) e linhas (−29,5%) | **Não se sustenta**: o AAAC afeta mais (11 × 6 arquivos; 760 × 298 linhas) |
| Segunda evolução Falcon-512 → SLH-DSA-SHA2-128f (95,5%) | **Sem base**: não existe implementação nem diff dessa etapa, nem no repositório antigo nem neste |

O próprio manuscrito já diz que "interfaces, adaptadores e pontos de extensão possuem custo próprio"
(seção 7.3). Os dados novos confirmam isso de forma quantitativa.

---

## 6. Limitações do experimento novo

1. A evidência PQC **não participa do consenso** e não é produzida pelos validadores em operação (missão:
   "não precisa participar do consenso"). Com o recurso desligado, que é o padrão, o nó funciona normalmente.
2. A criptografia é real, mas exercitada nos **testes unitários** (Linux). A imagem Docker de execução não
   inclui a liboqs nativa.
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

Testes de cada estado (Linux, liboqs 0.15.0): crypto 116 → 120 → 124 (B1) e 129 → 133 (B2); pacote
`ethereum.mainnet` 351 → 355 → 355 (B1) e 355 → 359 (B2); nenhuma falha. Instruções em `EXPERIMENTO.md`.
O registro completo de execução está em `docs/DIARIO_DE_EXECUCAO.md`.
