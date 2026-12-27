# Metricas no formato da missao

Chamadas diretas a liboqs = pontos de chamada da API `org.openquantumsafe.Signature` (construtor, `generate_keypair`, `sign`, `verify`) em codigo de producao. NUCLEO = fora do modulo `crypto:algorithms`.

Pontos dependentes do algoritmo = arquivos Java de producao, exceto a propria classe do algoritmo, que citam o algoritmo pelo nome ou pela classe no codigo (comentarios e Javadoc nao contam; literais de texto contam).


## Estado B1.1

- Chamadas diretas a liboqs: 5 (no nucleo: 2)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java`: 3 (fronteira criptografica)
  - `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`: 2 (NUCLEO)
- Pontos dependentes de ML-DSA-44: 3 - `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B1.2

- Chamadas diretas a liboqs: 8 (no nucleo: 2)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/FalconSigner.java`: 3 (fronteira criptografica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java`: 3 (fronteira criptografica)
  - `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`: 2 (NUCLEO)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 3 - `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B2.1

- Chamadas diretas a liboqs: 5 (no nucleo: 0)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java`: 5 (fronteira criptografica)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B2.2

- Chamadas diretas a liboqs: 10 (no nucleo: 0)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/FalconProvider.java`: 5 (fronteira criptografica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java`: 5 (fronteira criptografica)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B1.3

- Chamadas diretas a liboqs: 11 (no nucleo: 2)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/FalconSigner.java`: 3 (fronteira criptografica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java`: 3 (fronteira criptografica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SlhDsaSigner.java`: 3 (fronteira criptografica)
  - `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`: 2 (NUCLEO)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 3 - `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`

## Estado B2.3

- Chamadas diretas a liboqs: 15 (no nucleo: 0)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/FalconProvider.java`: 5 (fronteira criptografica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java`: 5 (fronteira criptografica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/SlhDsaProvider.java`: 5 (fronteira criptografica)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Quadro no formato pedido na missao

```
B1

Arquivos alterados .......... 7  (Java: 6)
Linhas adicionadas .......... 299  (Java: 298)
Chamadas diretas ............ 5  (no nucleo do Besu: 2)
Componentes afetados ........ 3  (besu, crypto:algorithms, ethereum:core)
Pontos dependentes de ML-DSA  3

Troca para Falcon

Arquivos alterados .......... 6  (Java: 6; core reeditados: 3)
Linhas modificadas .......... 189  (Java: 189)
Testes modificados .......... 1  (testes criados: 1)


B2

Arquivos alterados .......... 13  (Java: 11)
Linhas adicionadas .......... 763  (Java: 760)
Chamadas diretas ............ 5  (no nucleo do Besu: 0)
Componentes afetados ........ 3  (besu, crypto:algorithms, ethereum:core)
Pontos dependentes de ML-DSA  0

Troca para Falcon

Arquivos alterados .......... 4  (Java: 3; core reeditados: 0)
Linhas modificadas .......... 168  (Java: 167)
Testes modificados .......... 1  (testes criados: 1)


```

## Segunda troca

[Resultados, testes JUnit e inicialização dos nós](../docs/SLH_DSA.md) · [Tabela de hashes](00_tabela_hashes.md)
