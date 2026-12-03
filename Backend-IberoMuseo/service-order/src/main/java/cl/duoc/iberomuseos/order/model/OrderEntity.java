package cl.duoc.iberomuseos.order.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_code", nullable = false, unique = true, length = 50)
    private String trackingCode; // ej. SOL-1001

    @Column(name = "idempotency_key", unique = true, length = 80)
    private String idempotencyKey;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "cliente_nombre", nullable = false, length = 150)
    private String cliente;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(length = 30)
    private String telefono;

    @Column(length = 20)
    private String rut;

    @Column(name = "tipo_entrega", nullable = false, length = 30)
    private String tipoEntrega; // ENVIO_FISICO, VIRTUAL

    @Column(name = "courier_label", length = 80)
    private String courierLabel; // Starken, Chilexpress, DHL, Digital

    @Column(name = "total_weight_kg")
    private Double totalWeightKg;

    @Column(length = 200)
    private String direccion;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String comuna;

    @Column(nullable = false)
    private Long subtotal;

    @Column(nullable = false)
    private Long descuento;

    @Column(name = "costo_envio", nullable = false)
    private Long costoEnvio;

    @Column(nullable = false)
    private Long total;

    @Column(nullable = false, length = 40)
    private String estado; // PENDIENTE, EN_PROCESO, ENVIADO, ENTREGADO, CANCELADO

    @Column(name = "metodo_pago", length = 50)
    private String metodoPago; // FLOW_WEBPAY, TRANSFERENCIA

    @Column(name = "flow_order", length = 80)
    private String flowOrder;

    @Column(name = "payment_token", length = 120)
    private String paymentToken;

    @Column(name = "items_summary", columnDefinition = "TEXT")
    private String itemsSummary;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(name = "fecha_entrega_estimada")
    private String fechaEntregaEstimada;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    @Builder.Default
    private List<OrderItemEntity> items = new ArrayList<>();

    public void addItem(OrderItemEntity item) {
        if (items == null) items = new ArrayList<>();
        items.add(item);
        item.setOrder(this);
    }
}
