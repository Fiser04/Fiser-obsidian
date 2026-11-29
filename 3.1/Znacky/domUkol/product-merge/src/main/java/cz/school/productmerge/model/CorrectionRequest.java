package cz.school.productmerge.model;

import java.math.BigDecimal;

public class CorrectionRequest {

    private String name;
    private String priceChoice; // SKLAD, VYDEJNA, CUSTOM, DIRECT
    private BigDecimal customPrice;
    private BigDecimal directPrice;
    private Integer warehouseStock;
    private Integer dispensaryStock;
    private Integer selectedWarehouseIndex;
    private Integer selectedDispensaryIndex;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPriceChoice() {
        return priceChoice;
    }

    public void setPriceChoice(String priceChoice) {
        this.priceChoice = priceChoice;
    }

    public BigDecimal getCustomPrice() {
        return customPrice;
    }

    public void setCustomPrice(BigDecimal customPrice) {
        this.customPrice = customPrice;
    }

    public BigDecimal getDirectPrice() {
        return directPrice;
    }

    public void setDirectPrice(BigDecimal directPrice) {
        this.directPrice = directPrice;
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
}
