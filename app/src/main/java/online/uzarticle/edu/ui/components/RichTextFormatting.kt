package online.uzarticle.edu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.uzarticle.edu.ui.theme.BrandBlue
import online.uzarticle.edu.ui.theme.IosGlassReveal
import online.uzarticle.edu.ui.theme.LocalIsDarkTheme
import online.uzarticle.edu.ui.theme.floatingGlassPill
import kotlin.math.roundToInt

enum class RichFormatStyle(val marker: String) {
    BOLD("**"),
    ITALIC("_"),
    MONO("`"),
    SPOILER("||")
}

private val RICH_TOKEN_REGEX = Regex("""\*\*(.+?)\*\*|\|\|(.+?)\|\||`([^`]+?)`|_(.+?)_""")

/**
 * Parses lightweight markers (**bold**, _italic_, `mono`, ||spoiler||) into clean
 * styled AnnotatedString with ALL marker characters hidden.
 */
fun buildRichAnnotatedText(
    raw: String,
    revealSpoilers: Boolean,
    spoilerBg: Color,
    monoBg: Color,
    onOffsetMap: ((IntArray, IntArray) -> Unit)? = null
): AnnotatedString {
    val sb = StringBuilder()
    val spans = mutableListOf<Triple<Int, Int, SpanStyle>>()
    val origToTrans = IntArray(raw.length + 1)
    val transToOrigList = ArrayList<Int>(raw.length + 1)

    var cursor = 0
    val matches = RICH_TOKEN_REGEX.findAll(raw).toList()
    for (m in matches) {
        // Plain text before match
        for (i in cursor until m.range.first) {
            origToTrans[i] = sb.length
            transToOrigList.add(i)
            sb.append(raw[i])
        }

        val groupIdx = when {
            m.groups[1] != null -> 1 // bold
            m.groups[2] != null -> 2 // spoiler
            m.groups[3] != null -> 3 // mono
            else -> 4                // italic
        }
        val markerLen = if (groupIdx == 1 || groupIdx == 2) 2 else 1
        val innerStart = m.range.first + markerLen
        val innerEnd = m.range.last + 1 - markerLen

        // Opening marker (hidden)
        for (i in m.range.first until innerStart) {
            origToTrans[i] = sb.length
        }

        val outStart = sb.length
        for (i in innerStart until innerEnd) {
            origToTrans[i] = sb.length
            transToOrigList.add(i)
            sb.append(raw[i])
        }
        val outEnd = sb.length

        // Closing marker (hidden)
        for (i in innerEnd..m.range.last) {
            origToTrans[i] = sb.length
        }

        val style = when (groupIdx) {
            1 -> SpanStyle(fontWeight = FontWeight.Bold)
            2 -> if (revealSpoilers) {
                SpanStyle(background = spoilerBg.copy(alpha = 0.25f))
            } else {
                SpanStyle(color = spoilerBg, background = spoilerBg)
            }
            3 -> SpanStyle(fontFamily = FontFamily.Monospace, background = monoBg)
            else -> SpanStyle(fontStyle = FontStyle.Italic)
        }
        if (outEnd > outStart) spans.add(Triple(outStart, outEnd, style))
        cursor = m.range.last + 1
    }

    // Remaining plain text
    for (i in cursor until raw.length) {
        origToTrans[i] = sb.length
        transToOrigList.add(i)
        sb.append(raw[i])
    }
    origToTrans[raw.length] = sb.length
    transToOrigList.add(raw.length)

    onOffsetMap?.invoke(origToTrans, transToOrigList.toIntArray())

    val builder = AnnotatedString.Builder(sb.toString())
    spans.forEach { (s, e, st) -> builder.addStyle(st, s, e) }
    return builder.toAnnotatedString()
}

/**
 * Live WYSIWYG VisualTransformation: users immediately see Bold, Italic, Monospace,
 * and tinted Spoiler in the input box without visible ** / _ / ` / || markers.
 */
class RichFormatVisualTransformation(
    private val spoilerBg: Color,
    private val monoBg: Color
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        var o2t = IntArray(text.text.length + 1) { it }
        var t2o = IntArray(text.text.length + 1) { it }
        val transformed = buildRichAnnotatedText(
            raw = text.text,
            revealSpoilers = true,
            spoilerBg = spoilerBg,
            monoBg = monoBg,
            onOffsetMap = { a, b -> o2t = a; t2o = b }
        )
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val i = offset.coerceIn(0, o2t.lastIndex)
                return o2t[i].coerceIn(0, transformed.text.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val i = offset.coerceIn(0, t2o.lastIndex)
                return t2o[i].coerceIn(0, text.text.length)
            }
        }
        return TransformedText(transformed, mapping)
    }
}

/**
 * Wraps the currently selected range in a TextFieldValue with a rich format marker.
 */
fun applyRichFormat(value: TextFieldValue, style: RichFormatStyle): TextFieldValue {
    val start = minOf(value.selection.start, value.selection.end).coerceIn(0, value.text.length)
    val end = maxOf(value.selection.start, value.selection.end).coerceIn(0, value.text.length)
    if (start == end) return value
    val selected = value.text.substring(start, end)
    val m = style.marker
    val replaced = if (selected.startsWith(m) && selected.endsWith(m) && selected.length >= m.length * 2) {
        selected.substring(m.length, selected.length - m.length)
    } else {
        "$m$selected$m"
    }
    val newText = value.text.substring(0, start) + replaced + value.text.substring(end)
    return TextFieldValue(
        text = newText,
        selection = TextRange(start + replaced.length)
    )
}

/**
 * Replaces the system floating edit menu with a Telegram-style frosted-glass popup:
 * Copy, Cut, Paste, Select All, and Format submenu (Bold, Italic, Monospace, Spoiler).
 */
@Composable
fun RichFormatToolbarContainer(
    onApplyFormat: (RichFormatStyle) -> Unit,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val density = LocalDensity.current

    var menuVisible by remember { mutableStateOf(false) }
    var showFormatSubmenu by remember { mutableStateOf(false) }
    var anchorRect by remember { mutableStateOf(Rect.Zero) }
    var onCopyFn by remember { mutableStateOf<(() -> Unit)?>(null) }
    var onCutFn by remember { mutableStateOf<(() -> Unit)?>(null) }
    var onPasteFn by remember { mutableStateOf<(() -> Unit)?>(null) }
    var onSelectAllFn by remember { mutableStateOf<(() -> Unit)?>(null) }
    var boxW by remember { mutableStateOf(0) }
    var boxH by remember { mutableStateOf(0) }

    val customToolbar = remember {
        object : TextToolbar {
            override var status: TextToolbarStatus = TextToolbarStatus.Hidden
                private set

            override fun showMenu(
                rect: Rect,
                onCopyRequested: (() -> Unit)?,
                onPasteRequested: (() -> Unit)?,
                onCutRequested: (() -> Unit)?,
                onSelectAllRequested: (() -> Unit)?
            ) {
                anchorRect = rect
                onCopyFn = onCopyRequested
                onPasteFn = onPasteRequested
                onCutFn = onCutRequested
                onSelectAllFn = onSelectAllRequested
                showFormatSubmenu = false
                menuVisible = true
                status = TextToolbarStatus.Shown
            }

            override fun hide() {
                menuVisible = false
                showFormatSubmenu = false
                status = TextToolbarStatus.Hidden
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { c ->
                boxW = c.size.width
                boxH = c.size.height
            }
    ) {
        CompositionLocalProvider(LocalTextToolbar provides customToolbar) {
            content()
        }

        if (menuVisible) {
            val padPx = with(density) { 10.dp.roundToPx() }
            val posProvider = remember(anchorRect, padPx) {
                object : PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: IntRect,
                        windowSize: IntSize,
                        layoutDirection: LayoutDirection,
                        popupContentSize: IntSize
                    ): IntOffset {
                        val centerX = anchorBounds.left + anchorRect.center.x.roundToInt()
                        val rawX = centerX - popupContentSize.width / 2
                        val maxX = (windowSize.width - popupContentSize.width - padPx).coerceAtLeast(padPx)
                        val x = rawX.coerceIn(padPx, maxX)
                        val rawY = anchorBounds.top - popupContentSize.height - padPx
                        val y = if (rawY >= padPx) rawY else (anchorBounds.bottom + padPx).coerceAtMost(
                            (windowSize.height - popupContentSize.height - padPx).coerceAtLeast(padPx)
                        )
                        return IntOffset(x, y)
                    }
                }
            }
            Popup(
                popupPositionProvider = posProvider,
                onDismissRequest = {
                    menuVisible = false
                    showFormatSubmenu = false
                },
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    clippingEnabled = false
                )
            ) {
                IosGlassReveal(visible = menuVisible) {
                    if (!showFormatSubmenu) {
                        Row(
                            modifier = Modifier
                                .floatingGlassPill(
                                    shape = RoundedCornerShape(18.dp),
                                    dark = isDark,
                                    elevation = 14.dp
                                )
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onCopyFn != null) {
                                ToolbarIconChip("Copy", Icons.Rounded.ContentCopy) {
                                    onCopyFn?.invoke(); menuVisible = false
                                }
                            }
                            if (onCutFn != null) {
                                ToolbarIconChip("Cut", Icons.Rounded.ContentCut) {
                                    onCutFn?.invoke(); menuVisible = false
                                }
                            }
                            if (onPasteFn != null) {
                                ToolbarIconChip("Paste", Icons.Rounded.ContentPaste) {
                                    onPasteFn?.invoke(); menuVisible = false
                                }
                            }
                            if (onSelectAllFn != null) {
                                ToolbarIconChip("All", Icons.Rounded.SelectAll) {
                                    onSelectAllFn?.invoke()
                                }
                            }
                            ToolbarIconChip("Format", Icons.Rounded.TextFormat, tint = BrandBlue) {
                                showFormatSubmenu = true
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .width(196.dp)
                                .floatingGlassPill(
                                    shape = RoundedCornerShape(20.dp),
                                    dark = isDark,
                                    elevation = 14.dp
                                )
                                .padding(vertical = 6.dp)
                        ) {
                            FormatMenuRow("Bold", Icons.Rounded.FormatBold) {
                                onApplyFormat(RichFormatStyle.BOLD)
                                menuVisible = false
                                showFormatSubmenu = false
                            }
                            FormatMenuRow("Italic", Icons.Rounded.FormatItalic) {
                                onApplyFormat(RichFormatStyle.ITALIC)
                                menuVisible = false
                                showFormatSubmenu = false
                            }
                            FormatMenuRow("Monospace", Icons.Rounded.Code) {
                                onApplyFormat(RichFormatStyle.MONO)
                                menuVisible = false
                                showFormatSubmenu = false
                            }
                            FormatMenuRow("Spoiler", Icons.Rounded.VisibilityOff) {
                                onApplyFormat(RichFormatStyle.SPOILER)
                                menuVisible = false
                                showFormatSubmenu = false
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            FormatMenuRow("Back", Icons.AutoMirrored.Rounded.ArrowBack) {
                                showFormatSubmenu = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolbarIconChip(
    label: String,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.height(1.dp))
        Text(label, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, color = tint, maxLines = 1)
    }
}

@Composable
private fun FormatMenuRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
