# Evidencias git diff - experimento B0/B1/B2 (refeito)

Gerado por `python tools/coletar_com_slh.py`, a partir das tags `B0`, `B1.1`, `B1.2`, `B2.1`, `B2.2`, `B1.3` e `B2.3`.
Todas as comparacoes sao entre commits (`git diff <A>..<B>`), conforme a Orientacao de Coleta.

| Arquivo | Passo | Comando |
|---|---|---|
| `00_passo1_git_status.txt` | 1 | `git status --short --untracked-files=no` |
| `00_passo2_git_log_graph.txt`, `00_tabela_hashes.md` | 2 | `git log --oneline --all --decorate --graph -30`; `git rev-parse <tag>^{commit}` / `^{tree}` |
| `00_passo3_shortstat.txt` | 3 | `git diff --shortstat <A>..<B>` |
| `NN_<A>_<B>_{stat,numstat,name-status,name-only}.txt` | 4 | `git diff --stat|--numstat|--name-status|--name-only <A>..<B>` |
| `NN_<A>_<B>_java_{numstat,name-status}.txt` | 5 | `git diff --numstat|--name-status <A>..<B> -- '*.java'` |
| `06_classificacao_arquivos.md` | 6 | classificacao por arquivo |
| `07_resumo_final.md` | 7 | tabela-resumo e reducoes |
| `08_metricas_missao.md` | missao | quadro no formato da missao |
| `testes/` | - | saida de `tools/run-tests.sh <tag>` em cada estado |
| `09_planilha_arquivo_motivo.{md,csv}` | missao | planilha Arquivo / Motivo, uma linha por arquivo alterado em cada comparacao |
| `11_codigo_efetivo_producao.txt` | - | `python tools/contar_com_slh.py` (linhas brutas e de codigo efetivo, so producao) |
| `testes/testes_completos_<tag>.txt` | missao | suites completas do Besu: `tools/run-tests.sh <tag> --continue :crypto:algorithms:test :ethereum:core:test :besu:test` |
| `testes/BesuCommandTest_*.txt` | - | `BesuCommandTest` isolado (B0, B1.1, B2.2; B0 tambem com `LC_ALL=C.UTF-8`) |
| `verificacao_nos/10_*.txt` | missao | `sh tools/verificar_no.sh <tag> [--pqc-signature-algorithm=<alg>]` (configuracao `run/`) |
| `verificacao_nos/12_sonda_pqc_B2.2.txt` | - | `tools/sonda/Sonda.java` na toolchain (liboqs nativa) e na imagem do no |

Comparacoes: 01 = B0->B1.1, 02 = B1.1->B1.2, 03 = B0->B2.1, 04 = B2.1->B2.2, 05 = B1.2->B1.3, 06 = B2.2->B2.3.

## Segunda troca

[Resultados, testes JUnit e inicialização dos nós](../docs/SLH_DSA.md) · [Tabela de hashes](00_tabela_hashes.md)

Os arquivos de status e grafo 00_passo1 e 00_passo2 na raiz preservam a coleta histórica. O grafo das tags após a extensão consta de [00_grafo_slh.txt](00_grafo_slh.txt). Os diffs 05 e 06, as planilhas de motivos e os hashes abrangem a segunda troca. Os arquivos testes/junit_B1.3.txt e testes/junit_B2.3.txt contêm os resumos e falhas dos três módulos, executados com JUnit Console. O procedimento Gradle dos estados até Falcon permanece no histórico.
