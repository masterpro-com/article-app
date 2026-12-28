package online.uzarticle.edu.ui.components

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import online.uzarticle.edu.R

/**
 * Exact 3-state port of web ActionAnim.jsx:
 * - active (playTrigger > 0) -> plays .gif ONCE (repeatCount = 0) and freezes on last frame.
 * - settled == true          -> shows static -last.png (ZERO AndroidView / CPU overhead).
 * - settled == false         -> shows static -first.png (ZERO AndroidView / CPU overhead).
 */
@Composable
fun ActionAnimIcon(
    name: String,
    settled: Boolean,
    playTrigger: Int,
    fallbackIcon: ImageVector,
    tint: Color? = null,
    modifier: Modifier = Modifier
) {
    val (rawGif, firstPng, lastPng) = when (name) {
        "like" -> Triple(R.raw.anim_like, R.drawable.anim_like_first, R.drawable.anim_like_last)
        "bookmark" -> Triple(R.raw.anim_bookmark, R.drawable.anim_bookmark_first, R.drawable.anim_bookmark_last)
        "send" -> Triple(R.raw.anim_send, R.drawable.anim_send_first, R.drawable.anim_send_last)
        "success" -> Triple(R.raw.anim_success, R.drawable.anim_success_first, R.drawable.anim_success_last)
        else -> {
            Icon(imageVector = fallbackIcon, contentDescription = null, tint = tint ?: Color.Unspecified, modifier = modifier)
            return
        }
    }

    if (playTrigger > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                ImageView(ctx).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    tag = 0
                    runCatching {
                        val source = ImageDecoder.createSource(ctx.resources, rawGif)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable) drawable.repeatCount = 0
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
    } else {
        @DrawableRes val frameRes = if (settled) lastPng else firstPng
        Image(
            painter = painterResource(id = frameRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = if (tint != null && name == "send") ColorFilter.tint(tint) else null,
            modifier = modifier
        )
    }
}

@Composable
fun RawGifIcon(
    @RawRes resId: Int,
    fallbackIcon: ImageVector,
    tint: Color,
    playTrigger: Int = 0,
    settled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val name = when (resId) {
        R.raw.anim_like -> "like"
        R.raw.anim_bookmark -> "bookmark"
        R.raw.anim_send -> "send"
        R.raw.anim_success -> "success"
        else -> ""
    }
    ActionAnimIcon(
        name = name,
        settled = settled,
        playTrigger = playTrigger,
        fallbackIcon = fallbackIcon,
        tint = tint,
        modifier = modifier
    )
}
