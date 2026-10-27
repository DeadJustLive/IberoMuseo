// @pca:start
// @id(feature.auth.model)
// @kind(model)
// @limit(lines: 70)
// @contract(models: UserRole, AuthMode, AuthFormState)
// @relates(feature.auth.state)
// @relates(feature.auth.viewmodel)
// @desc(Modelos de dominio de autenticación: rol institucional, modo login/registro y estado del formulario)
// @pca:end
package cl.duoc.iberomuseos.features.auth.model

/** Perfiles institucionales disponibles para registro en el entorno de laboratorio. */
enum class UserRole(val label: String) {
    RESEARCHER("Investigador"),
    STUDENT("Estudiante"),
    INSTITUTION("Museo / Institución"),
    GENERAL("Público General")
}

/** Modo activo de la pantalla de autenticación. */
enum class AuthMode {
    LOGIN,
    REGISTER
}

/** Estado inmutable de los campos y errores de validación del formulario de autenticación. */
data class AuthFormState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val email: String = "f.campos@museos.cl",
    val password: String = "",
    val confirmPassword: String = "",
    val selectedRole: UserRole = UserRole.RESEARCHER,
    val acceptedSyntheticLaw: Boolean = true,
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val lawError: String? = null,
    val submitErrorBanner: String? = null,
)
