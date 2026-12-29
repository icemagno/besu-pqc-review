# Passo 6 - Classificação de cada arquivo afetado

Core = arquivo que já existia no Besu 23.4.1 upstream; Extensão = arquivo criado no experimento.


## B0 -> B1.1 (Integração inicial sem AAAC)

| Arquivo | Criado/Modificado | Módulo | Tipo | Core ou Extensão | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | produção | Core | 15 | 0 |
| `crypto/algorithms/build.gradle` | Modificado | crypto:algorithms | build | Core | 1 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/MLDSASigner.java` | Criado | crypto:algorithms | produção | Extensão | 60 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | produção | Core | 20 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/MLDSASignerTest.java` | Criado | crypto:algorithms | teste | Extensão | 60 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | produção | Core | 52 | 1 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core | teste | Extensão | 91 | 0 |

## B1.1 -> B1.2 (Evolução criptográfica sem AAAC)

| Arquivo | Criado/Modificado | Módulo | Tipo | Core ou Extensão | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | produção | Core | 4 | 4 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/FalconSigner.java` | Criado | crypto:algorithms | produção | Extensão | 60 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | produção | Core | 11 | 11 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/FalconSignerTest.java` | Criado | crypto:algorithms | teste | Extensão | 60 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | produção | Core | 13 | 12 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensão | 7 | 7 |

## B0 -> B2.1 (Integração inicial com AAAC)

| Arquivo | Criado/Modificado | Módulo | Tipo | Core ou Extensão | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | produção | Core | 16 | 0 |
| `crypto/algorithms/build.gradle` | Modificado | crypto:algorithms | build | Core | 1 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/ECDSAProvider.java` | Criado | crypto:algorithms | produção | Extensão | 82 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/MLDSAProvider.java` | Criado | crypto:algorithms | produção | Extensão | 71 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/PqcEvidenceCodec.java` | Criado | crypto:algorithms | produção | Extensão | 94 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/PqcProviderRegistry.java` | Criado | crypto:algorithms | produção | Extensão | 101 | 0 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/PqcSignatureProvider.java` | Criado | crypto:algorithms | produção | Extensão | 89 | 0 |
| `crypto/algorithms/src/main/resources/META-INF/services/org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Criado | crypto:algorithms | recurso (registro SPI) | Extensão | 2 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/ECDSAProviderTest.java` | Criado | crypto:algorithms | teste | Extensão | 57 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/MLDSAProviderTest.java` | Criado | crypto:algorithms | teste | Extensão | 57 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/PqcProviderRegistryTest.java` | Criado | crypto:algorithms | teste | Extensão | 62 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | produção | Core | 36 | 1 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core | teste | Extensão | 95 | 0 |

## B2.1 -> B2.2 (Evolução criptográfica com AAAC)

| Arquivo | Criado/Modificado | Módulo | Tipo | Core ou Extensão | + | - |
|---|---|---|---|---|---|---|
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/FalconProvider.java` | Criado | crypto:algorithms | produção | Extensão | 71 | 0 |
| `crypto/algorithms/src/main/resources/META-INF/services/org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms | recurso (registro SPI) | Extensão | 1 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/FalconProviderTest.java` | Criado | crypto:algorithms | teste | Extensão | 58 | 0 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensão | 20 | 18 |

## B1.2 -> B1.3 (Segunda troca sem AAAC)

| Arquivo | Criado/Modificado | Módulo | Tipo | Core ou Extensão | + | - |
|---|---|---|---|---|---|---|
| `besu/src/main/java/org/hyperledger/besu/cli/BesuCommand.java` | Modificado | besu | produção | Core | 4 | 4 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | produção | Core | 11 | 11 |
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/SlhDsaSigner.java` | Criado | crypto:algorithms | produção | Extensão | 60 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/SlhDsaSignerTest.java` | Criado | crypto:algorithms | teste | Extensão | 60 | 0 |
| `ethereum/core/src/main/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidator.java` | Modificado | ethereum:core | produção | Core | 12 | 13 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensão | 7 | 7 |

## B2.2 -> B2.3 (Segunda troca com AAAC)

| Arquivo | Criado/Modificado | Módulo | Tipo | Core ou Extensão | + | - |
|---|---|---|---|---|---|---|
| `crypto/algorithms/src/main/java/org/hyperledger/besu/crypto/aaac/SlhDsaProvider.java` | Criado | crypto:algorithms | produção | Extensão | 71 | 0 |
| `crypto/algorithms/src/main/resources/META-INF/services/org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms | recurso (registro SPI) | Extensão | 1 | 0 |
| `crypto/algorithms/src/test/java/org/hyperledger/besu/crypto/aaac/SlhDsaProviderTest.java` | Criado | crypto:algorithms | teste | Extensão | 58 | 0 |
| `ethereum/core/src/test/java/org/hyperledger/besu/ethereum/mainnet/BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core | teste | Extensão | 4 | 4 |
