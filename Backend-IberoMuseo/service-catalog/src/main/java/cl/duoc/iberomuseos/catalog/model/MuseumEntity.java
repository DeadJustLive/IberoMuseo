package cl.duoc.iberomuseos.catalog.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "museums")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MuseumEntity {

    @Id
    @Column(length = 30)
    private String id; // CL-MNBA, ES-PRADO

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 80)
    private String country;

    @Column(name = "country_code", nullable = false, length = 10)
    private String countryCode;

    @Column(nullable = false, length = 80)
    private String typology;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "virtual_visit_url", length = 300)
    private String virtualVisitUrl;

    @Column(name = "image_url", length = 400)
    private String imageUrl;
}
