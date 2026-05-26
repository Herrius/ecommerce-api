package com.enrique.ecommerce.catalog;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByName(String name);

    // Para validar nombre único al actualizar, excluyendo la propia categoría.
    boolean existsByNameAndIdNot(String name, Long id);
}
