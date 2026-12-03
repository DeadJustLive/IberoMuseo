package cl.duoc.iberomuseos.order.controller;

import cl.duoc.iberomuseos.order.model.OrderEntity;
import cl.duoc.iberomuseos.order.model.OrderItemEntity;
import cl.duoc.iberomuseos.order.repository.OrderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping({"/api/orders", "/api/v1/orders"})
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
@Tag(name = "Solicitudes y Trazabilidad IberoMuseos", description = "CRUD de solicitudes, idempotencia y transición de estados")
public class OrderController {

    private final OrderRepository orderRepository;

    @Operation(summary = "Listar todas las solicitudes ordenadas por fecha descendente")
    @GetMapping
    public ResponseEntity<List<OrderEntity>> listOrders() {
        return ResponseEntity.ok(orderRepository.findAllByOrderByFechaDesc());
    }

    @Operation(summary = "Obtener detalle de una solicitud por ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        return orderRepository.findById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NOT_FOUND", "mensaje", "Solicitud no encontrada con ID: " + id)));
    }

    @Operation(summary = "Consultar seguimiento por código (ej. SOL-1001)")
    @GetMapping("/tracking/{code}")
    public ResponseEntity<?> getTracking(@PathVariable String code) {
        String cleanCode = code.replace("#", "").trim();
        return orderRepository.findByTrackingCodeIgnoreCase(cleanCode)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NOT_FOUND", "mensaje", "Solicitud no encontrada: " + code)));
    }

    @Operation(summary = "Listar solicitudes por correo electrónico")
    @GetMapping("/email/{email}")
    public ResponseEntity<List<OrderEntity>> getOrdersByEmail(@PathVariable String email) {
        return ResponseEntity.ok(orderRepository.findByEmailIgnoreCaseOrderByFechaDesc(email));
    }

    @Operation(summary = "Crear una nueva solicitud con soporte de Idempotency-Key")
    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestHeader(value = "Idempotency-Key", required = false) String headerKey,
            @RequestBody OrderEntity order
    ) {
        String key = (headerKey != null && !headerKey.isBlank()) ? headerKey : order.getIdempotencyKey();
        if (key != null && !key.isBlank()) {
            Optional<OrderEntity> existing = orderRepository.findByIdempotencyKey(key);
            if (existing.isPresent()) {
                log.info("Idempotencia detectada para solicitud key={}", key);
                return ResponseEntity.ok(existing.get());
            }
            order.setIdempotencyKey(key);
        } else {
            order.setIdempotencyKey(UUID.randomUUID().toString());
        }

        if (order.getTrackingCode() == null || order.getTrackingCode().isBlank()) {
            long count = orderRepository.count() + 1;
            order.setTrackingCode("SOL-" + (1000 + count));
        }
        if (order.getFecha() == null) order.setFecha(LocalDateTime.now());
        if (order.getEstado() == null || order.getEstado().isBlank()) order.setEstado("PENDIENTE");
        if (order.getTipoEntrega() == null || order.getTipoEntrega().isBlank()) order.setTipoEntrega("ENVIO_FISICO");
        if (order.getDescuento() == null) order.setDescuento(0L);
        if (order.getCostoEnvio() == null) order.setCostoEnvio(0L);
        if (order.getTotalWeightKg() == null) order.setTotalWeightKg(0.0);

        if (order.getItems() != null) {
            for (OrderItemEntity item : order.getItems()) {
                item.setOrder(order);
                if (item.getSubtotal() == null && item.getPrecio() != null && item.getCantidad() != null) {
                    item.setSubtotal(item.getPrecio() * item.getCantidad());
                }
            }
        }

        if (order.getSubtotal() == null) {
            long sub = 0;
            if (order.getItems() != null) {
                for (OrderItemEntity it : order.getItems()) {
                    if (it.getSubtotal() != null) sub += it.getSubtotal();
                }
            }
            order.setSubtotal(sub);
        }
        if (order.getTotal() == null) {
            order.setTotal(Math.max(0L, order.getSubtotal() - order.getDescuento() + order.getCostoEnvio()));
        }

        OrderEntity saved = orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(summary = "Actualizar estado de una solicitud (PUT o PATCH)")
    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String nuevoEstado = body.getOrDefault("newStatus", body.get("estado"));
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "ESTADO_REQUERIDO", "mensaje", "El estado es obligatorio"));
        }

        return orderRepository.findById(id).<ResponseEntity<?>>map(order -> {
            order.setEstado(nuevoEstado.trim().toUpperCase());
            return ResponseEntity.ok(orderRepository.save(order));
        }).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "NOT_FOUND", "mensaje", "Solicitud no encontrada con ID: " + id)));
    }

    @Operation(summary = "Eliminar una solicitud por ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        if (!orderRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NOT_FOUND", "mensaje", "Solicitud no encontrada con ID: " + id));
        }
        orderRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", true, "id", id));
    }
}
