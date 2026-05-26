package com.enrique.ecommerce.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    // El listado público con paginación y filtros llega en M2.3.
}
