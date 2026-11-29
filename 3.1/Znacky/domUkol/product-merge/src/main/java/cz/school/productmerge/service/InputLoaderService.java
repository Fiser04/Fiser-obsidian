package cz.school.productmerge.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.school.productmerge.model.DispensaryInput;
import cz.school.productmerge.model.SourceRecord;
import cz.school.productmerge.model.WarehouseInput;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class InputLoaderService {

    private final ObjectMapper objectMapper;

    public InputLoaderService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public LoadedInputs loadAll(Path skladDir, Path vydejnaDir) {
        List<String> warnings = new ArrayList<>();
        List<SourceRecord<WarehouseInput>> warehouseRecords = loadDirectory(skladDir, WarehouseInput.class, "SKLAD", warnings);
        List<SourceRecord<DispensaryInput>> dispensaryRecords = loadDirectory(vydejnaDir, DispensaryInput.class, "VÝDEJNA", warnings);
        return new LoadedInputs(warehouseRecords, dispensaryRecords, warnings);
    }

    private <T> List<SourceRecord<T>> loadDirectory(Path directory, Class<T> targetType, String sourceLabel, List<String> warnings) {
        List<SourceRecord<T>> records = new ArrayList<>();
        if (directory == null || !Files.exists(directory)) {
            warnings.add("Složka pro zdroj " + sourceLabel + " neexistuje: " + directory);
            return records;
        }
        if (!Files.isDirectory(directory)) {
            warnings.add("Cesta pro zdroj " + sourceLabel + " není adresář: " + directory);
            return records;
        }

        List<Path> jsonFiles;
        try (Stream<Path> stream = Files.list(directory)) {
            jsonFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".json"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            warnings.add("Nepodařilo se načíst obsah složky " + sourceLabel + ": " + e.getMessage());
            return records;
        }

        int index = 0;
        for (Path file : jsonFiles) {
            try {
                T parsed = objectMapper.readValue(file.toFile(), targetType);
                records.add(new SourceRecord<>(index++, file.getFileName().toString(), parsed));
            } catch (IOException e) {
                warnings.add("Chyba při čtení souboru " + file.getFileName() + " (" + sourceLabel + "): " + e.getMessage());
            }
        }
        return records;
    }

    public record LoadedInputs(
            List<SourceRecord<WarehouseInput>> warehouseRecords,
            List<SourceRecord<DispensaryInput>> dispensaryRecords,
            List<String> warnings
    ) {
    }
}
