package cl.duoc.iberomuseos.catalog.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code; // CUR-001, MAT-001, PUB-001

    @Column(nullable = false, length = 160)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 50)
    private String category; // CURSOS, MATERIALES, PUBLICACIONES, MERCHANDISING

    @Column(nullable = false, length = 40)
    private String modality; // VIRTUAL, ENVIO_FISICO

    @Column(name = "price_clp", nullable = false)
    private Integer priceClp;

    @Column(name = "weight_kg", nullable = false)
    private Double weightKg;

    @Column(name = "is_virtual", nullable = false)
    private Boolean isVirtual;

    @Column(name = "image_url", nullable = false, columnDefinition = "MEDIUMTEXT")
    private String imageUrl;

    @Column(length = 30)
    private String barcode; // EAN-13

    @Column(length = 120)
    private String meta;

    @Column(nullable = false)
    private Boolean featured;

    @Column(nullable = false)
    private Boolean available;
}
