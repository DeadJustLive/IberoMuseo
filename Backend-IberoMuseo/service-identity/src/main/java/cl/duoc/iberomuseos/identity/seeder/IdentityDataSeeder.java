package cl.duoc.iberomuseos.identity.seeder;

import cl.duoc.iberomuseos.identity.model.RoleEntity;
import cl.duoc.iberomuseos.identity.model.RoleRequestEntity;
import cl.duoc.iberomuseos.identity.model.UserEntity;
import cl.duoc.iberomuseos.identity.repository.RoleRepository;
import cl.duoc.iberomuseos.identity.repository.RoleRequestRepository;
import cl.duoc.iberomuseos.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class IdentityDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoleRequestRepository roleRequestRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {
        seedRoles();
        seedUsers();
        seedRoleRequests();
    }

    private void seedRoles() {
        List<RoleEntity> roles = List.of(
                new RoleEntity("RESEARCHER", "Investigador Acreditado", 15, "CATALOG_VIEW,QR_INSPECTOR,ORDER_CREATE,DISCOUNT_15"),
                new RoleEntity("STUDENT", "Estudiante Activo", 20, "CATALOG_VIEW,COURSES_DISCOUNT,ORDER_CREATE,DISCOUNT_20"),
                new RoleEntity("INSTITUTION", "Museo / Institución Afiliada", 25, "CATALOG_VIEW,BULK_ORDER,ORDER_CREATE,DISCOUNT_25"),
                new RoleEntity("GENERAL", "Público General", 0, "CATALOG_VIEW,MAP_VIEW,ORDER_CREATE"),
                new RoleEntity("ADMIN", "Administrador / Supervisor", 0, "ROLE_REQUESTS_REVIEW,AUDIT_VIEW,CATALOG_VIEW,MAP_VIEW"),
                new RoleEntity("SUPERVISOR", "Supervisor de Roles", 0, "ROLE_REQUESTS_REVIEW,AUDIT_VIEW")
        );
        for (RoleEntity role : roles) {
            if (roleRepository.findById(role.getId()).isEmpty()) {
                roleRepository.save(role);
            }
        }
    }

    private void seedUsers() {
        log.info("Verificando usuarios sintéticos de IberoMuseos...");
        String hashDefault = passwordEncoder.encode("Ibero2026!");

        List<UserEntity> seeds = List.of(
                    UserEntity.builder()
                            .nombre("Fernanda")
                            .apellidos("Campos")
                            .rut("17.654.321-8")
                            .email("f.campos@museos.cl")
                            .passwordHash(hashDefault)
                            .telefono("+56 9 8111 2233")
                            .calle("Av. Libertador Bernardo O'Higgins 651")
                            .departamento("Oficina 304")
                            .region("Metropolitana de Santiago")
                            .comuna("Santiago")
                            .rol("RESEARCHER")
                            .institutionOrUniversity("Centro Nacional de Conservación y Restauración")
                            .careerOrId("ORCID-0000-0002-1825-0097")
                            .discountPercentage(15)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build(),

                    UserEntity.builder()
                            .nombre("Matías")
                            .apellidos("Retamal")
                            .rut("19.222.333-4")
                            .email("matiasretamalbarrera.45@gmail.com")
                            .passwordHash(hashDefault)
                            .telefono("+56 9 7222 3344")
                            .calle("Av. Antonio Varas 666")
                            .departamento("")
                            .region("Metropolitana de Santiago")
                            .comuna("Providencia")
                            .rol("STUDENT")
                            .institutionOrUniversity("Duoc UC")
                            .careerOrId("MAT-2026-DSY1105")
                            .discountPercentage(20)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build(),

                    UserEntity.builder()
                            .nombre("Matías")
                            .apellidos("Retamal")
                            .rut("19.222.333-4")
                            .email("estudiante@duocuc.cl")
                            .passwordHash(hashDefault)
                            .telefono("+56 9 7222 3344")
                            .calle("Av. Antonio Varas 666")
                            .departamento("")
                            .region("Metropolitana de Santiago")
                            .comuna("Providencia")
                            .rol("STUDENT")
                            .institutionOrUniversity("Duoc UC")
                            .careerOrId("MAT-2026-DSY1105")
                            .discountPercentage(20)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build(),

                    UserEntity.builder()
                            .nombre("Museo")
                            .apellidos("Histórico Nacional")
                            .rut("60.901.000-K")
                            .email("institucion@iberomuseos.cl")
                            .passwordHash(hashDefault)
                            .telefono("+56 2 2411 7000")
                            .calle("Plaza de Armas 951")
                            .departamento("Dirección")
                            .region("Metropolitana de Santiago")
                            .comuna("Santiago")
                            .rol("INSTITUTION")
                            .institutionOrUniversity("Museo Histórico Nacional")
                            .careerOrId("60.901.000-K")
                            .discountPercentage(25)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build(),

                    UserEntity.builder()
                            .nombre("Anaís")
                            .apellidos("Jorquera")
                            .rut("18.444.555-6")
                            .email("visitante@iberomuseos.cl")
                            .passwordHash(hashDefault)
                            .telefono("+56 9 6333 4455")
                            .calle("Calle Valparaíso 450")
                            .departamento("Depto 12")
                            .region("Valparaíso")
                            .comuna("Viña del Mar")
                            .rol("GENERAL")
                            .institutionOrUniversity("")
                            .careerOrId("")
                            .discountPercentage(0)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build(),

                    UserEntity.builder()
                            .nombre("Visitante")
                            .apellidos("IberoMuseos")
                            .rut("18.000.111-2")
                            .email("visitante@museos.cl")
                            .passwordHash(hashDefault)
                            .telefono("+56 9 6000 1122")
                            .calle("Alameda 651")
                            .departamento("")
                            .region("Metropolitana de Santiago")
                            .comuna("Santiago")
                            .rol("GENERAL")
                            .institutionOrUniversity("")
                            .careerOrId("")
                            .discountPercentage(0)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build(),

                    UserEntity.builder()
                            .nombre("Supervisor")
                            .apellidos("IberoMuseos")
                            .rut("15.999.888-7")
                            .email("admin@iberomuseos.cl")
                            .passwordHash(passwordEncoder.encode("Admin2026!"))
                            .telefono("+56 2 2411 7001")
                            .calle("Plaza de Armas 951")
                            .departamento("Supervisión")
                            .region("Metropolitana de Santiago")
                            .comuna("Santiago")
                            .rol("ADMIN")
                            .institutionOrUniversity("IberoMuseos Central")
                            .careerOrId("SUP-001")
                            .discountPercentage(0)
                            .estado("ACTIVO")
                            .createdAt(LocalDateTime.now())
                            .ultimoAcceso(LocalDateTime.now())
                            .build()
        );

        for (UserEntity seed : seeds) {
            if (userRepository.findByEmailIgnoreCase(seed.getEmail()).isEmpty()) {
                userRepository.save(seed);
            }
        }
    }

    private void seedRoleRequests() {
        if (roleRequestRepository.count() > 0) return;
        log.info("Sembrando 5 solicitudes de rol pendientes de ejemplo...");
        String hashDefault = passwordEncoder.encode("Ibero2026!");
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        record DemoReq(String nombre, String apellidos, String email, String requestedRole, String institution, String code, String justification, int hoursAgo) {}
        List<DemoReq> demoRequests = List.of(
                new DemoReq("Camila", "Rojas", "c.rojas@duocuc.cl", "STUDENT", "Duoc UC", "MAT-2026114", "Estudiante de Restauración Patrimonial", 6),
                new DemoReq("Rodrigo", "Mena", "r.mena@cncr.cl", "RESEARCHER", "Centro Nacional de Conservación (CNCR)", "ORCID-0000-0002-1825", "Investigador visitante en catalogación", 4),
                new DemoReq("Museo", "Arte Precolombino", "curaduria@precolombino.cl", "INSTITUTION", "Museo Chileno de Arte Precolombino", "65.432.198-K", "Convenio de compras institucionales", 3),
                new DemoReq("Valentina", "Soto", "v.soto@uchile.cl", "STUDENT", "Universidad de Chile", "ART-2026-889", "Magíster en Historia del Arte", 2),
                new DemoReq("Javier", "Paredes", "j.paredes@icom.cl", "RESEARCHER", "ICOM Chile", "ICOM-CL-4410", "Especialista en conservación preventiva", 1)
        );

        for (DemoReq req : demoRequests) {
            UserEntity applicant = userRepository.findByEmailIgnoreCase(req.email()).orElseGet(() ->
                    userRepository.save(UserEntity.builder()
                            .nombre(req.nombre())
                            .apellidos(req.apellidos())
                            .email(req.email())
                            .passwordHash(hashDefault)
                            .rol("GENERAL")
                            .institutionOrUniversity(req.institution())
                            .careerOrId(req.code())
                            .discountPercentage(0)
                            .estado("ACTIVO")
                            .createdAt(now.minusHours(req.hoursAgo()))
                            .ultimoAcceso(now.minusHours(req.hoursAgo()))
                            .build())
            );
            roleRequestRepository.save(RoleRequestEntity.builder()
                    .userId(applicant.getId())
                    .userEmail(applicant.getEmail())
                    .userNombre(req.nombre() + " " + req.apellidos())
                    .currentRole("GENERAL")
                    .requestedRole(req.requestedRole())
                    .status("PENDING")
                    .institutionOrUniversity(req.institution())
                    .careerOrId(req.code())
                    .justification(req.justification())
                    .originContext("MOBILE_REGISTER")
                    .createdAtUtc(now.minusHours(req.hoursAgo()))
                    .build());
        }
    }
}
