package cz.school.productmerge.model;

import java.util.List;

public record LoadSummary(
        int warehouseFilesLoaded,
        int dispensaryFilesLoaded,
        int totalProducts,
        List<String> warnings
) {
}
