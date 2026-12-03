package cl.duoc.iberomuseos.order.seeder;

import cl.duoc.iberomuseos.order.model.OrderEntity;
import cl.duoc.iberomuseos.order.model.OrderItemEntity;
import cl.duoc.iberomuseos.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderDataSeeder implements CommandLineRunner {

    private final OrderRepository orderRepository;

    @Override
    public void run(String... args) {
        if (orderRepository.count() > 0) {
            return;
        }

        log.info("OrderDataSeeder: Poblando solicitudes iniciales de IberoMuseos...");

        OrderEntity o1 = OrderEntity.builder()
                .trackingCode("SOL-1001")
                .idempotencyKey("seed-sol-1001")
                .cliente("Fernanda Campos")
                .email("f.campos@museos.cl")
                .telefono("+56 9 8111 2233")
                .rut("17.654.321-8")
                .tipoEntrega("ENVIO_FISICO")
                .courierLabel("Starken")
                .totalWeightKg(1.20)
                .direccion("Av. Libertador Bernardo O'Higgins 651")
                .region("Metropolitana de Santiago")
                .comuna("Santiago")
                .subtotal(22500L)
                .descuento(3375L)
                .costoEnvio(3740L)
                .total(22865L)
                .estado("EN_PROCESO")
                .metodoPago("FLOW_WEBPAY")
                .flowOrder("FLOW-9001")
                .itemsSummary("Manual de Museología Contemporánea x1")
                .fecha(LocalDateTime.now().minusHours(4))
                .fechaEntregaEstimada("2-4 días hábiles")
                .build();

        o1.addItem(OrderItemEntity.builder()
                .productId(4L)
                .nombre("Manual de Museología Contemporánea")
                .cantidad(1)
                .precio(22500L)
                .subtotal(22500L)
                .imagen("https://images.unsplash.com/photo-1532012164546-f432f2e3777a?auto=format&fit=crop&w=600&q=80")
                .variacion("ENVIO_FISICO")
                .build());

        orderRepository.save(o1);

        OrderEntity o2 = OrderEntity.builder()
                .trackingCode("SOL-1002")
                .idempotencyKey("seed-sol-1002")
                .cliente("Matías Retamal")
                .email("estudiante@duocuc.cl")
                .telefono("+56 9 7222 3344")
                .rut("19.222.333-4")
                .tipoEntrega("VIRTUAL")
                .courierLabel("Digital")
                .totalWeightKg(0.0)
                .subtotal(45000L)
                .descuento(9000L)
                .costoEnvio(0L)
                .total(36000L)
                .estado("ENTREGADO")
                .metodoPago("FLOW_WEBPAY")
                .flowOrder("FLOW-9002")
                .itemsSummary("Curso: Museografía Contemporánea x1")
                .fecha(LocalDateTime.now().minusDays(1))
                .fechaEntregaEstimada("Acceso inmediato")
                .build();

        o2.addItem(OrderItemEntity.builder()
                .productId(1L)
                .nombre("Curso: Museografía Contemporánea")
                .cantidad(1)
                .precio(45000L)
                .subtotal(45000L)
                .imagen("https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/Hampisch_Interior_of_a_gallery_of_paintings.jpg/960px-Hampisch_Interior_of_a_gallery_of_paintings.jpg")
                .variacion("VIRTUAL")
                .build());

        orderRepository.save(o2);
    }
}
