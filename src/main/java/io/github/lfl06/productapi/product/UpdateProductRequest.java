package io.github.lfl06.productapi.product;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public class UpdateProductRequest extends ProductRequest {

    private final Long id;

    @JsonCreator
    public UpdateProductRequest(@JsonProperty("id") Long id,
                                @JsonProperty("name") String name,
                                @JsonProperty("price") BigDecimal price,
                                @JsonProperty("stock") Integer stock,
                                @JsonProperty("category") String category) {
        super(name, price, stock, category);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
