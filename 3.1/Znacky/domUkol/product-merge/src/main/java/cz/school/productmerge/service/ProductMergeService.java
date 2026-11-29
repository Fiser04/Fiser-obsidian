package cz.school.productmerge.service;

import cz.school.productmerge.model.CorrectionRequest;
import cz.school.productmerge.model.DispensaryInput;
import cz.school.productmerge.model.MergedProduct;
import cz.school.productmerge.model.Provenance;
import cz.school.productmerge.model.SourceRecord;
import cz.school.productmerge.model.WarehouseInput;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
public class ProductMergeService {

    public String normalizeId(String rawId) {
        if (rawId == null) {
            return "";
        }
        return rawId.trim().toUpperCase(Locale.ROOT);
    }

    public Map<String, MergedProduct> merge(List<SourceRecord<WarehouseInput>> warehouseRecords,
                                            List<SourceRecord<DispensaryInput>> dispensaryRecords) {
        Map<String, List<SourceRecord<WarehouseInput>>> warehouseById = new LinkedHashMap<>();
        if (warehouseRecords != null) {
            for (SourceRecord<WarehouseInput> record : warehouseRecords) {
                if (record.payload() == null) {
                    continue;
                }
                String normalizedId = normalizeId(record.payload().getId());
                if (normalizedId.isEmpty()) {
                    continue;
                }
                List<SourceRecord<WarehouseInput>> list = warehouseById.computeIfAbsent(normalizedId, k -> new ArrayList<>());
                list.add(new SourceRecord<>(list.size(), record.fileName(), record.payload()));
            }
        }

        Map<String, List<SourceRecord<DispensaryInput>>> dispensaryById = new LinkedHashMap<>();
        if (dispensaryRecords != null) {
            for (SourceRecord<DispensaryInput> record : dispensaryRecords) {
                if (record.payload() == null) {
                    continue;
                }
                String normalizedId = normalizeId(record.payload().getCode());
                if (normalizedId.isEmpty()) {
                    continue;
                }
                List<SourceRecord<DispensaryInput>> list = dispensaryById.computeIfAbsent(normalizedId, k -> new ArrayList<>());
                list.add(new SourceRecord<>(list.size(), record.fileName(), record.payload()));
            }
        }

        Set<String> allIds = new TreeSet<>();
        allIds.addAll(warehouseById.keySet());
        allIds.addAll(dispensaryById.keySet());

        Map<String, MergedProduct> merged = new TreeMap<>();
        for (String id : allIds) {
            List<SourceRecord<WarehouseInput>> wList = warehouseById.getOrDefault(id, List.of());
            List<SourceRecord<DispensaryInput>> dList = dispensaryById.getOrDefault(id, List.of());
            merged.put(id, mergeSingleProduct(id, wList, dList));
        }
        return merged;
    }

    private MergedProduct mergeSingleProduct(String id,
                                             List<SourceRecord<WarehouseInput>> wCandidates,
                                             List<SourceRecord<DispensaryInput>> dCandidates) {
        MergedProduct product = new MergedProduct(id);
        product.setWarehouseCandidates(wCandidates);
        product.setDispensaryCandidates(dCandidates);

        boolean wDuplicate = wCandidates.size() > 1;
        boolean dDuplicate = dCandidates.size() > 1;
        product.setWarehouseDuplicate(wDuplicate);
        product.setDispensaryDuplicate(dDuplicate);

        WarehouseInput activeWarehouse = null;
        if (wCandidates.size() == 1) {
            product.setSelectedWarehouseIndex(0);
            activeWarehouse = wCandidates.get(0).payload();
        } else if (wDuplicate) {
            product.setSelectedWarehouseIndex(null);
        }

        DispensaryInput activeDispensary = null;
        if (dCandidates.size() == 1) {
            product.setSelectedDispensaryIndex(0);
            activeDispensary = dCandidates.get(0).payload();
        } else if (dDuplicate) {
            product.setSelectedDispensaryIndex(null);
        }

        applySourceFields(product, activeWarehouse, activeDispensary, wCandidates, dCandidates);
        rebuildConflicts(product);
        return product;
    }

    private void applySourceFields(MergedProduct product,
                                   WarehouseInput activeWarehouse,
                                   DispensaryInput activeDispensary,
                                   List<SourceRecord<WarehouseInput>> wCandidates,
                                   List<SourceRecord<DispensaryInput>> dCandidates) {
        // Metadata from warehouse (if a single record is active, otherwise preview from first if duplicate)
        WarehouseInput metaWarehouse = activeWarehouse != null
                ? activeWarehouse
                : (!wCandidates.isEmpty() ? wCandidates.get(0).payload() : null);
        DispensaryInput metaDispensary = activeDispensary != null
                ? activeDispensary
                : (!dCandidates.isEmpty() ? dCandidates.get(0).payload() : null);

        if (metaWarehouse != null) {
            product.setActive(metaWarehouse.getActive());
            product.setChannels(metaWarehouse.getChannels() != null ? metaWarehouse.getChannels() : List.of());
            product.setNote(metaWarehouse.getNote());
        } else {
            product.setActive(null);
            product.setChannels(List.of());
            product.setNote(null);
        }

        // Name resolution: SKLAD wins as master data, VYDEJNA recorded in conflicts if different
        String wName = metaWarehouse != null ? trimToNull(metaWarehouse.getName()) : null;
        String dName = metaDispensary != null ? trimToNull(metaDispensary.getName()) : null;
        product.setWarehouseName(wName);
        product.setDispensaryName(dName);

        if (wName != null && dName != null && !wName.equals(dName)) {
            product.setName(wName);
            product.setNameConflict(true);
        } else if (wName != null) {
            product.setName(wName);
            product.setNameConflict(false);
        } else {
            product.setName(dName);
            product.setNameConflict(false);
        }

        // Price resolution: SKLAD preselected on conflict, both recorded; single source uses that source
        BigDecimal wPrice = activeWarehouse != null ? activeWarehouse.getPriceAmount()
                : (metaWarehouse != null ? metaWarehouse.getPriceAmount() : null);
        BigDecimal dPrice = activeDispensary != null ? activeDispensary.getPriceCzk()
                : (metaDispensary != null ? metaDispensary.getPriceCzk() : null);
        product.setWarehousePrice(wPrice);
        product.setDispensaryPrice(dPrice);
        product.setCurrency("CZK");

        if (wPrice != null && dPrice != null) {
            if (wPrice.compareTo(dPrice) != 0) {
                product.setPriceCzk(wPrice);
                product.setPriceProvenance(Provenance.SKLAD);
                product.setPriceConflict(true);
                product.setPriceConflictResolved(false);
            } else {
                product.setPriceCzk(wPrice);
                product.setPriceProvenance(Provenance.SKLAD);
                product.setPriceConflict(false);
                product.setPriceConflictResolved(true);
            }
        } else if (wPrice != null) {
            product.setPriceCzk(wPrice);
            product.setPriceProvenance(Provenance.SKLAD);
            product.setPriceConflict(false);
            product.setPriceConflictResolved(true);
        } else if (dPrice != null) {
            product.setPriceCzk(dPrice);
            product.setPriceProvenance(Provenance.VYDEJNA);
            product.setPriceConflict(false);
            product.setPriceConflictResolved(true);
        } else {
            product.setPriceCzk(null);
            product.setPriceProvenance(null);
            product.setPriceConflict(false);
            product.setPriceConflictResolved(true);
        }

        // Stock resolution: missing or absent -> null (never assume 0); unresolved duplicate leaves that source stock null until chosen
        Integer wStock = activeWarehouse != null ? activeWarehouse.getWarehouseStock() : null;
        Integer dStock = activeDispensary != null ? activeDispensary.getStock() : null;
        product.setWarehouseStock(wStock);
        product.setDispensaryStock(dStock);

        if (wStock != null) {
            product.setStockProvenance(Provenance.SKLAD);
        } else if (dStock != null) {
            product.setStockProvenance(Provenance.VYDEJNA);
        } else if (!wCandidates.isEmpty()) {
            product.setStockProvenance(Provenance.SKLAD);
        } else if (!dCandidates.isEmpty()) {
            product.setStockProvenance(Provenance.VYDEJNA);
        }

        product.recomputeTotalStock();
    }

    public void applyCorrection(MergedProduct product, CorrectionRequest request) {
        boolean resolvedWarehouseDuplicateNow = false;
        boolean resolvedDispensaryDuplicateNow = false;
        Integer candidateWarehouseStock = null;
        Integer candidateDispensaryStock = null;
        BigDecimal candidateWarehousePrice = null;
        BigDecimal candidateDispensaryPrice = null;

        // 1. Duplicate resolution if selected
        if (product.isWarehouseDuplicate() && request.getSelectedWarehouseIndex() != null) {
            int idx = request.getSelectedWarehouseIndex();
            if (idx < 0 || idx >= product.getWarehouseCandidates().size()) {
                throw new IllegalArgumentException("Neplatný výběr záznamu ze skladu.");
            }
            product.setSelectedWarehouseIndex(idx);
            product.setWarehouseDuplicateResolved(true);
            resolvedWarehouseDuplicateNow = true;

            WarehouseInput chosen = product.getWarehouseCandidates().get(idx).payload();
            product.setActive(chosen.getActive());
            product.setChannels(chosen.getChannels() != null ? chosen.getChannels() : List.of());
            product.setNote(chosen.getNote());
            product.setWarehouseName(trimToNull(chosen.getName()));
            candidateWarehousePrice = chosen.getPriceAmount();
            product.setWarehousePrice(candidateWarehousePrice);
            candidateWarehouseStock = chosen.getWarehouseStock();
        }

        if (product.isDispensaryDuplicate() && request.getSelectedDispensaryIndex() != null) {
            int idx = request.getSelectedDispensaryIndex();
            if (idx < 0 || idx >= product.getDispensaryCandidates().size()) {
                throw new IllegalArgumentException("Neplatný výběr záznamu z výdejny.");
            }
            product.setSelectedDispensaryIndex(idx);
            product.setDispensaryDuplicateResolved(true);
            resolvedDispensaryDuplicateNow = true;

            DispensaryInput chosen = product.getDispensaryCandidates().get(idx).payload();
            product.setDispensaryName(trimToNull(chosen.getName()));
            candidateDispensaryPrice = chosen.getPriceCzk();
            product.setDispensaryPrice(candidateDispensaryPrice);
            candidateDispensaryStock = chosen.getStock();
        }

        // 2. Name update (optional override, otherwise keep current/preselected)
        String requestedName = trimToNull(request.getName());
        if (requestedName != null) {
            product.setName(requestedName);
        }

        // 3. Price update & conflict resolution
        BigDecimal oldPrice = product.getPriceCzk();
        BigDecimal newPrice = oldPrice;
        boolean priceOperatorDecision = false;

        if (product.isPriceConflict() || (request.getPriceChoice() != null && !request.getPriceChoice().isBlank())) {
            String choice = request.getPriceChoice() != null ? request.getPriceChoice().trim().toUpperCase(Locale.ROOT) : "SKLAD";
            switch (choice) {
                case "SKLAD" -> {
                    if (product.getWarehousePrice() != null) {
                        newPrice = product.getWarehousePrice();
                    }
                    product.setPriceConflictResolved(true);
                    priceOperatorDecision = true;
                }
                case "VYDEJNA" -> {
                    if (product.getDispensaryPrice() != null) {
                        newPrice = product.getDispensaryPrice();
                    }
                    product.setPriceConflictResolved(true);
                    priceOperatorDecision = true;
                }
                case "CUSTOM" -> {
                    if (request.getCustomPrice() == null) {
                        throw new IllegalArgumentException("Při volbě vlastní ceny musíte zadat částku v CZK.");
                    }
                    newPrice = request.getCustomPrice();
                    product.setPriceConflictResolved(true);
                    priceOperatorDecision = true;
                }
                case "DIRECT" -> {
                    if (request.getDirectPrice() != null) {
                        newPrice = request.getDirectPrice();
                        if (oldPrice == null || oldPrice.compareTo(newPrice) != 0) {
                            priceOperatorDecision = true;
                        }
                    }
                }
                default -> throw new IllegalArgumentException("Neznámá volba ceny: " + choice);
            }
        } else if (request.getDirectPrice() != null) {
            newPrice = request.getDirectPrice();
            if (oldPrice == null || oldPrice.compareTo(newPrice) != 0) {
                priceOperatorDecision = true;
            }
        } else if (resolvedWarehouseDuplicateNow && candidateWarehousePrice != null) {
            newPrice = candidateWarehousePrice;
            if (oldPrice == null || oldPrice.compareTo(newPrice) != 0) {
                priceOperatorDecision = true;
            }
        } else if (resolvedDispensaryDuplicateNow && candidateDispensaryPrice != null && product.getWarehousePrice() == null) {
            newPrice = candidateDispensaryPrice;
            if (oldPrice == null || oldPrice.compareTo(newPrice) != 0) {
                priceOperatorDecision = true;
            }
        }

        if (newPrice != null && newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cena nesmí být záporná.");
        }
        product.setPriceCzk(newPrice);
        if (priceOperatorDecision) {
            product.setPriceProvenance(Provenance.OPRAVA_OBSLUHY);
        }

        // 4. Stock updates
        Integer oldWarehouseStock = product.getWarehouseStock();
        Integer oldDispensaryStock = product.getDispensaryStock();

        Integer newWarehouseStock;
        if (resolvedWarehouseDuplicateNow && request.getWarehouseStock() == null) {
            newWarehouseStock = candidateWarehouseStock;
        } else if (product.hasUnresolvedWarehouseDuplicate() && request.getWarehouseStock() == null) {
            newWarehouseStock = oldWarehouseStock;
        } else {
            newWarehouseStock = request.getWarehouseStock();
        }

        Integer newDispensaryStock;
        if (resolvedDispensaryDuplicateNow && request.getDispensaryStock() == null) {
            newDispensaryStock = candidateDispensaryStock;
        } else if (product.hasUnresolvedDispensaryDuplicate() && request.getDispensaryStock() == null) {
            newDispensaryStock = oldDispensaryStock;
        } else {
            newDispensaryStock = request.getDispensaryStock();
        }

        product.setWarehouseStock(newWarehouseStock);
        product.setDispensaryStock(newDispensaryStock);

        boolean stockChanged = !Objects.equals(oldWarehouseStock, newWarehouseStock)
                || !Objects.equals(oldDispensaryStock, newDispensaryStock)
                || resolvedWarehouseDuplicateNow
                || resolvedDispensaryDuplicateNow;
        if (stockChanged) {
            product.setStockProvenance(Provenance.OPRAVA_OBSLUHY);
        }

        // 5. Recompute total stock and refresh conflict notes
        product.recomputeTotalStock();
        rebuildConflicts(product);

        if (product.isExportable()) {
            product.setResolvedByOperator(true);
        }
    }

    public void rebuildConflicts(MergedProduct product) {
        List<String> notes = new ArrayList<>();

        if (product.isWarehouseDuplicate()) {
            String files = product.getWarehouseCandidates().stream()
                    .map(SourceRecord::fileName)
                    .collect(Collectors.joining(", "));
            if (product.isWarehouseDuplicateResolved() && product.getSelectedWarehouseIndex() != null) {
                String chosenFile = product.getWarehouseCandidates().get(product.getSelectedWarehouseIndex()).fileName();
                notes.add("Duplicita ve zdroji SKLAD vyřešena obsluhou (vybrán soubor " + chosenFile + " ze souborů: " + files + ")");
            } else {
                notes.add("Duplicita ve zdroji SKLAD (" + product.getWarehouseCandidates().size() + " záznamy: " + files + ") – vyžaduje rozhodnutí obsluhy");
            }
        }

        if (product.isDispensaryDuplicate()) {
            String files = product.getDispensaryCandidates().stream()
                    .map(SourceRecord::fileName)
                    .collect(Collectors.joining(", "));
            if (product.isDispensaryDuplicateResolved() && product.getSelectedDispensaryIndex() != null) {
                String chosenFile = product.getDispensaryCandidates().get(product.getSelectedDispensaryIndex()).fileName();
                notes.add("Duplicita ve zdroji VÝDEJNA vyřešena obsluhou (vybrán soubor " + chosenFile + " ze souborů: " + files + ")");
            } else {
                notes.add("Duplicita ve zdroji VÝDEJNA (" + product.getDispensaryCandidates().size() + " záznamy: " + files + ") – vyžaduje rozhodnutí obsluhy");
            }
        }

        if (product.isPriceConflict()) {
            String wPriceStr = MergedProduct.formatPrice(product.getWarehousePrice());
            String dPriceStr = MergedProduct.formatPrice(product.getDispensaryPrice());
            if (product.isPriceConflictResolved()) {
                notes.add("Cenový konflikt vyřešen obsluhou: SKLAD = " + wPriceStr + " CZK, VÝDEJNA = " + dPriceStr
                        + " CZK (zvolena cena " + MergedProduct.formatPrice(product.getPriceCzk()) + " CZK)");
            } else {
                notes.add("Cenový konflikt: SKLAD = " + wPriceStr + " CZK, VÝDEJNA = " + dPriceStr
                        + " CZK (předvybrána cena ze skladu)");
            }
        }

        if (product.isNameConflict()) {
            notes.add("Konflikt názvu: SKLAD = '" + product.getWarehouseName() + "', VÝDEJNA = '"
                    + product.getDispensaryName() + "' (použit název ze skladu)");
        }

        if (product.hasNegativeWarehouseStock()) {
            notes.add("Záporná zásoba na skladě (" + product.getWarehouseStock() + " ks) – vyžaduje opravu obsluhy");
        }

        if (product.hasNegativeDispensaryStock()) {
            notes.add("Záporná zásoba na výdejně (" + product.getDispensaryStock() + " ks) – vyžaduje opravu obsluhy");
        }

        if (product.hasInvalidPrice()) {
            notes.add("Chybějící nebo neplatná cena produktu – vyžaduje opravu obsluhy");
        }

        product.setConflicts(notes);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
