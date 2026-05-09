package com.duoc.backend;

import java.math.BigDecimal;

public class InvoiceLineItemDTO {

    private Integer id;
    private String type; 
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;

    public InvoiceLineItemDTO() {}

    public InvoiceLineItemDTO(Integer id, String type, String description,
                              Integer quantity, BigDecimal unitPrice) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getType() {  
        return type;
    }

    public void setType(String type) { 
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}