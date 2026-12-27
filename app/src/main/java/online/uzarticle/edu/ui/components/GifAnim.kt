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

@Composable
fun RawGifIcon(
    @RawRes resId: Int,
    fallbackIcon: ImageVector,
    tint: Color,
    playOnce: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                ImageView(ctx).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    runCatching {
                        val source = ImageDecoder.createSource(ctx.resources, resId)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable) {
                            drawable.repeatCount = if (playOnce) 0 else AnimatedImageDrawable.REPEAT_INFINITE
                            drawable.start()
                        }
                    }
                }
            },
            update = { view ->
                val d = view.drawable
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && d is AnimatedImageDrawable && !d.isRunning) {
                    d.start()
                }
            }
        )
    } else {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            tint = tint,
            modifier = modifier
        )
    }
}
