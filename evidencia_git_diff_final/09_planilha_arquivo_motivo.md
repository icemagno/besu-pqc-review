# Planilha Arquivo | Motivo

A planilha apresenta uma linha por arquivo alterado em cada comparação. A lista corresponde à saída de `git diff --name-only`. Versão para Excel: [`09_planilha_arquivo_motivo.csv`](09_planilha_arquivo_motivo.csv).


## B0 -> B1.1

| Arquivo | Criado/Modificado | Módulo | Motivo |
|---|---|---|---|
| `BesuCommand.java` | Modificado | besu (CLI) | Nova opção --pqc-signature-algorithm; if específico ("ML-DSA-44") que ativa a evidência na fábrica; erro para outros valores |
| `build.gradle` | Modificado | crypto:algorithms | Dependência da liboqs-java exposta como api para o núcleo (ethereum:core) importar a liboqs diretamente |
| `MLDSASigner.java` | Criado | crypto:algorithms | Classe concreta ML-DSA-44: geração de chaves e assinatura com chamadas diretas à liboqs (3); tamanhos fixos 1312/2420 |
| `SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | Flag e métodos específicos de ML-DSA (enableMlDsa, disableMlDsa, isMlDsaEnabled) |
| `BlockHeaderValidator.java` | Modificado | ethereum:core (núcleo) | Import direto de org.openquantumsafe e MLDSASigner; if específico de ML-DSA no fluxo de validação; extração da evidência com tamanhos fixos de ML-DSA; verificação chamando a liboqs (2 chamadas); mensagem assinada |
| `MLDSASignerTest.java` | Criado | crypto:algorithms (teste) | Teste: tamanhos, assinatura válida, mensagem adulterada e chave de outro par rejeitadas |
| `BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core (teste) | Teste do ponto de validação: aceita evidência válida; rejeita evidência de outro bloco e ausência de evidência; aceita tudo com PQC desligado |

## B1.1 -> B1.2

| Arquivo | Criado/Modificado | Módulo | Motivo |
|---|---|---|---|
| `FalconSigner.java` | Criado | crypto:algorithms | Classe concreta Falcon-512 com chamadas diretas à liboqs (3); chave 897, assinatura variável até 752 |
| `SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | Flag e métodos de ML-DSA substituídos pelos de Falcon (enableFalcon, disableFalcon, isFalconEnabled) |
| `BlockHeaderValidator.java` | Modificado | ethereum:core (núcleo) | Import MLDSASigner -> FalconSigner; gancho e método de validação renomeados; regra de extração reescrita para assinatura de tamanho variável; nome do algoritmo e logs |
| `BesuCommand.java` | Modificado | besu (CLI) | if ("ML-DSA-44") -> if ("Falcon-512"); enableFalcon(); descrição e mensagem de erro |
| `FalconSignerTest.java` | Criado | crypto:algorithms (teste) | Teste equivalente ao MLDSASignerTest para Falcon-512 |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Teste existente adaptado: o núcleo passou a suportar apenas Falcon-512 |

## B0 -> B2.1

| Arquivo | Criado/Modificado | Módulo | Motivo |
|---|---|---|---|
| `PqcSignatureProvider.java` | Criado | crypto:algorithms (AAAC) | Cryptographic Abstraction Boundary: interface agnóstica de algoritmo (nome, tamanhos dos artefatos, newSigner, verify) |
| `MLDSAProvider.java` | Criado | crypto:algorithms (AAAC) | Provider ML-DSA-44; único ponto com chamadas à liboqs (5) |
| `ECDSAProvider.java` | Criado | crypto:algorithms (AAAC) | Adaptador do ECDSA secp256k1 existente para a mesma interface (previsto no diagrama do documento de definição do experimento) |
| `PqcProviderRegistry.java` | Criado | crypto:algorithms (AAAC) | Crypto-SPI (descoberta por ServiceLoader) e Evolutionary Compatibility (ativação apenas em capacidades ∩ política) |
| `PqcEvidenceCodec.java` | Criado | crypto:algorithms (AAAC) | Cryptographic Artifact Adapter: codifica/decodifica a evidência usando os tamanhos declarados pelo provider |
| `org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Criado | crypto:algorithms (registro SPI) | Registro dos providers ECDSAProvider e MLDSAProvider |
| `build.gradle` | Modificado | crypto:algorithms | Mesma linha de dependência da liboqs-java usada no B1 |
| `BlockHeaderValidator.java` | Modificado | ethereum:core (núcleo) | Mesmo ponto de validação do B1, mas só via interface: provider ativo do registro + codec; sem liboqs e sem nome de algoritmo; mensagem assinada idêntica ao B1 |
| `BesuCommand.java` | Modificado | besu (CLI) | Mesma opção --pqc-signature-algorithm; delega a PqcProviderRegistry.activate(nome), sem if por algoritmo |
| `MLDSAProviderTest.java` | Criado | crypto:algorithms (teste) | Teste equivalente ao MLDSASignerTest, via interface |
| `ECDSAProviderTest.java` | Criado | crypto:algorithms (teste) | Teste do adaptador ECDSA |
| `PqcProviderRegistryTest.java` | Criado | crypto:algorithms (teste) | Teste do SPI e da política (descoberta, ativação, rejeição, restrição por política) |
| `BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core (teste) | Mesmo teste do ponto de validação do B1, via registro |

## B2.1 -> B2.2

| Arquivo | Criado/Modificado | Módulo | Motivo |
|---|---|---|---|
| `FalconProvider.java` | Criado | crypto:algorithms (AAAC) | Provider Falcon-512 (chamadas à liboqs: 5); declara chave 897 e assinatura 1..752 |
| `org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms (registro SPI) | +1 linha: registro do FalconProvider |
| `FalconProviderTest.java` | Criado | crypto:algorithms (teste) | Teste equivalente ao FalconSignerTest, via interface |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Teste existente parametrizado para ML-DSA-44 e Falcon-512 (os dois coexistem) |


## B1.2 -> B1.3

| Arquivo | Criado/Modificado | Módulo | Motivo |
|---|---|---|---|
| `BesuCommand.java` | Modificado | besu | Seleciona SLH-DSA-SHA2-128f na CLI |
| `SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | Mantém o estado de ativação de SLH-DSA |
| `SlhDsaSigner.java` | Criado | crypto:algorithms | Gera chaves e assina via JNI |
| `SlhDsaSignerTest.java` | Criado | crypto:algorithms (teste) | Confere tamanhos, assinatura, mensagem e chave |
| `BlockHeaderValidator.java` | Modificado | ethereum:core | Valida o comprimento fixo e verifica a assinatura |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Valida os quatro casos do cabeçalho com SLH-DSA |



## B2.2 -> B2.3

| Arquivo | Criado/Modificado | Módulo | Motivo |
|---|---|---|---|
| `SlhDsaProvider.java` | Criado | crypto:algorithms | Implementa o provedor e declara tamanhos fixos |
| `org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms | Registra o provedor no ServiceLoader |
| `SlhDsaProviderTest.java` | Criado | crypto:algorithms (teste) | Confere tamanhos e comportamento do provedor |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Amplia os quatro testes parametrizados para o terceiro algoritmo |
