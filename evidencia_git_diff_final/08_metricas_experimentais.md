# Métricas experimentais por estado e cenário

Chamadas diretas à liboqs = pontos de chamada da API `org.openquantumsafe.Signature` (construtor, `generate_keypair`, `sign`, `verify`) em código de produção. NÚCLEO = fora do módulo `crypto:algorithms`.

Pontos dependentes do algoritmo = arquivos Java de produção, exceto a própria classe do algoritmo, que citam o algoritmo pelo nome ou pela classe no código (comentários e Javadoc não contam; literais de texto contam).


## Estado B1.1

- Chamadas diretas à liboqs: 5 (no núcleo: 2)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java`: 3 (fronteira criptográfica)
  - `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`: 2 (NÚCLEO)
- Pontos dependentes de ML-DSA-44: 3 - `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B1.2

- Chamadas diretas à liboqs: 8 (no núcleo: 2)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/FalconSigner.java`: 3 (fronteira criptográfica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java`: 3 (fronteira criptográfica)
  - `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`: 2 (NÚCLEO)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 3 - `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B2.1

- Chamadas diretas à liboqs: 5 (no núcleo: 0)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java`: 5 (fronteira criptográfica)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B2.2

- Chamadas diretas à liboqs: 10 (no núcleo: 0)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/FalconProvider.java`: 5 (fronteira criptográfica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java`: 5 (fronteira criptográfica)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Estado B1.3

- Chamadas diretas à liboqs: 11 (no núcleo: 2)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/FalconSigner.java`: 3 (fronteira criptográfica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java`: 3 (fronteira criptográfica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SlhDsaSigner.java`: 3 (fronteira criptográfica)
  - `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`: 2 (NÚCLEO)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 3 - `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java`, `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java`, `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java`

## Estado B2.3

- Chamadas diretas à liboqs: 15 (no núcleo: 0)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/FalconProvider.java`: 5 (fronteira criptográfica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java`: 5 (fronteira criptográfica)
  - `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/SlhDsaProvider.java`: 5 (fronteira criptográfica)
- Pontos dependentes de ML-DSA-44: 0
- Pontos dependentes de Falcon-512: 0
- Pontos dependentes de SLH-DSA-SHA2-128f: 0

## Quadro-resumo por cenário: integração inicial e primeira troca

```
B1

Arquivos alterados .......... 7  (Java: 6)
Linhas adicionadas .......... 299  (Java: 298)
Chamadas diretas ............ 5  (no núcleo do Besu: 2)
Componentes afetados ........ 3  (besu, crypto:algorithms, ethereum:core)
Pontos dependentes de ML-DSA  3

Troca para Falcon

Arquivos alterados .......... 6  (Java: 6; core reeditados: 3)
Linhas modificadas .......... 189  (Java: 189)
Testes modificados .......... 1  (testes criados: 1)


B2

Arquivos alterados .......... 13  (Java: 11)
Linhas adicionadas .......... 763  (Java: 760)
Chamadas diretas ............ 5  (no núcleo do Besu: 0)
Componentes afetados ........ 3  (besu, crypto:algorithms, ethereum:core)
Pontos dependentes de ML-DSA  0

Troca para Falcon

Arquivos alterados .......... 4  (Java: 3; core reeditados: 0)
Linhas modificadas .......... 168  (Java: 167)
Testes modificados .......... 1  (testes criados: 1)


```

[Relatório da extensão para SLH-DSA](../docs/SLH_DSA.md) · [Tabela de hashes](00_tabela_hashes.md)
