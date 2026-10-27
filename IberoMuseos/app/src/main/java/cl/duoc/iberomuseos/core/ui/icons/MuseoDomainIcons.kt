// @pca:start
// @id(core.ui.domainicons)
// @kind(component)
// @limit(lines: 180)
// @contract(icons: OrdersReceipt, TruckShipping, ShieldLock, WarningTriangle, CheckCircle, Trash, Refresh, BugDebug, Compass, TargetCenter, ZoomIn, ZoomOut, Globe, ShareNodes, Logout)
// @relates(core.ui.icons)
// @desc(Iconos vectoriales SVG de dominio para Pedidos, Logística, Seguridad, Cartografía y QA)
// @pca:end
package cl.duoc.iberomuseos.core.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons.buildIcon

/**
 * Extensión de iconos vectoriales de dominio para [MuseoIcons].
 */
object MuseoDomainIcons {

    val OrdersReceipt: ImageVector by lazy {
        buildIcon("OrdersReceipt") {
            moveTo(6f, 3f); lineTo(18f, 3f); lineTo(18f, 21f); lineTo(15f, 19f); lineTo(12f, 21f); lineTo(9f, 19f); lineTo(6f, 21f); close()
            moveTo(9f, 8f); lineTo(15f, 8f)
            moveTo(9f, 12f); lineTo(15f, 12f)
            moveTo(9f, 16f); lineTo(13f, 16f)
        }
    }

    val TruckShipping: ImageVector by lazy {
        buildIcon("TruckShipping") {
            moveTo(2f, 6f); lineTo(14f, 6f); lineTo(14f, 16f); lineTo(2f, 16f); close()
            moveTo(14f, 9f); lineTo(18.5f, 9f); lineTo(21.5f, 12.5f); lineTo(21.5f, 16f); lineTo(14f, 16f); close()
            moveTo(5.5f, 16f); lineTo(5.5f, 18.5f); lineTo(8.5f, 18.5f); lineTo(8.5f, 16f)
            moveTo(16.5f, 16f); lineTo(16.5f, 18.5f); lineTo(19.5f, 18.5f); lineTo(19.5f, 16f)
        }
    }

    val ShieldLock: ImageVector by lazy {
        buildIcon("ShieldLock") {
            moveTo(12f, 3f); lineTo(19f, 6f); lineTo(19f, 12f); lineTo(12f, 21f); lineTo(5f, 12f); lineTo(5f, 6f); close()
            moveTo(10f, 12f); lineTo(14f, 12f); lineTo(14f, 16f); lineTo(10f, 16f); close()
            moveTo(10.8f, 12f); lineTo(10.8f, 9.8f); lineTo(13.2f, 9.8f); lineTo(13.2f, 12f)
        }
    }

    val WarningTriangle: ImageVector by lazy {
        buildIcon("WarningTriangle") {
            moveTo(12f, 3.5f); lineTo(21f, 19.5f); lineTo(3f, 19.5f); close()
            moveTo(12f, 9.5f); lineTo(12f, 14f)
            moveTo(12f, 16.8f); lineTo(12.1f, 16.8f)
        }
    }

    val CheckCircle: ImageVector by lazy {
        buildIcon("CheckCircle") {
            moveTo(12f, 3f); lineTo(18.5f, 5.5f); lineTo(21f, 12f); lineTo(18.5f, 18.5f); lineTo(12f, 21f); lineTo(5.5f, 18.5f); lineTo(3f, 12f); lineTo(5.5f, 5.5f); close()
            moveTo(8.5f, 12.2f); lineTo(11f, 14.8f); lineTo(15.8f, 9.5f)
        }
    }

    val Trash: ImageVector by lazy {
        buildIcon("Trash") {
            moveTo(4f, 7f); lineTo(20f, 7f)
            moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
            moveTo(6.5f, 7f); lineTo(7.5f, 20f); lineTo(16.5f, 20f); lineTo(17.5f, 7f)
            moveTo(10.5f, 11f); lineTo(10.5f, 16.5f)
            moveTo(13.5f, 11f); lineTo(13.5f, 16.5f)
        }
    }

    val Refresh: ImageVector by lazy {
        buildIcon("Refresh") {
            moveTo(19f, 8f); lineTo(15.5f, 4.5f); lineTo(8.5f, 4.5f); lineTo(5f, 8.5f); lineTo(5f, 15.5f); lineTo(8.5f, 19.5f); lineTo(15.5f, 19.5f); lineTo(19f, 15.5f)
            moveTo(19f, 4.5f); lineTo(19f, 8.5f); lineTo(15f, 8.5f)
        }
    }

    val BugDebug: ImageVector by lazy {
        buildIcon("BugDebug") {
            moveTo(8f, 8f); lineTo(16f, 8f); lineTo(16f, 18f); lineTo(12f, 20f); lineTo(8f, 18f); close()
            moveTo(9.5f, 8f); lineTo(9.5f, 5.5f); lineTo(14.5f, 5.5f); lineTo(14.5f, 8f)
            moveTo(4f, 10f); lineTo(8f, 11f); moveTo(16f, 11f); lineTo(20f, 10f)
            moveTo(4f, 14f); lineTo(8f, 14f); moveTo(16f, 14f); lineTo(20f, 14f)
            moveTo(4f, 18f); lineTo(8f, 17f); moveTo(16f, 17f); lineTo(20f, 18f)
        }
    }

    val Compass: ImageVector by lazy {
        buildIcon("Compass") {
            moveTo(12f, 3f); lineTo(18.5f, 5.5f); lineTo(21f, 12f); lineTo(18.5f, 18.5f); lineTo(12f, 21f); lineTo(5.5f, 18.5f); lineTo(3f, 12f); lineTo(5.5f, 5.5f); close()
            moveTo(15.5f, 8.5f); lineTo(13.5f, 13.5f); lineTo(8.5f, 15.5f); lineTo(10.5f, 10.5f); close()
        }
    }

    val TargetCenter: ImageVector by lazy {
        buildIcon("TargetCenter") {
            moveTo(12f, 5f); lineTo(17f, 7f); lineTo(19f, 12f); lineTo(17f, 17f); lineTo(12f, 19f); lineTo(7f, 17f); lineTo(5f, 12f); lineTo(7f, 7f); close()
            moveTo(12f, 2f); lineTo(12f, 6f); moveTo(12f, 18f); lineTo(12f, 22f)
            moveTo(2f, 12f); lineTo(6f, 12f); moveTo(18f, 12f); lineTo(22f, 12f)
            moveTo(11f, 11f); lineTo(13f, 11f); lineTo(13f, 13f); lineTo(11f, 13f); close()
        }
    }

    val ZoomIn: ImageVector by lazy {
        buildIcon("ZoomIn") {
            moveTo(12f, 6f); lineTo(12f, 18f)
            moveTo(6f, 12f); lineTo(18f, 12f)
        }
    }

    val ZoomOut: ImageVector by lazy {
        buildIcon("ZoomOut") {
            moveTo(6f, 12f); lineTo(18f, 12f)
        }
    }

    val Globe: ImageVector by lazy {
        buildIcon("Globe") {
            moveTo(12f, 3f); lineTo(18.5f, 5.5f); lineTo(21f, 12f); lineTo(18.5f, 18.5f); lineTo(12f, 21f); lineTo(5.5f, 18.5f); lineTo(3f, 12f); lineTo(5.5f, 5.5f); close()
            moveTo(3.5f, 12f); lineTo(20.5f, 12f)
            moveTo(12f, 3f); lineTo(9.5f, 12f); lineTo(12f, 21f); lineTo(14.5f, 12f); close()
        }
    }

    val ShareNodes: ImageVector by lazy {
        buildIcon("ShareNodes") {
            moveTo(16f, 4.5f); lineTo(19f, 4.5f); lineTo(19f, 7.5f); lineTo(16f, 7.5f); close()
            moveTo(5f, 10.5f); lineTo(8f, 10.5f); lineTo(8f, 13.5f); lineTo(5f, 13.5f); close()
            moveTo(16f, 16.5f); lineTo(19f, 16.5f); lineTo(19f, 19.5f); lineTo(16f, 19.5f); close()
            moveTo(8f, 11.2f); lineTo(16f, 6.8f)
            moveTo(8f, 12.8f); lineTo(16f, 17.2f)
        }
    }

    val Logout: ImageVector by lazy {
        buildIcon("Logout") {
            moveTo(9f, 21f); lineTo(5f, 21f); lineTo(5f, 3f); lineTo(9f, 3f)
            moveTo(16f, 17f); lineTo(21f, 12f); lineTo(16f, 7f)
            moveTo(21f, 12f); lineTo(9f, 12f)
        }
    }
}
