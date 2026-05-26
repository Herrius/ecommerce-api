package com.enrique.ecommerce.catalog;

import com.enrique.ecommerce.catalog.dto.CategoryRequest;
import com.enrique.ecommerce.catalog.dto.CategoryResponse;
import com.enrique.ecommerce.common.ConflictException;
import com.enrique.ecommerce.common.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ConflictException("Ya existe una categoría con el nombre: " + request.name());
        }
        return toResponse(repository.save(new Category(request.name())));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = find(id);
        if (repository.existsByNameAndIdNot(request.name(), id)) {
            throw new ConflictException("Ya existe una categoría con el nombre: " + request.name());
        }
        category.setName(request.name());
        // No hace falta save(): dentro de la transacción Hibernate detecta el
        // cambio (dirty checking) y lo persiste al commit.
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Category find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría no encontrada: " + id));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName());
    }
}
