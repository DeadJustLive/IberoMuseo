package cl.duoc.iberomuseos.identity.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleEntity {

    @Id
    @Column(length = 50)
    private String id; // RESEARCHER, STUDENT, INSTITUTION, GENERAL

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "discount_percentage", nullable = false)
    private Integer discountPercentage;

    @Column(columnDefinition = "TEXT")
    private String permisos;
}
