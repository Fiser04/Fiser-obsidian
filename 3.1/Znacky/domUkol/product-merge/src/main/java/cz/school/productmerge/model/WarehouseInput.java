package cz.school.productmerge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WarehouseInput {

    @JsonProperty("id")
    private String id;

    @JsonProperty("nazev")
    private String name;

    @JsonProperty("cena")
    private PriceInput price;

    @JsonProperty("sklad_ks")
    private Integer warehouseStock;

    @JsonProperty("aktivni")
    private Boolean active;

    @JsonProperty("kanaly")
    private List<String> channels;

    @JsonProperty("poznamka")
    private String note;

    public WarehouseInput() {
    }

    public WarehouseInput(String id, String name, PriceInput price, Integer warehouseStock,
                          Boolean active, List<String> channels, String note) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.warehouseStock = warehouseStock;
        this.active = active;
        this.channels = channels;
        this.note = note;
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

    public PriceInput getPrice() {
        return price;
    }

    public void setPrice(PriceInput price) {
        this.price = price;
    }

    public BigDecimal getPriceAmount() {
        return price != null ? price.getAmount() : null;
    }

    public String getPriceCurrency() {
        return price != null ? price.getCurrency() : null;
    }

    public Integer getWarehouseStock() {
        return warehouseStock;
    }

    public void setWarehouseStock(Integer warehouseStock) {
        this.warehouseStock = warehouseStock;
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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PriceInput {

        @JsonProperty("castka")
        private BigDecimal amount;

        @JsonProperty("mena")
        private String currency;

        public PriceInput() {
        }

        public PriceInput(BigDecimal amount, String currency) {
            this.amount = amount;
            this.currency = currency;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
}
