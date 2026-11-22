// @pca:start
// @id(feature.checkout.flowtestcredentials)
// @kind(model)
// @limit(lines: 50)
// @contract(object: FlowTestCredentials)
// @desc(Credenciales de prueba oficiales de Flow.cl para Chile (Crédito y simulación bancaria))
// @pca:end
package cl.duoc.iberomuseos.features.checkout.model

data class FlowTestField(
    val label: String,
    val displayValue: String,
    val copyValue: String = displayValue,
)

object FlowTestCredentials {
    val chileCreditCard: List<FlowTestField> = listOf(
        FlowTestField("N° Tarjeta (Crédito)", "4051 8856 0044 6623", "4051885600446623"),
        FlowTestField("Caducidad", "11/27", "11/27"),
        FlowTestField("Caducidad (sin /)", "1127", "1127"),
        FlowTestField("CVV", "123", "123"),
    )

    val chileBankSimulation: List<FlowTestField> = listOf(
        FlowTestField("RUT (con guion)", "11111111-1", "11111111-1"),
        FlowTestField("RUT (sin guion)", "111111111", "111111111"),
        FlowTestField("Clave", "123", "123"),
    )
}
