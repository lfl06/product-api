package io.github.lfl06.productapi.product;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id){
        super(String.format("Product with %d not found",id));
    }
}
