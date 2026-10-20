// @pca:start
// @id(feature.checkout.model)
// @kind(model)
// @limit(lines: 70)
// @contract(models: PaymentMethod)
// @desc(Modelos de dominio y medios de pago para pasarela de checkout T16-01)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.model

/**
 * Medios de pago disponibles en la pasarela institucional IberoMuseos (US-10).
 */
enum class PaymentMethod(
    val id: String,
    val title: String,
    val subtitle: String,
) {
    WEBPAY(
        id = "WEBPAY",
        title = "Webpay Plus / Tarjeta Débito o Crédito",
        subtitle = "Procesamiento instantáneo seguro",
    ),
    TRANSFER(
        id = "TRANSFER",
        title = "Transferencia Institucional",
        subtitle = "Banco Estado / Cuenta Museológica",
    ),
    ACADEMIC(
        id = "ACADEMIC",
        title = "Convenio Académico Iberoamericano",
        subtitle = "Orden de compra institucional",
    ),
}
