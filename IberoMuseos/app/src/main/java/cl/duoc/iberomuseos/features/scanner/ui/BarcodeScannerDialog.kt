// @pca:start
// @id(feature.scanner.dialog)
// @kind(component)
// @limit(lines: 420)
// @contract(composable: BarcodeScannerDialog(onProductScanned, onHeritageQrScanned, onDismiss))
// @relates(feature.scanner.model)
// @relates(feature.scanner.optical.decoder)
// @relates(feature.scanner.qr.dialog)
// @relates(feature.scanner.camerapreview)
// @relates(core.theme)
// @desc(Modal de escaner universal expansivo con auto-deteccion EAN-13 y QR, laser animado y decodificador ZXing)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.view.TextureView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.scanner.model.HeritageQrPayload
import cl.duoc.iberomuseos.features.scanner.model.LabBarcodeOption
import cl.duoc.iberomuseos.features.scanner.model.LabQrOption
import cl.duoc.iberomuseos.features.scanner.model.parseHeritageQr
import cl.duoc.iberomuseos.features.scanner.ui.components.CameraPreview
import cl.duoc.iberomuseos.features.scanner.ui.components.ScannerLabModePanel
import cl.duoc.iberomuseos.features.scanner.util.OpticalCodeDecoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

typealias LabBarcodeOption = cl.duoc.iberomuseos.features.scanner.model.LabBarcodeOption

/** Modal de escáner universal expansivo con auto-detección óptica: EAN-13 y QR JSON (`T20` / `T-SCANNER-03`). */
@Composable
fun BarcodeScannerDialog(
    onProductScanned: (catalogItemId: String, ean13: String) -> Unit = { _, _ -> },
    onHeritageQrScanned: ((HeritageQrPayload) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    var isLabMode by remember { mutableStateOf(!hasCameraPermission) }
    var selectedScanPresetType by rememberSaveable { mutableIntStateOf(0) } // 0 = Barcode, 1 = QR
    var selectedBarcodeOption by remember { mutableStateOf(LabBarcodeOption.BOOK_CONSERVATION) }
    var selectedQrOption by remember { mutableStateOf(LabQrOption.PAINTING_RESTORE) }
    var inspectedQrPayload by remember { mutableStateOf<HeritageQrPayload?>(null) }
    var cameraTextureView by remember { mutableStateOf<TextureView?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isProcessingScan by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "scanner_laser")
    val laserFraction by infiniteTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "laser_y",
    )

    fun handleDecodedText(rawText: String) {
        val trimmed = rawText.trim()
        val qrResult = parseHeritageQr(trimmed)
        if (qrResult.isSuccess) {
            val payload = qrResult.getOrNull()!!
            inspectedQrPayload = payload
            onHeritageQrScanned?.invoke(payload)
            return
        }

        val matchedLab = LabBarcodeOption.entries.firstOrNull { it.ean13 == trimmed }
        if (matchedLab != null) {
            val targetId = matchedLab.catalogItemId
            if (targetId != null) {
                onProductScanned(targetId, trimmed)
                onDismiss()
            } else {
                errorMessage = "Código EAN-13 ($trimmed) reconocido pero no disponible en catálogo."
            }
            return
        }

        if (trimmed.all { it.isDigit() } && trimmed.length in 8..14) {
            onProductScanned("MAT-001", trimmed)
            onDismiss()
            return
        }

        errorMessage = "Código leído: '$trimmed', pero no corresponde a un formato reconocido."
    }

    // Bucle continuo de auto-detección estilo Google Lens (350 ms por ciclo en hilo secundario)
    LaunchedEffect(isLabMode, hasCameraPermission, cameraTextureView) {
        if (isLabMode || !hasCameraPermission) return@LaunchedEffect
        while (isActive) {
            delay(350L)
            if (isProcessingScan || inspectedQrPayload != null) continue
            val tv = cameraTextureView ?: continue
            val bitmap = tv.bitmap ?: continue
            val decoded = withContext(Dispatchers.Default) {
                OpticalCodeDecoder.decodeBitmap(bitmap)
            }
            if (decoded != null && !isProcessingScan && inspectedQrPayload == null) {
                isProcessingScan = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                handleDecodedText(decoded)
                delay(1200L)
                isProcessingScan = false
            }
        }
    }

    fun submitScan() {
        if (!isLabMode) {
            val tv = cameraTextureView
            val bitmap = tv?.bitmap
            if (bitmap != null) {
                val decoded = OpticalCodeDecoder.decodeBitmap(bitmap)
                if (decoded != null) {
                    handleDecodedText(decoded)
                } else {
                    errorMessage = "No se detectó código en el encuadre. Apunta bien al código de barra o QR, o prueba el Modo Laboratorio."
                }
            } else {
                errorMessage = "Cámara inicializando o no disponible para captura. Usa el Modo Laboratorio para pruebas."
            }
            return
        }

        if (selectedScanPresetType == 0) {
            val targetId = selectedBarcodeOption.catalogItemId
            if (targetId == null) {
                errorMessage = "Código EAN-13 (${selectedBarcodeOption.ean13}) no registrado en el catálogo patrimonial."
            } else {
                onProductScanned(targetId, selectedBarcodeOption.ean13)
                onDismiss()
            }
        } else {
            val result = parseHeritageQr(selectedQrOption.rawJson)
            result.onSuccess { payload ->
                inspectedQrPayload = payload
                onHeritageQrScanned?.invoke(payload)
            }.onFailure { err ->
                errorMessage = err.message ?: "El código QR no cumple con el formato patrimonial requerido."
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
                .padding(vertical = spacing.xs),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                // Header con botón de cierre
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Escáner Óptico Universal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = if (isLabMode) "Modo Laboratorio: simulación de códigos" else "Detección automática de códigos de barra EAN-13 y QR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar escáner")
                    }
                }

                // Selector de Cámara en Vivo vs Modo Laboratorio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    FilterChip(
                        selected = !isLabMode,
                        onClick = { isLabMode = false; errorMessage = null },
                        label = { Text("Cámara en vivo") },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = isLabMode,
                        onClick = { isLabMode = true; errorMessage = null },
                        label = { Text("Modo Laboratorio") },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Área principal de visión (expansiva)
                if (!isLabMode) {
                    if (hasCameraPermission) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(MaterialTheme.shapes.large)
                                .background(Color.Black),
                        ) {
                            CameraPreview(
                                modifier = Modifier.fillMaxSize(),
                                onTextureViewCreated = { cameraTextureView = it },
                            )
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = Color.Transparent,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(spacing.md),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .offset(y = (laserFraction * 180).dp)
                                            .height(3.dp)
                                            .background(
                                                brush = Brush.horizontalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        MaterialTheme.colorScheme.primary,
                                                        Color.White,
                                                        MaterialTheme.colorScheme.primary,
                                                        Color.Transparent,
                                                    )
                                                ),
                                                shape = CircleShape,
                                            ),
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = spacing.sm),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isProcessingScan) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary),
                                            )
                                            Text(
                                                text = if (isProcessingScan) "✓ ¡Código detectado!" else "⚡ Google Lens: Auto-detección activa",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = FontFamily.Monospace,
                                                color = if (isProcessingScan) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(spacing.lg),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    "Se requiere permiso de cámara para escanear en vivo.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(spacing.sm))
                                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                    Text("Conceder permiso de cámara")
                                }
                            }
                        }
                    }
                } else {
                    ScannerLabModePanel(
                        selectedScanPresetType = selectedScanPresetType,
                        selectedBarcodeOption = selectedBarcodeOption,
                        selectedQrOption = selectedQrOption,
                        onSelectBarcode = { option ->
                            selectedBarcodeOption = option
                            selectedScanPresetType = 0
                            errorMessage = null
                        },
                        onSelectQr = { option ->
                            selectedQrOption = option
                            selectedScanPresetType = 1
                            errorMessage = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }

                // Error feedback
                errorMessage?.let { error ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(spacing.sm),
                        )
                    }
                }

                // Botones de acción inferiores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cerrar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Button(
                        onClick = { submitScan() },
                        enabled = !isProcessingScan,
                    ) {
                        Text(if (isLabMode) "Simular código seleccionado" else "Forzar captura manual")
                    }
                }
            }
        }
    }

    inspectedQrPayload?.let { payload ->
        HeritageQrResultDialog(
            payload = payload,
            onOpenCatalogItem = { catalogItemId ->
                onProductScanned(catalogItemId, "QR-${payload.inventoryId}")
                onDismiss()
            },
            onDismiss = { inspectedQrPayload = null },
        )
    }
}
