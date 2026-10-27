// @pca:start
// @id(feature.scanner.dialog)
// @kind(component)
// @limit(lines: 375)
// @contract(composable: BarcodeScannerDialog(onProductScanned, onHeritageQrScanned, onDismiss))
// @relates(feature.scanner.model)
// @relates(feature.scanner.optical.decoder)
// @relates(feature.scanner.qr.dialog)
// @relates(core.theme)
// @desc(Modal de escaner hibrido EAN-13 y QR patrimonial con laser animado, decodificador ZXing y modo laboratorio)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.view.Surface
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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.scanner.model.HeritageQrPayload
import cl.duoc.iberomuseos.features.scanner.model.LabBarcodeOption
import cl.duoc.iberomuseos.features.scanner.model.LabQrOption
import cl.duoc.iberomuseos.features.scanner.model.ScannerType
import cl.duoc.iberomuseos.features.scanner.model.parseHeritageQr
import cl.duoc.iberomuseos.features.scanner.util.OpticalCodeDecoder

typealias LabBarcodeOption = cl.duoc.iberomuseos.features.scanner.model.LabBarcodeOption

/** Modal de escáner híbrido: códigos de barras EAN-13 y QR patrimoniales con estructura JSON (`T20` / `T-SCANNER-02`). */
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
    var scannerType by rememberSaveable { mutableStateOf(ScannerType.BARCODE_EAN13) }
    var isLabMode by remember { mutableStateOf(!hasCameraPermission) }
    var selectedBarcodeOption by remember { mutableStateOf(LabBarcodeOption.BOOK_CONSERVATION) }
    var selectedQrOption by remember { mutableStateOf(LabQrOption.PAINTING_RESTORE) }
    var inspectedQrPayload by remember { mutableStateOf<HeritageQrPayload?>(null) }
    var cameraTextureView by remember { mutableStateOf<TextureView?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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

        when (scannerType) {
            ScannerType.BARCODE_EAN13 -> {
                val targetId = selectedBarcodeOption.catalogItemId
                if (targetId == null) {
                    errorMessage = "Código EAN-13 (${selectedBarcodeOption.ean13}) no registrado en el catálogo patrimonial."
                } else {
                    onProductScanned(targetId, selectedBarcodeOption.ean13)
                    onDismiss()
                }
            }
            ScannerType.HERITAGE_QR -> {
                val result = parseHeritageQr(selectedQrOption.rawJson)
                result.onSuccess { payload ->
                    inspectedQrPayload = payload
                    onHeritageQrScanned?.invoke(payload)
                }.onFailure { err ->
                    errorMessage = err.message ?: "El código QR no cumple con el formato patrimonial requerido."
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(
                    text = if (scannerType == ScannerType.BARCODE_EAN13) "Escáner EAN-13 de Tienda" else "Escáner QR Patrimonial",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isLabMode) "Modo Laboratorio: simulación de captura sin cámara" else "Apunta la cámara al código óptico",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    FilterChip(
                        selected = scannerType == ScannerType.BARCODE_EAN13,
                        onClick = { scannerType = ScannerType.BARCODE_EAN13; errorMessage = null },
                        label = { Text("EAN-13 Tienda") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = scannerType == ScannerType.HERITAGE_QR,
                        onClick = { scannerType = ScannerType.HERITAGE_QR; errorMessage = null },
                        label = { Text("QR Patrimonial") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = !isLabMode, onClick = { isLabMode = false; errorMessage = null }, label = { Text("Cámara en vivo") })
                    FilterChip(selected = isLabMode, onClick = { isLabMode = true; errorMessage = null }, label = { Text("Modo Laboratorio") })
                }

                if (!isLabMode) {
                    if (hasCameraPermission) {
                        Box(modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium).background(Color.Black)) {
                            CameraPreview(
                                modifier = Modifier.fillMaxSize(),
                                onTextureViewCreated = { cameraTextureView = it },
                            )
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = Color.Transparent,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxSize().padding(spacing.md)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .offset(y = (laserFraction * 130).dp)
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
                                            )
                                    )
                                    if (scannerType == ScannerType.BARCODE_EAN13) {
                                        Text(
                                            text = "[  ${selectedBarcodeOption.ean13}  ]",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)).padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    } else {
                                        Box(modifier = Modifier.size(80.dp).border(1.5.dp, MaterialTheme.colorScheme.secondary))
                                        Text(
                                            text = "[ QR: JSON Patrimonial ]",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)).padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xs)) {
                            Column(modifier = Modifier.padding(spacing.md), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                Text("Se requiere permiso de cámara para escanear en vivo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Conceder permiso de cámara") }
                            }
                        }
                    }
                } else {
                    if (scannerType == ScannerType.BARCODE_EAN13) {
                        Text("Códigos EAN-13 de laboratorio:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        LabBarcodeOption.entries.forEach { option ->
                            Row(modifier = Modifier.fillMaxWidth().clickable { selectedBarcodeOption = option; errorMessage = null }.padding(vertical = spacing.xxs), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedBarcodeOption == option, onClick = { selectedBarcodeOption = option; errorMessage = null })
                                Text(text = option.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    } else {
                        Text("Códigos QR patrimoniales de laboratorio:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        LabQrOption.entries.forEach { option ->
                            Row(modifier = Modifier.fillMaxWidth().clickable { selectedQrOption = option; errorMessage = null }.padding(vertical = spacing.xxs), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedQrOption == option, onClick = { selectedQrOption = option; errorMessage = null })
                                Text(text = option.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                errorMessage?.let { error ->
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(text = error, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(spacing.sm))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { submitScan() }) {
                Text(if (isLabMode) "Simular lectura" else "Escanear código enfocado")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
    )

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

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    onTextureViewCreated: (TextureView) -> Unit = {},
) {
    var cameraDevice by remember { mutableStateOf<CameraDevice?>(null) }
    var captureSession by remember { mutableStateOf<CameraCaptureSession?>(null) }
    DisposableEffect(Unit) { onDispose { captureSession?.close(); cameraDevice?.close() } }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                onTextureViewCreated(this)
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                        val mgr = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
                        try {
                            val id = mgr.cameraIdList.firstOrNull { mgr.getCameraCharacteristics(it).get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK } ?: mgr.cameraIdList.firstOrNull() ?: return
                            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                mgr.openCamera(id, object : CameraDevice.StateCallback() {
                                    override fun onOpened(cam: CameraDevice) {
                                        cameraDevice = cam
                                        val surface = Surface(st)
                                        val req = cam.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply { addTarget(surface) }
                                        @Suppress("DEPRECATION")
                                        cam.createCaptureSession(listOf(surface), object : CameraCaptureSession.StateCallback() {
                                            override fun onConfigured(s: CameraCaptureSession) {
                                                captureSession = s
                                                runCatching { s.setRepeatingRequest(req.build(), null, null) }
                                            }
                                            override fun onConfigureFailed(s: CameraCaptureSession) {}
                                        }, null)
                                    }
                                    override fun onDisconnected(cam: CameraDevice) { cam.close() }
                                    override fun onError(cam: CameraDevice, err: Int) { cam.close() }
                                }, null)
                            }
                        } catch (_: Exception) {}
                    }
                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        captureSession?.close(); cameraDevice?.close(); return true
                    }
                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                }
            }
        },
    )
}
