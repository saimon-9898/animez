package org.skepsun.kototoro.download.ui.worker

/**
 * Pure planning logic for segmented (multi-connection) direct downloads.
 *
 * A download is split into disjoint byte ranges, fetched in parallel with Range
 * requests into per-segment part files, then concatenated. Planning is kept pure
 * so the range math can be unit-tested without any network or storage.
 */
internal data class SegmentRange(
    val index: Int,
    val start: Long,
    val endInclusive: Long,
) {
    val length: Long
        get() = endInclusive - start + 1
}

internal object SegmentedDownloadPlanner {

    /** Parallel connections opened for one segmented download. */
    const val SEGMENT_COUNT = 4

    /** Below this size a single stream is just as fast and far simpler to resume. */
    const val MIN_SEGMENTED_TOTAL_BYTES = 8L * 1024 * 1024

    /**
     * Splits [totalBytes] into [segmentCount] contiguous ranges covering the whole
     * file exactly once, or returns null when segmenting is not worthwhile.
     */
    fun plan(totalBytes: Long, segmentCount: Int = SEGMENT_COUNT): List<SegmentRange>? {
        if (totalBytes < MIN_SEGMENTED_TOTAL_BYTES || segmentCount < 2) {
            return null
        }
        val count = minOf(segmentCount.toLong(), totalBytes).toInt()
        val baseSize = totalBytes / count
        val remainder = (totalBytes % count).toInt()
        return List(count) { index ->
            val start = index * baseSize + minOf(index, remainder)
            val length = baseSize + if (index < remainder) 1L else 0L
            SegmentRange(index = index, start = start, endInclusive = start + length - 1)
        }
    }

    /**
     * Parses the total size from a `Content-Range` header such as
     * `bytes 0-1048575/268435456`. Returns null for `*`, malformed input, or zero.
     */
    fun parseTotalFromContentRange(headerValue: String?): Long? {
        val total = headerValue
            ?.substringAfterLast('/', "")
            ?.trim()
            ?.toLongOrNull()
            ?: return null
        return total.takeIf { it > 0L }
    }
}
