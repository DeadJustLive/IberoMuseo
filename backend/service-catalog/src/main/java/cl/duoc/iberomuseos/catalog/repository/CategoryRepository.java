// @pca:start
// @id(backend.service_catalog.main.java.cl.duoc.iberomuseos.catalog.repository.categoryrepository)
// @kind(component)
// @limit(lines: 200)
// @desc(Archivo component auto-registrado por FIDA/OPL bootstrap (CategoryRepository.java))
// @pca:end
package cl.duoc.iberomuseos.catalog.repository;

import cl.duoc.iberomuseos.catalog.model.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
    Optional<CategoryEntity> findBySlugIgnoreCase(String slug);
    boolean existsBySlugIgnoreCase(String slug);
}
