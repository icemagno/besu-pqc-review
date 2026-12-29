# Evidências git diff do experimento B0/B1/B2

Gerado por `python tools/coletar_com_slh.py`, a partir das tags `B0`, `B1.1`, `B1.2`, `B2.1`, `B2.2`, `B1.3` e `B2.3`.
Todas as comparações são entre commits (`git diff <A>..<B>`), conforme a Orientação de Coleta.
A coluna Passo indica a etapa desse protocolo; "compl." identifica as evidências complementares do experimento.

| Arquivo | Passo | Comando |
|---|---|---|
| `00_passo1_git_status.txt` | 1 | `git status --short --untracked-files=no` |
| `00_passo2_git_log_graph.txt`, `00_tabela_hashes.md` | 2 | `git log --oneline --all --decorate --graph -30`; `git rev-parse <tag>^{commit}` / `^{tree}` |
| `00_passo3_shortstat.txt` | 3 | `git diff --shortstat <A>..<B>` |
| `NN_<A>_<B>_{stat,numstat,name-status,name-only}.txt` | 4 | `git diff --stat`, `--numstat`, `--name-status` ou `--name-only`, com `<A>..<B>` |
| `NN_<A>_<B>_java_{numstat,name-status}.txt` | 5 | `git diff --numstat` ou `--name-status`, com `<A>..<B> -- '*.java'` |
| `06_classificacao_arquivos.md` | 6 | classificação por arquivo |
| `07_resumo_final.md` | 7 | tabela-resumo e reduções |
| `08_metricas_experimentais.md` | compl. | chamadas à liboqs, pontos dependentes do algoritmo e quadro-resumo por cenário |
| `testes/` | - | saída de `tools/run-tests.sh <tag>` em cada estado até Falcon-512 |
| `09_planilha_arquivo_motivo.{md,csv}` | compl. | planilha Arquivo / Motivo, uma linha por arquivo alterado em cada comparação |
| `11_codigo_efetivo_producao.txt` | - | `python tools/contar_com_slh.py` (linhas brutas e de código efetivo, só produção) |
| `testes/testes_completos_<tag>.txt` | compl. | suítes completas do Besu: `tools/run-tests.sh <tag> --continue :crypto:algorithms:test :ethereum:core:test :besu:test` |
| `testes/BesuCommandTest_*.txt` | - | `BesuCommandTest` isolado (B0, B1.1, B2.2; B0 também com `LC_ALL=C.UTF-8`) |
| `verificacao_nos/10_*.txt` | compl. | `sh tools/verificar_no.sh <tag> [--pqc-signature-algorithm=<alg>]` (configuração `run/`) |
| `verificacao_nos/12_sonda_pqc_B2.2.txt` | - | `tools/sonda/Sonda.java` na toolchain (liboqs nativa) e na imagem do nó |

Comparações: 01 = B0->B1.1, 02 = B1.1->B1.2, 03 = B0->B2.1, 04 = B2.1->B2.2, 05 = B1.2->B1.3, 06 = B2.2->B2.3.

## Segunda troca

[Resultados, testes JUnit e inicialização dos nós](../docs/SLH_DSA.md) · [Tabela de hashes](00_tabela_hashes.md)

Na pasta versionada, `00_passo1_git_status.txt` e `00_passo2_git_log_graph.txt` preservam a coleta de 10/12/2026. O grafo das tags após a extensão consta de [00_grafo_slh.txt](00_grafo_slh.txt). As comparações 05 e 06, a planilha de motivos e a tabela de hashes abrangem a segunda troca.

Os arquivos `testes/junit_B1.3.txt` e `testes/junit_B2.3.txt` contêm os resumos e as falhas dos três módulos, executados com JUnit Console. Os testes focados constam de `testes/testes_B1.3.txt` e `testes/testes_B2.3.txt`; o diagnóstico da opção de CLI, de `testes/toml_*.txt`; as respostas RPC dos nós, de `verificacao_nos/12_rpc_*.txt`; e a sonda, de `verificacao_nos/12_sonda_pqc_B2.3.txt`. Os estados até Falcon-512 foram testados com Gradle.

A coleta automática não gera a planilha de motivos, os registros de teste nem os registros de verificação dos nós.
