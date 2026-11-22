package cl.duoc.iberomuseos.identity.repository;

import cl.duoc.iberomuseos.identity.model.RoleRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleRequestRepository extends JpaRepository<RoleRequestEntity, Long> {
    List<RoleRequestEntity> findAllByOrderByCreatedAtUtcDesc();
    List<RoleRequestEntity> findByStatusOrderByCreatedAtUtcDesc(String status);
    List<RoleRequestEntity> findByUserIdOrderByCreatedAtUtcDesc(Long userId);
    boolean existsByUserIdAndRequestedRoleAndStatus(Long userId, String requestedRole, String status);
}
