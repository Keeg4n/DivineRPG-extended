#!/usr/bin/env python3
"""Same code metrics for several Forge 1.7.10 code bases.
usage: cmpmetrics.py [label=srcroot:package.prefix ...] [--json]   (srcroot holds the package dirs, e.g. .../java)
Without bases it compares the add-on of this repository (src/main/java) with Botania 1.7.10 (~/mc/compare/botania), the original
DivineRPG 1.4.1.5 (~/mc/compare/divine-orig) and the add-on before the fork (~/mc/compare/addon-prefork); a missing one is skipped.
Prints a comparison table and per-base details, and the JSON of all of it with --json.
The add-on's own ratchet over a few of these numbers is MetricsRatchetTest (src/test/java/com/divinerpgextended/arch)."""
import os, re, sys, json, collections

ADDON = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java')
COMPARE = os.path.expanduser('~/mc/compare')
DEFAULT_BASES = [
    'addon=%s:com.divinerpgextended' % os.path.normpath(ADDON),
    'botania=%s:vazkii.botania' % os.path.join(COMPARE, 'botania', 'src', 'main', 'java'),
    'divine-orig=%s:net.divinerpg' % os.path.join(COMPARE, 'divine-orig', 'java'),
    'addon-prefork=%s:com.divinerpgextended' % os.path.join(COMPARE, 'addon-prefork', 'src', 'main', 'java'),
]

def strip(src):
    src = re.sub(r'/\*.*?\*/', lambda m: '\n' * m.group(0).count('\n'), src, flags=re.S)
    src = re.sub(r'//[^\n]*', '', src)
    src = re.sub(r'"(\\.|[^"\\\n])*"', '""', src)
    src = re.sub(r"'(\\.|[^'\\\n])'", "''", src)
    return src

def body_end(src, start):
    depth = 1; i = start
    n = len(src)
    while i < n and depth:
        c = src[i]
        if c == '{': depth += 1
        elif c == '}': depth -= 1
        i += 1
    return i

METHOD = re.compile(r'(?:(?:public|private|protected|static|final|synchronized|abstract|native)\s+)*'
                    r'(?:<[^>]+>\s+)?[\w.<>\[\],? ]+\s+(\w+)\s*\([^;{}()]*(?:\([^)]*\)[^;{}()]*)*\)\s*(?:throws\s+[\w., ]+)?\s*\{')
KEYWORDS = {'if', 'for', 'while', 'switch', 'catch', 'synchronized', 'return', 'new', 'else', 'try', 'do'}

def analyze(label, root, prefix):
    pdir = os.path.join(root, *prefix.split('.'))
    files = []
    for d, _, fs in os.walk(pdir):
        for f in fs:
            if f.endswith('.java'): files.append(os.path.join(d, f))
    classes = {}
    for p in files:
        fq = os.path.relpath(p, root)[:-5].replace(os.sep, '.')
        raw = open(p, encoding='utf-8', errors='replace').read()
        classes[fq] = (raw, strip(raw))
    simple = collections.defaultdict(list)
    for fq in classes: simple[fq.rsplit('.', 1)[1]].append(fq)
    bypkg = collections.defaultdict(list)
    for fq in classes: bypkg[fq.rsplit('.', 1)[0]].append(fq)

    R = collections.OrderedDict()
    R['label'] = label
    R['files'] = len(classes)
    raw_lines = sum(r.count('\n') + 1 for r, _ in classes.values())
    code_lines = sum(sum(1 for l in s.split('\n') if l.strip()) for _, s in classes.values())
    R['lines'] = raw_lines
    R['code_lines'] = code_lines
    k = code_lines / 1000.0
    R['types_incl_nested'] = sum(len(re.findall(r'\b(class|interface|enum)\s+[A-Z]\w*', s)) for _, s in classes.values())

    # --- references and package graph
    refs = collections.defaultdict(set)
    for fq, (raw, s) in classes.items():
        mypkg = fq.rsplit('.', 1)[0]
        imps = re.findall(r'^import\s+(?:static\s+)?([\w.]+)(\.\*)?\s*;', raw, re.M)
        toks = set(re.findall(r'\b([A-Z]\w*)\b', s))
        def add(c):
            if c in classes and c != fq: refs[fq].add(c)
        for name, star in imps:
            if not name.startswith(prefix): continue
            if star:
                for c in bypkg.get(name, []):
                    if c.rsplit('.', 1)[1] in toks: add(c)
                continue
            parts = name.split('.')
            for i in range(len(parts), 1, -1):
                c = '.'.join(parts[:i])
                if c in classes: add(c); break
        for m in re.findall(r'\b(' + re.escape(prefix) + r'(?:\.\w+)+)', s):
            parts = m.split('.')
            for i in range(len(parts), 1, -1):
                c = '.'.join(parts[:i])
                if c in classes: add(c); break
        for t in toks:
            for c in simple.get(t, []):
                if c.rsplit('.', 1)[0] == mypkg: add(c)
    def pk(c): return c.rsplit('.', 1)[0]
    pg = collections.defaultdict(set)
    for a, bs in refs.items():
        for b in bs:
            if pk(a) != pk(b): pg[pk(a)].add(pk(b))
    pkgs = sorted({pk(c) for c in classes})
    # Tarjan, iterative
    index = {}; low = {}; onst = set(); st = []; sccs = []; cnt = [0]
    for v0 in pkgs:
        if v0 in index: continue
        work = [(v0, iter(sorted(pg[v0])))]
        index[v0] = low[v0] = cnt[0]; cnt[0] += 1; st.append(v0); onst.add(v0)
        while work:
            v, it = work[-1]
            nxt = next(it, None)
            if nxt is not None:
                if nxt not in index:
                    index[nxt] = low[nxt] = cnt[0]; cnt[0] += 1; st.append(nxt); onst.add(nxt)
                    work.append((nxt, iter(sorted(pg[nxt]))))
                elif nxt in onst:
                    low[v] = min(low[v], index[nxt])
            else:
                work.pop()
                if work: low[work[-1][0]] = min(low[work[-1][0]], low[v])
                if low[v] == index[v]:
                    comp = []
                    while True:
                        w = st.pop(); onst.discard(w); comp.append(w)
                        if w == v: break
                    sccs.append(comp)
    big = max(sccs, key=len)
    R['packages'] = len(pkgs)
    R['largest_pkg_cycle'] = len(big)
    R['largest_pkg_cycle_share'] = round(len(big) / len(pkgs), 2)
    mutual = sum(1 for a in pg for b in pg[a] if a < b and a in pg[b])
    R['mutual_pkg_pairs'] = mutual
    # class-level SCC
    cg = refs
    index = {}; low = {}; onst = set(); st = []; csccs = []; cnt = [0]
    for v0 in sorted(classes):
        if v0 in index: continue
        work = [(v0, iter(sorted(cg[v0])))]
        index[v0] = low[v0] = cnt[0]; cnt[0] += 1; st.append(v0); onst.add(v0)
        while work:
            v, it = work[-1]
            nxt = next(it, None)
            if nxt is not None:
                if nxt not in index:
                    index[nxt] = low[nxt] = cnt[0]; cnt[0] += 1; st.append(nxt); onst.add(nxt)
                    work.append((nxt, iter(sorted(cg[nxt]))))
                elif nxt in onst:
                    low[v] = min(low[v], index[nxt])
            else:
                work.pop()
                if work: low[work[-1][0]] = min(low[work[-1][0]], low[v])
                if low[v] == index[v]:
                    comp = []
                    while True:
                        w = st.pop(); onst.discard(w); comp.append(w)
                        if w == v: break
                    csccs.append(comp)
    cbig = max(csccs, key=len)
    R['largest_class_cycle'] = len(cbig)
    R['largest_class_cycle_share'] = round(len(cbig) / len(classes), 2)
    fanout = sorted((len(refs[c]) for c in classes), reverse=True)
    R['class_fanout_p95'] = fanout[int(len(fanout) * 0.05)]
    R['class_fanout_max'] = fanout[0]

    # --- sizes
    sizes = sorted(((r.count('\n') + 1, fq) for fq, (r, s) in classes.items()), reverse=True)
    R['files_over_500'] = sum(1 for n, _ in sizes if n > 500)
    R['files_over_1000'] = sum(1 for n, _ in sizes if n > 1000)
    R['top_files'] = [(n, fq.replace(prefix + '.', '')) for n, fq in sizes[:6]]

    # --- methods
    mlens = []; bodies = collections.defaultdict(list); longest = []
    for fq, (raw, s) in classes.items():
        for m in METHOD.finditer(s):
            name = m.group(1)
            if name in KEYWORDS: continue
            end = body_end(s, m.end())
            body = s[m.end():end - 1]
            lines = [l.strip() for l in body.split('\n') if l.strip()]
            mlens.append(len(lines))
            longest.append((len(lines), fq.replace(prefix + '.', '') + '.' + name))
            if len(lines) >= 6:
                bodies[re.sub(r'\s+', ' ', ' '.join(lines))].append(fq + '.' + name)
    mlens.sort()
    R['methods'] = len(mlens)
    R['methods_over_50'] = sum(1 for x in mlens if x > 50)
    R['methods_over_100'] = sum(1 for x in mlens if x > 100)
    R['method_p95'] = mlens[int(len(mlens) * 0.95)] if mlens else 0
    R['top_methods'] = sorted(longest, reverse=True)[:5]
    dup = [(len(k.split(';')), v) for k, v in bodies.items() if len(v) > 1]
    R['dup_method_groups'] = len(dup)
    R['dup_method_extra_copies'] = sum(len(v) - 1 for _, v in dup)

    def per_k(n): return round(n / k, 2)
    def count(rx, use_raw=False, flags=0):
        return sum(len(re.findall(rx, r if use_raw else s, flags)) for r, s in classes.values())

    # --- static state
    nf = count(r'^\s*(?:(?:public|private|protected)\s+)?static\s+(?!final\b)(?!class\b|interface\b|enum\b|void\b|abstract\b)(?:volatile\s+|transient\s+)?[\w<>\[\],.? ]+?\s+\w+\s*(?:=|;|,)', flags=re.M)
    R['nonfinal_static_fields'] = nf
    R['nonfinal_static_per_k'] = per_k(nf)
    coll = count(r'static\s+final\s+(?:java\.util\.)?(?:Map|HashMap|WeakHashMap|Set|HashSet|List|ArrayList|LinkedList|Deque|ArrayDeque|IdentityHashMap|TreeMap|LinkedHashMap|Multimap|ConcurrentHashMap)\b')
    R['static_mutable_collections'] = coll
    R['static_mutable_collections_per_k'] = per_k(coll)
    so = 0
    for r, s in classes.values():
        ps = len(re.findall(r'\bpublic\s+static\s+(?!final\s+(?!\w+\s*\())(?!class|interface|enum)[\w<>\[\], .]+\s+\w+\s*\(', s))
        pi = len(re.findall(r'\bpublic\s+(?!static)(?!class|interface|enum|abstract class|final class)[\w<>\[\], .]+\s+\w+\s*\(', s))
        if ps >= 3 and pi == 0: so += 1
    R['static_only_classes'] = so
    R['static_only_share'] = round(so / len(classes), 2)

    # --- events
    subs = count(r'@SubscribeEvent'); R['subscribe_event'] = subs; R['subscribe_per_k'] = per_k(subs)
    R['listener_classes'] = sum(1 for r, s in classes.values() if '@SubscribeEvent' in s)
    R['bus_register_calls'] = count(r'(?:EVENT_BUS|TERRAIN_GEN_BUS|ORE_GEN_BUS|bus\(\))\s*\.\s*register\s*\(')
    R['self_register'] = count(r'(?:EVENT_BUS|bus\(\))\s*\.\s*register\s*\(\s*this\s*\)')

    # --- errors
    catches = 0; empty = 0; swallowed = 0
    for r, s in classes.values():
        for m in re.finditer(r'\bcatch\s*\([^)]*\)\s*\{', s):
            end = body_end(s, m.end()); b = s[m.end():end - 1]
            catches += 1
            if not b.strip(): empty += 1
            elif not re.search(r'\b(log|LOG|Log|logger|LOGGER|warn|error|info|throw|printStackTrace|println|FMLLog)\b', b): swallowed += 1
    R['catch_blocks'] = catches; R['catch_empty'] = empty; R['catch_no_log_no_throw'] = swallowed
    R['printStackTrace_or_println'] = count(r'printStackTrace\s*\(|System\.(?:out|err)\.print')

    # --- readability
    fqn = 0
    for r, s in classes.values():
        for line in s.split('\n'):
            if line.lstrip().startswith(('import ', 'package ')): continue
            fqn += len(re.findall(r'\b(?:net\.minecraft|net\.minecraftforge|cpw\.mods|com\.\w+|vazkii|net\.divinerpg|org\.lwjgl|java\.util)\.(?:[a-z]\w*\.)*[A-Z]\w*', line))
    R['inline_fqn'] = fqn; R['inline_fqn_per_k'] = per_k(fqn)
    ll = sum(1 for r, _ in classes.values() for l in r.split('\n') if len(l.expandtabs(4)) > 160)
    R['lines_over_160'] = ll; R['lines_over_160_per_k'] = per_k(ll)
    R['srg_names'] = count(r'\b(?:func|field)_\d+_[a-zA-Z]+\b')
    R['instanceof_per_k'] = per_k(count(r'\binstanceof\b'))
    R['switch_per_k'] = per_k(count(r'\bswitch\s*\('))
    R['todo_fixme'] = count(r'\b(TODO|FIXME|XXX|HACK)\b', use_raw=True)

    # --- reflection / asm / net
    R['reflection'] = count(r'getDeclaredField|getDeclaredMethod|\.getMethod\s*\(|\.getField\s*\(|ReflectionHelper|ObfuscationReflectionHelper|Class\.forName|setAccessible|MethodHandles')
    R['transformers'] = count(r'implements\s+[\w, ]*IClassTransformer')
    R['net_channels'] = count(r'newSimpleChannel|newChannel\s*\(|newEventDrivenChannel')
    R['register_message'] = count(r'\bregisterMessage\s*\(')
    R['imessage_impl'] = count(r'implements\s+[\w, .<>]*\bIMessage\b')

    # --- NBT keys
    lit = collections.defaultdict(set)
    nlit = 0; nconst = 0
    for fq, (r, s) in classes.items():
        for m in re.finditer(r'\.(?:get|set|has|remove)(?:Integer|Boolean|String|Float|Double|Long|Tag|CompoundTag|IntArray|ByteArray|Byte|Short|TagList|Key)\s*\(\s*("(?:[^"\\]|\\.)*"|[A-Za-z_][\w.]*)', r):
            a = m.group(1)
            if a.startswith('"'): nlit += 1; lit[a].add(fq)
            else: nconst += 1
        for m in re.finditer(r'\.removeTag\s*\(\s*("(?:[^"\\]|\\.)*")', r):
            nlit += 1; lit[m.group(1)].add(fq)
    R['nbt_key_uses_literal'] = nlit
    R['nbt_key_uses_named'] = nconst
    R['nbt_literal_share'] = round(nlit / max(1, nlit + nconst), 2)
    R['nbt_literal_keys_in_2plus_files'] = sum(1 for v in lit.values() if len(v) > 1)

    # --- side separation
    leak = 0; leak_nosideonly = 0
    for fq, (r, s) in classes.items():
        segs = fq.split('.')
        if 'client' in segs or fq.endswith('ClientProxy'): continue
        if re.search(r'^import\s+net\.minecraft\.client\.|Minecraft\.getMinecraft\(\)', r, re.M):
            leak += 1
            if '@SideOnly' not in s: leak_nosideonly += 1
    R['common_files_touching_client'] = leak
    R['common_files_touching_client_without_SideOnly'] = leak_nosideonly
    R['sideonly'] = count(r'@SideOnly')

    # --- config fan-in: classes using the class that builds the Configuration
    cfg = [fq for fq, (r, s) in classes.items() if re.search(r'new\s+Configuration\s*\(', s)]
    names = [c.rsplit('.', 1)[1] for c in cfg]
    R['config_classes'] = names
    users = 0
    for fq, (r, s) in classes.items():
        if fq in cfg: continue
        if any(re.search(r'\b' + n + r'\.\w', s) for n in names): users += 1
    R['config_fanin_classes'] = users
    R['config_fanin_share'] = round(users / len(classes), 2)

    # --- api package
    api = [c for c in classes if '.api.' in c + '.']
    R['api_types'] = len(api)
    R['api_to_internal_refs'] = sum(1 for c in api for d in refs[c] if '.api.' not in d + '.')

    # --- fan-in top
    fanin = collections.Counter()
    for a, bs in refs.items():
        for b in bs: fanin[b] += 1
    R['top_fanin'] = [(n, c.replace(prefix + '.', '')) for c, n in fanin.most_common(6)]
    R['top_fanout'] = sorted(((len(refs[c]), c.replace(prefix + '.', '')) for c in classes), reverse=True)[:6]
    return R

def main():
    out = []
    bases = [a for a in sys.argv[1:] if not a.startswith('--')] or DEFAULT_BASES
    for arg in bases:
        label, rest = arg.split('=', 1)
        root, prefix = rest.rsplit(':', 1)
        if not os.path.isdir(os.path.join(root, *prefix.split('.'))):
            print('skipped %s: no %s under %s' % (label, prefix, root), file=sys.stderr)
            continue
        out.append(analyze(label, root, prefix))
    if not out: sys.exit('nothing to compare')
    keys = [k for k in out[0] if not isinstance(out[0][k], list) and k != 'label']
    w = max(len(k) for k in keys)
    print(('%-' + str(w) + 's') % 'metric' + ''.join('%16s' % r['label'] for r in out))
    for k in keys:
        print(('%-' + str(w) + 's') % k + ''.join('%16s' % (r[k],) for r in out))
    for r in out:
        print('\n==', r['label'])
        for k, v in r.items():
            if isinstance(v, list): print('  %s: %s' % (k, v))
    if '--json' in sys.argv:
        print(json.dumps(out, ensure_ascii=False))

if __name__ == '__main__':
    main()
