# SZZ – Teoretické základy informatiky (Aplikovaná informatika)

**Pokryté otázky:** 10–19 (k těm existují studijní materiály – přednášky *Výpočetní inteligence* + notebooky k neuronovým sítím).

**Nepokryté (data nebyla poslána):** 1–9 (algoritmy, datové struktury, stromy, grafy, text, hašování) a 20–25 (automaty, regulární jazyky, bezkontextové gramatiky, Turingův stroj, řešitelnost). K těm si najdi jiný zdroj.

**Jak to číst:** Každá odpověď je stavěná na 5–10 minut ústního zkoušení. Nejdřív je vždy „jádro odpovědi" (co říct komisi), pak detailní vysvětlení s příklady. Neurony beru opravdu od základů.

---

## Otázka 10: Neuronové sítě, základní pojmy – neuron, synapse, axon, dendrit, váha, práh, aktivační funkce

### Jádro odpovědi
Neuronová síť je zjednodušený matematický model toho, jak funguje mozek. Základem je **biologický neuron**: tělo buňky (soma), vstupní výběžky (**dendrity**), výstupní vlákno (**axon**) a spoje mezi neurony (**synapse**). Mozek má ~86 miliard neuronů, každý má až desetitisíce synapsí. Umělý neuron to kopíruje: má vstupy, každý vstup má **váhu**, vstupy se váženě sečtou, přičte se **bias** (posun/práh) a výsledek projde **aktivační funkcí**, která rozhodne, jak silný bude výstup.

### Biologie (pro pochopení)
- **Dendrity** – výběžky na těle buňky, přijímají signály z jiných neuronů.
- **Soma** (tělo buňky) – zpracovává příchozí signály. Uvnitř buňky je elektrický potenciál; když excitace překročí **práh**, neuron „vystřelí" – vznikne **akční potenciál**, který se po axonu šíří k dalším neuronům.
- **Axon** – výstupní vlákno; některé jsou obalené **myelinovou pochvou**, což urychluje vedení signálu.
- **Synapse** – spoj mezi axonálním zakončením jednoho neuronu a dendritem druhého. Při „výstřelu" se uvolňují **neurotransmitery**, které buď zvyšují (excitační synapse), nebo snižují (inhibiční synapse) potenciál cílového neuronu.
- **Práh** – potenciál, který musí být překročen, aby neuron vystřelil (klidový potenciál cca −70 mV, špička akčního potenciálu cca +40 mV). Po výstřelu následuje **refrakterní doba**, kdy neuron nereaguje.
- **Plasticita synapse** – vlastnosti synapse se v čase mění; síla spojení se posiluje nebo zeslabuje. **To je biologický základ učení** – a umělé váhy neuronové sítě to napodobují.

> Příklad z reálného světa: Když se učíš jezdit na kole, opakovaným tréninkem se posilují synaptické spoje mezi neurony zodpovědnými za rovnováhu. „Buňky, které spolu vystřelují, se spojují" (Hebbovo pravidlo). Umělá síť se učí úplně stejně – mění sílu (váhu) svých spojů.

### Umělý neuron (matematický model)
Vstupy x₁…xₙ se vynásobí váhami w₁…wₙ, sečtou se a přičte bias b. Výsledek je **vnitřní potenciál** φ:

```
φ = Σ wᵢ·xᵢ + b        y = f(φ)
```

- **Váha (w)** – síla spojení. Kladná váha = excitační synapse, záporná = inhibiční. Učení = hledání správných vah.
- **Bias (b)** – posun, ekvivalent biologického prahu; určuje, jak „lehce" neuron „vystřelí".
- **Aktivační funkce (f)** – nelineární funkce, která z vnitřního potenciálu udělá výstup. Bez ní by i mnohavrstvá síť byla jen lineární kombinace (= jedna přímka) a nešlo by řešit složité úlohy.

### Aktivační funkce (detailněji viz otázka 11)
- **Sigmoida** S(φ) = 1/(1+e^(−γφ)) – výstup v (0,1), hladká, historicky nejčastější. Parametr γ určuje strmost.
- **ReLU** y = max(x, 0) – dnes standard ve skrytých vrstvách; jednoduchá na výpočet, řeší problém mizejícího gradientu.
- **Tanh** – výstup v (−1,1).
- **Softmax** – používá se ve výstupní vrstvě klasifikátoru; převede vnitřní potenciály všech neuronů vrstvy na pravděpodobnosti (součet výstupů = 1).
- **Skoková (threshold)** – výstup 0 nebo 1; nejstarší model (původní perceptron).

> Příklad z reálného světa: rozpoznávání ručně psaných číslic (třídění obálek na poště). Obrázek 32×32 pixelů = 1024 vstupů neuronové sítě. Každý pixel má váhu – pixely ve tvaru „smyčky" mají u neuronu pro číslici 0 velkou kladnou váhu, u neuronu pro číslici 1 malou. Síť se pak „dívá" na obrazek jako mozek.

### Co říct na závěr
Neuronová síť tedy není nic magického – je to velké množství jednoduchých výpočtů „vážený součet + nelinearita", propojených jako mozkové neurony. Inteligence vzniká z počtu, propojení a nastavených vah.

---

## Otázka 11: Základní modely neuronových sítí – Perceptron a RBF, aktivační funkce, topologie

### Jádro odpovědi
Existují dva základní typy umělých neuronů:
1. **Perceptron** (Frank Rosenblatt, 50. léta) – vnitřní potenciál je **skalární součin** vstupů a vah; výstupní funkcí je typicky sigmoida (nebo skoková). Perceptrony v síti **oddělují množiny dat** – každý přidá „zeď" (nadrovina) do prostoru dat.
2. **RBF neuron** (radial basis function) – vnitřní potenciál je **Eukleidovská vzdálenost** vstupu od středového vektoru **c**; výstupní funkcí je Gaussova křivka. RBF neurony **reprezentují shluky (centra) dat** – reagují, když je vstup „blízko" jejich středu.

### Perceptron (detail)
```
y = S( Σ wᵢ·xᵢ + b )          skalární součin
```
Sigmoida: S(φ) = 1/(1+e^(−γφ)); γ = strmost křivky.

**Výpočetní příklad ze slidů:** vstupy x₁=0,5; x₂=0,8; x₃=1; váhy w₁=1,7; w₂=3,2; w₃=−2,5; bias b=1,3; γ=1,5.

```
φ = 0,5·1,7 + 0,8·3,2 + 1·(−2,5) + 1,3 = 0,85 + 2,56 − 2,5 + 1,3 = 2,21
y = S(1,5 · 2,21) = 1 / (1 + e^(−3,315)) ≈ 0,965
```
Neuron tedy „spíná" skoro naplno.

> Příklad z reálného světa: rozhodování „dám si kávu, nebo čaj?". Vstupy: hladina únavy (0–1), venkovní teplota (0–1), jestli je večer (0/1). Vysoká váha u únavy → káva. Perceptron je jako prosté hlasování, kde každý faktor má svůj „hlas" (váhu).

### RBF neuron (detail)
```
φ = Σ (xᵢ − cᵢ)²          y = G(φ) = e^(−φ / 2σ²)     Eukleidovská vzdálenost, Gaussova křivka
```
- **c** = středový (centrový) vektor – poloha neuronu v prostoru dat.
- **σ** = šířka (rozptyl) – jak daleko „sahá" vliv neuronu; určuje strmost Gaussovy křivky.

Rozdíl v intuici: perceptron odpovídá na otázku „na které straně přímky/roviny vstup leží?", RBF neuron na otázku „jak daleko je vstup od mého středu?". Proto jsou RBF sítě dobře interpretovatelné – každý neuron „hlídá" jeden shluk dat.

**RBF síť** typicky: skrytá vrstva RBF neuronů (středy se určí K-means algoritmem, σ² je rozptyl shluku) + výstupní vrstva s lineární aktivační funkcí (vahy se spočtou metodou nejmenších čtverců nebo gradientně).

### Perceptron a lineární separabilita
Jeden perceptron umí oddělit pouze **lineárně separabilní** problémy – data, která jdou oddělit přímkou (rovinou). Klasický XOR problém je lineárně neseparabilní → jeden perceptron ho nikdy nenaučí; potřebuje alespoň skrytou vrstvu (4 perceptrony). Klasifikace „muž vs. žena podle výšky" je nelineárně separabilní (data se promíchávají); teprve více příznaků (šířka očí, vzdálenost očí od nosu…) dá smysluplně oddělitelný problém.

### Aktivační funkce – přehled
| Funkce | Vzorec | Výstup | Použití |
|---|---|---|---|
| Sigmoida | 1/(1+e^(−γφ)) | (0,1) | historicky skryté vrstvy, výstup pravděpodobnosti |
| Tanh | tanh(φ) | (−1,1) | skryté vrstvy, centrovaná kolem 0 |
| **ReLU** | max(x,0) | ⟨0,∞) | dnes standard ve skrytých vrstvách hlubokých sítí |
| Softplus | log(1+e^x) | (0,∞) | hladká aproximace ReLU |
| Softmax | e^(−φᵢ)/Σe^(−φⱼ) | (0,1), Σ=1 | výstupní vrstva klasifikátoru – výstupy = pravděpodobnosti tříd |
| Skoková | 0/1 | {0,1} | původní perceptron |

> Příklad Softmax: síť klasifikuje obrázek do 10 tříd (číslice 0–9). Vnitřní potenciály výstupní vrstvy jsou např. [2,1; 0,3; 5,7; …]. Softmax převede na pravděpodobnosti [0,03; 0,01; 0,84; …] → síť říká „84 % je to číslice 2".

### Topologie neuronových sítí (způsob propojení)
- **S dopředným šířením (feedforward)** – signál teče jen vstup → výstup. Žádné cykly. Každý neuron se vypočte jednou. Realizuje mapování y = f(x), nezávislé na pořadí vstupů. Dnes naprostý standard (MLP, CNN).
- **Rekurentní (RNN)** – obsahují zpětné vazby; síť má vnitřní stav. Výpočet je iterativní. Vhodné pro časové řady, sekvence (podrobně otázka 15).

Schopnosti sítě určuje: typ (dopředná/rekurentní), hustota propojení (úplná/částečná), počet vrstev a neuronů, typ aktivační funkce.

> Realistická poznámka pro komisi: třívrstvá síť (vstupní–skrytá–výstupní) teoreticky umí aproximovat libovolnou funkci – proto jsou neuronové sítě univerzální aproximátory.

---

## Otázka 12: Učení neuronové sítě – cíl, zevšeobecnění, přeučení, lokální minimum, trénovací/testovací/validační množina

### Jádro odpovědi
**Cíl učení:** najít takovou konfiguraci vah, aby průměrná chyba sítě přes celou trénovací množinu byla menší než požadované kritérum. Učení je **optimalizační úloha** – buď gradientními metodami (backpropagation), nebo přírodou inspirovanými algoritmy (genetický algoritmus).

Chyba sítě (energie):

```
E = ½ · Σⱼ Σᵢ ( yᵢ⁽ʲ⁾ − dᵢ⁽ʲ⁾ )²
```
(součet přes všechny vzory j a výstupy i; d = požadovaný výstup, y = skutečný výstup). Pro hodnocení se často používá RMS = √(2E/M/N) – normalizovaná chyba nezávislá na velikosti sítě a počtu vzorů.

### Klíčové pojmy
- **Zevšeobecnění (generalizace)** – schopnost sítě správně reagovat na **neučená**, ale učeným datům podobná data. Bez generalizace učení ztrácí smysl.
  > Příklad: v autoškole se učíme na kreslených křižovatkách, ale zvládneme i skutečnou křižovatku. Student, který se naučí fakta zpaměti, ale nechápe souvislosti, neumí zevšeobecnit.
- **Přeučení (overfitting)** – nadměrná doba učení; síť se „naučí nazpaměti" trénovací data včetně šumu. Na trénovacích datech malá chyba, na nových datech velká chyba → špatný model.
  > Příklad: student, který se naučil na zpaměti řešení všech příkladů z učebnice, ale u zkoušky dostane jiný příklad – neuspěje.
  > Protipól: **underfitting** – síť je příliš malá / málo trénovaná, chyba je velká i na trénovacích datech (student, který se učil málo, nezvládne ani základní otázky).
- **Lokální minimum** – parazitní minimum chybové (energetické) hyperplochy, jehož hodnota je vyšší než hodnota očekávaného **globálního minima**. Gradientní algoritmus je „slepý" – vidí jen okolí, kde právě je; když se kutálí do údolí, za kopcem lepší minimum neuvidí a skončí v lokálním minimu. (Řešení viz otázka 13 – setrvačnost, náhodné pořadí vzorů.)
- **Trénovací množina** – data, na kterých se síť učí (mění se podle nich váhy).
- **Testovací množina** – **neučená** data, na kterých se hotová síť finálně ohodnotí. Nikdy se na ni neučí – simuluje reálné nasazení.
- **Validační množina** – data používaná **během učení** ke kontrole; podle ní se zastavuje učení (když chyba na validační množině začne růst, zastavíme – jinak by došlo k přeučení).

> Příklad rozdělení: máme 10 000 fotek koček a psů. 70 % (7 000) trénovací, 15 % (1 500) validační, 15 % (1 500) testovací. Trénujeme na trénovací, během tréninku kontrolujeme validační, a když je hotovo, jednou změříme přesnost na testovací. Analogie: trénovací = cvičení ve škole, validační = zkouškové cvičení, testovací = opravdová zkouška.

### Další důležité pojmy učení
- **Vzor** – element dat (typicky pár vstupní vektor + požadovaný výstupní vektor; SOM výstup nepotřebuje).
- **Vybavení** – předložení jednoho vzoru a výpočet výstupu.
- **Iterace** – vybavení + jeden krok učení (úprava vah).
- **Dávka (batch)** – počet iterací, po kterých se provedie aktualizace vah (hyperparametr).
- **Epocha** – jeden průchod všemi vzory trénovací množiny.
- **Hebbovo pravidlo** – „posilují se váhy mezi neurony, které vykazují podobné reakce na stejné podněty" (biologicky inspirované).
- **Delta pravidlo** – pravidlo úpravy vah používané v backpropagation (viz otázka 13).

### Průběh chyby během učení (pověz si o tom obrázek)
- Správný průběh: chyba klesá a ustálí se na nízké hodnotě.
- Uváznutí v lokálním minimu: chyba klesne a „zamrzne" výš, než by mohla.
- Oscilace: chyba kolísá – typicky příliš vysoká rychlost učení (eta); krok je větší než minimum a algoritmus „přeskakuje".

### Příprava trénovací množiny
Data rozdělíme na trénovací a testovací **se stejným procentním zastoupením všech tříd** (např. pokaždé 70/30). Problém nevyvážených tříd řeší selektivní výběr nebo duplikace vzorů. Vstupy se **normalizují** (změna měřítka do rozsahu ⟨0,1⟩ nebo ⟨−1,1⟩; pozor – měřítko musí být stejné pro trénovací i testovací data; lze použít i nelineární transformace jako log(x)).

---

## Otázka 13: Učení s učitelem, zpětné šíření (Backpropagation), parametry, delta pravidlo

### Jádro odpovědi
**Učení s učitelem (supervised learning):** máme trénovací vzory = páry (vstup, požadovaný výstup). Roli učitele hraje **požadovaná odezva** – síť se snaží minimalizovat rozdíl mezi svou odezvou y a požadovanou odezvou d. Postupně upravuje váhy tak, aby chyba klesala.

**Backpropagation (zpětné šíření chyby)** je gradientní algoritmus:
1. Náhodně inicializujeme váhy (např. ±0,5).
2. Vezmeme vzor z trénovací množiny, přiložíme vstup na síť.
3. Spočítáme výstupy (vybavení – signál teče dopředu).
4. Porovnáme výstup s požadovaným výstupem → chyba.
5. **Chybu „rozšíříme" zpět** od výstupní vrstvy směrem ke vstupní a podle ní upravíme váhy o malý krok.
6. Opakujeme pro všechny vzory (epocha); dokud průměrná chyba není pod kritériem, opakujeme další epochy.

Idea: chybová funkce E závisí na všech vahách; **gradient ∇E** udává směr největšího růstu chyby – my se proto pohybujeme **opačným směrem** (metoda největšího spádu):

```
∇E = ( ∂E/∂w₁, …, ∂E/∂wₖ, ∂E/∂b₁, … )        Δw = −η·∇E
```
kde **η (eta) = rychlost učení**.

**Řetízkové pravidlo** – jak spočítat ∂E/∂wᵢⱼ:

```
∂E/∂wᵢⱼ = (∂E/∂yᵢ) · (∂yᵢ/∂φᵢ) · (∂φᵢ/∂wᵢⱼ)
```
Pro výstupní neuron se sigmoidou (γ=1) dostaneme elegantní výsledek:

```
∂E/∂wᵢⱼ = −(dᵢ − yᵢ) · yᵢ(1 − yᵢ) · xⱼ = −δᵢ · xⱼ
```
kde δᵢ je **chyba připadající na i-tý neuron**. (y(1−y) je derivace sigmoidy – proto je výhodné derivaci počítat z výstupu y, ne ze vstupu.)

Pro **skryté vrstvy** se chyba šíří od následujících vrstev zpět:

```
δᵢ = yᵢ(1 − yᵢ) · Σₖ wₖᵢ·δₖ        (N = počet neuronů v následující vrstvě)
```
Každý skrytý neuron dostane „podíl" na vině od všech neuronů, které napájí. Proto se algoritmu říká zpětné šíření – chyba se doslova propaguje od výstupu ke vstupu.

### Delta pravidlo (aktualizace vah)
```
Δwᵢⱼ(t) = η · δᵢ(t) · xⱼ + α · Δwᵢⱼ(t−1)
          └─ složka chyby ──┘   └── setrvačnost ──┘
wᵢⱼ := wᵢⱼ + Δwᵢⱼ(t)
```
- **η (eta) – rychlost učení** ⟨0,1⟩: jak velký krok uděláme proti gradientu. Velké η → rychlé učení, ale riziko oscilací a přeskočení minima. Malé η → pomalé, ale spolehlivé.
- **α (alfa) – setrvačnost (moment)** ⟨0,1): započítává předchozí změnu váhy. Pomáhá překonat lokální minima (kulička se kutálí z kopce, setrvačnost ji „vykope" přes hrbol) a zrychluje učení v rovných úsecích chybové plochy.

> Příklad z reálného světa: kulička koulená po mističce (chybová funkce). Bez setrvačnosti se zastaví v prvním dolíku (lokální minimum). S hmotností (setrvačností) vykutálí přes okraj a skončí v hlubším dolíku (globální minimum). Auto ve vysoké rychlosti přejede hrbol – setrvačnost pohybu.

### Parametry algoritmu (shrnutí pro komisi)
| Parametr | Význam | Pozor na |
|---|---|---|
| η – rychlost učení | velikost kroku proti gradientu | příliš vysoká → oscilace, nenalezení optima |
| α – setrvačnost | vliv předchozí změny vah | pomáhá z lokálního minima, špatný poměr η/α může škodit |
| počet epoch / stop kritérium | kdy učení ukončit | příliš mnoho → přeučení |
| velikost dávky (batch) | po kolika vzorech aktualizovat váhy | malý batch = hlučnější, ale často lepší generalizace |

### Jak řešit uváznutí v lokálním minimu (často se ptají)
1. Správné nastavení η a α (zvýšit α, snížit η – ale záleží na úloze, mnohdy pomůže experimentálně nalezený poměr).
2. **Náhodné pořadí vzorů** v trénovací množině (sekvenční pořadí může vést k mylným závislostem – jako když rychleji odpovídáš na 6×9 než 9×6, protože ses to naučil v tom pořadí). Uplatní se jen pokud se váhy aktualizují každou iteraci, ne v batch verzi.
3. Strukturou trénovací množiny – vyvážené zastoupení tříd, zředění příliš podobných vzorů.
4. Verze algoritmu s **proměnným krokem** (přizpůsobuje η průběhu učení).
5. Kombinace s přírodou inspirovanými metodami (genetický algoritmus šlechtí topologii/váhy – viz otázka 17).

### Varianty backpropagation
- **Batch** – změny vah se akumulují přes celou epochu, aktualizace až na konci (na pořadí vzorů nezáleží).
- Online/stochastické – aktualizace po každém vzoru.
- Rychlejší varianty: QuickProp, Quasi-Newton, Conjugate gradient, Levenberg–Marquardt, Delta-bar-Delta.

> Příklad celého cyklu: sít učí rozpoznávat spam. Vzor = e-mail reprezentovaný počty výskytů slov → vstup; požadovaný výstup 1 = spam, 0 = není spam. Síť řekne 0,7 (trochu spamový), ale měl říct 1. Chyba 0,3 se šíří zpět a váhy slov typických pro spam („výhra", „zdarma") se zvýší. Po tisících e-mailech se váhy ustálí a síť generalizuje na nové e-maily.

---

## Otázka 14: Učení bez učitele, samoorganizující se neuronové sítě (SOM)

### Jádro odpovědi
**Učení bez učitele (unsupervised learning):** trénovací vzory obsahují **pouze vstupy**, žádné požadované výstupy. Síť sama hledá **strukturu v datech** – typicky shluky (skupiny podobných vzorů). Typický úkol: **shluková analýza** – najít v neznámých datech podobnosti; podobná data v prostoru leží blízko sebe a tvoří shluky, které mají střed (reprezentanta) a velikost (rozptyl).

> Příklad z reálného světa: Máme výsledky vyšetření od skupiny pacientů a chceme zjistit, jestli existují podskupiny pacientů s podobnými výsledky (a jestli odpovídají zdravým/nemocným). Nebo segmentace zákazníků mobilního operátora – nalezení nových cílových skupin pro marketing. Nebo detikce typického chování hackerů v síťových logech.

### SOM / Kohonenova síť
**SOM (Self-Organizing Map)** = samoorganizující se mapa, též **Kohonenova síť** (podle autora Teuva Kohonena). Je to neuronová síť učená bez učitele, která provádí shlukovou analýzu. Hlavní výhoda oproti K-means: **není třeba předem znát počet shluků**.

Princip:
- Neurony jsou uspořádány do **pláte (mřížky)** – obvykle čtvercová nebo hexagonální mřížka (nebo řetízek, toroid).
- Každý neuron má váhový vektor wᵢ **stejné dimenze jako vstupní data**.
- **Vybavení:** na vstupy předložíme vzor x; výstup neuronu je Eukleidovská vzdálenost (spíše její čtverec):
  ```
  yᵢ = Σⱼ (xⱼ − wᵢⱼ)²
  ```
  **Vítězem (BMU – Best Matching Unit)** je neuron s **nejmenší odezvou**, tedy ten, jehož váhy jsou vstupu nejblíže. Vítěz je reprezentantem shluku, kam vzor patří. (Nejde o maximum jako v perceptronech, ale o minimum – hledáme nejbližší prototyp.)
- **Učení:** váhy vítěze posuneme o kousek směrem k učenému vzoru; **kromě vítěze se upravují i sousední neurony** – čím dále od vítěze, tím méně. To zajišťuje funkce sousedství h(i,b):
  ```
  Δwᵢⱼ = α(t) · (xⱼ − wᵢⱼ) · h(i, b)
  ```
  - **α(t)** – rychlost učení, v čase **klesá do nuly** (na začátku velké posuny, postupně jemné doladění).
  - **h(i,b)** – funkce sousedství: = 1 pro vítězný neuron (i = b), klesá s vzdáleností od vítěze (typicky Gaussovský „mexický klobouk"); extrém: 1 pro vítěze, 0 pro všechny ostatní.

### Algoritmus SOM (verze do 7 kroků)
1. Inicializujeme váhy neuronů náhodně; nastavíme počáteční α(t).
2. Vybereme vektor z učící množiny a přiložíme ho na vstupy.
3. Vypočteme výstupy neuronů (vzdálenosti yᵢ).
4. Najdeme neuron s nejmenší odezvou = vítěze/reprezentanta.
5. Upravíme váhy všech neuronů o Δwᵢⱼ (vítěz nejvíc, sousedé méně).
6. Pokud jsme nevyčerpali učící množinu, pokračujeme bodem 2.
7. Snížíme α(t); pokud je α(t) > 0, opakujeme od bodu 2 (nová epocha).

Výsledek: po ustálení mají blízké neurony v plátně podobné váhy → mřížka se „naskládá" nad daty a každý region mřížky reprezentuje jeden shluk.

### Uspořádání neuronů a U-matice
- Lineární řetízek, čtvercová mřížka, hexagonální mřížka, toroid (mřížka „slepená" do kruhu).
- Vzdálenosti sousedů: v hexagonální a lineární = 1 ve všech směrech; ve čtvercové 1 po osách (Manhattanská) nebo √2 úhlopříčně (Eukleidovská).
- **U-matice** – vizualizace natrénované SOM: barva neuronu = průměrná vzdálenost jeho vah od sousedů. **Svělé oblasti = shluky** (sousední neurony mají podobné váhy), **tmavé brázdy = hranice mezi shluky**. Z U-matice lze odečíst počet shluků v datech.

> Příklad z reálného světa: „mapa světa" – SOM natrénovaná na statistikách států (HDP, porodnost, průměrný věk…) sama uspořádá státy tak, že si podobné státy „sednou" vedle sebe. Nebo organizace knihovny: knihy se samy roztřídí podle témat, aniž bychom řekli, kolik témat existuje.

### Srovnání s K-means (dobré zmínit)
| | K-means | SOM |
|---|---|---|
| počet shluků | musí být znám předem | znát nemusíme |
| reprezentant | střed (průměr) shluku | váhový vektor neuronu |
| výstup | přiřazení ke shluku | přiřazení + topologické uspořádání (mapa) |

---

## Otázka 15: Rekurentní neuronové sítě

### Jádro odpovědi
Dopředná síť nemá paměť – na stejný vstup vždy odpovídá stejně. Ale spousta reálných úloh je **časová závislost**: další hodnota závisí na historii. **Rekurentní neuronová síť (RNN)** má **zpětné vazby** – výstup/vnitřní stav se vrací zpět na vstup. Síť má tedy **vnitřní stav** a její odezva závisí nejen na aktuálním vstupu, ale i na předchozích vstupech. Mapuje y(t+1) = f(q(t)), kde q je vnitřní stav. Výpočet je **iterativní** – signál se přes zpětné vazby šíří opakovaně.

> Příklad z reálného světa: předpověď burzovního indexu. Zítřejší hodnota akcie závisí nejen na dnešní, ale na celé historii. Nebo rozumění větě: význam slova „banka" závisí na předchozích slovech (řeka, nebo peníze?).

### Proč jsou vhodné pro časové řady
Časová řada = posloupnost hodnot xₜ, kde t je čas (minulost xₜ<t₀, přítomnost xₜ=t₀, budoucnost xₜ>t₀). RNN umí modelovat sekvence a naučit se chování podobné **konečnému automatu** – rozhodnutí závisí na aktuálním vstupu a na stavu, v jakém se síť nachází.

### Typy rekurentních sítí
- **Elmanova síť** – rekurentní vazby vedou **ze skryté vrstvy zpět do skryté vrstvy** (kontextové neurony kopírují hodnoty skryté vrstvy a posílají je jako další vstup). Nejznámější jednoduchá RNN.
- **Jordanova síť** – rekurentní vazby vedou **z výstupní vrstvy do skryté vrstvy**; skrytá vrstva nemá přímé rekurentní spoje.
- **TDNN (Time-Delay Neural Network)** – vlastně dopředná síť, která na vstup dostává **aktuální hodnotu + historii posledních N hodnot** (zpožděné vstupy). Výstup generuje na základě historie dat.

### Vybavení a učení RNN
- **Vybavení:** nejprve nastavíme výstupy rekurentních neuronů na nulu; pak postupně přikládáme vektory sekvence a počítáme výstupy. Do zpětných vazeb vždy dosazujeme hodnoty z **předchozího kroku**. Odezva tedy závisí na vstupech i na předchozím stavu sítě.
- **Učení:** zpětné vazby se „roztrhnou" – síť se převede na vrstvenou dopřednou síť (každý časový krok = jedna „vrstva") a učí se algoritmem backpropagation. Této variantě se říká **BPTT (Backpropagation Through Time)**.

> Příklad: strojový překlad. Překládáme větu slovo od slova. RNN si ve skrytém stavu „nese" informaci o překládané větě – např. že podmět je v mužském rodě, a správně přeloží zájmeno o tři slova dál.

### Problém a řešení: LSTM
Jednoduché RNN mají problém s **dlouhodobými závislostmi** – gradient se při zpětném šíření v čase násobí mnohokrát, takže buď „vymizí" (mizející gradient), nebo „exploduje". Signál z dávno minulosti se ztratí.
**LSTM (Long Short-Term Memory)** to řeší speciální jednotkou s **buňkovým stavem (cell state) Cₜ**, který teče skrz časové kroky a je regulován třemi „branami" (sigmoidními sítěmi):
- **Zapomínací brána (forget gate)** – rozhodne, co z minulého stavu se zahodí (např. zapomenout rod podmětu, když začne nová věta).
- **Vstupní brána (input gate)** – rozhodne, jaké nové informace se do stavu zapíšou.
- **Výstupní brána (output gate)** – rozhodne, jaká část stavu se vydá na výstup (pracuje s tanh).
> Analogie: cell state je jako páska/pamatovací registry, brány jsou štítky na přenosce – LSTM se naučí, co si pamatovat a co zahodit. Díky tomu zvládá závislosti na vzdálenost stovek kroků – např. v dlouhém textu si udrží kontext od začátku odstavce.

---

## Otázka 16: Fuzzy množina a fuzzy logika – funkce příslušnosti, fuzzy pravidla, fuzzyfikace, inference, defuzzyfikace

### Jádro odpovědi
Klasická (ostrá) množina: prvek do množiny **patří, nebo nepatří** (ano/ne, 0/1). **Fuzzy množina** (Lotfi A. Zadeh, 1965) připouští **spojitou míru příslušnosti** μ(x) ∈ ⟨0,1⟩ – prvek může do množiny „patřit částečně" (např. s mírou 0,6) a současně může mít nenulovou příslušnost k **více** fuzzy množinám. Fuzzy znamená anglicky „neostrý, neurčitý, rozmazaný".

> Příklad z reálného světa: Je 25 °C „teplo"? Ostrá množina by řekla ano/ne podle pevné hranice. Ale v praxi 20 °C může být „trochu teplé" (μ=0,3) a zároveň „trochu chladné" (μ=0,4). Lidské hodnocení („je docela teplo") je fuzzy – fuzzy logika to umí formalizovat.

### Funkce příslušnosti μ(x)
Je to zobrazení množiny prvků do množiny měr příslušnosti. Lze ji zadat:
- **graficky** (pro spojité veličiny – typicky trojúhelníkové nebo lichoběžníkové křivky),
- **analyticky** (např. Gaussovky μ(x) = e^(−(x−c)²/2σ²)),
- **tabulkou** (pro diskrétní veličiny: prvek A → μ=0,1; B → 0,3; …).

> Příklad: veličina venkovní teplota, fuzzy množiny **velká zima, zima, teplo, horko**, každá se svou funkcí příslušnosti přes rozsah teplot. Hodnota 25 °C může mít μ_teplo(25)=0,5 a μ_horko(25)=0,6 – patří částečně do obou.

### Fuzzy řízení – tři fáze
Fuzzy systém (typicky regulátor, např. pračka, kamera, fén) pracuje ve třech krocích:
1. **Fuzzyfikace** – převod konkrétních hodnot vstupních proměnných na **míry příslušnosti** k jednotlivým fuzzy množinám.
   *Příklad: teplota = 25 °C → μ_zima(25)=0, μ_teplo(25)=0,5, μ_horko(25)=0,6. Vítr = 35 m/s → μ_slabý(35)=0,5, μ_silný(35)=0,8, μ_vichr(35)=0.*
2. **Inference** – vyhodnocení **fuzzy pravidel** a získání výstupních fuzzy množin.
   - Fuzzy pravidlo má tvar: **IF (podmínka) THEN (akce)**, např. „If teplota is teplo then topit is malo", „If teplota is zima and vitr is silny then topit is hodne".
   - Hodnota pravdy (síla) levé strany: spojka **and → minimum**, spojka **or → maximum**.
   *Příklad: pravidlo „If teplota is teplo **and** vitr is silny then topit is slabě": μ = min(μ_teplo(25), μ_silný(35)) = min(0,5; 0,8) = 0,5. Výstupní fuzzy množina „slabě" se „osekne" na výšku 0,5.*
   - Pokud se stejná výstupní proměnná vyskytuje ve více pravidlech, jejich fuzzy množiny se sloučí jako **or → sjednocení (maximum)**.
3. **Defuzzyfikace** – převod výstupních fuzzy množin zpět na **konkrétní číselnou hodnotu** výstupní proměnné. Nejčastěji výpočtem **těžiště** výsledné plochy:
   ```
   x_t = ∫ x·μ(x)dx / ∫ μ(x)dx
   ```
   Složitý tvar se rozloží na jednoduché geometrické útvary (obdélníky, trojúhelníky), spočtou se dílčí těžiště a plochy, a pak:
   ```
   x_t = Σ x_tk·m_k / Σ m_k       (m_k = plocha k-tého útvaru)
   ```

> Příklad z reálného světa – chytré topení: Vstupy: teplota 25 °C, vítr 35 m/s. Pravidla dají např. „topit slabě" (μ=0,2), „topit středně" (μ=0,8), „topit hodně" (μ=0,1). Výsledná výstupní fuzzy množina = sjednocení „oseknutých" trojúhelníků. Těžiště dopadne někam k „středně" → regulátor nastaví topení na konkrétní výkon, např. 62 %. Pračka: „když je prádlo hodně špinavé a málo, per krátce na vysoké teplotě" – fuzzy regulátor nastaví program bez jediného matematického modelu praní.
> Výhoda fuzzy řízení: **není potřeba matematický model řízeného procesu** – stačí znalost zkušeného operátora přepsaná do pravidel. Používá se tam, kde je obtížné proces modelovat (chemické reaktory, spotřebiče, řízení metra).

---

## Otázka 17: Genetický algoritmus – princip, základní pojmy

### Jádro odpovědi
**Genetický algoritmus (GA)** je přírodou inspirovaný optimalizační algoritmus napodobující **přirozený výběr a evoluci**. Místo aby hledal jedno řešení, pracuje s **populací** možných řešení, kterou postupně „vyvíjí": nejlepší řešení se dožívají, množí se a kombinují, občas se náhodně zmutují. Po dostatečném počtu generací populace konverguje k dobrému řešení. Hodí se tam, kde neznáme derivace (nebo neexistují), úloha má mnoho lokálních optim, nebo hledáme strukturu (topologii), ne jen čísla.

### Základní pojmy
| Pojem | Význam |
|---|---|
| **Jedinec** | jedno kandidátní řešení problému |
| **Chromozom** | zakódovaný předpis, jak jedince sestavit (např. bitový řetězec 101000100101…) |
| **Gen** | část chromozomu (jeden bit, jedno číslo) |
| **Genotyp** | soubor všech genetických informací (= chromozom) |
| **Fenotyp** | projev jedince – znaky a chování, která genotyp určuje |
| **Populace** | množina jedinců v jedné generaci |
| **Fitness (zdatnost)** | hodnota **cenové (účelové) funkce** – jak je řešení dobré; určuje šanci jedince na přežití |
| **Selekce** | výběr jedinců do další generace (lepší fitness = vyšší šance) |
| **Křížení (crossover)** | rekombinace genetické informace **dvou** rodičů → nový jedinec |
| **Mutace** | **náhodná** změna chromozomu (unární operace) – zdroj nové variability |

### Genotyp vs. fenotyp (konkrétní příklad ze slidů)
Šlechtíme neuronovou síť pro řízení robota: **genotypem** je chromozom popisující, jak síť vytvořit (typicky topologie a parametry). **Fenotypem** jsou schopnosti této sítě řídit robota (projíždění překážkovou dráhou). **Fitness** = úspěšnost projetí dráhy. Vztah mezi genotypem a fenotypem může být matematicky těžko popsatelný.

### Genetické operátory
- **Selekce** – nejčastěji **ruletová selekce**: jedinci se vybírají náhodně s pravděpodobností úměrnou jejich zdatnosti (kolo rulety – lepší jedinec má větší „klín"). Alternativa: přímé převzetí určitého procenta nejlepších (elitismus).
- **Křížení** – zvolí se náhodný **bod křížení** a chromozomy se prohodí za ním:
  ```
  Chromozom 1: 0010100011|100001
  Chromozom 2: 1110001000|101101
  Potomek:     1110001000|100001
  ```
  Možná i vícebodová křížení.
- **Mutace** – náhodná změna bitu: generátor náhodných čísel vybere pozici 5 → bit se překlopí:
  ```
  Původní: 01000100101001 → Nový: 01001100101001
  ```
  Mutace může i prodloužit chromozom (přidáním bitu). Menší pravděpodobnost mutace – je to „jemný tahoun", křížení je hlavní tahoun.

### Základní algoritmus (6 kroků)
1. Náhodně vygenerujeme počáteční populaci jedinců.
2. Vyhodnotíme zdatnost (fitness) všech jedinců.
3. Část jedinců s nejhorší zdatností odstraníme.
4. Populaci doplníme o nové jedince (křížení, mutace, reprodukce).
5. Pokud není splněna podmínka ukončení (počet generací, dostatečná fitness), pokračujeme bodem 2.
6. Vezmeme jedince s nejlepší zdatností jako výsledné řešení.

### Příklad: problém batohu (přímo ze slidů)
Batoh unese max. 6 kg; předměty: A (2 kg, 10 Kč), B (1 kg, 50 Kč), C (5 kg, 5 Kč), D (4 kg, 100 Kč).
Chromozom = 4 bity, každý říká, jestli předmět bereme:
```
Chromozom 0101 = beru B a D → hmotnost 5 kg, zdatnost = 50+100 = 150
Chromozom 1101 = A+B+D = 7 kg → překračuje limit → zdatnost 0
Chromozom 1001 = A+D = 6 kg → zdatnost = 10+100 = 110
```
Algoritmus pak kříží a mutuje takové chromozomy a hledá nejlepší (správně 0101, případně 0110 = B+C → 6 kg, 55 Kč).

### Výhody a nevýhody
- **Výhody:** prohledává několik řešení najednou (každý jedinec = jedno řešení); počáteční populace je rozprostřená po prostoru řešení → vysoká šance, že nějaký jedinec padne do blízkosti **globálního** optima (odolnost vůči lokálním minimům); stačí umět vypočítat fitness → použitelný pro širokou škálu úloh.
- **Nevýhody:** vysoká **paměťová a výpočetní náročnost** (fitness se musí vyhodnotit pro všechny jedince všech generací); vztah genotyp–fenotyp může být složitý; nezaručuje nalezení optima.

### Předčasná konvergence a diverzita
Populace se může předčasně soustředit do oblasti lokálního maxima – všichni jedinci jsou si geneticky podobní a algoritmus „zdechne" (**předčasná konvergence**). Řešení = udržovat **diverzitu populace**:
- nechat přežít i jedince s nižší zdatností,
- zvýšit mutaci u geneticky podobných jedinců (nebo podobnost zahrnout do fitness – větší podobnost = menší zdatnost),
- zavést „druhy" a křížení mezi nimi omezit.

### Příbuzné techniky (zmínit, pokud zbývá čas)
- **Diferenciální evoluce** – GA pro spojitou optimalizaci; nový jedinec = a + k·(b − c) ze tří náhodných jedinců, přijme se jen pokud je lepší.
- **Genetické programování** – chromozom obsahuje instrukce programu / dataflow graf; fitness = rozdíl výsledku programu od požadovaného. Problém: mutace/křížení často vytvářejí nefunkční řešení → operátory pracují nad grafem.
- **GA pro učení neuronových sítí** – šlechtí topologii i váhy. Pozor: dobrá topologie se špatnými vahami může mít horší fitness než horší topologie s dobrými vahami → šlechtí se dvouúrovňově (nejdřív topologie, pak se váhy doladí, typicky gradientně backpropagation).

> Příklad z reálného světa: návrh křídla letadla, rozvrhování (rozvrh hodin, jízdní řády), optimalizace trasy dodávek, ladění parametrů herních botů, šlechtění architektur neuronových sítí (Neural Architecture Search).

---

## Otázka 18: Přírodou inspirované optimalizační algoritmy – PSO a ACO

### Jádro odpovědi
Jsou to optimalizační algoritmy, které napodobují chování organismů v přírodě. Na rozdíl od genetického algoritmu, kde se řešení kódují chromozomy a evolvují generace, zde se **řešení pohybují přímo v prostoru** parametrů. Dva nejznámější: **PSO** (hejno ptáků) a **ACO** (mravenčí kolonie). Obě jsou vhodné pro úlohy, kde nelze použít gradientní metody (nespojité úlohy, úlohy s mnoha lokálními optimy, kombinatorické úlohy).

### PSO – Particle Swarm Optimization (optimální hejnem částic)
**Inspirace:** hejno ptáků hledající potravu – ptáci letí prostorem a sdílejí informaci o nejlepší nalezené pozici.

**Princip:** každá **částice** = jedno kandidátní řešení, které se pohybuje **spojitým prostorem** parametrů (má polohu x a rychlost v). Každá částice:
- vyhodnocuje **fitness** řešení v bodě, kde se nachází,
- pamatuje si své dosud nejlepší řešení **lbest / pbest**,
- celé hejno sdílí globálně nejlepší řešení **gbest** (to bude výsledek po ukončení).

**Aktualizace** (každý krok):
```
v(t)   = ω·v(t−1) + φp·rp·(pbest − x(t)) + φg·rg·(gbest − x(t))
x(t+1) = x(t) + v(t)
```
- **ω** – setrvačnost částice (jak moc si drží svůj původní směr),
- **φp, φg** – parametry určující sílu přitažlivosti k vlastnímu nejlepšímu řešení (pbest) a ke globálnímu nejlepšímu řešení (gbest),
- **rp, rg** – náhodná čísla z ⟨0,1⟩ (náhodná složka pohybu – prohledávání).

Intuice: částice je tažena **dvěma silami najednou** – k nejlepšímu řešení, které sama našla, a k nejlepšímu řešení celého hejna – a náhodnost jí dovoluje zkoumat okolí. Postupně se hejno **sbalí kolem nejlepší oblasti**.

> Příklad z reálného světa: hledání minima funkce více proměnných (např. kalibrace parametrů motoru), trénování vah neuronové sítě, optimalizace antén, rozvrhování. PSO se hodí pro **spojitou** optimalizaci.

### ACO – Ant Colony Optimization (optimální mravenčí kolonií)
**Inspirace:** skutečné mravenci hledají nejkratší cestu k potravě – po cestě kladou **feromony**; kratší cesta je projetá častěji, feromonů na ní přibývá rychleji, a další mravenci ji pak preferují. Feromony časem **vyprchávají** – staré, špatné cesty zanikají.

**Princip:** umělí „mravenci" procházejí **graf** (uzly = města/uzly sítě, hrany = cesty) a postupně budují řešení (např. trasu). Pravděpodobnost, že mravenec z uzlu i přejde do uzlu j:
```
p(i,j) = τ(i,j)^α · η(i,j)^β / Σ [τ(i,j)^α · η(i,j)^β]
```
- **τ(i,j)** – množství feromonu na hraně,
- **η(i,j)** – dílčí cena řešení (heuristika, např. převrácená vzdálenost 1/d),
- **α, β** – parametry vážící vliv feromonu vs. heuristiky.

**Aktualizace feromonu** po každé cestě:
```
τ(i,j) = (1 − ρ)·τ(i,j) + Δτ(i,j)
```
- **ρ** – rychlost **odparu (těkání)** feromonu,
- **Δτ(i,j)** – přírustek feromonu od mravenců, kteří hranou prošli (lepší/kratší řešení přidá více).

> Příklad přímo ze slidů – obchodní cestující (TSP): 5 měst, najdi pořadí projití s minimální vzdáleností. Všech (n−1)! možností nelze pro větší n projet. Mravenec staví trasu město po městě (nesmí navštívit město dvakrát), pravděpodobnost výběru dalšího města závisí na feromonu a vzdálenosti. Krátké trasy projdou mravenci rychle a často → více feromonu → další mravenci je volí → kolonie konverguje k dobré trase.

**Aplikace:** logistika a trasování vozidel, dopravní systémy, **směrování v sítích** (routing – mravenci v podstatě „naučí" směrovače lepší cesty), řešení TSP, rozvrhování.

### Srovnání PSO vs. ACO vs. GA (užitečné zakončení)
| | PSO | ACO | GA |
|---|---|---|---|
| inspirace | hejno ptáků | mravenčí kolonie | evoluce |
| reprezentace řešení | bod v prostoru (pozice částice) | cesta v grafu | chromozom |
| typ úlohy | spojitá optimalizace | kombinatorická (grafové) | obojí |
| sdílení informace | gbest (globální) | feromony na hranách (lokální, zprostředkované) | populace/genofond |
| hlavní mechanismus | pohyb směrem k nejlepším řešením | pozitivní zpětná vazba + odpar | selekce, křížení, mutace |

---

## Otázka 19: Hluboké neuronové sítě – vrstvy, aktivační funkce, frameworky (TensorFlow), aplikace

### Jádro odpovědi
**Hluboká neuronová síť (deep learning)** = síť s **mnoha skrytými vrstvami**. Platí, že třívrstvá síť už teoreticky umí aproximovat libovolnou funkci, ale **hlubší** sítě se učí reprezentace dat po vrstvách – od jednoduchých příznaků ke složitějším (v CNN od hran přes textury po celé objekty). Typická architektura pro obraz: **konvoluční vrstvy → ReLU → pool vrstvy → plně propojená (FC) vrstva s softmax** na výstupu.

> Příklad z reálného světa: klasifikace obrázku 640×480×3 (RGB). Konvoluční vrstva s 8 filtry → 640×480×8 výstupů; ReLU (fixní, bez vah); pool vrstva 2×2 → 320×240×8 (redukce); pak FC vrstva na 10 výstupů = 10 kategorií. To je kompletní klasifikátor „co je na obrázku".

### Typické vrstvy
1. **Konvoluční vrstva (CONV)** – klíčová pro obraz. Má **filtry (kernely)** = malé váhové matice, které se posouvají přes vstup a počítají **skalární součin** s okolím každého pixelu (konvoluce 1D/2D/3D). Každý filtr se naučí detekovat nějaký příznak (hrana, textura, oko…). Sdílením vah po celém obrázku má málo parametrů (na rozdíl od FC). Např. 8 filtrů 32×32×3 = 32·32·3·8 vah.
2. **ReLU vrstva** – fixní (nemá žádné váhy), aplikuje y = max(x, 0) prvek po prvku. Zavádí nelinearitu, je rychlá a řeší mizející gradient. (Hladká aproximace je softplus y = log(1+e^x).)
3. **Pool vrstva** – fixní, **redukuje rozměry** (sampling). Nejběžnější **MAX POOL**: z každé čtveřice 2×2 vezme maximum. Např. z matice [[6,1,2,1],[0,2,4,8],[3,5,0,3],[2,0,1,2]] vezme maxima čtveřic → [[6,8],[5,3]]. Výsledek: poloviční rozměr, zachová nejsilnější odezvy, odolnost vůči posunům.
4. **Plně propojená vrstva (FC, Fully Connected)** – klasická vrstva, každý vstup napojen na každý neuron; počet vah N_w = N_i·N_n. Používá se typicky na konci sítě. Pro klasifikaci výstupní funkce **softmax** – výstupy v (0,1) se součtem 1 = **pravděpodobnosti jednotlivých tříd**.

### Typické aktivační funkce v hlubokých sítích
- **ReLU** – ve skrytých vrstvách (standard).
- **Softmax** – výstupní vrstva klasifikátoru.
- **Sigmoida/tanh** – historicky, dnes méně (problémy s gradientem).
- **Lineární** – výstup regresních modelů (předpověď čísel, např. cena nemovitosti).

### Frameworky pro učení a inferenci
Framework = knihovna, která staví, trénuje a spouští neuronové sítě (automaticky počítá gradienty, optimalizuje, běží na CPU/GPU). Nejznámější:
- **TensorFlow** (Google) – průmyslový standard, od low-level grafů po vysokoúrovňová API.
- **Keras** – vysokoúrovňové API nad TensorFlow (dříve Theano); nejjednodušší na začátek.
- **PyTorch** (Meta) – oblíbený ve výzkumu, dynamické grafy.
- Dále: Caffe/Caffe2, MXNet, Microsoft Cognitive Toolkit, PaddlePaddle, Chainer, Mathematica/Matlab.

> Příklad modelu v Kerasu (přímo z přednášky) – klasifikátor na 10 tříd, 100 vstupů:
> ```python
> model = Sequential()
> model.add(Dense(units=64, activation='relu', input_dim=100))   # skrytá vrstva, 64 neuronů, ReLU
> model.add(Dense(units=10, activation='softmax'))               # výstupní vrstva, 10 tříd
> model.compile(loss='categorical_crossentropy', optimizer='sgd', metrics=['accuracy'])
> model.fit(x_train, y_train, epochs=5, batch_size=32)           # učení
> classes = model.predict(x_test, batch_size=128)                # predikce
> ```

### Aplikace (a speciální architektury pro detekci objektů)
- **Klasifikace obrazu** – „co je na obrázku" (ImageNet, diagnostika z rentgenů).
- **Detekce objektů v reálném čase** – nejen „kde je objekt", ale **rámeček (bounding box)** kolem něj. Příklad: model ssd_mobilenet_v1_coco – žlutý rámeček = automobil, zelený = osoba.
- **YOLO (You Only Look Once)** – rychlá detekce vhodná pro real-time. Vstup 448×448; obraz se rozdělí na mřížku S×S (7×7); každé pole definuje B bounding boxů (x, y, šířka, výška, confidence) a pravděpodobnosti C tříd. Výstupní vrstva má S×S×(5B+C) neuronů – např. 7×7×(2·5+20) = 7×7×30.
- **SSD (Single Shot MultiBox Detector)** – detekce na více úrovních přiblížení; pro každé pole několik bounding boxů s různým poměrem stran; ke každému se určí konfidence vzhledem k třídám.
- **Hodnocení bounding boxů – IOU (Intersection over Union):** poměr průniku a sjednocení predikovaného a skutečného rámečku. IOU = Sᵢ/Sᵤ. IOU = 1 = dokonalá shoda; obvykle se box považuje za správný od IOU ≥ 0,5.

> Příklady z reálného světa: autonomní vozidla (detekce chodců a aut v reálném čase – proto YOLO), rozpoznávání obličejů odemykajících telefon, filtry spamu, překladače (transformery nad RNN/LSTM), doporučovací systémy (Netflix, YouTube), medicínské diagnostiky (detekce nádorů na CT), generování obrazů.

### Proč „hluboké" a proč to funguje (pokud se zeptají)
Každá vrstva se naučí transformovat data na abstraktnější reprezentaci. U obrázku: 1. vrstva detekuje hrany → 2. kombinuje hrany do textur a rohů → 3. skládá části objektů (oka, kola) → 4. poznává celé objekty (kočka, auto). Tohoto vrstvení reprezentací dosáhne jedině **hloubka** – proto „deep". Trénuje se všemi vrstvami najednou backpropagation (případně předtrénováním + fine-tuningem, viz předmět o LLM: trénik → fine-tuning → prompt-tuning).

---

## Tahák na poslední minutu (klíčová čísla a vzorce)

- Perceptron: y = S(Σwᵢxᵢ + b); RBF: y = G(Σ(xᵢ−cᵢ)²), G(φ)=e^(−φ/2σ²)
- Sigmoida: S(φ)=1/(1+e^(−γφ)); ReLU: max(x,0); Softmax: e^(−φᵢ)/Σe^(−φⱼ), Σyᵢ=1
- Chyba sítě: E = ½ΣΣ(yᵢ−dᵢ)²; RMS = √(2E/M/N)
- Gradientní krok: Δw = −η∇E; delta pravidlo: Δwᵢⱼ(t) = η·δᵢ·xⱼ + α·Δwᵢⱼ(t−1)
- Výstupní neuron: ∂E/∂wᵢⱼ = −(dᵢ−yᵢ)·yᵢ(1−yᵢ)·xⱼ; skrytý: δᵢ = yᵢ(1−yᵢ)·Σwₖᵢδₖ
- SOM: yᵢ = Σ(xⱼ−wᵢⱼ)²; vítěz = minimum; Δwᵢⱼ = α(t)(xⱼ−wᵢⱼ)h(i,b)
- Fuzzy: and = min, or = max; defuzzyfikace = těžiště x_t = Σx_tk·m_k / Σm_k
- GA: selekce (ruleta), křížení, mutace; fitness = zdatnost
- PSO: v(t) = ωv(t−1) + φp·rp(pbest−x) + φg·rg(gbest−x); x(t+1)=x(t)+v(t)
- ACO: p(i,j) = τ^α·η^β / Στ^α·η^β; τ = (1−ρ)τ + Δτ
- Pool 2×2 max → poloviční rozměr; IOU = průnik/sjednocení
- Učení s učitelem = minimalizace chyby y vs. d; bez učitele = hledání shluků
- Přeučení = malá chyba na trénovacích, velká na nových datech; řeší se validační množinou
