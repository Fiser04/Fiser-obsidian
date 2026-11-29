package cz.school.productmerge.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import cz.school.productmerge.config.DataProperties;
import cz.school.productmerge.model.CanonicalProductExport;
import cz.school.productmerge.model.ExportResult;
import cz.school.productmerge.model.MergedProduct;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ExportService {

    private final DataProperties dataProperties;
    private final CatalogService catalogService;
    private final ObjectMapper objectMapper;

    public ExportService(DataProperties dataProperties,
                         CatalogService catalogService,
                         ObjectMapper objectMapper) {
        this.dataProperties = dataProperties;
        this.catalogService = catalogService;
        this.objectMapper = objectMapper.copy().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public ExportResult exportCatalog() {
        return exportProducts(catalogService.getAllProducts(), dataProperties.getOutputPath());
    }

    public ExportResult exportProducts(List<MergedProduct> products, Path outputPath) {
        List<CanonicalProductExport> exportable = new ArrayList<>();
        Map<String, List<String>> excludedReasons = new LinkedHashMap<>();
        Set<String> seenIds = new HashSet<>();

        for (MergedProduct product : products) {
            List<String> reasons = product.getExclusionReasons();
            if (!reasons.isEmpty()) {
                excludedReasons.put(product.getId(), reasons);
                continue;
            }
            if (!seenIds.add(product.getId())) {
                excludedReasons.put(product.getId(), List.of("Duplicitní ID při sestavování exportu"));
                continue;
            }
            exportable.add(product.toExportDto());
        }

        try {
            Path absolutePath = outputPath.toAbsolutePath().normalize();
            if (absolutePath.getParent() != null) {
                Files.createDirectories(absolutePath.getParent());
            }
            objectMapper.writeValue(absolutePath.toFile(), exportable);
            validateWrittenExport(absolutePath, exportable.size());

            ExportResult result = new ExportResult(
                    outputPath,
                    exportable.size(),
                    excludedReasons.size(),
                    excludedReasons,
                    true
            );
            if (catalogService != null) {
                catalogService.recordLastExport(result);
            }
            return result;
        } catch (IOException e) {
            throw new IllegalStateException("Export do souboru " + outputPath + " selhal: " + e.getMessage(), e);
        }
    }

    private void validateWrittenExport(Path filePath, int expectedCount) throws IOException {
        JsonNode root = objectMapper.readTree(filePath.toFile());
        if (root == null || !root.isArray()) {
            throw new IllegalStateException("Validace exportu selhala: kořenový uzel JSON není pole.");
        }
        if (root.size() != expectedCount) {
            throw new IllegalStateException("Validace exportu selhala: očekáváno " + expectedCount
                    + " záznamů, načteno " + root.size() + ".");
        }
        Set<String> ids = new HashSet<>();
        for (JsonNode node : root) {
            JsonNode idNode = node.get("id");
            if (idNode == null || !idNode.isTextual() || idNode.asText().isBlank()) {
                throw new IllegalStateException("Validace exportu selhala: záznam nemá platné textové ID.");
            }
            String id = idNode.asText();
            if (!ids.add(id)) {
                throw new IllegalStateException("Validace exportu selhala: nalezeno duplicitní ID '" + id + "'.");
            }
        }
    }
}
