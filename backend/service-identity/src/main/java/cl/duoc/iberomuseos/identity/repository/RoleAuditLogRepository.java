package cl.duoc.iberomuseos.identity.repository;

import cl.duoc.iberomuseos.identity.model.RoleAuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoleAuditLogRepository extends JpaRepository<RoleAuditLogEntity, Long> {
    List<RoleAuditLogEntity> findByRequestIdOrderByDecidedAtUtcDesc(Long requestId);
    List<RoleAuditLogEntity> findByTargetUserIdOrderByDecidedAtUtcDesc(Long targetUserId);
}
