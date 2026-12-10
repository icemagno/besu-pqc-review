# Experimento estrutural B0 / B1 / B2: AAAC no Hyperledger Besu (refeito em dez/2026)

Este repositório contém o experimento que compara a integração **direta** (B1) com a integração
**orientada pelo AAAC** (B2) de assinaturas pós-quânticas no Hyperledger Besu 23.4.1: introdução de
ML-DSA-44 e troca para Falcon-512.

GitHub: https://github.com/icemagno/besu-pqc-review (branches `main`, `b1-integracao-direta`,
`b2-integracao-aaac`; tags `upstream-23.4.1`, `B0`, `B1.1`, `B1.2`, `B2.1`, `B2.2`).

- **Criptografia real**: liboqs 0.15.0 + liboqs-java 0.3.0 (JNI), exercitada por testes unitários em Linux.
- **Validação arquitetural, não funcional**: a evidência PQC não participa do consenso (ver limitações).
- **Estados versionados como commits.** Toda métrica é reproduzível com `git diff <A>..<B>`.

## Estados

| Tag | Branch | Commit |
|---|---|---|
| `upstream-23.4.1` | `main` | snapshot com árvore idêntica ao commit oficial `4563ebb` |
| `B0` | `main` | `0877308` |
| `B1.1` → `B1.2` | `b1-integracao-direta` | `2733774` → `90cde57` |
| `B2.1` → `B2.2` | `b2-integracao-aaac` | `604a6d3` → `f95ef34` |

## Documentos

| Documento | Conteúdo |
|---|---|
| [`docs/ESPECIFICACAO_EXPERIMENTO.md`](docs/ESPECIFICACAO_EXPERIMENTO.md) | requisitos comuns R1–R7, escritos antes de qualquer código (commit `B0`) |
| [`docs/RESULTADO_FINAL_COMPARATIVO.md`](docs/RESULTADO_FINAL_COMPARATIVO.md) | resultado final: dados antigos × novos e o que se sustenta no manuscrito |
| [`docs/DIARIO_DE_EXECUCAO.md`](docs/DIARIO_DE_EXECUCAO.md) | registro cronológico completo: comandos, problemas, decisões, resultados, limitações |
| [`evidencia_git_diff_final/`](evidencia_git_diff_final/00_LEIAME.md) | saídas `git diff` (Passos 1–7 da Orientação de Coleta), métricas da missão e logs de teste |

## Reproduzir

```sh
# toolchain (liboqs + liboqs-java + JDK 17)
docker build -t besu-pqc/liboqs-toolchain:0.15.0 tools/liboqs
# testes de um estado, sobre um clone limpo da tag
docker run --rm -v "$PWD:/repo:ro" -v besu-pqc-gradle:/root/.gradle \
  besu-pqc/liboqs-toolchain:0.15.0 sh /repo/tools/run-tests.sh B2.2 \
  :crypto:algorithms:test :ethereum:core:test --tests 'org.hyperledger.besu.ethereum.mainnet.*'
# testes funcionais (suítes completas do Besu nos 3 módulos alterados)
docker run --rm -v "$PWD:/repo:ro" -v besu-pqc-gradle:/root/.gradle \
  besu-pqc/liboqs-toolchain:0.15.0 sh /repo/tools/run-tests.sh B2.2 \
  --continue :crypto:algorithms:test :ethereum:core:test :besu:test
# métricas
python tools/coletar_evidencias.py
python tools/contar_codigo_efetivo.py
# nó com a configuração do projeto (run/), a partir de um checkout da tag
./gradlew installDist -x checkSpdxHeader -x compileSolidity -x checkLicenses --dependency-verification=off
docker build -f run/Dockerfile -t besu-pqc:B2.2 .
sh tools/verificar_no.sh B2.2 --pqc-signature-algorithm=Falcon-512
```

No Git Bash (Windows), use `MSYS_NO_PATHCONV=1` e `$(pwd -W)` no lugar de `$PWD` nos `docker run`.
Compilação local (JDK 17): `./gradlew installDist -x checkSpdxHeader -x compileSolidity -x checkLicenses
--dependency-verification=off`. O `-x checkLicenses` é necessário em B1/B2, porque o jar local da
liboqs-java não declara licença (diário, seção 10.2).

## Relação com o repositório original

A primeira versão do experimento (commit `2d78a62` de `icemagno/besu-pqc`) usava implementações sem
criptografia (stubs), código não invocado e pastas irmãs em vez de commits. Ela foi preservada sem
alteração. Os motivos da refação estão na seção 0 do diário.
