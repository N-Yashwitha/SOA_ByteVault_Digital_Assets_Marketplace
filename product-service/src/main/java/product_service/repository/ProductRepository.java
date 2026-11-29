package product_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import product_service.entity.Product;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    @Query("""
        SELECT COUNT(p)
        FROM Product p
        WHERE LOWER(TRIM(p.name)) = LOWER(TRIM(:name))
        AND LOWER(TRIM(p.type)) = LOWER(TRIM(:type))
    """)
    long countDuplicateProducts(
            @Param("name") String name,
            @Param("type") String type
    );
}