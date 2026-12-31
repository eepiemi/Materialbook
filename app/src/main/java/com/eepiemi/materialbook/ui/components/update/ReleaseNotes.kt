package com.eepiemi.materialbook.ui.components.update

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.eepiemi.materialbook.utils.Block
import com.eepiemi.materialbook.utils.CalloutType
import com.eepiemi.materialbook.utils.Inline
import com.eepiemi.materialbook.utils.InlineStyle
import com.eepiemi.materialbook.utils.REPO
import com.eepiemi.materialbook.utils.parseInline
import com.eepiemi.materialbook.utils.parseMarkdown
import kotlin.math.max
import kotlin.math.min

@Composable
fun ReleaseNotes(markdown: String, modifier: Modifier = Modifier) {
    val blocks = remember(markdown) { parseMarkdown(markdown) }
    Blocks(blocks, modifier)
}

@Composable
private fun Blocks(blocks: List<Block>, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        blocks.forEach { block ->
            when (block) {
                is Block.Heading -> Column(modifier = Modifier.padding(top = 8.dp)) {
                    MarkdownText(
                        block.text,
                        when (block.level) {
                            1 -> MaterialTheme.typography.headlineMedium
                            2 -> MaterialTheme.typography.titleLarge
                            else -> MaterialTheme.typography.titleMedium
                        }.copy(fontWeight = FontWeight.SemiBold)
                    )
                    if (block.level <= 2) HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                }

                is Block.Bullet -> Row(
                    modifier = Modifier.padding(start = (block.indent * 16).dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(block.marker, style = MaterialTheme.typography.bodyMedium)
                    MarkdownText(block.text, MaterialTheme.typography.bodyMedium)
                }

                is Block.Paragraph -> MarkdownText(block.text, MaterialTheme.typography.bodyMedium)

                is Block.Callout -> Callout(block)

                is Block.Quote -> SideBar(MaterialTheme.colorScheme.outlineVariant) {
                    Blocks(block.blocks)
                }

                is Block.Code -> Text(
                    block.text,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun SideBar(color: Color, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind { drawRect(color, size = Size(3.dp.toPx(), size.height)) }
            .padding(start = 15.dp, top = 4.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) { content() }
}

@Composable
private fun Callout(callout: Block.Callout) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    fun pick(light: Long, night: Long) = Color(if (dark) night else light)
    val [icon, color] = when (callout.type) {
        CalloutType.Note -> Icons.Outlined.Info to pick(0xFF0969DA, 0xFF4493F8)
        CalloutType.Tip -> Icons.Outlined.Lightbulb to pick(0xFF1A7F37, 0xFF3FB950)
        CalloutType.Important -> Icons.Outlined.Feedback to pick(0xFF8250DF, 0xFFAB7DF8)
        CalloutType.Warning -> Icons.Outlined.WarningAmber to pick(0xFF9A6700, 0xFFD29922)
        CalloutType.Caution -> Icons.Outlined.Report to pick(0xFFCF222E, 0xFFF85149)
    }
    SideBar(color) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(callout.type.name, style = MaterialTheme.typography.titleSmall, color = color)
        }
        Blocks(callout.blocks)
    }
}

private class Chip(val start: Int, val end: Int, val color: Color)

// text with inline MD; drawing chips behind it, since spans can't exactly have round corners.
@Composable
private fun MarkdownText(text: String, style: TextStyle) {
    val accent = MaterialTheme.colorScheme.primary
    val neutral = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val [annotated, chips] = remember(text, accent, neutral) {
        val chips = mutableListOf<Chip>()
        val annotated = buildAnnotatedString {
            appendInlines(parseInline(text, REPO), accent, neutral, chips)
        }
        annotated to chips.toList()
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = annotated,
        style = style,
        onTextLayout = { layout = it },
        modifier = Modifier.drawBehind {
            val result = layout ?: return@drawBehind
            chips.forEach { chip ->
                if (chip.end > result.layoutInput.text.length) return@forEach
                val firstLine = result.getLineForOffset(chip.start)
                val lastLine = result.getLineForOffset(chip.end - 1)
                for (line in firstLine..lastLine) {
                    val from = max(chip.start, result.getLineStart(line))
                    val to = min(chip.end, result.getLineEnd(line))
                    if (to <= from) continue
                    val left = result.getBoundingBox(from).left
                    val right = result.getBoundingBox(to - 1).right
                    val top = result.getLineTop(line)
                    drawRoundRect(
                        color = chip.color,
                        topLeft = Offset(left, top + 1.dp.toPx()),
                        size = Size(right - left, result.getLineBottom(line) - top - 2.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                }
            }
        }
    )
}

private fun AnnotatedString.Builder.appendInlines(
    inlines: List<Inline>,
    accent: Color,
    neutral: Color,
    chips: MutableList<Chip>
) {
    val mono = SpanStyle(fontFamily = FontFamily.Monospace, fontSize = 0.9.em)
    fun chip(label: String, color: Color) {
        val start = length
        // side padding of the chip is achieved by the thin no-break spaces here. it's a neat hack.
        append("\u202F$label\u202F")
        chips += Chip(start, length, color)
    }
    inlines.forEach { inline ->
        when (inline) {
            is Inline.Text -> append(inline.text)

            is Inline.Code -> withStyle(mono) { chip(inline.text, neutral) }

            is Inline.Reference -> withLink(
                LinkAnnotation.Url(
                    inline.url,
                    TextLinkStyles(mono.copy(color = accent, textDecoration = TextDecoration.Underline))
                )
            ) { chip(inline.label, accent.copy(alpha = 0.14f)) }

            is Inline.Link -> withLink(
                LinkAnnotation.Url(
                    inline.url,
                    TextLinkStyles(SpanStyle(color = accent, textDecoration = TextDecoration.Underline))
                )
            ) { appendInlines(inline.children, accent, neutral, chips) }

            is Inline.Styled -> withStyle(
                when (inline.style) {
                    InlineStyle.Bold -> SpanStyle(fontWeight = FontWeight.Bold)
                    InlineStyle.Italic -> SpanStyle(fontStyle = FontStyle.Italic)
                    InlineStyle.Underline -> SpanStyle(textDecoration = TextDecoration.Underline)
                    InlineStyle.Strikethrough -> SpanStyle(textDecoration = TextDecoration.LineThrough)
                }
            ) { appendInlines(inline.children, accent, neutral, chips) }
        }
    }
}