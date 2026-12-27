# Passo 7 - Resumo final (arquivos *.java)

| Comparacao | Arquivos Java afetados | Arquivos criados | Arquivos existentes modificados | Insercoes | Remocoes | Linhas modificadas | Arquivos do core reeditados |
|---|---|---|---|---|---|---|---|
| B0 -> B1.1 | 6 | 3 | 3 | 298 | 1 | 299 | 3 |
| B1.1 -> B1.2 | 6 | 2 | 4 | 155 | 34 | 189 | 3 |
| B0 -> B2.1 | 11 | 9 | 2 | 760 | 1 | 761 | 2 |
| B2.1 -> B2.2 | 3 | 2 | 1 | 149 | 18 | 167 | 0 |
| B1.2 -> B1.3 | 6 | 2 | 4 | 154 | 35 | 189 | 3 |
| B2.2 -> B2.3 | 3 | 2 | 1 | 133 | 4 | 137 | 0 |

Arquivos do core reeditados = arquivos Java de producao que ja existiam no Besu 23.4.1 upstream e foram modificados.

- B0 -> B1.1: `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- B1.1 -> B1.2: `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- B0 -> B2.1: `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- B2.1 -> B2.2: nenhum
- B1.2 -> B1.3: `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- B2.2 -> B2.3: nenhum

## Recorte: producao x teste (*.java)

| Comparacao | Arquivos de producao | Linhas modificadas (producao) | Testes criados | Testes modificados |
|---|---|---|---|---|
| B0 -> B1.1 | 4 | 148 | 2 | 0 |
| B1.1 -> B1.2 | 4 | 115 | 1 | 1 |
| B0 -> B2.1 | 7 | 490 | 4 | 0 |
| B2.1 -> B2.2 | 1 | 71 | 1 | 1 |
| B1.2 -> B1.3 | 4 | 115 | 1 | 1 |
| B2.2 -> B2.3 | 1 | 71 | 1 | 1 |

## Todos os arquivos (Java + build + recursos)

| Comparacao | Arquivos | Insercoes | Remocoes | Modulos afetados |
|---|---|---|---|---|
| B0 -> B1.1 | 7 | 299 | 1 | besu, crypto:algorithms, ethereum:core |
| B1.1 -> B1.2 | 6 | 155 | 34 | besu, crypto:algorithms, ethereum:core |
| B0 -> B2.1 | 13 | 763 | 1 | besu, crypto:algorithms, ethereum:core |
| B2.1 -> B2.2 | 4 | 150 | 18 | crypto:algorithms, ethereum:core |
| B1.2 -> B1.3 | 6 | 154 | 35 | besu, crypto:algorithms, ethereum:core |
| B2.2 -> B2.3 | 4 | 134 | 4 | crypto:algorithms, ethereum:core |

## Reducoes (formulas da secao 7 do Guia de Coleta)

Valores negativos indicam que o AAAC exigiu MAIS que a integracao direta.

| Metrica | Formula | Resultado |
|---|---|---|
| Reducao de arquivos na integracao inicial | 1 - (11/6) | -83.3% |
| Reducao de linhas na integracao inicial | 1 - (760/298) | -155.0% |
| Reducao de arquivos na evolucao | 1 - (3/6) | 50.0% |
| Reducao de linhas na evolucao | 1 - (167/189) | 11.6% |
| Reducao de arquivos do core reeditados na evolucao | 1 - (0/3) | 100.0% |
| Reducao de linhas de producao na evolucao | 1 - (71/115) | 38.3% |

## Segunda troca, somente Java de produção

B1.2 → B1.3 e B2.2 → B2.3

- prod: 4 / 1 (redução 75.0%)
- prod_lines: 115 / 71 (redução 38.3%)
- core: 3 / 0 (redução 100.0%)

## Segunda troca

[Resultados, testes JUnit e inicialização dos nós](../docs/SLH_DSA.md) · [Tabela de hashes](00_tabela_hashes.md)
