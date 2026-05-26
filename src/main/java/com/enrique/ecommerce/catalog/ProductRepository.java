package com.enrique.ecommerce.catalog;

import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Filtros opcionales con el patrón (:param IS NULL OR ...). JOIN FETCH de la
    // categoría para evitar N+1 (seguro con paginación porque es @ManyToOne).
    // countQuery aparte porque un JOIN FETCH no es válido en un COUNT.
    // namePattern viene ya armado ("%texto%" en minúsculas) desde el service: NO
    // se envuelve el parámetro en LOWER/CONCAT, porque con :q NULL Postgres no
    // infiere el tipo y asume bytea -> "function lower(bytea) does not exist".
    @Query(value = """
            SELECT p FROM Product p JOIN FETCH p.category c
            WHERE (:categoryId IS NULL OR c.id = :categoryId)
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
              AND (:namePattern IS NULL OR LOWER(p.name) LIKE :namePattern)
            """,
            countQuery = """
            SELECT COUNT(p) FROM Product p
            WHERE (:categoryId IS NULL OR p.category.id = :categoryId)
              AND (:minPrice IS NULL OR p.price >= :minPrice)
              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
              AND (:namePattern IS NULL OR LOWER(p.name) LIKE :namePattern)
            """)
    Page<Product> search(@Param("categoryId") Long categoryId,
                         @Param("minPrice") BigDecimal minPrice,
                         @Param("maxPrice") BigDecimal maxPrice,
                         @Param("namePattern") String namePattern,
                         Pageable pageable);
}
