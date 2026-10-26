// @pca:start
// @id(feature.scanner.dialog)
// @kind(component)
// @limit(lines: 195)
// @contract(composable: BarcodeScannerDialog, LabBarcodeOption)
// @relates(core.theme)
// @desc(Modal de escaner de camara y laboratorio EAN-13 T20 con visor optico, reticula y validacion)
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import cl.duoc.iberomuseos.core.theme.spacing

enum class LabBarcodeOption(val ean13: String, val label: String, val catalogItemId: String?) {
    JAPANESE_PAPER("7800000002012", "EAN-13 Papel Japón · 7800000002012", "material-001"),
    MUSEOGRAPHY_COURSE("7800000001015", "EAN-13 Curso Museografía · 7800000001015", "course-001"),
    BOOK_CONSERVATION("9789561234567", "EAN-13 Libro Conservación · 9789561234567", "publication-002"),
    KIT_RESTORATION("7804567890123", "EAN-13 Kit Restauración · 7804567890123", "material-002"),
    INVALID_CODE("0009998887776", "Código inválido / no encontrado · 0009998887776", null),
}

/** Modal de escáner óptico con cámara en vivo Camera2 y modo laboratorio EAN-13 (`T20` / `US-14`). */
@Composable
fun BarcodeScannerDialog(
    onProductScanned: (catalogItemId: String, ean13: String) -> Unit = { _, _ -> },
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
    var selectedOption by remember { mutableStateOf(LabBarcodeOption.BOOK_CONSERVATION) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun submitScan() {
        val targetId = selectedOption.catalogItemId
        if (targetId == null) {
            errorMessage = "Código EAN-13 (${selectedOption.ean13}) no registrado en el catálogo patrimonial."
        } else {
            onProductScanned(targetId, selectedOption.ean13)
            onDismiss()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text("Escáner de Códigos de Barra", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(if (isLabMode) "Modo Laboratorio: simulación de códigos EAN-13" else "Apunta la cámara al código EAN-13 / ISBN del producto", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(selected = !isLabMode, onClick = { isLabMode = false; errorMessage = null }, label = { Text("Cámara en vivo") })
                    FilterChip(selected = isLabMode, onClick = { isLabMode = true; errorMessage = null }, label = { Text("Modo Laboratorio") })
                }
                if (!isLabMode) {
                    if (hasCameraPermission) {
                        Box(modifier = Modifier.fillMaxWidth().height(180.dp).clip(MaterialTheme.shapes.medium).background(Color.Black)) {
                            CameraPreview(modifier = Modifier.fillMaxSize())
                            Surface(shape = MaterialTheme.shapes.medium, color = Color.Transparent, border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxSize().padding(spacing.md)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.error))
                                    Text(
                                        text = "[  ${selectedOption.ean13}  ]",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)).padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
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
                    Text("Códigos de prueba de laboratorio:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    LabBarcodeOption.entries.forEach { option ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { selectedOption = option; errorMessage = null }.padding(vertical = spacing.xxs), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedOption == option, onClick = { selectedOption = option; errorMessage = null })
                            Text(text = option.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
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
        confirmButton = { Button(onClick = { submitScan() }) { Text(if (isLabMode) "Simular lectura" else "Escanear código enfocado") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = MaterialTheme.colorScheme.onSurfaceVariant) } },
    )
}

@Composable
private fun CameraPreview(modifier: Modifier = Modifier) {
    var cameraDevice by remember { mutableStateOf<CameraDevice?>(null) }
    var captureSession by remember { mutableStateOf<CameraCaptureSession?>(null) }
    DisposableEffect(Unit) { onDispose { captureSession?.close(); cameraDevice?.close() } }
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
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
