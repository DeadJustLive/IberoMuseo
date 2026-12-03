package cl.duoc.iberomuseos.identity.controller;

import cl.duoc.iberomuseos.identity.service.JwtService;
import cl.duoc.iberomuseos.identity.service.RoleRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping({"/api/identity/admin", "/api/v1/identity/admin"})
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Administración de Roles", description = "Bandeja de solicitudes de rol y auditoría de decisiones")
public class AdminRoleRequestController {

    private final JwtService jwtService;
    private final RoleRequestService roleRequestService;

    @Operation(summary = "Listar solicitudes de rol (solo ADMIN/SUPERVISOR con token vigente)")
    @GetMapping("/role-requests")
    public ResponseEntity<?> listRequests(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(required = false) String status
    ) {
        AuthCheckResult auth = verifySupervisor(authHeader);
        if (auth.errorResponse() != null) return auth.errorResponse();
        try {
            return ResponseEntity.ok(roleRequestService.listRequestsDto(status));
        } catch (Exception ex) {
            log.error("Error al listar role-requests: {}", ex.getMessage(), ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", ex.getClass().getSimpleName(),
                    "mensaje", ex.getMessage() != null ? ex.getMessage() : "Error al consultar solicitudes de rol"
            ));
        }
    }

    @Operation(summary = "Aprobar o rechazar solicitud de rol dejando registro de auditoría")
    @PostMapping("/role-requests/{id}/decision")
    public ResponseEntity<?> decideRequest(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody(required = false) Map<String, String> body,
            HttpServletRequest servletRequest
    ) {
        AuthCheckResult auth = verifySupervisor(authHeader);
        if (auth.errorResponse() != null) return auth.errorResponse();

        Map<String, Object> claims = auth.claims();
        String decision = body != null ? body.get("decision") : null;
        String reason = body != null ? body.get("reason") : null;
        Long supervisorId = claims.get("userId") instanceof Number n ? n.longValue() : 0L;
        String supervisorEmail = claims.get("email") != null ? claims.get("email").toString() : "supervisor@iberomuseos.cl";
        String origin = "IP:" + servletRequest.getRemoteAddr();

        return ResponseEntity.ok(roleRequestService.decideRequest(
                id, decision, reason, origin, supervisorId, supervisorEmail
        ));
    }

    private AuthCheckResult verifySupervisor(String authHeader) {
        Optional<Map<String, Object>> claimsOpt = jwtService.verifyAccessToken(authHeader);
        if (claimsOpt.isEmpty()) {
            return new AuthCheckResult(null, ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "error", "INVALID_OR_EXPIRED_TOKEN",
                    "mensaje", "Token de acceso ausente o expirado."
            )));
        }
        Map<String, Object> claims = claimsOpt.get();
        String rol = claims.get("rol") != null ? claims.get("rol").toString().toUpperCase() : "";
        if (!"ADMIN".equals(rol) && !"SUPERVISOR".equals(rol)) {
            return new AuthCheckResult(null, ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "error", "FORBIDDEN_ROLE",
                    "mensaje", "Solo supervisores o administradores pueden resolver solicitudes."
            )));
        }
        return new AuthCheckResult(claims, null);
    }

    private record AuthCheckResult(Map<String, Object> claims, ResponseEntity<?> errorResponse) {}
}
