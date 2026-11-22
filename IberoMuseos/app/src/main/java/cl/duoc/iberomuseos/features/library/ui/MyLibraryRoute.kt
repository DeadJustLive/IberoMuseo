// @pca:start
// @id(feature.library.route)
// @kind(component)
// @limit(lines: 50)
// @contract(composable: MyLibraryRoute(onOpenOrders, onExploreCatalog, modifier))
// @relates(feature.library.screen)
// @relates(feature.library.progressstore)
// @relates(feature.orders.sampledata)
// @desc(Route stateful de Mis Cursos y Compras conectada a órdenes reales y progreso persistente)
// @pca:end
package cl.duoc.iberomuseos.features.library.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.iberomuseos.features.library.data.CourseProgressStore
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData

@Composable
fun MyLibraryRoute(
    onOpenOrders: () -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(context) {
        CourseProgressStore.ensureInit(context)
    }
    val orders by OrdersSampleData.ordersFlow.collectAsStateWithLifecycle()
    val completed by CourseProgressStore.completedLessons.collectAsStateWithLifecycle()
    val items = remember(orders, completed) {
        CourseProgressStore.buildAcquiredItems(orders, completed)
    }

    MyLibraryScreen(
        items = items,
        onToggleLesson = CourseProgressStore::toggleLesson,
        onOpenOrders = onOpenOrders,
        onExploreCatalog = onExploreCatalog,
        modifier = modifier,
    )
}
