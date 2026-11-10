import csv
from pathlib import Path
import xml.etree.ElementTree as ET

POLE = [
    'id', 'nazev', 'kategorie', 'vyrobce', 'cena',
    'mena', 'sklad_ks', 'hodnoceni', 'zaruka_mesicu', 'popis'
]

with Path('katalog_100.csv').open(encoding='utf-8-sig', newline='') as soubor:
    ctecka = csv.DictReader(soubor, delimiter=';')
    if ctecka.fieldnames != POLE:
        raise ValueError('Nesouhlasí názvy nebo pořadí sloupců.')
    zaznamy = list(ctecka)

if len(zaznamy) != 100:
    raise ValueError('Katalog musí obsahovat 100 výrobků.')
if len({r['id'] for r in zaznamy}) != len(zaznamy):
    raise ValueError('Identifikátory nejsou jedinečné.')

koren = ET.Element('katalog')
for radek in zaznamy:
    if set(radek) != set(POLE) or any(v is None for v in radek.values()):
        raise ValueError('Některý řádek nemá přesně deset polí.')
    produkt = ET.SubElement(koren, 'produkt', id=radek['id'])
    for nazev in POLE[1:]:
        ET.SubElement(produkt, nazev).text = radek[nazev]

ET.indent(koren, space='  ')
cesta = Path('katalog.xml')
ET.ElementTree(koren).write(cesta, encoding='utf-8', xml_declaration=True)

zpet = ET.parse(cesta).getroot().findall('produkt')
obnovene = [
    {'id': p.attrib['id'], **{k: p.findtext(k) for k in POLE[1:]}}
    for p in zpet
]
if obnovene != zaznamy:
    raise ValueError('Při převodu se změnila data.')

print(f'OK: {len(zpet)} výrobků, všech 10 polí zachováno.')
