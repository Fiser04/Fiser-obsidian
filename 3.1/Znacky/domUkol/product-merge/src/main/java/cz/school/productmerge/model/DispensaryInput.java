package cz.school.productmerge.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DispensaryInput {

    @JsonProperty("kod")
    private String code;

    @JsonProperty("nazev")
    private String name;

    @JsonProperty("cena_czk")
    private BigDecimal priceCzk;

    @JsonProperty("ks")
    private Integer stock;

    public DispensaryInput() {
    }

    public DispensaryInput(String code, String name, BigDecimal priceCzk, Integer stock) {
        this.code = code;
        this.name = name;
        this.priceCzk = priceCzk;
        this.stock = stock;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
