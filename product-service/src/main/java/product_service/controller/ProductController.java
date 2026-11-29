package product_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import product_service.entity.Product;
import product_service.repository.ProductRepository;
import product_service.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;
    private final ProductService productService;

    public ProductController(
            ProductRepository repository,
            ProductService productService) {

        this.repository = repository;
        this.productService = productService;
    }

    // 1. View all products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {

        return ResponseEntity.ok(repository.findAll());
    }

    // 2. View product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. Add product with duplicate detection
    @PostMapping
    public ResponseEntity<Product> addProduct(
            @RequestBody Product product) {

        Product savedProduct =
                productService.addProduct(product);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    // 4. Update product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product updated) {

        return repository.findById(id)
                .map(product -> {

                    product.setName(updated.getName());
                    product.setType(updated.getType());
                    product.setPrice(updated.getPrice());
                    product.setDownloadUrl(
                            updated.getDownloadUrl()
                    );

                    return ResponseEntity.ok(
                            repository.save(product)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}