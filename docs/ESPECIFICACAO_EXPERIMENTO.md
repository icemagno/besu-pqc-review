# Especificação do Experimento Estrutural B0 / B1 / B2

Este documento fixa os requisitos que B1 e B2 devem cumprir, para que os dois cenários sejam funcionalmente
equivalentes e a comparação meça a diferença de organização arquitetural.

A especificação original integra o commit `B0` e antecede as implementações
(`git show B0:docs/ESPECIFICACAO_EXPERIMENTO.md`). A versão atual incorpora a extensão de 27/12/2026 e a
revisão editorial de 28/12/2026. Os requisitos e as métricas não mudaram.

**Fontes.** `missão.md` (documento de definição do experimento), `implementation_plan.md`,
`DOCUMENTO_DE_INTENCAO_B1.md`, `DOCUMENTO_DE_INTENCAO_B2.md` e `Orientacao_Coleta_Git_Diff_AAAC.pdf` (protocolo
de coleta, citado como Orientação de Coleta), do repositório original `icemagno/besu-pqc`, commit `2d78a62`.

## 1. Natureza do experimento

- A validação é **arquitetural, não funcional**, conforme o documento de definição. A evidência PQC **não
  participa do consenso** e não é produzida pelos validadores em operação. O nó funciona normalmente com o
  recurso desligado (padrão).
- As operações criptográficas são **reais**: liboqs 0.15.0 via liboqs-java 0.3.0 (JNI). Os testes unitários de
  cada estado, executados em Linux, exercitam essas operações (`tools/run-tests.sh` até B1.2 e B2.2;
  `tools/slh_dsa/` em B1.3 e B2.3).
- A base é o Hyperledger Besu 23.4.1, cuja árvore é idêntica (mesmo hash de árvore Git) à do commit upstream
  `4563ebbcec8a32d031e862c57734c3569e0f37a6`.

## 2. Requisitos funcionais comuns (idênticos em B1 e B2)

| ID | Requisito |
|---|---|
| R1 | **Seleção por configuração**: a opção de CLI `--pqc-signature-algorithm=<nome>` (vazia = desligado) é lida pelo `BesuCommand` e ativa o algoritmo PQC. |
| R2 | **Operações**: geração de chaves, assinatura e verificação do algoritmo ativo via liboqs. |
| R3 | **Mensagem assinada**: `keccak256(parentHash ‖ stateRoot ‖ transactionsRoot ‖ receiptsRoot ‖ number)` do cabeçalho do bloco (32 bytes). O campo `extraData` fica de fora porque carrega a evidência. |
| R4 | **Artefato (evidência PQC)**: sufixo do `extraData` do cabeçalho no formato `assinatura ‖ chavePública ‖ tamanhoAssinatura (2 bytes, big-endian)`. Os tamanhos dependem do algoritmo. |
| R5 | **Ponto de validação**: `BlockHeaderValidator`, depois das regras existentes. Com o PQC ativo, um cabeçalho sem evidência válida é rejeitado. Com o PQC desligado, o comportamento é idêntico ao B0. |
| R6 | **Testes unitários**: assinatura e verificação reais (incluindo rejeição de mensagem adulterada) e o ponto de validação aceitando ou rejeitando cabeçalhos. |
| R7 | **Política de evolução**: na troca ML-DSA-44 → Falcon-512, nenhum cenário apaga a implementação anterior. Muda o algoritmo em uso. |

A extensão de 27/12/2026 aplica R1 a R7 à segunda troca e preserva as implementações anteriores nas duas
árvores. O método e os testes constam do [relatório da extensão](SLH_DSA.md).

## 3. Variável independente: a organização arquitetural

**B1: integração direta.** O núcleo conhece a primitiva. A classe `MLDSASigner` é concreta, o
`BlockHeaderValidator` importa e chama a liboqs diretamente, os tamanhos e o nome do algoritmo estão fixos no
núcleo e há condicionais específicas de ML-DSA na fábrica e na CLI. O documento de definição prescreve esse
desenho: "adicionar chamadas diretas da liboqs", "importar liboqs diretamente em classes do núcleo" e "criar
ifs específicos".

**B2: integração pelo AAAC.** O núcleo conhece apenas interfaces:

| Padrão AAAC | Materialização |
|---|---|
| Cryptographic Abstraction Boundary | interface `PqcSignatureProvider`. Implementações: `MLDSAProvider`, `ECDSAProvider` (adaptador do ECDSA existente), `FalconProvider` (a partir do B2.2) e `SlhDsaProvider` (B2.3). |
| Crypto-SPI | registro por `java.util.ServiceLoader` (`META-INF/services`) e ponto de extensão único chamado pelo `BlockHeaderValidator`. |
| Cryptographic Artifact Adapter | `PqcEvidenceCodec`, que codifica e decodifica a evidência usando os tamanhos informados pelo provedor. |
| Evolutionary Compatibility | `PqcProviderRegistry`: seleção do algoritmo dentro de `capacidades ∩ política`, conforme a configuração. |

A liboqs é importada somente nos provedores. O documento de definição prevê a interface de assinatura com
implementações para ML-DSA, Falcon e ECDSA, o que explica a presença do `ECDSAProvider`.

## 4. Estados e tags

| Tag | Conteúdo |
|---|---|
| `B0` | Besu 23.4.1 + infraestrutura (build, `run/`, `tools/`, este documento). Sem alteração em Java. |
| `B1.1` | B0 + integração direta ML-DSA-44. |
| `B1.2` | B1.1 + troca para Falcon-512. |
| `B2.1` | B0 + integração AAAC ML-DSA-44 (ramo independente do B1). |
| `B2.2` | B2.1 + troca para Falcon-512. |
| `B1.3` | B1.2 + troca direta para SLH-DSA-SHA2-128f. |
| `B2.3` | B2.2 + provedor SLH-DSA-SHA2-128f. |

Depois do congelamento de um estado, seu código não é alterado (Orientação de Coleta, "Regra final"). B0, B1.1,
B1.2, B2.1 e B2.2 foram congelados em 10/12/2026; B1.3 e B2.3, em 27/12/2026.

## 5. Métricas

Todas as métricas são obtidas entre commits (`git diff <A>..<B>`), conforme o documento de definição e a
Orientação de Coleta:

- arquivos afetados (criados / existentes modificados), total e somente `*.java`;
- inserções, remoções e linhas modificadas (= inserções + remoções);
- arquivos do núcleo reeditados (fora da fronteira criptográfica);
- módulos Gradle afetados;
- chamadas diretas à liboqs: pontos de chamada da API `org.openquantumsafe` (total e fora dos providers);
- testes modificados (arquivos de teste existentes alterados) e testes criados.

A ferramenta de coleta adota definições operacionais mais específicas para os arquivos reeditados e as
chamadas à liboqs. As diferenças estão descritas nas
[observações metodológicas](OBSERVACOES_METODOLOGICAS.md#2-duas-definições-de-arquivo-do-núcleo-reeditado).
