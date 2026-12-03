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
@Table(name = "role_requests")
public class RoleRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 150)
    private String userEmail;

    @Column(length = 150)
    private String userNombre;

    @Column(name = "previous_role", nullable = false, length = 50)
    private String currentRole;

    @Column(nullable = false, length = 50)
    private String requestedRole;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 160)
    private String institutionOrUniversity;

    @Column(length = 120)
    private String careerOrId;

    @Column(length = 500)
    private String justification;

    @Column(length = 80)
    private String originContext;

    private Long reviewedByUserId;

    @Column(length = 150)
    private String reviewedByEmail;

    @Column(length = 500)
    private String decisionReason;

    @Column(nullable = false)
    private LocalDateTime createdAtUtc;

    private LocalDateTime decidedAtUtc;
}
