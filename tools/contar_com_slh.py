"""Conta linhas brutas e linhas de codigo efetivo do codigo de producao (*/src/main/*.java)
em cada comparacao do experimento.

Regra de "codigo efetivo": das linhas adicionadas (+) e removidas (-) do `git diff -U0`,
retiram-se comentarios (/* ... */, Javadoc, cabecalho de licenca e //), linhas em branco e
linhas `import`/`package`. Todo o resto conta (inclusive anotacoes, chaves e assinaturas de metodo).

Uso: python tools/contar_com_slh.py [caminho do repositorio]
"""
import re
import subprocess
import sys

REPO = sys.argv[1] if len(sys.argv) > 1 else "."
COMPARACOES = [("B0", "B1.1"), ("B0", "B2.1"), ("B1.1", "B1.2"), ("B2.1", "B2.2"), ("B1.2", "B1.3"), ("B2.2", "B2.3")]
COMENTARIOS = re.compile(r"/\*.*?\*/|//[^\n]*", re.S)


def git(*args):
    return subprocess.run(["git", "-C", REPO, *args], capture_output=True, text=True,
                          encoding="utf-8", check=True).stdout


def efetivas(texto):
    sem_comentarios = COMENTARIOS.sub("", texto)
    return sum(1 for linha in sem_comentarios.splitlines()
               if linha.strip() and not re.match(r"\s*(import|package)\s", linha))


for a, b in COMPARACOES:
    print(f"== {a} -> {b} (producao: */src/main/*.java)")
    total = [0, 0, 0, 0]
    for linha in git("diff", "--numstat", a, b, "--", "*/src/main/*.java").splitlines():
        ins, rem, caminho = linha.split("\t")
        diff = git("diff", "-U0", a, b, "--", caminho).splitlines()
        adic = "\n".join(l[1:] for l in diff if l.startswith("+") and not l.startswith("+++"))
        remo = "\n".join(l[1:] for l in diff if l.startswith("-") and not l.startswith("---"))
        e_ins, e_rem = efetivas(adic), efetivas(remo)
        total = [total[0] + int(ins), total[1] + int(rem), total[2] + e_ins, total[3] + e_rem]
        print(f"  bruto +{ins:>4} -{rem:>3} = {int(ins) + int(rem):>4} | "
              f"efetivo +{e_ins:>4} -{e_rem:>3} = {e_ins + e_rem:>4} | {caminho}")
    print(f"  TOTAL bruto {total[0] + total[1]} (+{total[0]} -{total[1]}) | "
          f"efetivo {total[2] + total[3]} (+{total[2]} -{total[3]})")
    print()
