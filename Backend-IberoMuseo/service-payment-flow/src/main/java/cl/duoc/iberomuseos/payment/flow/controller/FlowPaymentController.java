// @pca:start
// @id(backend.payment.flowController)
// @kind(controller)
// @limit(lines: 120)
// @contract(createPayment, refundPayment, getStatus, getStatusByToken, getDiagnostics)
// @relates(backend.payment.flowService)
// @desc(Controlador REST de creacion de cobros idempotentes, reembolsos y consulta de estado en Flow.cl)
// @pca:end
package cl.duoc.iberomuseos.payment.flow.controller;

import cl.duoc.iberomuseos.payment.flow.dto.*;
import cl.duoc.iberomuseos.payment.flow.service.FlowPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping({"/api/payments/flow", "/api/v1/payments/flow"})
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Pagos Flow.cl y Webhooks", description = "CreaciÃ³n de cobros idempotentes en Flow.cl con firma HMAC-SHA256, consultas de estado, reembolsos y webhooks")
public class FlowPaymentController {

    private final FlowPaymentService flowPaymentService;

    /**
     * Endpoint para generar un cobro en Flow con Idempotencia garantizada.
     * Equivalente a la Edge Function create-payment de Supabase.
     */
    @Operation(summary = "Crear orden de pago en Flow.cl firmada con HMAC-SHA256")
    @PostMapping("/create")
    public ResponseEntity<PaymentCreateResponse> createPayment(@Valid @RequestBody PaymentCreateRequest request) {
        log.info("PeticiÃ³n recibida en /create con idempotencyKey: {}", request.getIdempotencyKey());
        PaymentCreateResponse response = flowPaymentService.createPayment(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para emitir un reembolso de orden en Flow.
     * Equivalente a refund-payment de Supabase.
     */
    @Operation(summary = "Emitir reembolso de orden en Flow.cl")
    @PostMapping("/refund")
    public ResponseEntity<RefundPaymentResponse> refundPayment(@Valid @RequestBody RefundPaymentRequest request) {
        log.info("PeticiÃ³n recibida en /refund para orden: {}", request.getOriginalOrderId());
        RefundPaymentResponse response = flowPaymentService.refundPayment(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Consulta el estado de un pago por token o por orderId.
     */
    @Operation(summary = "Consultar estado de pago en Flow.cl por token u orderId")
    @GetMapping("/status")
    public ResponseEntity<PaymentStatusDto> getStatus(
            @RequestParam(value = "token", required = false) String token,
            @RequestParam(value = "orderId", required = false) String orderId
    ) {
        return ResponseEntity.ok(flowPaymentService.getStatus(token, orderId));
    }

    /**
     * Consulta directa por path variable del token.
     */
    @Operation(summary = "Consultar estado de pago en Flow.cl por token en URL")
    @GetMapping("/status/{token}")
    public ResponseEntity<PaymentStatusDto> getStatusByToken(@PathVariable("token") String token) {
        return ResponseEntity.ok(flowPaymentService.getStatus(token, null));
    }

    /**
     * Endpoint de diagnÃ³stico de conectividad, credenciales y URLs de Flow.cl.
     */
    @Operation(summary = "DiagnÃ³stico de credenciales, modo real/hÃ­brido y URLs de Flow.cl")
    @GetMapping("/diagnostics")
    public ResponseEntity<FlowDiagnosticsResponse> getDiagnostics() {
        return ResponseEntity.ok(flowPaymentService.getDiagnostics());
    }
}
