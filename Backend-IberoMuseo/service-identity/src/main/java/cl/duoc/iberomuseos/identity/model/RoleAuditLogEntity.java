package cl.duoc.iberomuseos.identity.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "role_audit_logs")
public class RoleAuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long requestId;

    @Column(nullable = false)
    private Long targetUserId;

    @Column(nullable = false, length = 50)
    private String requestedRole;

    @Column(nullable = false, length = 20)
    private String decision;

    @Column(nullable = false)
    private Long supervisorId;

    @Column(nullable = false, length = 150)
    private String supervisorEmail;

    @Column(nullable = false)
    private LocalDateTime decidedAtUtc;

    @Column(length = 80)
    private String originContext;

    @Column(length = 500)
    private String reason;
}
