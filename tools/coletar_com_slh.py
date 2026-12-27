#!/usr/bin/env python3
"""Coleta das evidencias git diff do experimento B0/B1/B2.

Segue a "Orientacao para Coleta Correta dos Git Diff" (Passos 1 a 7) e acrescenta as
metricas pedidas na missao (chamadas diretas a liboqs, pontos dependentes do algoritmo,
testes modificados). Todas as comparacoes sao entre commits Git (tags), nunca entre diretorios.

Uso (na raiz do repositorio):  python tools/coletar_com_slh.py [pasta_saida]
"""
import os
import re
import subprocess
import sys

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(REPO, sys.argv[1] if len(sys.argv) > 1 else "evidencia_git_diff_final")

STATES = [
    ("B0", "Besu 23.4.1 original (arvore = upstream 4563ebb) + infraestrutura"),
    ("B1.1", "integracao direta com ML-DSA-44"),
    ("B1.2", "B1 apos troca ML-DSA-44 -> Falcon-512"),
    ("B2.1", "integracao via AAAC com ML-DSA-44"),
    ("B2.2", "B2 apos troca ML-DSA-44 -> Falcon-512"),
    ("B1.3", "B1 direta com SLH-DSA-SHA2-128f"),
    ("B2.3", "B2 AAAC com SLH-DSA-SHA2-128f"),
]
COMPARISONS = [
    ("01", "B0", "B1.1", "Integracao inicial sem AAAC"),
    ("02", "B1.1", "B1.2", "Evolucao criptografica sem AAAC"),
    ("03", "B0", "B2.1", "Integracao inicial com AAAC"),
    ("04", "B2.1", "B2.2", "Evolucao criptografica com AAAC"),
    ("05","B1.2","B1.3","Segunda troca direta"),
    ("06","B2.2","B2.3","Segunda troca AAAC"),
]
ALGO_PATTERNS = {"ML-DSA-44": r"MLDSA|MlDsa|ML-DSA", "Falcon-512": r"Falcon", "SLH-DSA-SHA2-128f":r"SlhDsa|SLH_DSA"}
COMMENTS = re.compile(r"/\*.*?\*/|//[^\n]*", re.S)
LIBOQS_CALL = re.compile(
    r"new Signature\(|\.generate_keypair\(|oqsSignature\.sign\(|verifier\.verify\(|^\s*\.verify\(",
    re.M,
)


def git(*args):
    return subprocess.run(
        ["git", *args], cwd=REPO, capture_output=True, text=True, encoding="utf-8", check=True
    ).stdout


def write(name, content):
    with open(os.path.join(OUT, name), "w", encoding="utf-8", newline="\n") as f:
        f.write(content)


def tag_name(t):
    return t.replace(".", "")


def module_of(path):
    parts = path.split("/")
    if parts[0] in ("crypto", "ethereum", "consensus", "plugins") and len(parts) > 1:
        return parts[0] + ":" + parts[1]
    return parts[0]


def kind_of(path):
    if "/src/test/" in path:
        return "teste"
    if path.endswith(".java"):
        return "producao"
    if "/src/main/resources/" in path:
        return "recurso (registro SPI)"
    if path.endswith(".gradle"):
        return "build"
    return "outro"


def existed_in_upstream(path):
    return subprocess.run(
        ["git", "cat-file", "-e", f"upstream-23.4.1:{path}"], cwd=REPO, capture_output=True
    ).returncode == 0


def numstat(a, b, java_only=False):
    args = ["diff", "--numstat", f"{a}..{b}"] + (["--", "*.java"] if java_only else [])
    rows = []
    for line in git(*args).splitlines():
        ins, rem, path = line.split("\t")
        rows.append((int(ins), int(rem), path))
    return rows


def name_status(a, b, java_only=False):
    args = ["diff", "--name-status", f"{a}..{b}"] + (["--", "*.java"] if java_only else [])
    return dict(reversed(line.split("\t")) for line in git(*args).splitlines())


def grep_files(tag, pattern, extended=False):
    """Arquivos Java de producao do estado `tag` que contem `pattern` (git grep)."""
    args = ["git", "grep", "-l"] + (["-E"] if extended else ["-F"]) + [pattern, tag, "--", "*.java"]
    result = subprocess.run(args, cwd=REPO, capture_output=True, text=True, encoding="utf-8")
    if result.returncode not in (0, 1):
        raise RuntimeError(result.stderr)
    paths = [line.split(":", 1)[1] for line in result.stdout.splitlines()]
    return [p for p in paths if "/src/main/" in p]


def state_metrics(tag):
    """Metricas de estado: chamadas liboqs e pontos dependentes do algoritmo."""
    calls_total = calls_core = 0
    liboqs_files = []
    for path in grep_files(tag, "import org.openquantumsafe"):
        n = len(LIBOQS_CALL.findall(git("show", f"{tag}:{path}")))
        calls_total += n
        in_boundary = path.startswith("crypto/algorithms/")
        if not in_boundary:
            calls_core += n
        liboqs_files.append((path, n, "fronteira criptografica" if in_boundary else "NUCLEO"))
    dependent = {}
    for algo, pattern in ALGO_PATTERNS.items():
        files = []
        for path in grep_files(tag, pattern, extended=True):
            if re.search(pattern, os.path.basename(path)):  # a propria implementacao do algoritmo
                continue
            code = COMMENTS.sub("", git("show", f"{tag}:{path}"))  # comentarios nao contam
            if re.search(pattern, code):
                files.append(path)
        dependent[algo] = files
    return calls_total, calls_core, liboqs_files, dependent


def main():
    os.makedirs(OUT, exist_ok=True)

    # Passo 1 e 2: repositorio limpo e hashes dos sete estados
    status = git("status", "--short", "--untracked-files=no")
    write("00_passo1_git_status.txt", status or "(vazio: nenhum arquivo rastreado modificado)\n")
    write("00_passo2_git_log_graph.txt", git("log", "--oneline", "--all", "--decorate", "--graph", "-30"))
    lines = ["# Tabela de hashes dos sete estados\n",
             "| Estado | Commit | Arvore | Descricao |", "|---|---|---|---|"]
    for t, desc in STATES:
        commit = git("rev-parse", f"{t}^{{commit}}").strip()
        tree = git("rev-parse", f"{t}^{{tree}}").strip()
        lines.append(f"| {t} | `{commit}` | `{tree}` | {desc} |")
    up = git("rev-parse", "upstream-23.4.1^{tree}").strip()
    lines += ["", f"Arvore do snapshot `upstream-23.4.1`: `{up}` "
              "(identica a arvore do commit oficial `4563ebbcec8a32d031e862c57734c3569e0f37a6`)."]
    write("00_tabela_hashes.md", "\n".join(lines) + "\n")

    # Passo 3: conferencia rapida
    write("00_passo3_shortstat.txt", "".join(
        f"{a}..{b}: {git('diff', '--shortstat', f'{a}..{b}')}" for _, a, b, _ in COMPARISONS))

    summary = []
    classification = ["# Passo 6 - Classificacao de cada arquivo afetado\n",
                      "Core = arquivo que ja existia no Besu 23.4.1 upstream; Extensao = arquivo criado "
                      "no experimento.\n"]
    for num, a, b, label in COMPARISONS:
        prefix = f"{num}_{tag_name(a)}_{tag_name(b)}"
        rng = f"{a}..{b}"
        # Passo 4
        write(f"{prefix}_stat.txt", git("diff", "--stat", rng))
        write(f"{prefix}_numstat.txt", git("diff", "--numstat", rng))
        write(f"{prefix}_name-status.txt", git("diff", "--name-status", rng))
        write(f"{prefix}_name-only.txt", git("diff", "--name-only", rng))
        # Passo 5
        write(f"{prefix}_java_numstat.txt", git("diff", "--numstat", rng, "--", "*.java"))
        write(f"{prefix}_java_name-status.txt", git("diff", "--name-status", rng, "--", "*.java"))

        # Passo 6
        st_all = name_status(a, b)
        classification += [f"\n## {a} -> {b} ({label})\n",
                           "| Arquivo | Criado/Modificado | Modulo | Tipo | Core ou Extensao | + | - |",
                           "|---|---|---|---|---|---|---|"]
        for ins, rem, path in numstat(a, b):
            cm = {"A": "Criado", "M": "Modificado", "D": "Removido"}[st_all[path][0]]
            ce = "Core" if existed_in_upstream(path) else "Extensao"
            classification.append(
                f"| `{path}` | {cm} | {module_of(path)} | {kind_of(path)} | {ce} | {ins} | {rem} |")

        # Passo 7 (somente *.java, como na orientacao) + recortes
        java = numstat(a, b, java_only=True)
        st = name_status(a, b, java_only=True)
        prod = [r for r in java if "/src/test/" not in r[2]]
        test = [r for r in java if "/src/test/" in r[2]]
        ins = sum(r[0] for r in java)
        rem = sum(r[1] for r in java)
        summary.append({
            "cmp": f"{a} -> {b}", "label": label,
            "java": len(java),
            "created": sum(1 for p in st if st[p].startswith("A")),
            "modified": sum(1 for p in st if st[p].startswith("M")),
            "ins": ins, "rem": rem, "mod": ins + rem,
            "core": sum(1 for r in prod if st[r[2]].startswith("M") and existed_in_upstream(r[2])),
            "core_files": [r[2] for r in prod if st[r[2]].startswith("M") and existed_in_upstream(r[2])],
            "prod": len(prod), "prod_lines": sum(r[0] + r[1] for r in prod),
            "tests_created": sum(1 for r in test if st[r[2]].startswith("A")),
            "tests_modified": sum(1 for r in test if st[r[2]].startswith("M")),
            "modules": sorted({module_of(r[2]) for r in numstat(a, b)}),
            "all_files": len(numstat(a, b)),
            "all_ins": sum(r[0] for r in numstat(a, b)),
            "all_rem": sum(r[1] for r in numstat(a, b)),
        })
    write("06_classificacao_arquivos.md", "\n".join(classification) + "\n")

    s = {x["cmp"]: x for x in summary}
    out = ["# Passo 7 - Resumo final (arquivos *.java)\n",
           "| Comparacao | Arquivos Java afetados | Arquivos criados | Arquivos existentes modificados "
           "| Insercoes | Remocoes | Linhas modificadas | Arquivos do core reeditados |",
           "|---|---|---|---|---|---|---|---|"]
    for x in summary:
        out.append(f"| {x['cmp']} | {x['java']} | {x['created']} | {x['modified']} | {x['ins']} "
                   f"| {x['rem']} | {x['mod']} | {x['core']} |")
    out += ["", "Arquivos do core reeditados = arquivos Java de producao que ja existiam no Besu "
            "23.4.1 upstream e foram modificados.", ""]
    for x in summary:
        out.append(f"- {x['cmp']}: {', '.join('`' + f + '`' for f in x['core_files']) or 'nenhum'}")

    out += ["", "## Recorte: producao x teste (*.java)\n",
            "| Comparacao | Arquivos de producao | Linhas modificadas (producao) | Testes criados "
            "| Testes modificados |", "|---|---|---|---|---|"]
    for x in summary:
        out.append(f"| {x['cmp']} | {x['prod']} | {x['prod_lines']} | {x['tests_created']} "
                   f"| {x['tests_modified']} |")

    out += ["", "## Todos os arquivos (Java + build + recursos)\n",
            "| Comparacao | Arquivos | Insercoes | Remocoes | Modulos afetados |", "|---|---|---|---|---|"]
    for x in summary:
        out.append(f"| {x['cmp']} | {x['all_files']} | {x['all_ins']} | {x['all_rem']} "
                   f"| {', '.join(x['modules'])} |")

    def red(b1, b2):
        return "n/a" if b1 == 0 else f"{(1 - b2 / b1) * 100:.1f}%"

    i1, i2, e1, e2 = s["B0 -> B1.1"], s["B0 -> B2.1"], s["B1.1 -> B1.2"], s["B2.1 -> B2.2"]
    out += ["", "## Reducoes (formulas da secao 7 do Guia de Coleta)\n",
            "Valores negativos indicam que o AAAC exigiu MAIS que a integracao direta.\n",
            "| Metrica | Formula | Resultado |", "|---|---|---|",
            f"| Reducao de arquivos na integracao inicial | 1 - ({i2['java']}/{i1['java']}) | {red(i1['java'], i2['java'])} |",
            f"| Reducao de linhas na integracao inicial | 1 - ({i2['ins']}/{i1['ins']}) | {red(i1['ins'], i2['ins'])} |",
            f"| Reducao de arquivos na evolucao | 1 - ({e2['java']}/{e1['java']}) | {red(e1['java'], e2['java'])} |",
            f"| Reducao de linhas na evolucao | 1 - ({e2['mod']}/{e1['mod']}) | {red(e1['mod'], e2['mod'])} |",
            f"| Reducao de arquivos do core reeditados na evolucao | 1 - ({e2['core']}/{e1['core']}) | {red(e1['core'], e2['core'])} |",
            f"| Reducao de linhas de producao na evolucao | 1 - ({e2['prod_lines']}/{e1['prod_lines']}) | {red(e1['prod_lines'], e2['prod_lines'])} |"]
    out += ["", "## Segunda troca, somente Java de produção", "", "B1.2 → B1.3 e B2.2 → B2.3", ""]
    for key in ("prod", "prod_lines", "core"):
        u,v=s["B1.2 -> B1.3"][key],s["B2.2 -> B2.3"][key]
        out.append(f"- {key}: {u} / {v} (redução {red(u,v)})")
    write("07_resumo_final.md", "\n".join(out) + "\n")

    # Metricas da missao
    m = ["# Metricas no formato da missao\n",
         "Chamadas diretas a liboqs = pontos de chamada da API `org.openquantumsafe.Signature` "
         "(construtor, `generate_keypair`, `sign`, `verify`) em codigo de producao. NUCLEO = fora do "
         "modulo `crypto:algorithms`.\n",
         "Pontos dependentes do algoritmo = arquivos Java de producao, exceto a propria classe do "
         "algoritmo, que citam o algoritmo pelo nome ou pela classe no codigo (comentarios e "
         "Javadoc nao contam; literais de texto contam).\n"]
    for t, _ in STATES[1:]:
        total, core, files, dep = state_metrics(t)
        m += [f"\n## Estado {t}\n", f"- Chamadas diretas a liboqs: {total} (no nucleo: {core})"]
        m += [f"  - `{p}`: {n} ({w})" for p, n, w in files]
        for algo, fl in dep.items():
            m.append(f"- Pontos dependentes de {algo}: {len(fl)}"
                     + ("" if not fl else " - " + ", ".join(f"`{f}`" for f in fl)))
    m += ["\n## Quadro no formato pedido na missao\n", "```"]
    for scen, init, evo, st_init in (("B1", i1, e1, "B1.1"), ("B2", i2, e2, "B2.1")):
        total, core, _, dep = state_metrics(st_init)
        m += [scen, "",
              f"Arquivos alterados .......... {init['all_files']}  (Java: {init['java']})",
              f"Linhas adicionadas .......... {init['all_ins']}  (Java: {init['ins']})",
              f"Chamadas diretas ............ {total}  (no nucleo do Besu: {core})",
              f"Componentes afetados ........ {len(init['modules'])}  ({', '.join(init['modules'])})",
              f"Pontos dependentes de ML-DSA  {len(dep['ML-DSA-44'])}",
              "", "Troca para Falcon", "",
              f"Arquivos alterados .......... {evo['all_files']}  (Java: {evo['java']}; core reeditados: {evo['core']})",
              f"Linhas modificadas .......... {evo['all_ins'] + evo['all_rem']}  (Java: {evo['mod']})",
              f"Testes modificados .......... {evo['tests_modified']}  (testes criados: {evo['tests_created']})",
              "", ""]
    m.append("```")
    write("08_metricas_missao.md", "\n".join(m) + "\n")

    write("00_LEIAME.md", """# Evidencias git diff - experimento B0/B1/B2 (refeito)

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
""")
    print("Evidencias geradas em", OUT)


if __name__ == "__main__":
    main()
