package cz.school.productmerge.model;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public record ExportResult(
        Path outputPath,
        int exportedCount,
        int excludedCount,
        Map<String, List<String>> excludedReasons,
        boolean validated
) {
}
