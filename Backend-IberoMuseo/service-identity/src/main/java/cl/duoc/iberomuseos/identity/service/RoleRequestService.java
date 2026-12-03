package cl.duoc.iberomuseos.identity.service;

import cl.duoc.iberomuseos.identity.model.RoleAuditLogEntity;
import cl.duoc.iberomuseos.identity.model.RoleRequestEntity;
import cl.duoc.iberomuseos.identity.model.UserEntity;
import cl.duoc.iberomuseos.identity.repository.RoleAuditLogRepository;
import cl.duoc.iberomuseos.identity.repository.RoleRequestRepository;
import cl.duoc.iberomuseos.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RoleRequestService {

    private final RoleRequestRepository roleRequestRepository;
    private final RoleAuditLogRepository roleAuditLogRepository;
    private final UserRepository userRepository;

    public RoleRequestEntity createPendingRequest(
            UserEntity user,
            String requestedRole,
            String institutionOrUniversity,
            String careerOrId,
            String justification,
            String originContext
    ) {
        if (roleRequestRepository.existsByUserIdAndRequestedRoleAndStatus(user.getId(), requestedRole, "PENDING")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una solicitud pendiente para ese rol.");
        }
        RoleRequestEntity entity = RoleRequestEntity.builder()
                .userId(user.getId())
                .userEmail(user.getEmail())
                .userNombre(user.getNombre())
                .currentRole(user.getRol())
                .requestedRole(requestedRole)
                .status("PENDING")
                .institutionOrUniversity(institutionOrUniversity)
                .careerOrId(careerOrId)
                .justification(justification)
                .originContext(originContext != null && !originContext.isBlank() ? originContext : "MOBILE_REGISTER")
                .createdAtUtc(LocalDateTime.now(ZoneOffset.UTC))
                .build();
        return roleRequestRepository.save(entity);
    }

    public List<Map<String, Object>> listRequestsDto(String status) {
        List<RoleRequestEntity> rows = (status == null || status.isBlank())
                ? roleRequestRepository.findAllByOrderByCreatedAtUtcDesc()
                : roleRequestRepository.findByStatusOrderByCreatedAtUtcDesc(status.trim().toUpperCase());
        return rows.stream().map(this::toRequestDto).toList();
    }

    @Transactional
    public Map<String, Object> decideRequest(
            Long requestId,
            String decision,
            String reason,
            String originContext,
            Long supervisorId,
            String supervisorEmail
    ) {
        String normalizedDecision = decision != null ? decision.trim().toUpperCase() : "";
        if (!"APPROVED".equals(normalizedDecision) && !"REJECTED".equals(normalizedDecision)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La decisión debe ser APPROVED o REJECTED.");
        }

        RoleRequestEntity request = roleRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud de rol no encontrada."));
        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La solicitud ya fue resuelta previamente.");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        String safeReason = (reason != null && !reason.isBlank()) ? reason.trim() : "Decisión administrativa registrada";
        String safeOrigin = (originContext != null && !originContext.isBlank()) ? originContext.trim() : "ADMIN_CONSOLE";

        request.setStatus(normalizedDecision);
        request.setReviewedByUserId(supervisorId);
        request.setReviewedByEmail(supervisorEmail);
        request.setDecisionReason(safeReason);
        request.setDecidedAtUtc(now);
        roleRequestRepository.save(request);

        if ("APPROVED".equals(normalizedDecision)) {
            UserEntity targetUser = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario solicitante no encontrado."));
            targetUser.setRol(request.getRequestedRole());
            targetUser.setDiscountPercentage(discountForRole(request.getRequestedRole()));
            if (request.getInstitutionOrUniversity() != null && !request.getInstitutionOrUniversity().isBlank()) {
                targetUser.setInstitutionOrUniversity(request.getInstitutionOrUniversity());
            }
            if (request.getCareerOrId() != null && !request.getCareerOrId().isBlank()) {
                targetUser.setCareerOrId(request.getCareerOrId());
            }
            userRepository.save(targetUser);
        }

        RoleAuditLogEntity audit = roleAuditLogRepository.save(RoleAuditLogEntity.builder()
                .requestId(request.getId())
                .targetUserId(request.getUserId())
                .requestedRole(request.getRequestedRole())
                .decision(normalizedDecision)
                .supervisorId(supervisorId)
                .supervisorEmail(supervisorEmail)
                .decidedAtUtc(now)
                .originContext(safeOrigin)
                .reason(safeReason)
                .build());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("request", toRequestDto(request, audit));
        result.put("audit", toAuditDto(audit));
        result.put("message", "Solicitud " + request.getId() + " marcada como " + normalizedDecision);
        return result;
    }

    public Map<String, Object> toRequestDto(RoleRequestEntity req) {
        RoleAuditLogEntity latestAudit = roleAuditLogRepository
                .findByRequestIdOrderByDecidedAtUtcDesc(req.getId())
                .stream()
                .findFirst()
                .orElse(null);
        return toRequestDto(req, latestAudit);
    }

    private Map<String, Object> toRequestDto(RoleRequestEntity req, RoleAuditLogEntity audit) {
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("requestId", String.valueOf(req.getId()));
        dto.put("requesterName", req.getUserNombre() != null ? req.getUserNombre() : req.getUserEmail());
        dto.put("requesterEmail", req.getUserEmail());
        dto.put("requestedRole", req.getRequestedRole());
        dto.put("institutionName", req.getInstitutionOrUniversity() != null ? req.getInstitutionOrUniversity() : "");
        dto.put("affiliationCode", req.getCareerOrId() != null ? req.getCareerOrId() : "");
        dto.put("requestedAtUtc", req.getCreatedAtUtc().toString());
        dto.put("status", req.getStatus());
        dto.put("lastAudit", audit != null ? toAuditDto(audit) : null);
        return dto;
    }

    private Map<String, Object> toAuditDto(RoleAuditLogEntity audit) {
        Map<String, Object> dto = new LinkedHashMap<>();
        dto.put("auditId", "AUD-" + audit.getId());
        dto.put("supervisorName", audit.getSupervisorEmail());
        dto.put("supervisorEmail", audit.getSupervisorEmail());
        dto.put("decision", audit.getDecision());
        dto.put("decidedAtUtc", audit.getDecidedAtUtc().toString());
        dto.put("originContext", audit.getOriginContext() != null ? audit.getOriginContext() : "");
        dto.put("reason", audit.getReason() != null ? audit.getReason() : "");
        return dto;
    }

    private int discountForRole(String role) {
        return switch (role) {
            case "RESEARCHER" -> 15;
            case "STUDENT" -> 20;
            case "INSTITUTION" -> 25;
            default -> 0;
        };
    }
}
