package cz.school.productmerge.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MergedProduct {

    private String id;
    private String name;
    private BigDecimal priceCzk;
    private String currency = "CZK";
    private Integer warehouseStock;
    private Integer dispensaryStock;
    private Integer totalStock;
    private Boolean active;
    private List<String> channels = new ArrayList<>();
    private String note;
    private Provenance priceProvenance;
    private Provenance stockProvenance;
    private List<String> conflicts = new ArrayList<>();

    private List<SourceRecord<WarehouseInput>> warehouseCandidates = new ArrayList<>();
    private List<SourceRecord<DispensaryInput>> dispensaryCandidates = new ArrayList<>();
    private Integer selectedWarehouseIndex;
    private Integer selectedDispensaryIndex;

    private boolean warehouseDuplicate;
    private boolean dispensaryDuplicate;
    private boolean warehouseDuplicateResolved;
    private boolean dispensaryDuplicateResolved;

    private BigDecimal warehousePrice;
    private BigDecimal dispensaryPrice;
    private boolean priceConflict;
    private boolean priceConflictResolved;

    private String warehouseName;
    private String dispensaryName;
    private boolean nameConflict;

    private boolean resolvedByOperator;

    public MergedProduct(String id) {
        this.id = id;
    }

    public void recomputeTotalStock() {
        if (warehouseStock != null && dispensaryStock != null && warehouseStock >= 0 && dispensaryStock >= 0) {
            this.totalStock = warehouseStock + dispensaryStock;
        } else {
            this.totalStock = null;
        }
    }

    public boolean hasUnresolvedWarehouseDuplicate() {
        return warehouseDuplicate && !warehouseDuplicateResolved;
    }

    public boolean hasUnresolvedDispensaryDuplicate() {
        return dispensaryDuplicate && !dispensaryDuplicateResolved;
    }

    public boolean hasUnresolvedDuplicate() {
        return hasUnresolvedWarehouseDuplicate() || hasUnresolvedDispensaryDuplicate();
    }

    public boolean hasAnyDuplicate() {
        return warehouseDuplicate || dispensaryDuplicate;
    }

    public boolean hasNegativeWarehouseStock() {
        return warehouseStock != null && warehouseStock < 0;
    }

    public boolean hasNegativeDispensaryStock() {
        return dispensaryStock != null && dispensaryStock < 0;
    }

    public boolean hasNegativeStock() {
        return hasNegativeWarehouseStock() || hasNegativeDispensaryStock();
    }

    public boolean hasUnresolvedPriceConflict() {
        return priceConflict && !priceConflictResolved;
    }

    public boolean hasInvalidPrice() {
        return priceCzk == null || priceCzk.compareTo(BigDecimal.ZERO) < 0;
    }

    public List<String> getExclusionReasons() {
        List<String> reasons = new ArrayList<>();
        if (hasUnresolvedWarehouseDuplicate()) {
            reasons.add("Nevyřešená duplicita ve zdroji SKLAD (" + warehouseCandidates.size() + " záznamy)");
        }
        if (hasUnresolvedDispensaryDuplicate()) {
            reasons.add("Nevyřešená duplicita ve zdroji VÝDEJNA (" + dispensaryCandidates.size() + " záznamy)");
        }
        if (hasNegativeWarehouseStock()) {
            reasons.add("Neopravená záporná zásoba na skladě (" + warehouseStock + " ks)");
        }
        if (hasNegativeDispensaryStock()) {
            reasons.add("Neopravená záporná zásoba na výdejně (" + dispensaryStock + " ks)");
        }
        if (hasUnresolvedPriceConflict()) {
            reasons.add("Nevyřešený cenový konflikt (SKLAD: " + formatPrice(warehousePrice)
                    + " CZK vs. VÝDEJNA: " + formatPrice(dispensaryPrice) + " CZK)");
        }
        if (hasInvalidPrice()) {
            reasons.add("Chybějící nebo záporná cena produktu");
        }
        return reasons;
    }

    public boolean isExportable() {
        return getExclusionReasons().isEmpty();
    }

    public CanonicalProductExport toExportDto() {
        return new CanonicalProductExport(
                id,
                name,
                priceCzk,
                currency,
                warehouseStock,
                dispensaryStock,
                totalStock,
                active,
                channels != null ? new ArrayList<>(channels) : new ArrayList<>(),
                note,
                priceProvenance,
                stockProvenance,
                conflicts != null ? new ArrayList<>(conflicts) : new ArrayList<>()
        );
    }

    public static String formatPrice(BigDecimal value) {
        return value == null ? "—" : value.stripTrailingZeros().toPlainString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPriceCzk() {
        return priceCzk;
    }

    public void setPriceCzk(BigDecimal priceCzk) {
        this.priceCzk = priceCzk;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Integer getWarehouseStock() {
        return warehouseStock;
    }

    public void setWarehouseStock(Integer warehouseStock) {
        this.warehouseStock = warehouseStock;
    }

    public Integer getDispensaryStock() {
        return dispensaryStock;
    }

    public void setDispensaryStock(Integer dispensaryStock) {
        this.dispensaryStock = dispensaryStock;
    }

    public Integer getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<String> getChannels() {
        return channels;
    }

    public void setChannels(List<String> channels) {
        this.channels = channels != null ? new ArrayList<>(channels) : new ArrayList<>();
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Provenance getPriceProvenance() {
        return priceProvenance;
    }

    public void setPriceProvenance(Provenance priceProvenance) {
        this.priceProvenance = priceProvenance;
    }

    public Provenance getStockProvenance() {
        return stockProvenance;
    }

    public void setStockProvenance(Provenance stockProvenance) {
        this.stockProvenance = stockProvenance;
    }

    public List<String> getConflicts() {
        return conflicts;
    }

    public void setConflicts(List<String> conflicts) {
        this.conflicts = conflicts != null ? new ArrayList<>(conflicts) : new ArrayList<>();
    }

    public List<SourceRecord<WarehouseInput>> getWarehouseCandidates() {
        return warehouseCandidates;
    }

    public void setWarehouseCandidates(List<SourceRecord<WarehouseInput>> warehouseCandidates) {
        this.warehouseCandidates = warehouseCandidates != null ? new ArrayList<>(warehouseCandidates) : new ArrayList<>();
    }

    public List<SourceRecord<DispensaryInput>> getDispensaryCandidates() {
        return dispensaryCandidates;
    }

    public void setDispensaryCandidates(List<SourceRecord<DispensaryInput>> dispensaryCandidates) {
        this.dispensaryCandidates = dispensaryCandidates != null ? new ArrayList<>(dispensaryCandidates) : new ArrayList<>();
    }

    public Integer getSelectedWarehouseIndex() {
        return selectedWarehouseIndex;
    }

    public void setSelectedWarehouseIndex(Integer selectedWarehouseIndex) {
        this.selectedWarehouseIndex = selectedWarehouseIndex;
    }

    public Integer getSelectedDispensaryIndex() {
        return selectedDispensaryIndex;
    }

    public void setSelectedDispensaryIndex(Integer selectedDispensaryIndex) {
        this.selectedDispensaryIndex = selectedDispensaryIndex;
    }

    public boolean isWarehouseDuplicate() {
        return warehouseDuplicate;
    }

    public void setWarehouseDuplicate(boolean warehouseDuplicate) {
        this.warehouseDuplicate = warehouseDuplicate;
    }

    public boolean isDispensaryDuplicate() {
        return dispensaryDuplicate;
    }

    public void setDispensaryDuplicate(boolean dispensaryDuplicate) {
        this.dispensaryDuplicate = dispensaryDuplicate;
    }

    public boolean isWarehouseDuplicateResolved() {
        return warehouseDuplicateResolved;
    }

    public void setWarehouseDuplicateResolved(boolean warehouseDuplicateResolved) {
        this.warehouseDuplicateResolved = warehouseDuplicateResolved;
    }

    public boolean isDispensaryDuplicateResolved() {
        return dispensaryDuplicateResolved;
    }

    public void setDispensaryDuplicateResolved(boolean dispensaryDuplicateResolved) {
        this.dispensaryDuplicateResolved = dispensaryDuplicateResolved;
    }

    public BigDecimal getWarehousePrice() {
        return warehousePrice;
    }

    public void setWarehousePrice(BigDecimal warehousePrice) {
        this.warehousePrice = warehousePrice;
    }

    public BigDecimal getDispensaryPrice() {
        return dispensaryPrice;
    }

    public void setDispensaryPrice(BigDecimal dispensaryPrice) {
        this.dispensaryPrice = dispensaryPrice;
    }

    public boolean isPriceConflict() {
        return priceConflict;
    }

    public void setPriceConflict(boolean priceConflict) {
        this.priceConflict = priceConflict;
    }

    public boolean isPriceConflictResolved() {
        return priceConflictResolved;
    }

    public void setPriceConflictResolved(boolean priceConflictResolved) {
        this.priceConflictResolved = priceConflictResolved;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getDispensaryName() {
        return dispensaryName;
    }

    public void setDispensaryName(String dispensaryName) {
        this.dispensaryName = dispensaryName;
    }

    public boolean isNameConflict() {
        return nameConflict;
    }

    public void setNameConflict(boolean nameConflict) {
        this.nameConflict = nameConflict;
    }

    public boolean isResolvedByOperator() {
        return resolvedByOperator;
    }

    public void setResolvedByOperator(boolean resolvedByOperator) {
        this.resolvedByOperator = resolvedByOperator;
    }
}
