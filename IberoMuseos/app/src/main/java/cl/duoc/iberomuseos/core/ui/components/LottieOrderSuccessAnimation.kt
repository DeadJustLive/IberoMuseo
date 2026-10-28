// @pca:start
// @id(core.ui.lottie.success)
// @kind(component)
// @limit(lines: 60)
// @contract(composable: LottieOrderSuccessAnimation(modifier))
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Animacion vectorial Lottie offline de confirmacion de orden y exito en tono NewCork)
// @pca:end
package cl.duoc.iberomuseos.core.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition

@Composable
fun LottieOrderSuccessAnimation(
    modifier: Modifier = Modifier.size(64.dp),
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.Asset("animations/order_success.json")
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
    )
    if (composition != null) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = modifier,
        )
    } else {
        Icon(
            imageVector = MuseoIcons.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = modifier,
        )
    }
}
