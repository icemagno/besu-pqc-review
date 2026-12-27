# Segunda substituição de assinatura no Hyperledger Besu 23.4.1

**27 de dezembro de 2026** · [Hashes dos estados](../evidencia_git_diff_final/00_tabela_hashes.md) · [Reprodução](../tools/slh_dsa/README.md) · [Plano e critérios](ESPECIFICACAO_EXPERIMENTO.md) · [Código B1.3](https://github.com/icemagno/besu-pqc-review/tree/20b407d1567a4004eb038c096b35fa441112e919) · [Código B2.3](https://github.com/icemagno/besu-pqc-review/tree/77086c79447ff830715b20d9dc08b8d5d65595c5)

Na migração de Falcon-512 para SLH-DSA-SHA2-128f, a integração direta modificou três arquivos preexistentes do Besu. A implementação AAAC adicionou o provedor e uma linha no registro SPI, preservando o cliente original. O ensaio avalia o ponto de validação de cabeçalhos. As duas árvores conservam as classes antigas. B1 seleciona a nova primitiva diretamente e B2 mantém os provedores disponíveis por configuração.

## Resultados para o artigo

| Métrica da segunda troca | [B1.2 → B1.3](../evidencia_git_diff_final/05_B12_B13_numstat.txt) | [B2.2 → B2.3](../evidencia_git_diff_final/06_B22_B23_numstat.txt) | Redução |
|---|---:|---:|---:|
| Arquivos preexistentes do Besu reeditados em produção | 3 | 0 | 100,00% |
| Arquivos Java de produção criados ou modificados | 4 | 1 | 75,00% |
| Linhas Java de produção inseridas + removidas | 87 + 28 = 115 | 71 + 0 = 71 | 38,26% |
| Linhas efetivas de produção | 66 | 40 | 39,39% |
| Arquivos de produção com o registro SPI | 4 | 2 | 50,00% |
| Linhas de produção com o registro SPI | 115 | 72 | 37,39% |
| Arquivos Java com testes | 6 | 3 | 50,00% |
| Linhas Java com testes | 189 | 137 | 27,51% |
| Todos os arquivos com testes e registro SPI | 6 | 4 | 33,33% |
| Todas as linhas com testes e registro SPI | 189 | 138 | 26,98% |
| Chamadas diretas à liboqs fora do módulo criptográfico | 2 | 0 | 100,00% |

A redução relativa usa B1 como denominador. As [linhas efetivas](../evidencia_git_diff_final/11_codigo_efetivo_producao.txt) excluem comentários, linhas em branco e declarações de pacote e importação. As chamadas são pontos estáticos de código. As implementações preservadas elevam o total de chamadas a 11 em B1.3 e 15 em B2.3. Apenas B1.3 possui chamadas no núcleo. Consulte a [classificação](../evidencia_git_diff_final/06_classificacao_arquivos.md), os [motivos por arquivo](../evidencia_git_diff_final/09_planilha_arquivo_motivo.md) e as [métricas](../evidencia_git_diff_final/08_metricas_missao.md).

### Interpretação

Nas duas substituições sucessivas, ML-DSA-44 para Falcon-512 e Falcon-512 para SLH-DSA-SHA2-128f, a abordagem direta exigiu a reedição dos mesmos três arquivos originais do Besu em cada etapa. A integração pelo AAAC preservou esses arquivos em ambas as substituições. Na segunda etapa, a inclusão do provedor e seu registro totalizou 72 linhas de produção alteradas, frente a 115 na integração direta, uma redução de 37,39%. A soma das linhas Java efetivas modificadas desde a introdução de ML-DSA-44 alcançou 211 na abordagem direta (79 + 66 + 66) e 288 no AAAC (208 + 40 + 40). Assim, o confinamento das alterações foi observado nas duas substituições, enquanto o maior custo inicial do AAAC ainda não havia sido compensado segundo essa métrica. A soma mede alterações por etapa, inclusive reedições do mesmo arquivo, e não representa horas de desenvolvimento.

## Validação funcional

[16 de 16 testes focados em B1.3](../evidencia_git_diff_final/testes/testes_B1.3.txt) e [33 de 33 em B2.3](../evidencia_git_diff_final/testes/testes_B2.3.txt) passaram. O subconjunto específico de SLH-DSA compreende oito casos por abordagem. Quatro verificam tamanho dos artefatos, assinatura válida, mensagem alterada e chave diferente. Quatro verificam o cabeçalho com evidência válida, evidência de outro bloco, ausência com PQC ativo e ausência com PQC desativado. Os outros testes cobrem componentes anteriores. Estes casos integram as suítes abaixo e não devem ser somados a elas.

| Módulo | B1.3 aprovados / executados | B2.3 aprovados / executados | Ignorados B1 / B2 |
|---|---:|---:|---:|
| crypto:algorithms | 128 / 128 | 137 / 137 | 0 / 0 |
| ethereum:core | 819 / 819 | 827 / 827 | 122 / 122 |
| besu | 699 / 700 | 699 / 700 | 0 / 0 |

[Saída resumida B1.3](../evidencia_git_diff_final/testes/junit_B1.3.txt) · [Saída resumida B2.3](../evidencia_git_diff_final/testes/junit_B2.3.txt)

O teste de cobertura das opções CLI em everything_config.toml falhou pela ausência de --pqc-signature-algorithm, já registrada nos estados Falcon. Uma execução isolada do mesmo teste com o campo acrescentado somente em recurso temporário passou em ambas as abordagens. Os commits medidos permanecem inalterados. [Diagnóstico B1.3](../evidencia_git_diff_final/testes/toml_B1.3.txt) · [Diagnóstico B2.3](../evidencia_git_diff_final/testes/toml_B2.3.txt)

## Ambiente e limites

Usamos Linux x86_64, Java 17, liboqs 0.15.0 e liboqs-java 0.3.0 por JNI. Após a falha de resolução do plugin Spotless 6.12.0 no Gradle, compilamos com Eclipse ECJ 3.38.0 as classes alteradas desde B0 e executamos os testes via JUnit Platform Console 1.10.2 sobre a distribuição Besu 23.4.1. A seleção do cliente por classes encontrou 700 casos, contra 713 na execução Gradle histórica. Os ensaios não constituem reprodução integral da compilação Gradle ou do ambiente dos autores.

A [sonda do provedor B2.3](../evidencia_git_diff_final/verificacao_nos/12_sonda_pqc_B2.3.txt) confirmou chave pública de 32 bytes e assinatura de 17.088 bytes, aceitando a assinatura válida e rejeitando a adulterada. Com os dois bytes de comprimento, o sufixo tem 17.122 bytes. As chaves acompanham as evidências. A verificação não estabelece por si só o vínculo com um validador autorizado.

Iniciamos [B1.3](../evidencia_git_diff_final/verificacao_nos/12_rpc_B1.3.txt) e [B2.3](../evidencia_git_diff_final/verificacao_nos/12_rpc_B2.3.txt) com SLH_DSA_PURE_SHA2_128F, gênese do projeto, dados temporários e P2P desabilitado. Os dois clientes responderam em JSON-RPC com chainId 8658 e altura zero. Não se avaliou propagação da evidência entre nós, produção de blocos, consenso, vazão ou latência das plataformas originais.
