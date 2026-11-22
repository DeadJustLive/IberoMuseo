// @pca:start
// @id(feature.library.progressstore)
// @kind(util)
// @limit(lines: 90)
// @contract(store: CourseProgressStore)
// @relates(feature.library.model)
// @relates(feature.orders.model)
// @desc(Almacén persistente de progreso de lecciones y derivación de cursos/productos desde órdenes reales)
// @pca:end
package cl.duoc.iberomuseos.features.library.data

import android.content.Context
import android.content.SharedPreferences
import cl.duoc.iberomuseos.features.library.model.AcquiredItem
import cl.duoc.iberomuseos.features.library.model.CourseLesson
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object CourseProgressStore {
    private const val PREFS_NAME = "iberomuseos_course_progress"
    private const val KEY_COMPLETED = "completed_lessons"
    private var prefs: SharedPreferences? = null

    private val _completedLessons = MutableStateFlow<Set<String>>(emptySet())
    val completedLessons: StateFlow<Set<String>> = _completedLessons.asStateFlow()

    fun ensureInit(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        _completedLessons.value = sp.getStringSet(KEY_COMPLETED, emptySet())?.toSet().orEmpty()
    }

    fun toggleLesson(lessonKey: String) {
        val current = _completedLessons.value
        val next = if (lessonKey in current) current - lessonKey else current + lessonKey
        _completedLessons.value = next
        prefs?.edit()?.putStringSet(KEY_COMPLETED, next)?.apply()
    }

    fun buildAcquiredItems(orders: List<OrderSummary>, completedKeys: Set<String>): List<AcquiredItem> {
        val result = mutableListOf<AcquiredItem>()
        orders.forEach { order ->
            order.items.forEachIndexed { idx, line ->
                val cleanTitle = line.title.replace(Regex("\\s*\\(x\\d+\\)$"), "").trim()
                val isCourse = line.modalityLabel.contains("Virtual", ignoreCase = true) ||
                    cleanTitle.contains("Curso", ignoreCase = true) ||
                    cleanTitle.contains("Diplomado", ignoreCase = true)
                val baseId = "${order.code}_$idx"
                val lessons = if (isCourse) {
                    listOf(
                        CourseLesson("${baseId}_m1", "Módulo 1 · Marco Conceptual", "25 min lectura", "Introducción a criterios curatoriales y contexto iberoamericano.", "${baseId}_m1" in completedKeys),
                        CourseLesson("${baseId}_m2", "Módulo 2 · Metodología y Conservación", "35 min práctica", "Protocolos preventivos, control ambiental y documentación técnica.", "${baseId}_m2" in completedKeys),
                        CourseLesson("${baseId}_m3", "Módulo 3 · Caso Aplicado y Cierre", "20 min evaluación", "Resolución de estudio museográfico y validación de aprendizaje.", "${baseId}_m3" in completedKeys),
                    )
                } else emptyList()

                result += AcquiredItem(
                    id = baseId,
                    title = cleanTitle.ifBlank { line.title },
                    orderCode = order.code,
                    dateLabel = order.dateLabel,
                    isCourse = isCourse,
                    statusLabel = order.status.label,
                    lessons = lessons,
                )
            }
        }
        return result.distinctBy { "${it.title.lowercase()}_${it.isCourse}" }
    }
}
