# Extensão para SLH-DSA: segunda troca de assinatura no Hyperledger Besu 23.4.1

**27 de dezembro de 2026** · [Hashes dos estados](../evidencia_git_diff_final/00_tabela_hashes.md) · [Reprodução](../tools/slh_dsa/README.md) · [Especificação](ESPECIFICACAO_EXPERIMENTO.md) · [Código B1.3](https://github.com/icemagno/besu-pqc-review/tree/20b407d1567a4004eb038c096b35fa441112e919) · [Código B2.3](https://github.com/icemagno/besu-pqc-review/tree/77086c79447ff830715b20d9dc08b8d5d65595c5)

A extensão mede a troca de Falcon-512 para SLH-DSA-SHA2-128f nas duas abordagens. A integração direta modificou três arquivos preexistentes do Besu. A integração pelo AAAC acrescentou o provedor e uma linha no registro SPI, sem modificar arquivos Java de produção preexistentes.

O ensaio abrange o ponto de validação de cabeçalhos. As duas árvores conservam as classes dos algoritmos anteriores. O B1 seleciona diretamente a nova primitiva, e o B2 mantém os três provedores pós-quânticos disponíveis por configuração. O código e a opção de CLI identificam o algoritmo por `SLH_DSA_PURE_SHA2_128F`, nome adotado na liboqs.

## Resultados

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

A redução relativa usa B1 como denominador. As [linhas efetivas](../evidencia_git_diff_final/11_codigo_efetivo_producao.txt) excluem comentários, linhas em branco e declarações de pacote e importação. A contagem do B1 apresenta uma divergência em relação a esse critério, descrita nas [observações metodológicas](OBSERVACOES_METODOLOGICAS.md#1-contagem-de-código-efetivo-inclui-linhas-de-javadoc).

As chamadas à liboqs são pontos estáticos de código. As implementações preservadas elevam o total a 11 em B1.3 e a 15 em B2.3. Apenas B1.3 possui chamadas no núcleo.

As evidências complementares incluem a [classificação dos arquivos](../evidencia_git_diff_final/06_classificacao_arquivos.md), os [motivos por arquivo](../evidencia_git_diff_final/09_planilha_arquivo_motivo.md) e as [métricas por estado](../evidencia_git_diff_final/08_metricas_experimentais.md).

### Interpretação

Nas duas trocas sucessivas, de ML-DSA-44 para Falcon-512 e de Falcon-512 para SLH-DSA-SHA2-128f, a integração direta exigiu a reedição dos mesmos três arquivos preexistentes do Besu. A integração pelo AAAC preservou esses arquivos em ambas.

Na segunda troca, o provedor e seu registro totalizaram 72 linhas de produção alteradas, frente a 115 na integração direta, uma redução de 37,39%.

A soma das linhas Java efetivas modificadas desde a introdução do ML-DSA-44 alcançou 211 na integração direta (79 + 66 + 66) e 288 no AAAC (208 + 40 + 40). O confinamento das alterações foi, portanto, observado nas duas trocas, enquanto o maior custo inicial do AAAC ainda não havia sido compensado segundo essa métrica. A soma mede alterações por etapa, inclusive reedições do mesmo arquivo, e não representa horas de desenvolvimento.

## Validação funcional

### Testes focados

Passaram [16 de 16 testes focados em B1.3](../evidencia_git_diff_final/testes/testes_B1.3.txt) e [33 de 33 em B2.3](../evidencia_git_diff_final/testes/testes_B2.3.txt). O subconjunto específico de SLH-DSA compreende oito casos por abordagem:

- quatro verificam o tamanho dos artefatos, a assinatura válida, a mensagem alterada e a chave diferente;
- quatro verificam o cabeçalho com evidência válida, com evidência de outro bloco, sem evidência e com PQC ativo, e sem evidência e com PQC desativado.

Os demais testes focados cobrem componentes anteriores. Todos esses casos integram as suítes ampliadas e não devem ser somados a elas.

### Suítes ampliadas

As suítes foram executadas com JUnit Platform Console. O denominador exclui os testes ignorados.

| Módulo | B1.3 aprovados / executados | B2.3 aprovados / executados | Ignorados B1 / B2 |
|---|---:|---:|---:|
| crypto:algorithms | 128 / 128 | 137 / 137 | 0 / 0 |
| ethereum:core | 819 / 819 | 827 / 827 | 122 / 122 |
| besu | 699 / 700 | 699 / 700 | 0 / 0 |

[Saída resumida B1.3](../evidencia_git_diff_final/testes/junit_B1.3.txt) · [Saída resumida B2.3](../evidencia_git_diff_final/testes/junit_B2.3.txt)

A única falha ocorreu no teste que exige a presença de todas as opções de CLI em `everything_config.toml`. A opção `--pqc-signature-algorithm` não consta desse recurso, condição já registrada nos estados anteriores com PQC. Em uma execução isolada, com o campo acrescentado somente em recurso temporário, o mesmo teste passou nas duas abordagens. Os commits medidos permaneceram inalterados. [Diagnóstico B1.3](../evidencia_git_diff_final/testes/toml_B1.3.txt) · [Diagnóstico B2.3](../evidencia_git_diff_final/testes/toml_B2.3.txt)

### Sonda do provedor

A [sonda do provedor B2.3](../evidencia_git_diff_final/verificacao_nos/12_sonda_pqc_B2.3.txt) registrou chave pública de 32 bytes e assinatura de 17.088 bytes. A assinatura válida foi aceita, e a adulterada, rejeitada. Com os dois bytes de comprimento, o sufixo tem 17.122 bytes.

### Inicialização dos nós

Os nós [B1.3](../evidencia_git_diff_final/verificacao_nos/12_rpc_B1.3.txt) e [B2.3](../evidencia_git_diff_final/verificacao_nos/12_rpc_B2.3.txt) foram iniciados com `SLH_DSA_PURE_SHA2_128F`, gênese do projeto, dados temporários e P2P desabilitado. Ambos responderam em JSON-RPC com chainId 8658 e altura zero. Nenhum bloco foi produzido.

## Ambiente e limitações

O ambiente reuniu Linux x86_64, Java 17, liboqs 0.15.0 e liboqs-java 0.3.0 por JNI. O Gradle não resolveu o plugin Spotless 6.12.0. Por esse motivo, as classes alteradas desde B0 foram compiladas com Eclipse ECJ 3.38.0, e os testes foram executados com JUnit Platform Console 1.10.2 sobre a distribuição Besu 23.4.1.

- **Procedimento de teste.** Os ensaios não constituem reprodução integral da compilação Gradle nem do ambiente usado nos estados até Falcon-512. No módulo `besu`, a seleção por classes encontrou 700 casos, contra 713 na execução Gradle anterior.
- **Autenticidade do signatário.** As chaves públicas acompanham as evidências. A verificação não estabelece, por si só, o vínculo com um validador autorizado.
- **Operação em rede.** Não foram avaliados a propagação da evidência entre nós, a produção de blocos, o consenso, a vazão nem a latência das plataformas originais.
