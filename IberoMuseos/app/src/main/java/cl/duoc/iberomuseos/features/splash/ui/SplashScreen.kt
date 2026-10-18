// @pca:start
// @id(splash.screen)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: SplashScreen(uiState, onEnterApp, modifier))
// @relates(splash.uistate)
// @relates(core.theme)
// @desc(Pantalla de bienvenida stateless: fondo con overlay, marca institucional y bloque inferior de carga o de ingreso)
// @pca:end
package cl.duoc.iberomuseos.features.splash.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.Nightwalker
import cl.duoc.iberomuseos.core.theme.RiverStyx
import cl.duoc.iberomuseos.core.theme.spacing

private val LOGO_BADGE_SIZE = 90.dp
private val LOGO_BADGE_BORDER = 1.dp
private val SUBTITLE_MAX_WIDTH = 260.dp
private val LOADING_STROKE_WIDTH = 3.dp
private val LOADING_BAR_WIDTH = 180.dp
private val ENTER_BUTTON_HEIGHT = 56.dp

/**
 * Pantalla de bienvenida stateless (UDF): fondo con overlay, marca institucional y bloque inferior
 * según el estado. El fondo `fondo_splash.jpg` (564×846 del mockup) se ve algo blando en pantallas
 * grandes: se usa tal cual con `ContentScale.Crop`, sin escalarlo ni reemplazarlo.
 */
@Composable
fun SplashScreen(uiState: SplashUiState, onEnterApp: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.fondo_splash),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Nightwalker.copy(alpha = 0.75f), RiverStyx.copy(alpha = 0.88f)),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = spacing.lg),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SplashBrand(modifier = Modifier.padding(top = spacing.xl))
            SplashBottom(
                uiState = uiState,
                onEnterApp = onEnterApp,
                modifier = Modifier.padding(bottom = spacing.xl),
            )
        }
    }
}

/** Bloque superior centrado: isotipo en una píldora, nombre institucional y subtítulo. */
@Composable
private fun SplashBrand(modifier: Modifier = Modifier) {
    val badgeShape = MaterialTheme.shapes.extraLarge
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Box(
            modifier = Modifier
                .size(LOGO_BADGE_SIZE)
                .clip(badgeShape)
                .border(LOGO_BADGE_BORDER, MaterialTheme.colorScheme.outline, badgeShape),
        ) {
            Image(
                painter = painterResource(R.drawable.logo_museo),
                contentDescription = stringResource(R.string.splash_logo_content_description),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Text(
            text = stringResource(R.string.splash_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.splash_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = SUBTITLE_MAX_WIDTH),
        )
    }
}

/** Bloque inferior: carga o acceso según el estado, con el sello de cumplimiento siempre visible. */
@Composable
private fun SplashBottom(uiState: SplashUiState, onEnterApp: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        when (uiState) {
            is SplashUiState.Loading -> SplashLoading(state = uiState)
            SplashUiState.Ready -> SplashReady(onEnterApp = onEnterApp)
        }
        Text(text = stringResource(R.string.splash_compliance), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Indicador de carga: spinner, mensaje de inicialización dinámico y barra de progreso. */
@Composable
private fun SplashLoading(state: SplashUiState.Loading, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = LOADING_STROKE_WIDTH)
        Text(text = state.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.width(LOADING_BAR_WIDTH))
    }
}

/** Estado listo: confirmación de carga y botón prominente de ingreso con flecha. */
@Composable
private fun SplashReady(onEnterApp: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            Icon(imageVector = Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(text = stringResource(R.string.splash_ready_label), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        Button(onClick = onEnterApp, modifier = Modifier.fillMaxWidth().height(ENTER_BUTTON_HEIGHT), shape = CircleShape) {
            Text(text = stringResource(R.string.splash_enter), style = MaterialTheme.typography.labelLarge)
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = spacing.xs))
        }
    }
}
