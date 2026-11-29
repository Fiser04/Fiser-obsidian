package cz.school.productmerge.model;

import java.util.List;
import java.util.Map;

public record ReportSummary(
        int totalProducts,
        int exportableCount,
        int excludedCount,
        List<MergedProduct> duplicates,
        List<MergedProduct> productsWithConflicts,
        Map<String, List<String>> excludedRecords,
        Map<Provenance, Long> priceProvenanceCounts,
        Map<Provenance, Long> stockProvenanceCounts,
        LoadSummary lastLoadSummary,
        ExportResult lastExportResult
) {
}
