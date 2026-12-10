#!/bin/sh
# Executa tarefas Gradle sobre um clone limpo de um commit/tag exato, em Linux,
# com liboqs 0.15.0 + liboqs-java disponiveis (LD_LIBRARY_PATH alimenta java.library.path).
# Uso (no host):
#   docker run --rm -v <repo>:/repo:ro -v besu-pqc-gradle:/root/.gradle \
#     besu-pqc/liboqs-toolchain:0.15.0 sh /repo/tools/run-tests.sh <ref> <tarefas gradle...>
REF="$1"; shift
git config --global --add safe.directory '*'
git clone -q /repo /work && cd /work && git checkout -q "$REF" || exit 2
echo "== commit testado: $(git rev-parse HEAD) ($REF)"
export LD_LIBRARY_PATH=/out/native
./gradlew --no-daemon -q --dependency-verification=off -x checkSpdxHeader -x compileSolidity "$@"
STATUS=$?
python3 - <<'PY'
import glob,re
for d in sorted(glob.glob('**/build/test-results/test', recursive=True)):
    t=s=f=e=0; bad=[]
    for p in glob.glob(d+'/*.xml'):
        x=open(p).read(); m=re.search(r'tests="(\d+)" skipped="(\d+)" failures="(\d+)" errors="(\d+)"',x)
        a=list(map(int,m.groups())); t+=a[0];s+=a[1];f+=a[2];e+=a[3]
        if a[2] or a[3]:
            bad.append(p.split('/')[-1])
            for tc in re.finditer(r'<testcase name="([^"]*)"[^>]*>\s*<(failure|error) message="([^"]{0,300})',x):
                bad.append("      - "+tc.group(1)+" :: "+tc.group(3).replace('&quot;','"').replace('&#10;',' '))
    print(f"{d}: testes={t} falhas={f} erros={e} ignorados={s}")
    for b in bad: print("   FALHOU:" if not b.startswith("      -") else "", b)
PY
exit $STATUS
