package io.github.lfl06.productapi.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public ProductResponse create(ProductRequest productRequest){
        Product product = productRepository.save(productMapper.toProduct(productRequest));
        return productMapper.toProductResponse(product);
    }

    public ProductResponse find(Long id){
        Product product = productRepository.findById(id).orElseThrow(ProductExceptionSupplier.productNotFound(id));
        return productMapper.toProductResponse(product);
    }

    public ProductResponse update(Long id, UpdateProductRequest updateProductRequest) {
        if (updateProductRequest.getId() != null && !updateProductRequest.getId().equals(id)) {
            throw new ProductIdMismatchException(id, updateProductRequest.getId());
        }
        Product product = productRepository.findById(id).orElseThrow(
                ProductExceptionSupplier.productNotFound(id));
        productRepository.save(productMapper.toProduct(product, updateProductRequest));
        return productMapper.toProductResponse(product);
    }

    public Page<ProductResponse> findAll(String name, String category, int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Product> products = category.isBlank()
                ? productRepository.findByNameContainingIgnoreCase(name, pageable)
                : productRepository.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(name, category, pageable);
        return products.map(productMapper::toProductResponse);
    }

    public void delete(Long id){
        Product product = productRepository.findById(id).orElseThrow(ProductExceptionSupplier.productNotFound(id));
        productRepository.deleteById(product.getId());
    }
}
