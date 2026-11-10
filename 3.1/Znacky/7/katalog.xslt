<?xml version="1.0" encoding="utf-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

  <xsl:output method="html" encoding="utf-8" indent="yes"/>

  <xsl:template match="/">
    <html>
      <head>
        <meta charset="utf-8"/>
        <title>Katalog produktů</title>
        <style>
          .produkt {
            border: 1px solid #333;
            border-radius: 6px;
            padding: 10px 14px;
            margin: 10px 0;
            font-family: sans-serif;
            max-width: 600px;
          }
          .produkt h2 {
            margin: 0 0 8px 0;
          }
          .radek {
            padding: 2px 0;
          }
          .cena {
            font-weight: bold;
          }
        </style>
      </head>
      <body>
        <h1>Katalog produktů</h1>
        <xsl:apply-templates select="katalog/produkt"/>
      </body>
    </html>
  </xsl:template>

  <xsl:template match="produkt">
    <div class="produkt">
      <h2><xsl:value-of select="nazev"/></h2>
      <div class="radek"><strong>Kategorie:</strong> <xsl:value-of select="kategorie"/></div>
      <div class="radek"><strong>Výrobce:</strong> <xsl:value-of select="vyrobce"/></div>
      <div class="radek cena"><strong>Cena:</strong> <xsl:value-of select="cena"/> <xsl:value-of select="mena"/></div>
      <div class="radek"><strong>Skladem:</strong> <xsl:value-of select="sklad_ks"/> ks</div>
      <div class="radek"><strong>Hodnocení:</strong> <xsl:value-of select="hodnoceni"/>/5</div>
      <div class="radek"><strong>Záruka:</strong> <xsl:value-of select="zaruka_mesicu"/> měsíců</div>
      <div class="radek"><strong>Popis:</strong> <xsl:value-of select="popis"/></div>
    </div>
  </xsl:template>

</xsl:stylesheet>
