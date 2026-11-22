// @pca:start
// @id(home.acquireditemssection)
// @kind(component)
// @limit(lines: 125)
// @contract(composable: AcquiredItemsSection(onOpenLibrary, onOpenOrders, modifier))
// @relates(feature.library.progressstore)
// @relates(feature.library.classroomdialog)
// @relates(feature.orders.sampledata)
// @relates(core.theme)
// @desc(Panel en Inicio para acceder rápidamente a cursos virtuales y productos adquiridos)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.library.data.CourseProgressStore
import cl.duoc.iberomuseos.features.library.ui.CourseClassroomDialog
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData

@Composable
fun AcquiredItemsSection(
    onOpenLibrary: () -> Unit,
    onOpenOrders: () -> Unit,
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
    if (items.isEmpty()) return

    var activeCourseId by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Mis Cursos y Adquisiciones",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            TextButton(onClick = onOpenLibrary) {
                Text("Ver todos")
            }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            contentPadding = PaddingValues(vertical = spacing.xxs),
        ) {
            items(items, key = { it.id }) { item ->
                Card(
                    modifier = Modifier.width(210.dp).clickable {
                        if (item.isCourse) activeCourseId = item.id else onOpenOrders()
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(modifier = Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                        Text(
                            text = if (item.isCourse) "CURSO VIRTUAL · ${item.progressPercent}%" else "PRODUCTO · ${item.statusLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (item.isCourse) {
                            LinearProgressIndicator(progress = { item.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }

    items.firstOrNull { it.id == activeCourseId }?.let { course ->
        CourseClassroomDialog(
            course = course,
            onToggleLesson = CourseProgressStore::toggleLesson,
            onDismiss = { activeCourseId = null },
        )
    }
}
