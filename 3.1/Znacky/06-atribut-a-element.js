for (const p of zaznam.products) {
  const produkt = xml.createElement("produkt");

  produkt.setAttribute("id", p.id);
  produkt.setAttribute("price-unit", p["price-unit"]);

  const nazev = xml.createElement("nazev");
  nazev.textContent = p.name;
  produkt.appendChild(nazev);

  const kategorie = xml.createElement("kategorie");
  kategorie.textContent = p.category;
  produkt.appendChild(kategorie);

  const cena = xml.createElement("cena");
  cena.textContent = p.price;
  produkt.appendChild(cena);

  const popis = xml.createElement("popis");
  const dulezite = xml.createElement("important");
  dulezite.textContent = p.description.important;
  popis.appendChild(dulezite);
  produkt.appendChild(popis);

  const mnozstvi = xml.createElement("mnozstvi");
  mnozstvi.textContent = p.quantity;
  produkt.appendChild(mnozstvi);

  const kanaly = xml.createElement("kanaly");
  for (const kanal of p.channels) {
    const prvek = xml.createElement("kanal");
    prvek.textContent = kanal;
    kanaly.appendChild(prvek);
  }
  produkt.appendChild(kanaly);

  uzel.appendChild(produkt);
}
