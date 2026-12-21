"""Thaumcraft aspect table of the add-on from the aspect sheet.

The sheet (one row per DivineRPG or add-on item, block and mob) is where the numbers are balanced; this script turns its CSV export
into the resource that compat/AspectTable reads at startup and AspectTableTest checks.
Run: python3 tools/thaum_aspects.py <sheet.csv> [out]
  sheet.csv - the aspect tab downloaded as CSV (columns are found by their headers: kind, Aspect 1-4, Amount 1-4, ID, Meta)
  out       - default src/main/resources/assets/divinerpgextended/thaumcraft/aspects.txt
Lines are sorted (items by ID and metadata, then mobs), so a resorted sheet gives the same file.
"""
import csv
import os
import re
import sys

KIND = 'Вид'
ITEM, MOB = 'Предмет', 'Моб'
ASPECT, AMOUNT = 'Аспект {}', 'Кол-во {}'
ID, META = 'ID', 'Мета'
MAX_AMOUNT = 64  # Thaumcraft keeps at most this much of one aspect on an object

HEADER = """# DivineRPG Extended: Thaumcraft aspects of DivineRPG and add-on items, blocks and mobs.
# Made by tools/thaum_aspects.py from the aspect sheet: change the sheet, not this file.
# item <registry name> <metadata> <aspect>=<amount>...
# mob <entity name> <aspect>=<amount>...
"""


def fail(row, why):
    sys.exit('sheet row {}: {}'.format(row, why))


def main():
    src = sys.argv[1]
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    out = sys.argv[2] if len(sys.argv) > 2 else os.path.join(
        root, 'src/main/resources/assets/divinerpgextended/thaumcraft/aspects.txt')
    with open(src, encoding='utf-8') as f:
        rows = list(csv.reader(f))
    head = rows[0]
    col = {name: head.index(name) for name in [KIND, ID, META] + [ASPECT.format(i) for i in range(1, 5)]
           + [AMOUNT.format(i) for i in range(1, 5)]}
    items, mobs, seen = [], [], set()
    for n, r in enumerate(rows[1:], start=2):
        kind, oid = r[col[KIND]].strip(), r[col[ID]].strip()
        if not kind and not oid:
            continue
        if kind not in (ITEM, MOB):
            fail(n, 'unknown kind ' + repr(kind))
        if not oid or re.search(r'\s', oid):
            fail(n, 'bad ID ' + repr(oid))
        aspects = []
        for i in range(1, 5):
            name, amount = r[col[ASPECT.format(i)]].strip(), r[col[AMOUNT.format(i)]].strip()
            if not name:
                continue
            if not re.fullmatch(r'[a-z]+', name):
                fail(n, 'bad aspect ' + repr(name))
            if not re.fullmatch(r'\d+', amount) or not 1 <= int(amount) <= MAX_AMOUNT:
                fail(n, 'bad amount {!r} of {}'.format(amount, name))
            if name in (a for a, _ in aspects):
                fail(n, 'aspect {} twice'.format(name))
            aspects.append((name, int(amount)))
        if not aspects:
            continue
        tail = ' '.join('{}={}'.format(a, k) for a, k in aspects)
        if kind == ITEM:
            meta = r[col[META]].strip() or '0'
            if ':' not in oid or not re.fullmatch(r'\d+', meta):
                fail(n, 'bad item {} meta {!r}'.format(oid, meta))
            key = (oid, int(meta))
            items.append((key, 'item {} {} {}'.format(oid, meta, tail)))
        else:
            key = (oid, -1)
            mobs.append((key, 'mob {} {}'.format(oid, tail)))
        if key in seen:
            fail(n, 'duplicate {}'.format(key))
        seen.add(key)
    lines = [line for _, line in sorted(items)] + [line for _, line in sorted(mobs)]
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, 'w', encoding='utf-8', newline='\n') as f:
        f.write(HEADER)
        f.write('\n'.join(lines) + '\n')
    print('{}: {} items and blocks, {} mobs'.format(out, len(items), len(mobs)))


main()
