#!/usr/bin/env python3
"""Переписывает исходники из intermediary-имён (class_310, method_1551...) в yarn-имена.
Строки и комментарии не трогает (строки в миксинах должны остаться intermediary).
Использование: python3 remap.py yarn.tiny src/main/java"""
import re, sys, pathlib

tiny, root = sys.argv[1], pathlib.Path(sys.argv[2])

cls_full = {}      # class_NNN -> полное yarn-имя через точки
cls_inner = {}     # class_NNN (вложенный) -> короткое yarn-имя
members = {}       # method_/field_/comp_ NNN -> yarn-имя

with open(tiny, encoding="utf-8") as f:
    next(f)  # заголовок
    for line in f:
        line = line.rstrip("\n")
        if line.startswith("c\t"):
            parts = line.split("\t")
            a, b = parts[1], parts[2]
            token = a.split("/")[-1].split("$")[-1]
            cls_full[token] = b.replace("/", ".").replace("$", ".")
            if "$" in a:
                cls_inner[token] = b.split("$")[-1]
        elif line.startswith("\t") and not line.startswith("\t\t"):
            parts = line[1:].split("\t")
            if parts[0] in ("m", "f") and len(parts) >= 4:
                a, b = parts[2], parts[3]
                if re.match(r"(method|field|comp)_\d+$", a) and b and b != a:
                    members[a] = b

print(f"mappings: {len(cls_full)} classes, {len(members)} members")

SKIP = re.compile(r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*.*?\*/', re.S)
CHAIN = re.compile(r"net\.minecraft\.class_\d+(?:\.class_\d+)*")
CLS = re.compile(r"\bclass_\d+\b")
MEM = re.compile(r"\b(?:method|field|comp)_\d+\b")
missing = set()


def fix_code(code: str) -> str:
    def chain(m):
        last = m.group(0).split(".")[-1]
        if last in cls_full:
            return cls_full[last]
        missing.add(last)
        return m.group(0)
    code = CHAIN.sub(chain, code)

    def one(m):
        t = m.group(0)
        if t not in cls_full:
            missing.add(t)
            return t
        prev = code[m.start() - 1] if m.start() > 0 else ""
        if prev == "." and t in cls_inner:
            return cls_inner[t]
        return cls_full[t]
    code = CLS.sub(one, code)

    def mem(m):
        t = m.group(0)
        if t in members:
            return members[t]
        missing.add(t)
        return t
    return MEM.sub(mem, code)


def fix_file(text: str) -> str:
    out, pos = [], 0
    for m in SKIP.finditer(text):
        out.append(fix_code(text[pos:m.start()]))
        out.append(m.group(0))
        pos = m.end()
    out.append(fix_code(text[pos:]))
    return "".join(out)


for p in root.rglob("*.java"):
    src = p.read_text(encoding="utf-8")
    new = fix_file(src)
    if new != src:
        p.write_text(new, encoding="utf-8")

if missing:
    print("НЕ НАЙДЕНЫ в маппингах:", ", ".join(sorted(missing)))
print("готово")
