package io.github.lfl06.productapi.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.math.BigDecimal;

@Entity(name = "products")
public class Product {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock = 0;

    @Column(length = 50)
    private String category;

    public Product() {
    }

    public Product(String name) { this.name = name; }

    public Long getId() { return id; }

    public String getName() { return name; }

    public BigDecimal getPrice() { return price; }

    public Integer getStock() { return stock; }

    public String getCategory() { return category; }

    public void setId(Long id) { this.id = id; }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(BigDecimal price) { this.price = price; }

    public void setStock(Integer stock) { this.stock = stock; }

    public void setCategory(String category) { this.category = category; }
}
