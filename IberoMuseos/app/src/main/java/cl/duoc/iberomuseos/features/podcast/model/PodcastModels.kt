// @pca:start
// @id(feature.podcast.model)
// @kind(model)
// @limit(lines: lines: 90)
// @contract(models: PodcastEpisode, samplePodcastEpisodes)
// @relates(feature.podcast.screen)
// @desc(Modelos de dominio del Podcast Patrimonial y colección de episodios de muestra)
// @pca:end
package cl.duoc.iberomuseos.features.podcast.model

data class PodcastEpisode(
    val id: String,
    val title: String,
    val guest: String,
    val durationMin: Int,
    val summary: String,
    val imageUrl: String,
    val tags: List<String> = emptyList(),
)

val samplePodcastEpisodes: List<PodcastEpisode> = listOf(
    PodcastEpisode(
        id = "POD-001",
        title = "Conservación preventiva en archivos históricos",
        guest = "Dra. Carmen Morales",
        durationMin = 32,
        summary = "Métodos de control ambiental, estabilización de papel antiguo y estrategias para salvaguardar fondos documentales en América Latina.",
        imageUrl = "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=600&q=80",
        tags = listOf("Conservación", "Archivos", "Prevención"),
    ),
    PodcastEpisode(
        id = "POD-002",
        title = "Curaduría digital y museos virtuales en la era web",
        guest = "Prof. Roberto Silva",
        durationMin = 28,
        summary = "Experiencias de curaduría inmersiva, mediación de audiencias remotas y digitalización 3D en colecciones patrimoniales.",
        imageUrl = "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=600&q=80",
        tags = listOf("Curaduría", "Digital", "Virtualidad"),
    ),
    PodcastEpisode(
        id = "POD-003",
        title = "Historia viva del patrimonio textil andino",
        guest = "Lic. Sofía Huamán",
        durationMin = 41,
        summary = "Técnicas ancestrales de telar de cintura, simbolismo iconográfico de los tocapus y trabajo conjunto con tejedoras tradicionales.",
        imageUrl = "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=600&q=80",
        tags = listOf("Textilería", "Andino", "Memoria"),
    ),
    PodcastEpisode(
        id = "POD-004",
        title = "Nuevas tecnologías en restauración de papel y obras",
        guest = "Dr. Marcos Valenzuela",
        durationMin = 35,
        summary = "Uso de geles rígidos de agarosa, nanopartículas y análisis multiespectral para la recuperación de pintura de caballete y papel.",
        imageUrl = "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?auto=format&fit=crop&w=600&q=80",
        tags = listOf("Restauración", "Tecnología", "Química"),
    ),
)
