// @pca:start
// @id(feature.scanner.optical.decoder)
// @kind(util)
// @limit(lines: 70)
// @contract(util: OpticalCodeDecoder.decodeBitmap(bitmap))
// @relates(feature.scanner.model)
// @desc(Decodificador optico nativo ZXing offline para codigos QR y barras EAN-13 desde fotogramas de camara)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.util

import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer

object OpticalCodeDecoder {
    private val reader = MultiFormatReader().apply {
        val hints = mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.QR_CODE,
                BarcodeFormat.EAN_13,
                BarcodeFormat.EAN_8,
                BarcodeFormat.CODE_128,
            ),
            DecodeHintType.TRY_HARDER to true,
        )
        setHints(hints)
    }

    /**
     * Decodifica un código óptico (QR o EAN) a partir de un [Bitmap] capturado por la cámara TextureView.
     * Retorna el texto plano contenido en el código o null si no se detectó ninguno en el fotograma.
     */
    fun decodeBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val source = RGBLuminanceSource(width, height, pixels)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
        return try {
            val result = reader.decodeWithState(binaryBitmap)
            result.text
        } catch (_: Exception) {
            null
        } finally {
            reader.reset()
        }
    }
}
