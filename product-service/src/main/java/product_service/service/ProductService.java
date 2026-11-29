package product_service.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import product_service.entity.Product;
import product_service.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product addProduct(Product product) {

        // Check product name
        if (product.getName() == null ||
                product.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product name is required"
            );
        }

        // Check product type
        if (product.getType() == null ||
                product.getType().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product type is required"
            );
        }

        // Remove unnecessary spaces
        String name = product.getName().trim();
        String type = product.getType().trim();

        product.setName(name);
        product.setType(type);

        // Check whether duplicate product exists
        long count = productRepository.countDuplicateProducts(
                name,
                type
        );

        if (count > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Duplicate digital product detected!"
            );
        }

        // Save if it is a new product
        return productRepository.save(product);
    }
}