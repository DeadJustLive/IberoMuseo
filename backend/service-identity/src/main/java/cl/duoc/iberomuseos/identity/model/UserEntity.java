package cl.duoc.iberomuseos.identity.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 100)
    private String apellidos;

    @Column(length = 20)
    private String rut;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(length = 30)
    private String telefono;

    @Column(length = 200)
    private String calle;

    @Column(length = 50)
    private String departamento;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(nullable = false, length = 50)
    private String rol; // RESEARCHER, STUDENT, INSTITUTION, GENERAL

    @Column(name = "institution_or_university", length = 160)
    private String institutionOrUniversity;

    @Column(name = "career_or_id", length = 120)
    private String careerOrId;

    @Column(name = "discount_percentage", nullable = false)
    private Integer discountPercentage;

    @Column(nullable = false, length = 20)
    private String estado; // ACTIVO, BLOQUEADO

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (estado == null) {
            estado = "ACTIVO";
        }
        if (rol == null || rol.isBlank()) {
            rol = "GENERAL";
        }
        if (discountPercentage == null) {
            discountPercentage = switch (rol.toUpperCase()) {
                case "RESEARCHER" -> 15;
                case "STUDENT" -> 20;
                case "INSTITUTION" -> 25;
                default -> 0;
            };
        }
    }
}
