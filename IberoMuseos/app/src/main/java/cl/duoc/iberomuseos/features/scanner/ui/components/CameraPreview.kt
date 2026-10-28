// @pca:start
// @id(feature.scanner.camerapreview)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: CameraPreview(onTextureViewCreated, modifier))
// @relates(core.theme)
// @desc(Componente de vista previa de camara Camera2 TextureView para Compose)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

@Composable
fun CameraPreview(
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
