package cz.school.productmerge.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.school.productmerge.config.DataProperties;
import cz.school.productmerge.model.CorrectionRequest;
import cz.school.productmerge.model.DispensaryInput;
import cz.school.productmerge.model.ExportResult;
import cz.school.productmerge.model.MergedProduct;
import cz.school.productmerge.model.Provenance;
import cz.school.productmerge.model.SourceRecord;
import cz.school.productmerge.model.WarehouseInput;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMergeServiceTest {

    private ProductMergeService mergeService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mergeService = new ProductMergeService();
        objectMapper = new ObjectMapper();
    }

    @Test
    void shouldNormalizeIdsByTrimAndUppercase() {
        WarehouseInput sklad = new WarehouseInput(
                "  p001 ",
                "Myš Basic",
                new WarehouseInput.PriceInput(new BigDecimal("199"), "CZK"),
                12,
                true,
                List.of("eshop", "prodejna"),
                null
        );
        DispensaryInput vydejna = new DispensaryInput("P001  ", "Myš Basic", new BigDecimal("199"), 3);

        Map<String, MergedProduct> result = mergeService.merge(
                List.of(new SourceRecord<>(0, "sklad-p001.json", sklad)),
                List.of(new SourceRecord<>(0, "vydejna-p001.json", vydejna))
        );

        assertThat(result).containsOnlyKeys("P001");
        MergedProduct product = result.get("P001");
        assertThat(product.getId()).isEqualTo("P001");
        assertThat(product.getWarehouseStock()).isEqualTo(12);
        assertThat(product.getDispensaryStock()).isEqualTo(3);
        assertThat(product.getTotalStock()).isEqualTo(15);
        assertThat(product.isExportable()).isTrue();
    }

    @Test
    void shouldDetectDuplicateWithinSingleSourceAndBlockExportUntilResolved() {
        DispensaryInput first = new DispensaryInput("p002", "USB-C kabel 1m", new BigDecimal("129"), 7);
        DispensaryInput second = new DispensaryInput("P002", "USB-C kabel 1m", new BigDecimal("129"), 11);

        Map<String, MergedProduct> result = mergeService.merge(
                List.of(),
                List.of(
                        new SourceRecord<>(0, "03-vydejna-p002-a.json", first),
                        new SourceRecord<>(1, "04-vydejna-p002-b.json", second)
                )
        );

        assertThat(result).containsOnlyKeys("P002");
        MergedProduct product = result.get("P002");
        assertThat(product.isDispensaryDuplicate()).isTrue();
        assertThat(product.hasUnresolvedDuplicate()).isTrue();
        assertThat(product.isExportable()).isFalse();
        assertThat(product.getExclusionReasons())
                .anySatisfy(r -> assertThat(r).contains("duplicita").contains("VÝDEJNA"));

        // Resolve by choosing candidate index 1 (ks = 11)
        CorrectionRequest correction = new CorrectionRequest();
        correction.setName("USB-C kabel 1m");
        correction.setPriceChoice("DIRECT");
        correction.setDirectPrice(new BigDecimal("129"));
        correction.setSelectedDispensaryIndex(1);

        mergeService.applyCorrection(product, correction);

        assertThat(product.hasUnresolvedDuplicate()).isFalse();
        assertThat(product.getDispensaryStock()).isEqualTo(11);
        assertThat(product.getWarehouseStock()).isNull();
        assertThat(product.getTotalStock()).isNull();
        assertThat(product.getStockProvenance()).isEqualTo(Provenance.OPRAVA_OBSLUHY);
        assertThat(product.isExportable()).isTrue();
    }

    @Test
    void shouldKeepNullStockWhenAbsentInOneSource() {
        WarehouseInput skladOnly = new WarehouseInput(
                "P006",
                "Klávesnice Office",
                new WarehouseInput.PriceInput(new BigDecimal("499"), "CZK"),
                8,
                true,
                List.of("eshop"),
                null
        );
        DispensaryInput vydejnaOnly = new DispensaryInput("P003", "Sluchátka Studio", new BigDecimal("899"), 4);

        Map<String, MergedProduct> result = mergeService.merge(
                List.of(new SourceRecord<>(0, "sklad-p006.json", skladOnly)),
                List.of(new SourceRecord<>(0, "vydejna-p003.json", vydejnaOnly))
        );

        MergedProduct p006 = result.get("P006");
        assertThat(p006.getWarehouseStock()).isEqualTo(8);
        assertThat(p006.getDispensaryStock()).isNull();
        assertThat(p006.getTotalStock()).isNull();
        assertThat(p006.getPriceProvenance()).isEqualTo(Provenance.SKLAD);
        assertThat(p006.getStockProvenance()).isEqualTo(Provenance.SKLAD);
        assertThat(p006.isExportable()).isTrue();

        MergedProduct p003 = result.get("P003");
        assertThat(p003.getWarehouseStock()).isNull();
        assertThat(p003.getDispensaryStock()).isEqualTo(4);
        assertThat(p003.getTotalStock()).isNull();
        assertThat(p003.getPriceProvenance()).isEqualTo(Provenance.VYDEJNA);
        assertThat(p003.getStockProvenance()).isEqualTo(Provenance.VYDEJNA);
        assertThat(p003.isExportable()).isTrue();
    }

    @Test
    void shouldComputeTotalOnlyFromTwoKnownNonNegativeValues() {
        WarehouseInput skladZero = new WarehouseInput(
                "P005",
                "Myš Compact",
                new WarehouseInput.PriceInput(new BigDecimal("399"), "CZK"),
                0,
                false,
                List.of("eshop"),
                null
        );
        DispensaryInput vydejnaFive = new DispensaryInput("p005", "Myš Compact", new BigDecimal("399"), 5);

        WarehouseInput skladMissingStock = new WarehouseInput(
                "P010",
                "Kabel HDMI",
                new WarehouseInput.PriceInput(new BigDecimal("199"), "CZK"),
                null,
                true,
                List.of("eshop"),
                null
        );
        DispensaryInput vydejnaTwo = new DispensaryInput("P010", "Kabel HDMI", new BigDecimal("199"), 2);

        Map<String, MergedProduct> result = mergeService.merge(
                List.of(
                        new SourceRecord<>(0, "p005.json", skladZero),
                        new SourceRecord<>(1, "p010.json", skladMissingStock)
                ),
                List.of(
                        new SourceRecord<>(0, "v-p005.json", vydejnaFive),
                        new SourceRecord<>(1, "v-p010.json", vydejnaTwo)
                )
        );

        assertThat(result.get("P005").getTotalStock()).isEqualTo(5);
        assertThat(result.get("P010").getWarehouseStock()).isNull();
        assertThat(result.get("P010").getDispensaryStock()).isEqualTo(2);
        assertThat(result.get("P010").getTotalStock()).isNull();
    }

    @Test
    void shouldFlagNegativeStockAsErrorRequiringCorrection() {
        WarehouseInput negativeSklad = new WarehouseInput(
                "P007",
                "Podložka pod myš",
                new WarehouseInput.PriceInput(new BigDecimal("149"), "CZK"),
                -4,
                true,
                List.of("prodejna"),
                "Chyba inventury"
        );

        Map<String, MergedProduct> result = mergeService.merge(
                List.of(new SourceRecord<>(0, "p007.json", negativeSklad)),
                List.of()
        );

        MergedProduct p007 = result.get("P007");
        assertThat(p007.hasNegativeStock()).isTrue();
        assertThat(p007.getWarehouseStock()).isEqualTo(-4);
        assertThat(p007.getTotalStock()).isNull();
        assertThat(p007.isExportable()).isFalse();
        assertThat(p007.getExclusionReasons())
                .anySatisfy(r -> assertThat(r).contains("záporná zásoba").contains("-4"));

        CorrectionRequest fix = new CorrectionRequest();
        fix.setName("Podložka pod myš");
        fix.setPriceChoice("DIRECT");
        fix.setDirectPrice(new BigDecimal("149"));
        fix.setWarehouseStock(6);
        fix.setDispensaryStock(null);

        mergeService.applyCorrection(p007, fix);

        assertThat(p007.hasNegativeStock()).isFalse();
        assertThat(p007.getWarehouseStock()).isEqualTo(6);
        assertThat(p007.getTotalStock()).isNull();
        assertThat(p007.getStockProvenance()).isEqualTo(Provenance.OPRAVA_OBSLUHY);
        assertThat(p007.getPriceProvenance()).isEqualTo(Provenance.SKLAD);
        assertThat(p007.isExportable()).isTrue();
    }

    @Test
    void shouldDetectPriceConflictRecordBothValuesAndPreselectSklad() {
        WarehouseInput sklad = new WarehouseInput(
                "P001",
                "Myš Basic",
                new WarehouseInput.PriceInput(new BigDecimal("199"), "CZK"),
                12,
                true,
                List.of("eshop", "prodejna"),
                null
        );
        DispensaryInput vydejna = new DispensaryInput("p001", "Myš Basic", new BigDecimal("219"), 3);

        Map<String, MergedProduct> result = mergeService.merge(
                List.of(new SourceRecord<>(0, "p001.json", sklad)),
                List.of(new SourceRecord<>(0, "v-p001.json", vydejna))
        );

        MergedProduct p001 = result.get("P001");
        assertThat(p001.isPriceConflict()).isTrue();
        assertThat(p001.hasUnresolvedPriceConflict()).isTrue();
        assertThat(p001.getWarehousePrice()).isEqualByComparingTo("199");
        assertThat(p001.getDispensaryPrice()).isEqualByComparingTo("219");
        assertThat(p001.getPriceCzk()).isEqualByComparingTo("199");
        assertThat(p001.getPriceProvenance()).isEqualTo(Provenance.SKLAD);
        assertThat(p001.getConflicts())
                .anySatisfy(c -> assertThat(c).contains("199").contains("219"));
        assertThat(p001.isExportable()).isFalse();

        // Operator overrides with dispensary price
        CorrectionRequest override = new CorrectionRequest();
        override.setName("Myš Basic");
        override.setPriceChoice("VYDEJNA");
        override.setWarehouseStock(12);
        override.setDispensaryStock(3);

        mergeService.applyCorrection(p001, override);

        assertThat(p001.hasUnresolvedPriceConflict()).isFalse();
        assertThat(p001.getPriceCzk()).isEqualByComparingTo("219");
        assertThat(p001.getPriceProvenance()).isEqualTo(Provenance.OPRAVA_OBSLUHY);
        assertThat(p001.getStockProvenance()).isEqualTo(Provenance.SKLAD);
        assertThat(p001.isExportable()).isTrue();
    }

    @Test
    void shouldExportOnlyResolvedProductsWithUniqueIdsAndPreservedJsonTypes(@TempDir Path tempDir) throws Exception {
        WarehouseInput p001Sklad = new WarehouseInput("P001", "Myš Basic",
                new WarehouseInput.PriceInput(new BigDecimal("199"), "CZK"), 12, true, List.of("eshop"), null);
        DispensaryInput p001Vydejna = new DispensaryInput("p001", "Myš Basic", new BigDecimal("219"), 3);

        WarehouseInput p006Sklad = new WarehouseInput("P006", "Klávesnice Office",
                new WarehouseInput.PriceInput(new BigDecimal("499"), "CZK"), 8, true, List.of("eshop", "prodejna"), "Novinka");

        WarehouseInput p007Sklad = new WarehouseInput("P007", "Podložka",
                new WarehouseInput.PriceInput(new BigDecimal("149"), "CZK"), -4, true, List.of("prodejna"), null);

        DispensaryInput p002a = new DispensaryInput("p002", "Kabel", new BigDecimal("129"), 7);
        DispensaryInput p002b = new DispensaryInput("P002", "Kabel", new BigDecimal("129"), 11);
        DispensaryInput p003 = new DispensaryInput("P003", "Sluchátka", new BigDecimal("899"), 4);

        Map<String, MergedProduct> merged = mergeService.merge(
                List.of(
                        new SourceRecord<>(0, "p001.json", p001Sklad),
                        new SourceRecord<>(1, "p006.json", p006Sklad),
                        new SourceRecord<>(2, "p007.json", p007Sklad)
                ),
                List.of(
                        new SourceRecord<>(0, "v-p001.json", p001Vydejna),
                        new SourceRecord<>(1, "v-p002-a.json", p002a),
                        new SourceRecord<>(2, "v-p002-b.json", p002b),
                        new SourceRecord<>(3, "v-p003.json", p003)
                )
        );

        ExportService exportService = new ExportService(new DataProperties(), null, objectMapper);
        Path outputFile = tempDir.resolve("export.json");

        ExportResult exportResult = exportService.exportProducts(List.copyOf(merged.values()), outputFile);

        assertThat(exportResult.validated()).isTrue();
        assertThat(exportResult.exportedCount()).isEqualTo(2); // P003 and P006
        assertThat(exportResult.excludedCount()).isEqualTo(3); // P001 (price conflict), P002 (duplicate), P007 (negative stock)
        assertThat(exportResult.excludedReasons()).containsOnlyKeys("P001", "P002", "P007");

        JsonNode root = objectMapper.readTree(outputFile.toFile());
        assertThat(root.isArray()).isTrue();
        assertThat(root.size()).isEqualTo(2);

        Set<String> exportedIds = new HashSet<>();
        for (JsonNode node : root) {
            String id = node.get("id").asText();
            assertThat(exportedIds.add(id)).isTrue();
            assertThat(node.get("cenaCzk").isNumber()).isTrue();
            assertThat(node.get("mena").asText()).isEqualTo("CZK");
            assertThat(node.get("kanaly").isArray()).isTrue();
            assertThat(node.get("konflikty").isArray()).isTrue();
            if ("P006".equals(id)) {
                assertThat(node.get("zasobaSklad").intValue()).isEqualTo(8);
                assertThat(node.get("zasobaVydejna").isNull()).isTrue();
                assertThat(node.get("celkovaZasoba").isNull()).isTrue();
                assertThat(node.get("aktivni").booleanValue()).isTrue();
            }
            if ("P003".equals(id)) {
                assertThat(node.get("zasobaSklad").isNull()).isTrue();
                assertThat(node.get("zasobaVydejna").intValue()).isEqualTo(4);
                assertThat(node.get("celkovaZasoba").isNull()).isTrue();
            }
        }
        assertThat(exportedIds).containsExactlyInAnyOrder("P003", "P006");
    }
}
