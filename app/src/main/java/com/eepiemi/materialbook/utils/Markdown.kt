package com.eepiemi.materialbook.utils

sealed interface Block {
    data class Heading(val level: Int, val text: String) : Block
    data class Bullet(val indent: Int, val marker: String, val text: String) : Block
    data class Paragraph(val text: String) : Block
    data class Callout(val type: CalloutType, val blocks: List<Block>) : Block
    data class Quote(val blocks: List<Block>) : Block
    data class Code(val text: String) : Block
}

enum class CalloutType { Note, Tip, Important, Warning, Caution }

private val heading = Regex("^(#{1,6})\\s+(.*)$")
private val bullet = Regex("^(\\s*)([-*+]|\\d+\\.)\\s+(.*)$")
private val callout = Regex("^\\[!(NOTE|TIP|IMPORTANT|WARNING|CAUTION)]$", RegexOption.IGNORE_CASE)

fun parseMarkdown(markdown: String): List<Block> {
    val lines = markdown.replace("\r\n", "\n").split("\n")
    val blocks = mutableListOf<Block>()
    var open = false
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()
        when {
            trimmed.isEmpty() -> open = false

            trimmed.startsWith("```") -> {
                val code = mutableListOf<String>()
                while (++i < lines.size && !lines[i].trim().startsWith("```")) code += lines[i]
                blocks += Block.Code(code.joinToString("\n"))
                open = false
            }

            trimmed.startsWith(">") -> {
                val quoted = mutableListOf<String>()
                while (i < lines.size && lines[i].trim().startsWith(">")) {
                    quoted += lines[i].trim().removePrefix(">").removePrefix(" ")
                    i++
                }
                i--
                val type = callout.find(quoted.first().trim())?.groupValues?.get(1)
                blocks += if (type != null) {
                    Block.Callout(
                        CalloutType.entries.first { it.name.equals(type, ignoreCase = true) },
                        parseMarkdown(quoted.drop(1).joinToString("\n"))
                    )
                } else {
                    Block.Quote(parseMarkdown(quoted.joinToString("\n")))
                }
                open = false
            }

            heading.matches(trimmed) -> {
                val [hashes, text] = heading.find(trimmed)!!.destructured
                blocks += Block.Heading(hashes.length, text)
                open = false
            }

            bullet.matches(line) -> {
                val [space, marker, text] = bullet.find(line)!!.destructured
                blocks += Block.Bullet(
                    indent = space.length / 2,
                    marker = if (marker.first().isDigit()) marker else "•",
                    text = text
                )
                open = true
            }

            else -> {
                val last = blocks.lastOrNull()
                if (open && last is Block.Bullet) {
                    blocks[blocks.lastIndex] = last.copy(text = "${last.text} $trimmed")
                } else if (open && last is Block.Paragraph) {
                    blocks[blocks.lastIndex] = Block.Paragraph("${last.text} $trimmed")
                } else {
                    blocks += Block.Paragraph(trimmed)
                }
                open = true
            }
        }
        i++
    }
    return blocks
}

sealed interface Inline {
    data class Text(val text: String) : Inline
    data class Code(val text: String) : Inline
    data class Link(val children: List<Inline>, val url: String) : Inline
    data class Reference(val label: String, val url: String) : Inline // the auto-chipped commits, issues, pull requests or discussions are different from links, because it's GH that makes those links/shortens them
    data class Styled(val style: InlineStyle, val children: List<Inline>) : Inline
}

enum class InlineStyle { Bold, Italic, Underline, Strikethrough }

private val inlinePattern = Regex(
    listOf(
        "`([^`]+)`",                                                              // 1 code
        "\\[([^\\[\\]]+)]\\((https?://[^)\\s]+)\\)",                              // 2 label, 3 url
        "\\*\\*(.+?)\\*\\*",                                                      // 4 bold
        "<ins>(.+?)</ins>",                                                       // 5 underline
        "~~(.+?)~~",                                                              // 6 strikethrough
        "(?<![\\w*])\\*(?!\\s)([^*]+?)\\*(?![\\w*])",                             // 7 italic
        "(?<![\\w])_(?!\\s)([^_]+?)_(?![\\w])",                                   // 8 italic
        "(https?://[^\\s<>()]*[^\\s<>().,;:!?'\"])",                              // 9 bare url (in no world am I gonna seriously send people to a http:// URL so this is sufficient)
        "(?<![\\w/#&])#(\\d+)\\b",                                                // 10 #number
        "(?<![\\w/])(?=[0-9a-f]*\\d)(?=[0-9a-f]*[a-f])([0-9a-f]{7,40})(?![\\w])", // 11 bare hash
        "(?<![\\w@/.])@([A-Za-z0-9][A-Za-z0-9-]{0,38})(?![\\w-])"                 // 12 mention
    ).joinToString("|")
)

private val githubReference =
    Regex("^https://github\\.com/([\\w.-]+/[\\w.-]+)/(commit|issues|pull|discussions)/([0-9a-f]+)/?(#[\\w-]+)?$")

fun parseInline(text: String, repo: String): List<Inline> {
    val result = mutableListOf<Inline>()
    var last = 0
    for (match in inlinePattern.findAll(text)) {
        if (match.range.first > last) result += Inline.Text(text.substring(last, match.range.first))
        fun group(n: Int) = match.groups[n]?.value
        fun styled(style: InlineStyle, inner: String) = Inline.Styled(style, parseInline(inner, repo))
        result += when {
            group(1) != null -> Inline.Code(group(1)!!)
            group(3) != null -> {
                val url = group(3)!!
                // [3e2a751](…/commit/…) and [#12](…/issues/12) are also references, just in the way you'd go about doing it manually in MD instead of letting GH parse plaintext mentions
                // don't plan on doing mentions the "traditional" way, but if I somehow genuinely forget about GH parsing it's good to have fallback, so a changelog doesn't end up looking botched in-app
                val label = group(2)!!.trim('`')
                if (githubReference.matches(url) && label.matches(Regex("#\\d+|[0-9a-f]{7,40}"))) {
                    reference(url, repo)
                } else {
                    Inline.Link(parseInline(group(2)!!, repo), url)
                }
            }
            group(4) != null -> styled(InlineStyle.Bold, group(4)!!)
            group(5) != null -> styled(InlineStyle.Underline, group(5)!!)
            group(6) != null -> styled(InlineStyle.Strikethrough, group(6)!!)
            group(7) != null -> styled(InlineStyle.Italic, group(7)!!)
            group(8) != null -> styled(InlineStyle.Italic, group(8)!!)
            group(9) != null -> group(9)!!.let { url ->
                if (githubReference.matches(url)) reference(url, repo)
                else Inline.Link(listOf(Inline.Text(url)), url)
            }
            group(10) != null ->
                Inline.Reference("#${group(10)}", "https://github.com/$repo/issues/${group(10)}")
            group(11) != null -> group(11)!!.let {
                Inline.Reference(it.take(7), "https://github.com/$repo/commit/$it")
            }
            else -> group(12)!!.let { name ->
                Inline.Styled(
                    InlineStyle.Bold,
                    listOf(
                        Inline.Link(listOf(Inline.Text("@$name")), "https://github.com/$name")
                    )
                )
            }
        }
        last = match.range.last + 1
    }
    if (last < text.length) result += Inline.Text(text.substring(last))
    return result
}

private fun reference(url: String, repo: String): Inline.Reference {
    val [owner, kind, id] = githubReference.find(url)!!.destructured
    val other = !owner.equals(repo, ignoreCase = true)
    val label = if (kind == "commit") {
        (if (other) "$owner@" else "") + id.take(7)
    } else {
        (if (other) owner else "") + "#$id"
    }
    return Inline.Reference(label, url)
}