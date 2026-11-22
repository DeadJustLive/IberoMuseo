// @pca:start
// @id(feature.library.screen)
// @kind(component)
// @limit(lines: 130)
// @contract(composable: MyLibraryScreen(items, onToggleLesson, onOpenOrders, onExploreCatalog, modifier))
// @relates(feature.library.model)
// @relates(feature.library.classroomdialog)
// @relates(core.theme)
// @desc(Pantalla de Mis Cursos y Productos Adquiridos con pestañas Virtuales/Físicos y aula interactiva)
// @pca:end
package cl.duoc.iberomuseos.features.library.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.library.model.AcquiredItem

@Composable
fun MyLibraryScreen(
    items: List<AcquiredItem>,
    onToggleLesson: (String) -> Unit,
    onOpenOrders: () -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeCourseId by remember { mutableStateOf<String?>(null) }

    val courses = items.filter { it.isCourse }
    val products = items.filterNot { it.isCourse }
    val visible = if (selectedTab == 0) courses else products

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Cursos (${courses.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Productos (${products.size})") })
        }

        if (visible.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
            ) {
                Text(
                    text = if (selectedTab == 0) "Aún no tienes cursos adquiridos" else "Aún no tienes productos físicos adquiridos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Button(onClick = onExploreCatalog) {
                    Text("Explorar Catálogo")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(visible, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            if (item.isCourse) activeCourseId = item.id else onOpenOrders()
                        },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = item.orderCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (item.isCourse) {
                                Text(text = "Progreso: ${item.progressPercent}% · Toca para abrir el aula", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                LinearProgressIndicator(progress = { item.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                            } else {
                                Text(text = "Estado: ${item.statusLabel} · ${item.dateLabel} · Ver pedido →", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    val activeCourse = items.firstOrNull { it.id == activeCourseId }
    if (activeCourse != null) {
        CourseClassroomDialog(
            course = activeCourse,
            onToggleLesson = onToggleLesson,
            onDismiss = { activeCourseId = null },
        )
    }
}
