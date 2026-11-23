package cl.duoc.iberomuseos.identity.service;

import cl.duoc.iberomuseos.identity.model.RoleAuditLogEntity;
import cl.duoc.iberomuseos.identity.model.RoleRequestEntity;
import cl.duoc.iberomuseos.identity.model.UserEntity;
import cl.duoc.iberomuseos.identity.repository.RoleAuditLogRepository;
import cl.duoc.iberomuseos.identity.repository.RoleRequestRepository;
import cl.duoc.iberomuseos.identity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleRequestServiceTest {

    @Mock
    private RoleRequestRepository roleRequestRepository;

    @Mock
    private RoleAuditLogRepository roleAuditLogRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RoleRequestService roleRequestService;

    @Test
    void decideRequestApprovedPromotesUserAndWritesAudit() {
        RoleRequestEntity req = RoleRequestEntity.builder()
                .id(10L)
                .userId(2L)
                .userEmail("c.rojas@duocuc.cl")
                .userNombre("Camila")
                .currentRole("GENERAL")
                .requestedRole("STUDENT")
                .status("PENDING")
                .institutionOrUniversity("Duoc UC")
                .careerOrId("MAT-2026")
                .createdAtUtc(LocalDateTime.now())
                .build();
        UserEntity user = UserEntity.builder()
                .id(2L)
                .email("c.rojas@duocuc.cl")
                .rol("GENERAL")
                .discountPercentage(0)
                .build();

        when(roleRequestRepository.findById(10L)).thenReturn(Optional.of(req));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(roleRequestRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(roleAuditLogRepository.save(any())).thenAnswer(i -> {
            RoleAuditLogEntity a = i.getArgument(0);
            a.setId(99L);
            return a;
        });

        var result = roleRequestService.decideRequest(10L, "APPROVED", "Credencial verificada", "IP:127.0.0.1", 1L, "admin@iberomuseos.cl");

        assertEquals("STUDENT", user.getRol());
        assertEquals(20, user.getDiscountPercentage());
        assertNotNull(result.get("audit"));
        verify(roleAuditLogRepository, times(1)).save(any(RoleAuditLogEntity.class));
    }

    @Test
    void decideRequestThrowsConflictWhenAlreadyResolved() {
        RoleRequestEntity resolved = RoleRequestEntity.builder()
                .id(11L)
                .status("APPROVED")
                .build();
        when(roleRequestRepository.findById(11L)).thenReturn(Optional.of(resolved));

        assertThrows(ResponseStatusException.class, () ->
                roleRequestService.decideRequest(11L, "REJECTED", "Duplicada", "IP:127.0.0.1", 1L, "admin@iberomuseos.cl"));
    }
}
