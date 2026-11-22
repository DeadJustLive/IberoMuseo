// @pca:start
// @id(feature.library.model)
// @kind(model)
// @limit(lines: 70)
// @contract(models: CourseLesson, AcquiredItem)
// @desc(Modelos de dominio para cursos virtuales y productos físicos adquiridos por el usuario)
// @pca:end
package cl.duoc.iberomuseos.features.library.model

import androidx.compose.runtime.Immutable

@Immutable
data class CourseLesson(
    val id: String,
    val title: String,
    val durationLabel: String,
    val summary: String,
    val isCompleted: Boolean = false,
)

@Immutable
data class AcquiredItem(
    val id: String,
    val title: String,
    val orderCode: String,
    val dateLabel: String,
    val isCourse: Boolean,
    val statusLabel: String,
    val lessons: List<CourseLesson> = emptyList(),
) {
    val progressPercent: Int
        get() = if (lessons.isEmpty()) 0 else (lessons.count { it.isCompleted } * 100) / lessons.size
}
