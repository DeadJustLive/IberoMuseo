package cl.duoc.iberomuseos.catalog.service;

import cl.duoc.iberomuseos.catalog.model.CategoryEntity;
import cl.duoc.iberomuseos.catalog.model.ProductEntity;
import cl.duoc.iberomuseos.catalog.repository.CategoryRepository;
import cl.duoc.iberomuseos.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<ProductEntity> getProducts(String category, Boolean featured) {
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryIgnoreCase(category);
        }
        if (Boolean.TRUE.equals(featured)) {
            return productRepository.findByFeaturedTrue();
        }
        return productRepository.findAll();
    }

    public List<CategoryEntity> getCategories() {
        return categoryRepository.findAll();
    }

    public ProductEntity createProduct(ProductEntity product) {
        log.info("Creando producto en catálogo IberoMuseos: {}", product.getName());
        return productRepository.save(product);
    }

    public ProductEntity updateProduct(ProductEntity product) {
        log.info("Actualizando producto ID: {}", product.getId());
        return productRepository.save(product);
    }

    public void deleteProduct(ProductEntity product) {
        log.info("Eliminando producto ID: {}", product.getId());
        productRepository.delete(product);
    }

    public CategoryEntity createCategory(CategoryEntity category) {
        return categoryRepository.save(category);
    }

    public CategoryEntity updateCategory(CategoryEntity category) {
        return categoryRepository.save(category);
    }

    public void deleteCategory(CategoryEntity category) {
        categoryRepository.delete(category);
    }
}
