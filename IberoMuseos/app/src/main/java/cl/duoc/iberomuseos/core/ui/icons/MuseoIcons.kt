// @pca:start
// @id(core.ui.icons)
// @kind(component)
// @limit(lines: 180)
// @contract(icons: Cart, CloudOffline, Museum, VirtualCourse, PhysicalPackage, BookPublication, ConservationBrush, BarcodeScanner, FilterSliders, OrdersReceipt, TruckShipping, ShieldLock, WarningTriangle, CheckCircle, Trash, Refresh, BugDebug, Compass, TargetCenter, ZoomIn, ZoomOut, Globe, ShareNodes, Play, Pause, Podcast)
// @relates(core.ui.domainicons)
// @desc(Biblioteca central de iconos vectoriales SVG de diseño geométrico IberoMuseos sin emojis)
// @pca:end
package cl.duoc.iberomuseos.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

/**
 * Biblioteca de iconos vectoriales SVG nativos (`ImageVector`) con diseño geométrico uniforme.
 */
object MuseoIcons {

    internal fun buildIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = PathBuilder().apply(block).nodes,
            fill = SolidColor(Color.Transparent),
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()

    val Cart: ImageVector by lazy {
        buildIcon("Cart") {
            moveTo(3f, 4f); lineTo(5.5f, 4f); lineTo(8.2f, 15f); lineTo(18.5f, 15f); lineTo(20.5f, 7f); lineTo(6.5f, 7f)
            moveTo(9f, 19.5f); lineTo(9.1f, 19.5f)
            moveTo(17.5f, 19.5f); lineTo(17.6f, 19.5f)
            moveTo(8f, 18.5f); lineTo(10f, 18.5f); lineTo(10f, 20.5f); lineTo(8f, 20.5f); close()
            moveTo(16.5f, 18.5f); lineTo(18.5f, 18.5f); lineTo(18.5f, 20.5f); lineTo(16.5f, 20.5f); close()
        }
    }

    val CloudOffline: ImageVector by lazy {
        buildIcon("CloudOffline") {
            moveTo(3f, 3f); lineTo(21f, 21f)
            moveTo(6.5f, 18f); lineTo(17f, 18f)
            moveTo(5f, 14f); lineTo(3.5f, 15.5f); lineTo(5f, 18f); lineTo(6.5f, 18f)
            moveTo(9.5f, 6.5f); lineTo(12.5f, 5.5f); lineTo(16f, 7.5f); lineTo(17.5f, 10.5f); lineTo(20f, 12f); lineTo(20.5f, 15f)
        }
    }

    val Museum: ImageVector by lazy {
        buildIcon("Museum") {
            moveTo(3f, 9f); lineTo(12f, 4f); lineTo(21f, 9f); close()
            moveTo(4f, 20f); lineTo(20f, 20f)
            moveTo(6f, 9f); lineTo(6f, 17f)
            moveTo(10f, 9f); lineTo(10f, 17f)
            moveTo(14f, 9f); lineTo(14f, 17f)
            moveTo(18f, 9f); lineTo(18f, 17f)
            moveTo(4f, 17f); lineTo(20f, 17f)
        }
    }

    val VirtualCourse: ImageVector by lazy {
        buildIcon("VirtualCourse") {
            moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 15f); lineTo(4f, 15f); close()
            moveTo(8f, 19f); lineTo(16f, 19f)
            moveTo(12f, 15f); lineTo(12f, 19f)
            moveTo(10f, 8.5f); lineTo(15f, 10f); lineTo(10f, 11.5f); close()
        }
    }

    val PhysicalPackage: ImageVector by lazy {
        buildIcon("PhysicalPackage") {
            moveTo(12f, 3f); lineTo(20f, 7.5f); lineTo(20f, 16.5f); lineTo(12f, 21f); lineTo(4f, 16.5f); lineTo(4f, 7.5f); close()
            moveTo(4f, 7.5f); lineTo(12f, 12f); lineTo(20f, 7.5f)
            moveTo(12f, 12f); lineTo(12f, 21f)
            moveTo(8f, 5.2f); lineTo(16f, 9.8f)
        }
    }

    val BookPublication: ImageVector by lazy {
        buildIcon("BookPublication") {
            moveTo(4f, 5f); lineTo(11f, 6.5f); lineTo(11f, 19f); lineTo(4f, 17.5f); close()
            moveTo(20f, 5f); lineTo(13f, 6.5f); lineTo(13f, 19f); lineTo(20f, 17.5f); close()
        }
    }

    val ConservationBrush: ImageVector by lazy {
        buildIcon("ConservationBrush") {
            moveTo(18f, 4f); lineTo(20f, 6f); lineTo(11f, 15f); lineTo(9f, 13f); close()
            moveTo(9f, 13f); lineTo(6f, 16f); lineTo(5f, 19f); lineTo(8f, 18f); lineTo(11f, 15f)
        }
    }

    val BarcodeScanner: ImageVector by lazy {
        buildIcon("BarcodeScanner") {
            moveTo(4f, 8f); lineTo(4f, 5f); lineTo(7f, 5f)
            moveTo(17f, 5f); lineTo(20f, 5f); lineTo(20f, 8f)
            moveTo(20f, 16f); lineTo(20f, 19f); lineTo(17f, 19f)
            moveTo(7f, 19f); lineTo(4f, 19f); lineTo(4f, 16f)
            moveTo(8f, 8f); lineTo(8f, 16f)
            moveTo(12f, 8f); lineTo(12f, 16f)
            moveTo(16f, 8f); lineTo(16f, 16f)
        }
    }

    val FilterSliders: ImageVector by lazy {
        buildIcon("FilterSliders") {
            moveTo(4f, 7f); lineTo(20f, 7f)
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(4f, 17f); lineTo(20f, 17f)
            moveTo(9f, 5f); lineTo(9f, 9f)
            moveTo(15f, 10f); lineTo(15f, 14f)
            moveTo(11f, 15f); lineTo(11f, 19f)
        }
    }

    val OrdersReceipt: ImageVector get() = MuseoDomainIcons.OrdersReceipt
    val TruckShipping: ImageVector get() = MuseoDomainIcons.TruckShipping
    val ShieldLock: ImageVector get() = MuseoDomainIcons.ShieldLock
    val WarningTriangle: ImageVector get() = MuseoDomainIcons.WarningTriangle
    val CheckCircle: ImageVector get() = MuseoDomainIcons.CheckCircle
    val Trash: ImageVector get() = MuseoDomainIcons.Trash
    val Refresh: ImageVector get() = MuseoDomainIcons.Refresh
    val BugDebug: ImageVector get() = MuseoDomainIcons.BugDebug
    val Compass: ImageVector get() = MuseoDomainIcons.Compass
    val TargetCenter: ImageVector get() = MuseoDomainIcons.TargetCenter
    val ZoomIn: ImageVector get() = MuseoDomainIcons.ZoomIn
    val ZoomOut: ImageVector get() = MuseoDomainIcons.ZoomOut
    val Globe: ImageVector get() = MuseoDomainIcons.Globe
    val ShareNodes: ImageVector get() = MuseoDomainIcons.ShareNodes
    val Logout: ImageVector get() = MuseoDomainIcons.Logout

    val Play: ImageVector by lazy {
        buildIcon("Play") {
            moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close()
        }
    }

    val Pause: ImageVector by lazy {
        buildIcon("Pause") {
            moveTo(7f, 5f); lineTo(10f, 5f); lineTo(10f, 19f); lineTo(7f, 19f); close()
            moveTo(14f, 5f); lineTo(17f, 5f); lineTo(17f, 19f); lineTo(14f, 19f); close()
        }
    }

    val Podcast: ImageVector by lazy {
        buildIcon("Podcast") {
            moveTo(12f, 14f); lineTo(12f, 21f)
            moveTo(8f, 21f); lineTo(16f, 21f)
            moveTo(8f, 9f); lineTo(8f, 13f); lineTo(10f, 13f); lineTo(10f, 9f); close()
            moveTo(14f, 9f); lineTo(14f, 13f); lineTo(16f, 13f); lineTo(16f, 9f); close()
            moveTo(8f, 9f); lineTo(8f, 6f); lineTo(16f, 6f); lineTo(16f, 9f)
        }
    }

    val EyeOpen: ImageVector by lazy {
        buildIcon("EyeOpen") {
            moveTo(2f, 12f); quadTo(12f, 4f, 22f, 12f); quadTo(12f, 20f, 2f, 12f); close()
            moveTo(12f, 9.5f); quadTo(14.5f, 9.5f, 14.5f, 12f); quadTo(14.5f, 14.5f, 12f, 14.5f); quadTo(9.5f, 14.5f, 9.5f, 12f); quadTo(9.5f, 9.5f, 12f, 9.5f)
        }
    }

    val EyeClosed: ImageVector by lazy {
        buildIcon("EyeClosed") {
            moveTo(2f, 12f); quadTo(12f, 5f, 22f, 12f); quadTo(12f, 19f, 2f, 12f); close()
            moveTo(4f, 4f); lineTo(20f, 20f)
        }
    }
}
