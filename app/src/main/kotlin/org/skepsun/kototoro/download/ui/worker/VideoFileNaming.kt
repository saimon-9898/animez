package org.skepsun.kototoro.download.ui.worker

import org.skepsun.kototoro.core.util.ext.toFileNameSafe

/**
 * Flat video download file names.
 *
 * Videos are saved directly into the configured video download directory — no per-series
 * subfolder. The series title is therefore part of every file name: without it, two series
 * would both produce "Episode 1.mp4" in the same directory and overwrite (or be mistaken
 * for) each other's downloads.
 *
 * The base name is capped in UTF-8 bytes rather than chars: the common 255-byte filename
 * limit leaves little room for CJK titles (3 bytes per char), and downstream names append
 * ".part" while downloading plus "_sub_<lang>"/"_aud_<lang>" for external tracks.
 */
internal const val MAX_FLAT_VIDEO_BASE_BYTES = 160

private const val FLAT_VIDEO_SEPARATOR = " - "

internal fun flatVideoFileName(seriesTitle: String, episodeTitle: String, ext: String): String {
    val series = sanitizeFileNamePart(seriesTitle)
    val episode = sanitizeFileNamePart(episodeTitle)
    val cleanExt = ext.trim().trimStart('.').ifBlank { "mp4" }
    // Series comes first, so byte-capping the tail trims the episode title before the series.
    val base = truncateUtf8Bytes("$series$FLAT_VIDEO_SEPARATOR$episode", MAX_FLAT_VIDEO_BASE_BYTES)
        .trimEnd('_', '-', ' ')
        .ifBlank { "untitled" }
    return "$base.$cleanExt"
}

private fun sanitizeFileNamePart(raw: String): String =
    raw.toFileNameSafe().trim('_', '-', ' ').ifBlank { "untitled" }

private fun truncateUtf8Bytes(value: String, maxBytes: Int): String {
    if (value.toByteArray(Charsets.UTF_8).size <= maxBytes) {
        return value
    }
    var result = value
    while (result.isNotEmpty() && result.toByteArray(Charsets.UTF_8).size > maxBytes) {
        result = result.dropLast(1)
    }
    return result
}
