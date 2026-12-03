package cl.duoc.iberomuseos.catalog.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "shipping_rates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingRateEntity {

    @Id
    @Column(length = 30)
    private String id; // STARKEN, CHILEXPRESS, DHL

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "base_price", nullable = false)
    private Integer basePrice;

    @Column(name = "price_per_kg", nullable = false)
    private Integer pricePerKg;

    @Column(name = "max_weight_kg", nullable = false)
    private Integer maxWeightKg;

    @Column(nullable = false, length = 40)
    private String coverage; // CHILE, IBEROAMERICA

    @Column(name = "estimated_delivery", nullable = false, length = 80)
    private String estimatedDelivery;

    @Column(name = "coverage_label", nullable = false, length = 120)
    private String coverageLabel;
}
