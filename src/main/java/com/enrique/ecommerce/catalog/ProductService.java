package com.enrique.ecommerce.catalog;

import com.enrique.ecommerce.catalog.dto.CategoryResponse;
import com.enrique.ecommerce.catalog.dto.ProductRequest;
import com.enrique.ecommerce.catalog.dto.ProductResponse;
import com.enrique.ecommerce.common.NotFoundException;
import com.enrique.ecommerce.common.PageResponse;
import java.math.BigDecimal;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(Long categoryId, BigDecimal minPrice,
                                              BigDecimal maxPrice, String q, Pageable pageable) {
        // Armamos el patrón LIKE en minúsculas aquí (o null si no hay búsqueda),
        // para no aplicar funciones a un parámetro nulo en SQL.
        String namePattern = (q == null || q.isBlank()) ? null : "%" + q.toLowerCase() + "%";
        return PageResponse.from(
                productRepository.search(categoryId, minPrice, maxPrice, namePattern, pageable).map(this::toResponse));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.categoryId());
        Product product = new Product(request.name(), request.description(),
                request.price(), request.stock(), category);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = find(id);
        Category category = findCategory(request.categoryId());
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        return toResponse(product); // dirty checking
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(find(id));
    }

    private Product find(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría no encontrada: " + id));
    }

    private ProductResponse toResponse(Product p) {
        // Acceso a la categoría (LAZY) dentro de la transacción → sin problemas.
        Category c = p.getCategory();
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getStock(), new CategoryResponse(c.getId(), c.getName()), p.getCreatedAt());
    }
}
