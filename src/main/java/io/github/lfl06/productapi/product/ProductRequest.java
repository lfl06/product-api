package io.github.lfl06.productapi.product;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class ProductRequest {

    @NotBlank
    @Size(max = 255)
    private final String name;

    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private final BigDecimal price;

    @Min(0)
    private final Integer stock;

    @Size(max = 50)
    private final String category;

    @JsonCreator
    public ProductRequest(@JsonProperty("name") String name,
                          @JsonProperty("price") BigDecimal price,
                          @JsonProperty("stock") Integer stock,
                          @JsonProperty("category") String category) {
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    public String getName() { return name; }

    public BigDecimal getPrice() { return price; }

    public Integer getStock() { return stock; }

    public String getCategory() { return category; }
}
