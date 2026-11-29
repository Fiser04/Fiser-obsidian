package cz.school.productmerge.service;

import cz.school.productmerge.config.DataProperties;
import cz.school.productmerge.model.CorrectionRequest;
import cz.school.productmerge.model.ExportResult;
import cz.school.productmerge.model.LoadSummary;
import cz.school.productmerge.model.MergedProduct;
import cz.school.productmerge.model.Provenance;
import cz.school.productmerge.model.ReportSummary;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CatalogService {

    private final DataProperties dataProperties;
    private final InputLoaderService inputLoaderService;
    private final ProductMergeService productMergeService;

    private final ConcurrentHashMap<String, MergedProduct> products = new ConcurrentHashMap<>();
    private volatile LoadSummary lastLoadSummary;
    private volatile ExportResult lastExportResult;

    public CatalogService(DataProperties dataProperties,
                          InputLoaderService inputLoaderService,
                          ProductMergeService productMergeService) {
        this.dataProperties = dataProperties;
        this.inputLoaderService = inputLoaderService;
        this.productMergeService = productMergeService;
    }

    @PostConstruct
    public void init() {
        reload();
    }

    public synchronized LoadSummary reload() {
        InputLoaderService.LoadedInputs loaded = inputLoaderService.loadAll(
                dataProperties.getSkladPath(),
                dataProperties.getVydejnaPath()
        );
        Map<String, MergedProduct> merged = productMergeService.merge(
                loaded.warehouseRecords(),
                loaded.dispensaryRecords()
        );

        products.clear();
        products.putAll(merged);

        LoadSummary summary = new LoadSummary(
                loaded.warehouseRecords().size(),
                loaded.dispensaryRecords().size(),
                products.size(),
                loaded.warnings()
        );
        this.lastLoadSummary = summary;
        return summary;
    }

    public List<MergedProduct> getAllProducts() {
        return products.values().stream()
                .sorted(Comparator.comparing(MergedProduct::getId))
                .toList();
    }

    public Optional<MergedProduct> findById(String id) {
        String normalized = productMergeService.normalizeId(id);
        return Optional.ofNullable(products.get(normalized));
    }

    public synchronized MergedProduct applyCorrection(String id, CorrectionRequest request) {
        String normalized = productMergeService.normalizeId(id);
        MergedProduct product = products.get(normalized);
        if (product == null) {
            throw new IllegalArgumentException("Produkt s ID '" + id + "' nebyl nalezen.");
        }
        productMergeService.applyCorrection(product, request);
        return product;
    }

    public void recordLastExport(ExportResult result) {
        this.lastExportResult = result;
    }

    public LoadSummary getLastLoadSummary() {
        return lastLoadSummary;
    }

    public ExportResult getLastExportResult() {
        return lastExportResult;
    }

    public ReportSummary buildReport() {
        List<MergedProduct> all = getAllProducts();

        List<MergedProduct> duplicates = all.stream()
                .filter(MergedProduct::hasAnyDuplicate)
                .toList();

        List<MergedProduct> productsWithConflicts = all.stream()
                .filter(p -> !p.getConflicts().isEmpty())
                .toList();

        Map<String, List<String>> excludedRecords = new LinkedHashMap<>();
        int exportableCount = 0;
        for (MergedProduct product : all) {
            List<String> reasons = product.getExclusionReasons();
            if (reasons.isEmpty()) {
                exportableCount++;
            } else {
                excludedRecords.put(product.getId(), reasons);
            }
        }

        Map<Provenance, Long> priceProvenanceCounts = initProvenanceMap();
        Map<Provenance, Long> stockProvenanceCounts = initProvenanceMap();
        for (MergedProduct product : all) {
            if (product.getPriceProvenance() != null) {
                priceProvenanceCounts.merge(product.getPriceProvenance(), 1L, Long::sum);
            }
            if (product.getStockProvenance() != null) {
                stockProvenanceCounts.merge(product.getStockProvenance(), 1L, Long::sum);
            }
        }

        return new ReportSummary(
                all.size(),
                exportableCount,
                excludedRecords.size(),
                duplicates,
                productsWithConflicts,
                excludedRecords,
                priceProvenanceCounts,
                stockProvenanceCounts,
                lastLoadSummary,
                lastExportResult
        );
    }

    private Map<Provenance, Long> initProvenanceMap() {
        Map<Provenance, Long> map = new EnumMap<>(Provenance.class);
        for (Provenance p : Provenance.values()) {
            map.put(p, 0L);
        }
        return map;
    }
}
