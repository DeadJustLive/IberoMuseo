// @pca:start
// @id(backend.service_identity.main.java.cl.duoc.iberomuseos.identity.repository.userrepository)
// @kind(component)
// @limit(lines: 200)
// @desc(Archivo component auto-registrado por FIDA/OPL bootstrap (UserRepository.java))
// @pca:end
package cl.duoc.iberomuseos.identity.repository;

import cl.duoc.iberomuseos.identity.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
