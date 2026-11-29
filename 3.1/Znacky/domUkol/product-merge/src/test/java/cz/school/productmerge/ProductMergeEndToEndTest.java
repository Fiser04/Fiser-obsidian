package cz.school.productmerge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.school.productmerge.model.MergedProduct;
import cz.school.productmerge.model.Provenance;
import cz.school.productmerge.service.CatalogService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductMergeEndToEndTest {

    @TempDir
    static Path tempDir;

    static Path skladDir;
    static Path vydejnaDir;
    static Path outputFile;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void prepareFixtures() throws Exception {
        skladDir = tempDir.resolve("input/sklad");
        vydejnaDir = tempDir.resolve("input/vydejna");
        outputFile = tempDir.resolve("output/export.json");
        Files.createDirectories(skladDir);
        Files.createDirectories(vydejnaDir);

        Files.writeString(skladDir.resolve("03-produkt-p005.json"), """
                {
                  "id": "P005",
                  "nazev": "Myš Compact",
                  "cena": {
                    "castka": 399,
                    "mena": "CZK"
                  },
                  "sklad_ks": 0,
                  "aktivni": false,
                  "kanaly": ["eshop"],
                  "poznamka": "Čeká na dodání"
                }
                """);

        Files.writeString(vydejnaDir.resolve("02-vydejna-p005.json"), """
                {
                  "kod": "p005",
                  "nazev": "Myš compact bezdrátová",
                  "cena_czk": 399,
                  "ks": 5
                }
                """);

        Files.writeString(skladDir.resolve("05-produkt-p007.json"), """
                {
                  "id": "P007",
                  "nazev": "Podložka pod myš",
                  "cena": {
                    "castka": 149,
                    "mena": "CZK"
                  },
                  "sklad_ks": -4,
                  "aktivni": true,
                  "kanaly": ["prodejna"],
                  "poznamka": null
                }
                """);
    }

    @DynamicPropertySource
    static void overrideDataPaths(DynamicPropertyRegistry registry) {
        registry.add("app.data.sklad-dir", () -> skladDir.toString());
        registry.add("app.data.vydejna-dir", () -> vydejnaDir.toString());
        registry.add("app.data.output-file", () -> outputFile.toString());
    }

    @Test
    void shouldRunFullPipelineWithP005ThroughCorrectionAndRecomputeTotal() throws Exception {
        // 1. Reload inputs and inspect product list
        mockMvc.perform(post("/reload"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        MergedProduct before = catalogService.findById("P005").orElseThrow();
        assertThat(before.getName()).isEqualTo("Myš Compact");
        assertThat(before.isNameConflict()).isTrue();
        assertThat(before.getWarehouseStock()).isEqualTo(0);
        assertThat(before.getDispensaryStock()).isEqualTo(5);
        assertThat(before.getTotalStock()).isEqualTo(5);
        assertThat(before.getPriceProvenance()).isEqualTo(Provenance.SKLAD);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("P005")))
                .andExpect(content().string(containsString("Myš Compact")))
                .andExpect(content().string(containsString("Myš compact bezdrátová")));

        // 2. Open correction form for P005
        mockMvc.perform(get("/products/P005/correct"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Oprava produktu")))
                .andExpect(content().string(containsString("P005")));

        // 3. Submit correction updating P005 stocks (10 in sklad + 5 in vydejna => total 15)
        mockMvc.perform(post("/products/P005/correct")
                        .param("name", "Myš Compact")
                        .param("priceChoice", "DIRECT")
                        .param("directPrice", "399")
                        .param("warehouseStock", "10")
                        .param("dispensaryStock", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(flash().attributeExists("successMessage"));

        MergedProduct after = catalogService.findById("P005").orElseThrow();
        assertThat(after.getWarehouseStock()).isEqualTo(10);
        assertThat(after.getDispensaryStock()).isEqualTo(5);
        assertThat(after.getTotalStock()).isEqualTo(15);
        assertThat(after.getStockProvenance()).isEqualTo(Provenance.OPRAVA_OBSLUHY);
        assertThat(after.getPriceProvenance()).isEqualTo(Provenance.SKLAD);

        // 4. Export catalog and verify JSON file contents
        mockMvc.perform(post("/export"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("export.json")));

        assertThat(Files.exists(outputFile)).isTrue();
        JsonNode root = objectMapper.readTree(outputFile.toFile());
        assertThat(root.isArray()).isTrue();
        assertThat(root.size()).isEqualTo(1); // Only P005 exported; P007 excluded due to negative stock

        JsonNode p005Node = root.get(0);
        assertThat(p005Node.get("id").asText()).isEqualTo("P005");
        assertThat(p005Node.get("nazev").asText()).isEqualTo("Myš Compact");
        assertThat(p005Node.get("cenaCzk").decimalValue()).isEqualByComparingTo("399");
        assertThat(p005Node.get("mena").asText()).isEqualTo("CZK");
        assertThat(p005Node.get("zasobaSklad").intValue()).isEqualTo(10);
        assertThat(p005Node.get("zasobaVydejna").intValue()).isEqualTo(5);
        assertThat(p005Node.get("celkovaZasoba").intValue()).isEqualTo(15);
        assertThat(p005Node.get("aktivni").booleanValue()).isFalse();
        assertThat(p005Node.get("puvodCeny").asText()).isEqualTo("SKLAD");
        assertThat(p005Node.get("puvodZasoba").asText()).isEqualTo("OPRAVA_OBSLUHY");
        assertThat(p005Node.get("konflikty").toString()).contains("Myš compact bezdrátová");

        // 5. Verify report page lists excluded P007
        mockMvc.perform(get("/report"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("P007")))
                .andExpect(content().string(containsString("OPRAVA_OBSLUHY")));
    }
}
