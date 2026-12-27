package online.uzarticle.edu.ui.components

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.annotation.RawRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Strict first-frame / last-frame GIF component:
 * - Idle or already active on screen open (`playTrigger == 0`): renders crisp static Compose Icon (zero CPU/AndroidView overhead).
 * - User actively taps (`playTrigger > 0`): plays GIF exactly ONCE (`repeatCount = 0`) and freezes on the last frame.
 * - Never replays on recomposition (guarded by `view.tag != playTrigger`).
 */
@Composable
fun RawGifIcon(
    @RawRes resId: Int,
    fallbackIcon: ImageVector,
    tint: Color,
    playTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    if (playTrigger <= 0 || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            tint = tint,
            modifier = modifier
        )
        return
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            ImageView(ctx).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                tag = 0
                runCatching {
                    val source = ImageDecoder.createSource(ctx.resources, resId)
                    val drawable = ImageDecoder.decodeDrawable(source)
                    setImageDrawable(drawable)
                    if (drawable is AnimatedImageDrawable) {
                        drawable.repeatCount = 0
                    }
                }
            }
        },
        update = { view ->
            val lastPlayed = (view.tag as? Int) ?: 0
            if (lastPlayed != playTrigger) {
                view.tag = playTrigger
                val d = view.drawable
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && d is AnimatedImageDrawable) {
                    d.repeatCount = 0
                    d.stop()
                    d.start()
                }
            }
        }
    )
}
