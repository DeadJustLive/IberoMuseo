// @pca:start
// @id(backend.payment.flowSimulatorPageController)
// @kind(controller)
// @limit(lines: 100)
// @contract(simulatorCheckoutPage, paymentSuccessPage, paymentErrorPage)
// @relates(backend.payment.flowWebhookController)
// @desc(Paginas HTML ligeras para el simulador local de Flow y retorno movil sin 404)
// @pca:end
package cl.duoc.iberomuseos.payment.flow.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pago")
public class FlowSimulatorPageController {

    private static String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    @GetMapping(value = "/flow-gateway", produces = MediaType.TEXT_HTML_VALUE)
    public String simulatorCheckoutPage(
            @RequestParam(defaultValue = "") String token,
            @RequestParam(defaultValue = "") String orderId,
            @RequestParam(defaultValue = "0") long amount,
            @RequestParam(defaultValue = "") String email
    ) {
        return """
                <!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
                <title>Flow Sandbox - IberoMuseos</title>
                <style>body{font-family:sans-serif;background:#161A37;color:#F4EFE6;margin:0;padding:24px}
                .card{max-width:420px;margin:24px auto;background:#22274A;border:1px solid #B89C6B;border-radius:14px;padding:20px}
                h2{color:#B89C6B;margin-top:0} .btn{display:block;width:100%%;padding:12px;border:0;border-radius:8px;font-weight:bold;margin-top:10px;cursor:pointer;text-align:center;text-decoration:none}
                .ok{background:#2E7D32;color:#fff} .err{background:#B71C1C;color:#fff}</style></head>
                <body><div class="card"><h2>Simulador Flow.cl (Demo)</h2>
                <p><b>Orden:</b> %s<br><b>Monto:</b> $%d CLP<br><b>Correo:</b> %s</p>
                <form method="post" action="/api/v1/payments/flow/return">
                  <input type="hidden" name="token" value="%s"/>
                  <input type="hidden" name="orderId" value="%s"/>
                  <button class="btn ok" type="submit">Confirmar Pago Simulado</button>
                </form>
                <a class="btn err" href="/pago/error?reason=user_cancelled&orderId=%s">Cancelar / Simular Rechazo</a>
                </div></body></html>
                """.formatted(esc(orderId), amount, esc(email), esc(token), esc(orderId), esc(orderId));
    }

    @GetMapping(value = "/exito", produces = MediaType.TEXT_HTML_VALUE)
    public String paymentSuccessPage(@RequestParam(defaultValue = "") String orderId, @RequestParam(defaultValue = "0") long total) {
        return "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head>"
                + "<body style=\"font-family:sans-serif;background:#161A37;color:#F4EFE6;padding:24px;text-align:center\">"
                + "<h2 style=\"color:#66BB6A\">Pago Confirmado</h2><p>Orden: <b>" + esc(orderId) + "</b></p>"
                + "<p>Monto: $" + total + " CLP</p><p>Ya puedes volver a la app IberoMuseos.</p></body></html>";
    }

    @GetMapping(value = "/error", produces = MediaType.TEXT_HTML_VALUE)
    public String paymentErrorPage(@RequestParam(defaultValue = "cancelled") String reason, @RequestParam(defaultValue = "") String orderId) {
        return "<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head>"
                + "<body style=\"font-family:sans-serif;background:#161A37;color:#F4EFE6;padding:24px;text-align:center\">"
                + "<h2 style=\"color:#EF5350\">Pago No Completado</h2><p>Orden: <b>" + esc(orderId) + "</b></p>"
                + "<p>Motivo: " + esc(reason) + "</p><p>Ya puedes volver a la app IberoMuseos.</p></body></html>";
    }
}
