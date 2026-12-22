package io.github.lfl06.productapi.product;

public class ProductIdMismatchException extends RuntimeException {
    public ProductIdMismatchException(Long pathId, Long bodyId){
        super(String.format("Id in the body (%d) does not match id in the path (%d)", bodyId, pathId));
    }
}
