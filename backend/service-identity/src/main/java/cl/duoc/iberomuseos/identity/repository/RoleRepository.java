// @pca:start
// @id(backend.service_identity.main.java.cl.duoc.iberomuseos.identity.repository.rolerepository)
// @kind(component)
// @limit(lines: 200)
// @desc(Archivo component auto-registrado por FIDA/OPL bootstrap (RoleRepository.java))
// @pca:end
package cl.duoc.iberomuseos.identity.repository;

import cl.duoc.iberomuseos.identity.model.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, String> {
}
