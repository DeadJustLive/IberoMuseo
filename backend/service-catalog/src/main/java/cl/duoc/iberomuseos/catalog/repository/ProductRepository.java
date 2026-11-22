package cl.duoc.iberomuseos.catalog.repository;

import cl.duoc.iberomuseos.catalog.model.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    List<ProductEntity> findByCategoryIgnoreCase(String category);
    List<ProductEntity> findByFeaturedTrue();
    Optional<ProductEntity> findByCodeIgnoreCase(String code);
    Optional<ProductEntity> findByBarcode(String barcode);
}
