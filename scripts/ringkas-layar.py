"""Mencetak teks dan posisi pada setiap layar, supaya tata letak bisa diperiksa dari log CI."""
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

for file in sorted(pathlib.Path(sys.argv[1]).glob("*.xml")):
    print(f"--- {file.stem}")
    for node in ET.parse(file).iter("node"):
        label = node.get("text") or node.get("content-desc")
        tag = node.get("resource-id", "")
        if not label and (not tag or tag.startswith("android:")):
            continue
        box = ",".join(re.findall(r"-?\d+", node.get("bounds", "")))
        focus = " FOKUS" if node.get("focused") == "true" else ""
        print(f"[{box}] {tag} {label or ''}{focus}".rstrip())
