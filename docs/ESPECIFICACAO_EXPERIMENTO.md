# Especificação do Experimento Estrutural B0 / B1 / B2

A especificação original consta do commit `B0`. A presente versão registra também a extensão de 27/12/2026. Ele fixa o que B1 e B2 devem
fazer, para que os dois cenários sejam funcionalmente equivalentes e a comparação meça apenas a
diferença de organização arquitetural.

Fontes: `missão.md`, `implementation_plan.md`, `DOCUMENTO_DE_INTENCAO_B1.md`,
`DOCUMENTO_DE_INTENCAO_B2.md` e `Orientacao_Coleta_Git_Diff_AAAC.pdf` (repositório original
`icemagno/besu-pqc`, commit `2d78a62`).

## 1. Natureza do experimento

- A validação é **arquitetural, não funcional** (missão). A evidência PQC **não participa do consenso**,
  não é produzida pelos validadores em operação e o nó funciona normalmente com o recurso desligado
  (padrão).
- As operações criptográficas são **reais**: liboqs 0.15.0 via liboqs-java 0.3.0 (JNI). São exercitadas
  pelos testes unitários de cada estado, executados em Linux (`tools/run-tests.sh`).
- Base: Hyperledger Besu 23.4.1, cuja árvore é idêntica (mesmo hash de árvore Git) ao commit upstream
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

## 3. O que diferencia os cenários (variável independente)

**B1 — integração direta.** O núcleo conhece a primitiva: a classe `MLDSASigner` é concreta, o
`BlockHeaderValidator` importa e chama a liboqs diretamente, os tamanhos e o nome do algoritmo estão
fixos no núcleo e há `if`s específicos de ML-DSA na fábrica e na CLI (missão: "adicionar chamadas diretas
da liboqs", "importar liboqs diretamente em classes do núcleo", "criar ifs específicos").

**B2 — integração via AAAC.** O núcleo conhece apenas interfaces:

| Padrão AAAC | Materialização |
|---|---|
| Cryptographic Abstraction Boundary | interface `PqcSignatureProvider`. Implementações: `MLDSAProvider`, `ECDSAProvider` (adaptador do ECDSA existente) e, no B2.2, `FalconProvider`. |
| Crypto-SPI | registro por `java.util.ServiceLoader` (`META-INF/services`) e ponto de extensão único chamado pelo `BlockHeaderValidator`. |
| Cryptographic Artifact Adapter | `PqcEvidenceCodec`, que codifica e decodifica a evidência usando os tamanhos informados pelo provider. |
| Evolutionary Compatibility | `PqcProviderRegistry`: seleção do algoritmo dentro de `capacidades ∩ política`, conforme a configuração. |

A liboqs só é importada dentro dos providers.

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

A extensão de 27/12 aplica R1–R7 à segunda troca. A implementação anterior permanece nas duas árvores. [Método e testes](SLH_DSA.md).

Depois de congelados os sete estados, o código não é mais alterado: só se mede
(Orientação de Coleta, "Regra final").

## 5. Métricas

Conforme a missão e a Orientação de Coleta, todas são obtidas entre commits (`git diff <A>..<B>`):

- arquivos afetados (criados / existentes modificados), total e somente `*.java`;
- inserções, remoções e linhas modificadas (= inserções + remoções);
- arquivos do núcleo reeditados (fora da fronteira criptográfica);
- módulos Gradle afetados;
- chamadas diretas à liboqs: pontos de chamada da API `org.openquantumsafe` (total e fora dos providers);
- testes modificados (arquivos de teste existentes alterados) e testes criados.
