# Sloučení produktového katalogu (`product-merge`)

Webová aplikace v **Spring Boot 3** (Java 17, Maven, Thymeleaf, Jackson), která slučuje produktová data ze dvou heterogenních JSON zdrojů (**SKLAD** a **VÝDEJNA**) do jednoho kanonického katalogu, umožňuje obsluze řešit konflikty a chyby přes webové rozhraní a exportuje validovaný JSON soubor `data/output/export.json`.

---

## Mapovací tabulka polí

| Pole SKLAD | Pole VÝDEJNA | Cílové JSON pole | Datový typ | Pravidlo zpracování / chyby |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `kod` | `id` | `string` | Normalizace `trim()` + `UPPERCASE` (`p001` = `P001`). Duplicita v rámci jednoho zdroje blokuje export daného záznamu do rozhodnutí obsluhy. |
| `nazev` | `nazev` | `nazev` | `string` | Při shodě se převezme. Při rozdílu vyhrává SKLAD, název z VÝDEJNY se zapíše do `konflikty`. |
| `cena.castka` | `cena_czk` | `cenaCzk` | `number` | Pokud má cenu jen jeden zdroj, použije se. Pokud se ceny liší, zaznamená se konflikt obou hodnot, předvybere se SKLAD a záznam je vyloučen z exportu, dokud cenu nepotvrdí/neupraví obsluha. Chybějící nebo záporná cena blokuje export. |
| `cena.mena` | *(vždy `"CZK"`)* | `mena` | `string` | Vždy `"CZK"` (výdejna používá výhradně CZK, sklad dodává měnu ve struktuře `cena`). |
| `sklad_ks` | — | `zasobaSklad` | `int \| null` | Chybějící hodnota nebo absence produktu ve skladu = `null` (nikdy se nedoplňuje `0`). Záporná hodnota (`< 0`) = chyba blokující export do opravy obsluhou. |
| — | `ks` | `zasobaVydejna` | `int \| null` | Chybějící hodnota nebo absence produktu ve výdejně = `null` (nikdy se nedoplňuje `0`). Záporná hodnota (`< 0`) = chyba blokující export do opravy obsluhou. |
| *(vypočteno)* | *(vypočteno)* | `celkovaZasoba` | `int \| null` | Počítá se **pouze tehdy**, jsou-li obě zásoby (`zasobaSklad` i `zasobaVydejna`) známé (`!= null`) a nezáporné (`>= 0`); jinak `null`. |
| `aktivni` | — | `aktivni` | `boolean \| null` | Přebírá se ze skladu; u produktu pouze z výdejny je `null`. |
| `kanaly` | — | `kanaly` | `array<string>` | Přebírá se ze skladu; u produktu pouze z výdejny prázdné pole `[]`. |
| `poznamka` | — | `poznamka` | `string \| null` | Přebírá se ze skladu; jinak `null`. |
| *(odvozeno)* | *(odvozeno)* | `puvodCeny` | `string` | `"SKLAD"`, `"VYDEJNA"`, nebo `"OPRAVA_OBSLUHY"` (po zásahu obsluhy v opravném formuláři). |
| *(odvozeno)* | *(odvozeno)* | `puvodZasoba` | `string` | `"SKLAD"`, `"VYDEJNA"`, nebo `"OPRAVA_OBSLUHY"` (po úpravě zásob nebo vyřešení duplicity obsluhou). |
| *(odvozeno)* | *(odvozeno)* | `konflikty` | `array<string>` | Seznam zjištěných konfliktů (cenové, názvové, duplicity, záporné zásoby) a záznamů o jejich vyřešení. |

---

## Rozhodnutí při konfliktech a jejich zdůvodnění

### 1. Cenový konflikt
- **Pravidlo:** Pokud oba zdroje obsahují cenu a hodnoty se liší, zaznamenají se do pole `konflikty` **obě hodnoty** (SKLAD i VÝDEJNA), v opravném formuláři je předvybrána cena ze zdroje **SKLAD**, ale záznam zůstává **vyloučen z exportu**, dokud obsluha cenu explicitně nepotvrdí, nepřepíše cenou z výdejny nebo nezadá vlastní hodnotu. Po uložení se nastaví `puvodCeny = "OPRAVA_OBSLUHY"`.
- **Zdůvodnění:** SKLAD slouží jako primární katalog (master data) s plnou cenovou strukturou (`cena.castka` + `cena.mena`), proto je nejbezpečnější výchozí volbou. Zároveň však rozdílná cena na výdejně může znamenat chybu ceníku nebo nepropsanou změnu, a proto nesmí být tiše vyexportována bez potvrzení obsluhy.

### 2. Konflikt názvů
- **Pravidlo:** Pokud se `nazev` ve skladu a ve výdejně liší, automaticky vítězí název ze zdroje **SKLAD** a alternativní název ze zdroje **VÝDEJNA** je zaznamenán v poli `konflikty`. Konflikt názvu sám o sobě neblokuje export (obsluha jej ale může kdykoliv upravit ve formuláři).
- **Zdůvodnění:** SKLAD spravuje kanonická kmenová data produktu pro e-shop i prodejnu, zatímco výdejna mívá zkrácené nebo pracovní popisky. Zachování názvu z výdejny v `konflikty` zajišťuje dohledatelnost bez zbytečného blokování exportu.

### 3. Zpracování duplicit v rámci jednoho zdroje
- **Pravidlo:** Pokud se stejné normalizované ID (`trim` + `UPPERCASE`) objeví dvakrát či vícekrát v rámci **jednoho** zdroje (např. `p002` a `P002` ve složce `data/input/vydejna/`), produkt je označen jako **duplicitní** a jeho export je blokován.
- **Řešení:** Obsluha v opravném formuláři vidí všechny kandidátní soubory (včetně názvu souboru, původního kódu, ceny a počtu kusů) a vybere, který záznam se má zachovat (případně doplní ruční opravu počtu kusů). Po uložení se přepočítá celková zásoba a nastaví se `puvodZasoba = "OPRAVA_OBSLUHY"`.

### 4. Pravidlo pro výpočet celkové zásoby (`celkovaZasoba`)
- Chybějící údaj nebo absence produktu v jednom ze zdrojů je vždy reprezentována jako `null` — aplikace **nikdy nepředpokládá hodnotu `0`**, protože neznámá zásoba není totéž co ověřený nulový stav.
- `celkovaZasoba` se počítá **pouze tehdy**, když jsou známy obě hodnoty (`zasobaSklad != null` i `zasobaVydejna != null`) a obě jsou nezáporné (`>= 0`). V opačném případě je `celkovaZasoba = null`.
- Záporný počet kusů (např. `sklad_ks: -4`) je považován za datovou chybu a blokuje export produktu až do opravy obsluhou.

### 5. Politika exportu (vyloučení chybných záznamů namísto blokace celého exportu)
- **Pravidlo:** Při spuštění `POST /export` aplikace vyexportuje všechny platné a vyřešené záznamy do `data/output/export.json`. Produkty s nevyřešenou chybou (nevyřešená duplicita, neopravená záporná zásoba, nevyřešený cenový konflikt nebo chybějící cena) jsou **vyloučeny** a přesné důvody vyloučení se vypíší na stránce výsledku exportu i na stránce `/report`.
- **Zdůvodnění:** V reálném provozu jedna chyba inventury (např. záporný stav u jednoho kusu zboží) nesmí zastavit aktualizaci celého katalogu ostatních bezchybných produktů. Zároveň nesmí nekonzistentní záznam uniknout do cílového systému — proto je selektivně vyřazen s jasným auditem důvodů.
- **Zpětná validace:** Po zapsání `data/output/export.json` aplikace soubor ihned znovu načte pomocí Jacksonu a ověří, že jde o validní JSON pole a že každé `id` je unikátní a vyskytuje se nejvýše jednou.

---

## Formáty vstupních souborů a příklady

### Zdroj SKLAD (`data/input/sklad/*.json`)
```json
{
  "id": "P001",
  "nazev": "Myš Basic",
  "cena": {
    "castka": 199,
    "mena": "CZK"
  },
  "sklad_ks": 12,
  "aktivni": true,
  "kanaly": ["eshop", "prodejna"],
  "poznamka": null
}
```

### Zdroj VÝDEJNA (`data/input/vydejna/*.json`)
```json
{
  "kod": "p001",
  "nazev": "Myš Basic",
  "cena_czk": 219,
  "ks": 3
}
```

### Ukázka cílového kanonického exportu (`data/output/export.json`)
```json
[
  {
    "id": "P005",
    "nazev": "Myš Compact",
    "cenaCzk": 399,
    "mena": "CZK",
    "zasobaSklad": 0,
    "zasobaVydejna": 5,
    "celkovaZasoba": 5,
    "aktivni": false,
    "kanaly": ["eshop"],
    "poznamka": "Čeká na dodání",
    "puvodCeny": "SKLAD",
    "puvodZasoba": "SKLAD",
    "konflikty": [
      "Konflikt názvu: SKLAD = 'Myš Compact', VÝDEJNA = 'Myš compact bezdrátová' (použit název ze skladu)"
    ]
  }
]
```

### Připravené ukázkové scénáře v `data/input/`
- **P001**: Cenový konflikt (SKLAD `199 CZK` vs. VÝDEJNA `219 CZK`) → vyloučen z exportu do potvrzení/výběru ceny.
- **P002**: Duplicita ve výdejně (`p002` s `7 ks` a `P002` s `11 ks`) → vyloučen z exportu do výběru záznamu obsluhou.
- **P003**: Pouze ve výdejně (`ks: 4`) → `zasobaSklad = null`, `celkovaZasoba = null` → připraven k exportu.
- **P005**: Konflikt názvu (`"Myš Compact"` vs. `"Myš compact bezdrátová"`), stejná cena `399 CZK`, `0 + 5 = 5 ks` → SKLAD název předvybrán, připraven k exportu.
- **P006**: Pouze ve skladu (`sklad_ks: 8`) → `zasobaVydejna = null`, `celkovaZasoba = null` → připraven k exportu.
- **P007**: Záporná zásoba ve skladu (`sklad_ks: -4`) → vyloučen z exportu do opravy obsluhou.

---

## Jak aplikaci sestavit a spustit

Požadavky: **Java 17+** a **Maven 3.9+**.

```bash
cd product-merge

# Sestavení a spuštění všech unit + end-to-end testů
mvn -q package

# Spuštění webové aplikace (výchozí port 8080)
mvn spring-boot:run
```

Po spuštění otevřete v prohlížeči:
- `http://localhost:8080/` — seznam sloučených produktů se zásobami, konflikty a odkazy na opravu
- `http://localhost:8080/products/{id}/correct` — opravný formulář pro konkrétní produkt
- `http://localhost:8080/report` — report duplicit, konfliktů, vyloučených záznamů a souhrn původu dat
- `POST /export` — vygeneruje a zvaliduje `data/output/export.json`
- `POST /reload` — znovu načte soubory z `data/input/sklad/` a `data/input/vydejna/`
