<?xml version="1.0" encoding="utf-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

  <xsl:output method="html" encoding="utf-8" indent="yes"/>

  <xsl:template match="/">
    <html lang="cs">
      <head>
        <meta charset="utf-8"/>
        <meta name="viewport" content="width=device-width, initial-scale=1"/>
        <title>Katalog produktů</title>
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
              rel="stylesheet"
              integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH"
              crossorigin="anonymous"/>
        <style>
          .produkt {
            border: 1px solid #333;
            border-radius: 6px;
            padding: 12px 14px;
            margin-bottom: 1rem;
            font-size: 0.9rem;
            height: 100%;
          }
          .produkt h5 { margin-bottom: 8px; }
          .radek { padding: 1px 0; }
          .cena { font-weight: bold; }
        </style>
      </head>
      <body>
        <div class="container py-4">
          <h1 class="mb-4">Katalog produktů</h1>

          <div class="row">
            <xsl:apply-templates select="katalog/produkt"/>
          </div>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
                integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz"
                crossorigin="anonymous"></script>
      </body>
    </html>
  </xsl:template>

  <xsl:template match="produkt">
    <div class="col-6 col-sm-4 col-md-3 col-lg-2">
      <div class="produkt">
        <h5><xsl:value-of select="nazev"/></h5>
        <div class="radek"><strong>Kategorie:</strong> <xsl:value-of select="kategorie"/></div>
        <div class="radek"><strong>Výrobce:</strong> <xsl:value-of select="vyrobce"/></div>
        <div class="radek cena"><strong>Cena:</strong> <xsl:value-of select="cena"/> <xsl:value-of select="mena"/></div>
        <div class="radek"><strong>Skladem:</strong> <xsl:value-of select="sklad_ks"/> ks</div>
        <div class="radek"><strong>Hodnocení:</strong> <xsl:value-of select="hodnoceni"/>/5</div>
        <div class="radek"><strong>Záruka:</strong> <xsl:value-of select="zaruka_mesicu"/> měsíců</div>
        <div class="radek"><strong>Popis:</strong> <xsl:value-of select="popis"/></div>
      </div>
    </div>
  </xsl:template>

</xsl:stylesheet>
