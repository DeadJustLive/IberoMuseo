// @pca:start
// @id(feature.checkout.gatewaywebview)
// @kind(component)
// @limit(lines: 215)
// @contract(composable: CheckoutGatewayWebView(state, onPaymentSuccess, onPaymentError, onCancel))
// @relates(feature.checkout.state)
// @relates(feature.checkout.flowtestcardsbottomsheet)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(WebView embebido full-height para Flow.cl con botón flotante y modal de tarjetas de prueba Chile)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui.components

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CheckoutGatewayWebView(
    state: CheckoutUiState.GatewayWebView,
    onPaymentSuccess: () -> Unit,
    onPaymentError: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCardsSheet by rememberSaveable { mutableStateOf(false) }
    var isPageLoading by remember { mutableStateOf(true) }
    var handledResult by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = webViewRef?.canGoBack() == true) {
        webViewRef?.goBack()
    }

    LaunchedEffect(state.checkoutUrl) {
        kotlinx.coroutines.delay(8000L)
        isPageLoading = false
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.secondaryContainer,
            tonalElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.sm, vertical = spacing.xxs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pasarela Flow · ${state.orderCode}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                TextButton(onClick = onCancel) {
                    Text("Cancelar", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewRef = this
                        CookieManager.getInstance().setAcceptCookie(true)
                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.setSupportZoom(true)
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        webViewClient = object : WebViewClient() {
                            private fun checkReturnUrl(url: String?): Boolean {
                                val u = url ?: return false
                                if (handledResult) return false
                                if (u.contains("/pago/exito")) {
                                    handledResult = true
                                    onPaymentSuccess()
                                    return true
                                }
                                if (u.contains("/pago/error")) {
                                    handledResult = true
                                    onPaymentError("Pago cancelado o rechazado en la pasarela.")
                                    return true
                                }
                                return false
                            }

                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean =
                                checkReturnUrl(request?.url?.toString())

                            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                                if (request?.isForMainFrame == true && !handledResult) {
                                    isPageLoading = false
                                    handledResult = true
                                    onPaymentError("No se pudo conectar con la pasarela de pagos.")
                                }
                            }

                            override fun onPageCommitVisible(view: WebView?, url: String?) {
                                super.onPageCommitVisible(view, url)
                                isPageLoading = false
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isPageLoading = false
                                checkReturnUrl(url)
                            }
                        }
                        loadUrl(state.checkoutUrl)
                    }
                },
            )

            androidx.compose.animation.AnimatedVisibility(visible = isPageLoading, exit = fadeOut()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(spacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Conectando con la pasarela segura...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Preparando formulario de pago Flow.cl (${state.orderCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                shadowElevation = 6.dp,
                onClick = { showCardsSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(spacing.md)
                    .size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = MuseoIcons.ShieldLock,
                        contentDescription = "Ver credenciales de prueba Flow Chile",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }

    if (showCardsSheet) {
        FlowTestCardsBottomSheet(onDismiss = { showCardsSheet = false })
    }
}
