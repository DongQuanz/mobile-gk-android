"""Pick 164 ACL 2024 long papers into four poster zones and emit AclPapers.java (CC BY 4.0 metadata)."""
import json
import re
import sys

papers = json.load(open(sys.argv[1], encoding="utf-8"))
out = sys.argv[2]

# Zone order matches the map: A, B, C, D. Counts follow the boards that host a poster.
tracks = [
    ("A", r"question answer|retriev|\bRAG\b|knowledge graph|knowledge base", 42),
    ("B", r"translat|multilingual|cross-lingual|low-resource", 42),
    ("C", r"hallucinat|safety|jailbreak|\bbias|factual|toxic", 42),
    ("D", r"multimodal|vision|image|video|speech|dialog", 38),
]
FEATURED = "2024.acl-long.174"  # UniBridge, Ho Chi Minh City University of Technology -> board B-17
used = set()
chosen = {}
usable = [p for p in papers if p["abstract"] and p["affiliations"] and len(p["title"]) <= 120]
for zone, pattern, count in tracks:
    picks = []
    for p in usable:
        if p["id"] in used or p["id"] == FEATURED:
            continue
        if re.search(pattern, p["title"], re.I):
            picks.append(p)
            used.add(p["id"])
        if len(picks) == count - (1 if zone == "B" else 0):
            break
    if zone == "B":
        featured = next(p for p in papers if p["id"] == FEATURED)
        picks.insert(16, featured)
        used.add(FEATURED)
    assert len(picks) == count, (zone, len(picks))
    chosen[zone] = picks


def java(s):
    s = re.sub(r"[\x00-\x1f]", " ", s)
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'


def authors(names):
    return ", ".join(names[:5]) + (" et al." if len(names) > 5 else "")


def affiliations(values):
    seen = []
    for v in values:
        if v not in seen:
            seen.append(v)
    return "; ".join(seen[:2]) + ("; …" if len(seen) > 2 else "")


lines = [
    "package vn.edu.mobile.spatialmap.model;",
    "",
    "/**",
    " * 164 papers from the ACL 2024 main conference (Volume 1: Long Papers), taken from the",
    " * ACL Anthology metadata (https://github.com/acl-org/acl-anthology, data/xml/2024.acl.xml).",
    " * Licensed CC BY 4.0 (https://aclanthology.org/faq/copyright). Changes: author lists cut to",
    " * five names, at most two affiliations, whitespace normalised. Schedule, rooms, boards and",
    " * capacities in this app are simulated and were not part of ACL 2024.",
    " * Generated file: do not edit by hand.",
    " */",
    "final class AclPapers {",
    "    private AclPapers() { }",
    "",
    "    /** Per zone A-D, in board order: {anthologyId, title, authors, affiliations, abstract}. */",
    "    static final String[][][] ZONES = {",
]
for zone, _, _ in tracks:
    lines.append("        { // Zone " + zone)
    for p in chosen[zone]:
        fields = [p["id"], p["title"], authors(p["authors"]), affiliations(p["affiliations"]), p["abstract"]]
        lines.append("            {" + ", ".join(java(f) for f in fields) + "},")
    lines.append("        },")
lines += ["    };", "}", ""]
open(out, "w", encoding="utf-8", newline="\n").write("\n".join(lines))
for zone, _, _ in tracks:
    print(zone, len(chosen[zone]), "|", chosen[zone][0]["title"][:70])
print("B-17:", chosen["B"][16]["id"], chosen["B"][16]["title"])
