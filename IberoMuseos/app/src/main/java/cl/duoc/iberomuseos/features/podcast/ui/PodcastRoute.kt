// @pca:start
// @id(feature.podcast.route)
// @kind(component)
// @limit(lines: lines: 60)
// @contract(composable: PodcastRoute(onBack, modifier))
// @relates(feature.podcast.screen)
// @relates(feature.podcast.model)
// @desc(Route stateful de Podcast Patrimonial: gestiona el estado de reproducción y delega en PodcastScreen)
// @pca:end
package cl.duoc.iberomuseos.features.podcast.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cl.duoc.iberomuseos.features.podcast.model.PodcastEpisode
import cl.duoc.iberomuseos.features.podcast.model.samplePodcastEpisodes

@Composable
fun PodcastRoute(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    episodes: List<PodcastEpisode> = samplePodcastEpisodes,
) {
    var currentEpisode by remember { mutableStateOf<PodcastEpisode?>(episodes.firstOrNull()) }
    var isPlaying by remember { mutableStateOf(false) }

    PodcastScreen(
        episodes = episodes,
        currentEpisode = currentEpisode,
        isPlaying = isPlaying,
        onTogglePlay = { episode ->
            if (currentEpisode?.id == episode.id) {
                isPlaying = !isPlaying
            } else {
                currentEpisode = episode
                isPlaying = true
            }
        },
        onSelectEpisode = { episode ->
            if (currentEpisode?.id != episode.id) {
                currentEpisode = episode
                isPlaying = true
            }
        },
        onBack = onBack,
        modifier = modifier,
    )
}
