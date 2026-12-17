#!/bin/bash
# Builds libs/DivineRPG-<version>-dev.jar: the classes of DivineRPG at a commit of the DivineRPG repository (default: upstream
# c2676f6ab, the source of the 1.4.2.3 release, stable MCP names) with the DivineRPG lines of the add-on's access transformer
# applied, so the add-on compiles against the members it sees in game.
# Usage: tools/divine_dev_jar.sh [DivineRPG clone, default ~/mc/divinerpg]
# Environment: DIVINE_REF (commit), DIVINE_VERSION (name of the jar), OFFLINE=1 (gradle --offline)
set -e
cd "$(dirname "$0")/.." || exit 1
ADDON=$(pwd)
SRC=${1:-$HOME/mc/divinerpg}
REF=${DIVINE_REF:-c2676f6ab}
VERSION=${DIVINE_VERSION:-1.4.2.3}
JAR="$ADDON/libs/DivineRPG-$VERSION-dev.jar"
WT=$(mktemp -d /tmp/divine-dev.XXXXXX)
git -C "$SRC" worktree add -q --detach "$WT" "$REF"
trap 'git -C "$SRC" worktree remove --force "$WT"' EXIT
JAVA_DIR="$WT/src/main/java"
[ -d "$JAVA_DIR" ] || JAVA_DIR="$WT/java"
mkdir -p "$WT/libs" "$WT/gradle/wrapper"
cp "$SRC"/libs/*.jar "$WT/libs/" 2>/dev/null || true
[ -f "$WT/gradle/wrapper/gradle-wrapper.jar" ] || cp "$ADDON/gradle/wrapper/gradle-wrapper.jar" "$WT/gradle/wrapper/"
[ -f "$WT/gradle/wrapper/gradle-wrapper.properties" ] || cp "$ADDON/gradle/wrapper/gradle-wrapper.properties" "$WT/gradle/wrapper/"
python3 - "$ADDON/src/main/resources/META-INF/divinerpgextended_at.cfg" "$JAVA_DIR" <<'PY'
import re, sys
at, root = sys.argv[1], sys.argv[2]
missing = []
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
    try:
        s = open(path, encoding='utf-8').read()
    except FileNotFoundError:
        missing.append('no class: ' + ' '.join(line)); continue
    if member is None:
        inner = cls.split('$')[1]
        s2 = re.sub(r'\b(?:private|protected)\s+((?:static\s+)?class\s+' + inner + r'\b)', r'public \1', s, count=1)
        if s2 == s and re.search(r'\bpublic\s+(?:static\s+)?class\s+' + inner + r'\b', s): s2 = None
    else:
        s2 = re.sub(r'\b(?:private|protected)(\s+(?:static\s+)?(?:final\s+)?[\w<>\[\],. ]+?\s+' + member + r'\s*[;=])', r'public\1', s, count=1)
        if s2 == s: # a package-private field (model parts): the first declaration line of the member gets "public"
            s2 = re.sub(r'(?m)^([ \t]+)(?!(?:return|throw|new|else|case|public|private|protected)\b)((?:static\s+)?(?:final\s+)?[\w<>\[\].]+\s+'
                        + member + r'\s*[;=])', r'\1public \2', s, count=1)
        if s2 == s and re.search(r'\bpublic\s+(?:static\s+)?(?:final\s+)?[\w<>\[\],. ]+?\s+' + member + r'\s*[;=]', s): s2 = None
    if s2 is None:
        print('already public:', ' '.join(line[1:])); continue
    if s2 == s:
        missing.append('not applied: ' + ' '.join(line)); continue
    open(path, 'w', encoding='utf-8').write(s2)
    print('applied:', ' '.join(line[1:]))
if missing:
    sys.exit('\n'.join(missing))
PY
( cd "$WT" && JAVA_HOME=${JAVA_HOME:-$HOME/mc/jdk8} bash ./gradlew --no-daemon -q ${OFFLINE:+--offline} compileJava )
mkdir -p "$ADDON/libs"
CLASSES="$WT/build/classes/java/main"
[ -d "$CLASSES" ] || CLASSES="$WT/build/classes/main"
( cd "$CLASSES" && "${JAVA_HOME:-$HOME/mc/jdk8}/bin/jar" cf "$JAR" . )
echo "built $JAR"
