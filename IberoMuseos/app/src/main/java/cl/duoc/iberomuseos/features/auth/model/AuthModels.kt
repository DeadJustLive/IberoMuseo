// @pca:start
// @id(feature.auth.model)
// @kind(model)
// @limit(lines: 90)
// @contract(models: UserRole, AuthMode, AuthFormState)
// @relates(feature.auth.state)
// @relates(feature.auth.viewmodel)
// @desc(Modelos de dominio de autenticación: rol institucional, modo login/registro y estado del formulario)
// @pca:end
package cl.duoc.iberomuseos.features.auth.model

/** Perfiles institucionales disponibles con porcentaje de descuento y beneficios asociados. */
enum class UserRole(
    val label: String,
    val discountPercentage: Int = 0,
    val badgeLabel: String,
    val benefitDescription: String,
    val isSelectableInRegister: Boolean = true,
) {
    RESEARCHER(
        label = "Investigador",
        discountPercentage = 15,
        badgeLabel = "Investigador Acreditado",
        benefitDescription = "15% de descuento en materiales de conservación y acceso exclusivo al inspector técnico del escáner QR.",
    ),
    STUDENT(
        label = "Estudiante",
        discountPercentage = 20,
        badgeLabel = "Estudiante Activo",
        benefitDescription = "20% de descuento automático en todos los cursos formativos y publicaciones técnicas.",
    ),
    INSTITUTION(
        label = "Museo / Institución",
        discountPercentage = 25,
        badgeLabel = "Institución Afiliada",
        benefitDescription = "25% de descuento preferencial en compras por volumen y comprobante institucional con RUT.",
    ),
    GENERAL(
        label = "Público General",
        discountPercentage = 0,
        badgeLabel = "Visitante",
        benefitDescription = "Acceso completo al catálogo patrimonial, mapa interactivo y podcasts sin requisitos institucionales.",
    ),
    ADMIN(
        label = "Administrador",
        discountPercentage = 0,
        badgeLabel = "Supervisor / Admin",
        benefitDescription = "Acceso en línea a la bandeja de solicitudes de rol y auditoría institucional.",
        isSelectableInRegister = false,
    ),
}

/** Modo activo de la pantalla de autenticación. */
enum class AuthMode {
    LOGIN,
    REGISTER
}

/** Estado inmutable de los campos y errores de validación del formulario de autenticación dinámico. */
data class AuthFormState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val email: String = "f.campos@museos.cl",
    val password: String = "",
    val confirmPassword: String = "",
    val selectedRole: UserRole = UserRole.GENERAL,
    val institutionOrUniversity: String = "",
    val careerOrId: String = "",
    val acceptedSyntheticLaw: Boolean = true,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val institutionOrUniversityError: String? = null,
    val careerOrIdError: String? = null,
    val lawError: String? = null,
    val submitErrorBanner: String? = null,
)
