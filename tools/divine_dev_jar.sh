#!/bin/bash
# Builds libs/DivineRPG-1.4.1.5-dev.jar: the classes of DivineRPG 1.4.1.5 (Keeg4n/DivineRPG at 56bf38b55 - upstream 1.4.1.5 with
# stable MCP names) with the DivineRPG lines of the add-on's access transformer applied, so the add-on compiles against the
# members it sees in game. Usage: tools/divine_dev_jar.sh [DivineRPG clone, default ~/mc/divinerpg]
set -e
cd "$(dirname "$0")/.." || exit 1
ADDON=$(pwd)
SRC=${1:-$HOME/mc/divinerpg}
WT=$(mktemp -d /tmp/divine-dev.XXXXXX)
git -C "$SRC" worktree add -q --detach "$WT" 56bf38b55
trap 'git -C "$SRC" worktree remove --force "$WT"' EXIT
mkdir -p "$WT/libs" "$WT/gradle/wrapper"
cp "$SRC"/libs/*.jar "$WT/libs/" 2>/dev/null || true
cp "$SRC/gradle/wrapper/gradle-wrapper.jar" "$WT/gradle/wrapper/"
python3 - "$ADDON/src/main/resources/META-INF/divinerpgextended_at.cfg" "$WT/java" <<'PY'
import re, sys
at, root = sys.argv[1], sys.argv[2]
for raw in open(at):
    body, _, comment = raw.partition('#')
    line = body.split()
    if len(line) < 2 or not line[1].startswith('net.divinerpg.'): continue
    cls, member = line[1], (line[2] if len(line) > 2 else None)
    # a Divine field that shadows a Minecraft field: the line has the SRG name of Divine's release jar, the comment the source name
    if member and re.match(r'(?:field|func)_\d+_\w+$', member):
        member = comment.split()[0]
    outer = cls.split('$')[0]
    path = root + '/' + outer.replace('.', '/') + '.java'
    s = open(path, encoding='utf-8').read()
    if member is None:
        inner = cls.split('$')[1]
        s2 = re.sub(r'\b(?:private|protected)\s+((?:static\s+)?class\s+' + inner + r'\b)', r'public \1', s, count=1)
    else:
        s2 = re.sub(r'\b(?:private|protected)(\s+(?:static\s+)?(?:final\s+)?[\w<>\[\],. ]+?\s+' + member + r'\s*[;=])', r'public\1', s, count=1)
        if s2 == s: # a package-private field (model parts): the first declaration line of the member gets "public"
            s2 = re.sub(r'(?m)^([ \t]+)(?!(?:return|throw|new|else|case|public|private|protected)\b)((?:static\s+)?(?:final\s+)?[\w<>\[\].]+\s+'
                        + member + r'\s*[;=])', r'\1public \2', s, count=1)
    if s2 == s: sys.exit('not applied: ' + ' '.join(line))
    open(path, 'w', encoding='utf-8').write(s2)
    print('applied:', ' '.join(line[1:]))
PY
( cd "$WT" && JAVA_HOME=${JAVA_HOME:-$HOME/mc/jdk8} ./gradlew --no-daemon -q compileJava )
mkdir -p "$ADDON/libs"
( cd "$WT/build/classes/java/main" && "${JAVA_HOME:-$HOME/mc/jdk8}/bin/jar" cf "$ADDON/libs/DivineRPG-1.4.1.5-dev.jar" . )
echo "built $ADDON/libs/DivineRPG-1.4.1.5-dev.jar"
