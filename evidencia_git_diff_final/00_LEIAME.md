# Evidencias git diff - experimento B0/B1/B2 (refeito)

Gerado por `python tools/coletar_evidencias.py`, a partir das tags `B0`, `B1.1`, `B1.2`, `B2.1` e `B2.2`.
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

Comparacoes: 01 = B0->B1.1, 02 = B1.1->B1.2, 03 = B0->B2.1, 04 = B2.1->B2.2.
