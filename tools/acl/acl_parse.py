"""Parse ACL 2024 long papers from the Anthology XML into a JSON list (data only, no execution of input)."""
import json
import re
import sys
import xml.etree.ElementTree as ET

src, out = sys.argv[1], sys.argv[2]
root = ET.parse(src).getroot()


def text(node):
    """Flatten inline markup such as <fixed-case> and <tex-math>, then normalise spaces."""
    if node is None:
        return ""
    return re.sub(r"\s+", " ", "".join(node.itertext())).strip()


papers = []
for volume in root.findall("volume"):
    if volume.get("id") != "long":
        continue
    for paper in volume.findall("paper"):
        authors = []
        affiliations = []
        for a in paper.findall("author"):
            first, last = text(a.find("first")), text(a.find("last"))
            authors.append((first + " " + last).strip())
            aff = text(a.find("affiliation"))
            if aff:
                affiliations.append(aff)
        papers.append({
            "id": "2024.acl-long." + paper.get("id"),
            "title": text(paper.find("title")),
            "authors": authors,
            "affiliations": affiliations,
            "abstract": text(paper.find("abstract")),
        })
json.dump(papers, open(out, "w", encoding="utf-8"), ensure_ascii=False)
with_aff = sum(1 for p in papers if p["affiliations"])
with_abs = sum(1 for p in papers if p["abstract"])
print(len(papers), "long papers;", with_aff, "with affiliations;", with_abs, "with abstracts")
print(papers[0]["id"], "|", papers[0]["title"], "|", papers[0]["authors"][:3], "|", papers[0]["affiliations"][:2])
