# Planilha Arquivo | Motivo (pedida na missao)

Uma linha por arquivo alterado em cada comparacao. Os arquivos conferem exatamente com `git diff --name-only`. Versao para Excel: `09_planilha_arquivo_motivo.csv`.


## B0 -> B1.1

| Arquivo | Criado/Modificado | Modulo | Motivo |
|---|---|---|---|
| `BesuCommand.java` | Modificado | besu (CLI) | Nova opcao --pqc-signature-algorithm; if especifico ("ML-DSA-44") que ativa a evidencia na fabrica; erro para outros valores |
| `build.gradle` | Modificado | crypto:algorithms | Dependencia da liboqs-java exposta como api para o nucleo (ethereum:core) importar a liboqs diretamente |
| `MLDSASigner.java` | Criado | crypto:algorithms | Classe concreta ML-DSA-44: geracao de chaves e assinatura com chamadas diretas a liboqs (3); tamanhos fixos 1312/2420 |
| `SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | Flag e metodos especificos de ML-DSA (enableMlDsa, disableMlDsa, isMlDsaEnabled) |
| `BlockHeaderValidator.java` | Modificado | ethereum:core (nucleo) | Import direto de org.openquantumsafe e MLDSASigner; if especifico de ML-DSA no fluxo de validacao; extracao da evidencia com tamanhos fixos de ML-DSA; verificacao chamando a liboqs (2 chamadas); mensagem assinada |
| `MLDSASignerTest.java` | Criado | crypto:algorithms (teste) | Teste: tamanhos, assinatura valida, mensagem adulterada e chave de outro par rejeitadas |
| `BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core (teste) | Teste do ponto de validacao: aceita evidencia valida; rejeita evidencia de outro bloco e ausencia de evidencia; aceita tudo com PQC desligado |

## B1.1 -> B1.2

| Arquivo | Criado/Modificado | Modulo | Motivo |
|---|---|---|---|
| `FalconSigner.java` | Criado | crypto:algorithms | Classe concreta Falcon-512 com chamadas diretas a liboqs (3); chave 897, assinatura variavel ate 752 |
| `SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | Flag e metodos de ML-DSA substituidos pelos de Falcon (enableFalcon, disableFalcon, isFalconEnabled) |
| `BlockHeaderValidator.java` | Modificado | ethereum:core (nucleo) | Import MLDSASigner -> FalconSigner; gancho e metodo de validacao renomeados; regra de extracao reescrita para assinatura de tamanho variavel; nome do algoritmo e logs |
| `BesuCommand.java` | Modificado | besu (CLI) | if ("ML-DSA-44") -> if ("Falcon-512"); enableFalcon(); descricao e mensagem de erro |
| `FalconSignerTest.java` | Criado | crypto:algorithms (teste) | Teste equivalente ao MLDSASignerTest para Falcon-512 |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Teste existente adaptado: o nucleo passou a suportar apenas Falcon-512 |

## B0 -> B2.1

| Arquivo | Criado/Modificado | Modulo | Motivo |
|---|---|---|---|
| `PqcSignatureProvider.java` | Criado | crypto:algorithms (AAAC) | Cryptographic Abstraction Boundary: interface agnostica de algoritmo (nome, tamanhos dos artefatos, newSigner, verify) |
| `MLDSAProvider.java` | Criado | crypto:algorithms (AAAC) | Provider ML-DSA-44; unico ponto com chamadas a liboqs (5) |
| `ECDSAProvider.java` | Criado | crypto:algorithms (AAAC) | Adaptador do ECDSA secp256k1 existente para a mesma interface (pedido no diagrama da missao) |
| `PqcProviderRegistry.java` | Criado | crypto:algorithms (AAAC) | Crypto-SPI (descoberta por ServiceLoader) e Evolutionary Compatibility (ativacao apenas em capacidades ∩ politica) |
| `PqcEvidenceCodec.java` | Criado | crypto:algorithms (AAAC) | Cryptographic Artifact Adapter: codifica/decodifica a evidencia usando os tamanhos declarados pelo provider |
| `org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Criado | crypto:algorithms (registro SPI) | Registro dos providers ECDSAProvider e MLDSAProvider |
| `build.gradle` | Modificado | crypto:algorithms | Mesma linha de dependencia da liboqs-java usada no B1 |
| `BlockHeaderValidator.java` | Modificado | ethereum:core (nucleo) | Mesmo ponto de validacao do B1, mas so via interface: provider ativo do registro + codec; sem liboqs e sem nome de algoritmo; mensagem assinada identica ao B1 |
| `BesuCommand.java` | Modificado | besu (CLI) | Mesma opcao --pqc-signature-algorithm; delega a PqcProviderRegistry.activate(nome), sem if por algoritmo |
| `MLDSAProviderTest.java` | Criado | crypto:algorithms (teste) | Teste equivalente ao MLDSASignerTest, via interface |
| `ECDSAProviderTest.java` | Criado | crypto:algorithms (teste) | Teste do adaptador ECDSA |
| `PqcProviderRegistryTest.java` | Criado | crypto:algorithms (teste) | Teste do SPI e da politica (descoberta, ativacao, rejeicao, restricao por politica) |
| `BlockHeaderValidatorPqcTest.java` | Criado | ethereum:core (teste) | Mesmo teste do ponto de validacao do B1, via registro |

## B2.1 -> B2.2

| Arquivo | Criado/Modificado | Modulo | Motivo |
|---|---|---|---|
| `FalconProvider.java` | Criado | crypto:algorithms (AAAC) | Provider Falcon-512 (chamadas a liboqs: 5); declara chave 897 e assinatura 1..752 |
| `org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms (registro SPI) | +1 linha: registro do FalconProvider |
| `FalconProviderTest.java` | Criado | crypto:algorithms (teste) | Teste equivalente ao FalconSignerTest, via interface |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Teste existente parametrizado para ML-DSA-44 e Falcon-512 (os dois coexistem) |


## B1.2 -> B1.3

| Arquivo | Criado/Modificado | Modulo | Motivo |
|---|---|---|---|
| `BesuCommand.java` | Modificado | besu | Seleciona SLH-DSA-SHA2-128f na CLI |
| `SignatureAlgorithmFactory.java` | Modificado | crypto:algorithms | Mantém o estado de ativação de SLH-DSA |
| `SlhDsaSigner.java` | Criado | crypto:algorithms | Gera chaves e assina via JNI |
| `SlhDsaSignerTest.java` | Criado | crypto:algorithms (teste) | Confere tamanhos, assinatura, mensagem e chave |
| `BlockHeaderValidator.java` | Modificado | ethereum:core | Valida o comprimento fixo e verifica a assinatura |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Valida os quatro casos do cabeçalho com SLH-DSA |



## B2.2 -> B2.3

| Arquivo | Criado/Modificado | Modulo | Motivo |
|---|---|---|---|
| `SlhDsaProvider.java` | Criado | crypto:algorithms | Implementa o provedor e declara tamanhos fixos |
| `org.hyperledger.besu.crypto.aaac.PqcSignatureProvider` | Modificado | crypto:algorithms | Registra o provedor no ServiceLoader |
| `SlhDsaProviderTest.java` | Criado | crypto:algorithms (teste) | Confere tamanhos e comportamento do provedor |
| `BlockHeaderValidatorPqcTest.java` | Modificado | ethereum:core (teste) | Amplia os quatro testes parametrizados para o terceiro algoritmo |
