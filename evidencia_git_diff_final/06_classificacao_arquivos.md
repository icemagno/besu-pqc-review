# Passo 6 - Classificacao de cada arquivo afetado

Core = arquivo que ja existia no Besu 23.4.1 upstream; Extensao = arquivo criado no experimento.


## B0 -> B1.1 (Integracao inicial sem AAAC)

| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | producao | Core | 15 | 0 |
| `crypto/algorithms/build.gradle` | Modificado | crypto:algorithms | build | Core | 1 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java` | Criado | crypto:algorithms | producao | Extensao | 60 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | producao | Core | 20 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/MLDSASignerTest.java` | Criado | crypto:algorithms | teste | Extensao | 60 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | producao | Core | 52 | 1 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core | teste | Extensao | 91 | 0 |

## B1.1 -> B1.2 (Evolucao criptografica sem AAAC)

| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | producao | Core | 4 | 4 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/FalconSigner.java` | Criado | crypto:algorithms | producao | Extensao | 60 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | producao | Core | 11 | 11 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/FalconSignerTest.java` | Criado | crypto:algorithms | teste | Extensao | 60 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | producao | Core | 13 | 12 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensao | 7 | 7 |

## B0 -> B2.1 (Integracao inicial com AAAC)

| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | producao | Core | 16 | 0 |
| `crypto/algorithms/build.gradle` | Modificado | crypto:algorithms | build | Core | 1 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/ECDSAProvider.java` | Criado | crypto:algorithms | producao | Extensao | 82 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java` | Criado | crypto:algorithms | producao | Extensao | 71 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/PqcEvidenceCodec.java` | Criado | crypto:algorithms | producao | Extensao | 94 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/PqcProviderRegistry.java` | Criado | crypto:algorithms | producao | Extensao | 101 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/PqcSignatureProvider.java` | Criado | crypto:algorithms | producao | Extensao | 89 | 0 |
| `crypto/algorithms/src/main/resources/META-INF/services/org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Criado | crypto:algorithms | recurso (registro SPI) | Extensao | 2 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/ECDSAProviderTest.java` | Criado | crypto:algorithms | teste | Extensao | 57 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/MLDSAProviderTest.java` | Criado | crypto:algorithms | teste | Extensao | 57 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/PqcProviderRegistryTest.java` | Criado | crypto:algorithms | teste | Extensao | 62 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | producao | Core | 36 | 1 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core | teste | Extensao | 95 | 0 |

## B2.1 -> B2.2 (Evolucao criptografica com AAAC)

| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |
|---|---|---|---|---|---|---|
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/FalconProvider.java` | Criado | crypto:algorithms | producao | Extensao | 71 | 0 |
| `crypto/algorithms/src/main/resources/META-INF/services/org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms | recurso (registro SPI) | Extensao | 1 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/FalconProviderTest.java` | Criado | crypto:algorithms | teste | Extensao | 58 | 0 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensao | 20 | 18 |

## B1.2 -> B1.3 (Segunda troca direta)

| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | producao | Core | 4 | 4 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | producao | Core | 11 | 11 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SlhDsaSigner.java` | Criado | crypto:algorithms | producao | Extensao | 60 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/SlhDsaSignerTest.java` | Criado | crypto:algorithms | teste | Extensao | 60 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | producao | Core | 12 | 13 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensao | 7 | 7 |

## B2.2 -> B2.3 (Segunda troca AAAC)

| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |
|---|---|---|---|---|---|---|
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/SlhDsaProvider.java` | Criado | crypto:algorithms | producao | Extensao | 71 | 0 |
| `crypto/algorithms/src/main/resources/META-INF/services/org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms | recurso (registro SPI) | Extensao | 1 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/SlhDsaProviderTest.java` | Criado | crypto:algorithms | teste | Extensao | 58 | 0 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensao | 4 | 4 |
