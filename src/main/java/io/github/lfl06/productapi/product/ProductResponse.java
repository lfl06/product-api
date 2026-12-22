package io.github.lfl06.productapi.product;

import java.math.BigDecimal;

public class ProductResponse {

    private final Long id;
    private final String name;
    private final BigDecimal price;
    private final Integer stock;
    private final String category;

    public ProductResponse(Long id, String name, BigDecimal price, Integer stock, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public BigDecimal getPrice() { return price; }

    public Integer getStock() { return stock; }

    public String getCategory() { return category; }
}
