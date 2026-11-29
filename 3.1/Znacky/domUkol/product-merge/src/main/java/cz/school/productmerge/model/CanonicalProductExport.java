package cz.school.productmerge.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.math.BigDecimal;
import java.util.List;

@JsonPropertyOrder({
        "id",
        "nazev",
        "cenaCzk",
        "mena",
        "zasobaSklad",
        "zasobaVydejna",
        "celkovaZasoba",
        "aktivni",
        "kanaly",
        "poznamka",
        "puvodCeny",
        "puvodZasoba",
        "konflikty"
})
public class CanonicalProductExport {

    @JsonProperty("id")
    private String id;

    @JsonProperty("nazev")
    private String name;

    @JsonProperty("cenaCzk")
    private BigDecimal priceCzk;

    @JsonProperty("mena")
    private String currency;

    @JsonProperty("zasobaSklad")
    private Integer warehouseStock;

    @JsonProperty("zasobaVydejna")
    private Integer dispensaryStock;

    @JsonProperty("celkovaZasoba")
    private Integer totalStock;

    @JsonProperty("aktivni")
    private Boolean active;

    @JsonProperty("kanaly")
    private List<String> channels;

    @JsonProperty("poznamka")
    private String note;

    @JsonProperty("puvodCeny")
    private Provenance priceProvenance;

    @JsonProperty("puvodZasoba")
    private Provenance stockProvenance;

    @JsonProperty("konflikty")
    private List<String> conflicts;

    public CanonicalProductExport() {
    }

    public CanonicalProductExport(String id, String name, BigDecimal priceCzk, String currency,
                                  Integer warehouseStock, Integer dispensaryStock, Integer totalStock,
                                  Boolean active, List<String> channels, String note,
                                  Provenance priceProvenance, Provenance stockProvenance,
                                  List<String> conflicts) {
        this.id = id;
        this.name = name;
        this.priceCzk = priceCzk;
        this.currency = currency;
        this.warehouseStock = warehouseStock;
        this.dispensaryStock = dispensaryStock;
        this.totalStock = totalStock;
        this.active = active;
        this.channels = channels;
        this.note = note;
        this.priceProvenance = priceProvenance;
        this.stockProvenance = stockProvenance;
        this.conflicts = conflicts;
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
        this.channels = channels;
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
        this.conflicts = conflicts;
    }
}
