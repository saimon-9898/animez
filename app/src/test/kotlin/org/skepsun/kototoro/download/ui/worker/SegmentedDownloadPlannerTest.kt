package org.skepsun.kototoro.download.ui.worker

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SegmentedDownloadPlannerTest {

    @Test
    fun `ranges cover the whole file exactly once`() {
        val total = 100L * 1024 * 1024 + 12345L
        val ranges = SegmentedDownloadPlanner.plan(total)
            ?: error("expected a plan for a large file")
        assertEquals(SegmentedDownloadPlanner.SEGMENT_COUNT, ranges.size)
        assertEquals(0L, ranges.first().start)
        assertEquals(total - 1, ranges.last().endInclusive)
        assertEquals(total, ranges.sumOf { it.length })
        ranges.zipWithNext().forEach { (current, next) ->
            assertEquals(current.endInclusive + 1, next.start, "gap or overlap after segment ${current.index}")
        }
        val lengths = ranges.map { it.length }
        assertTrue(
            lengths.max() - lengths.min() <= 1,
            "segments should differ by at most one byte: $lengths",
        )
    }

    @Test
    fun `small files are not segmented`() {
        assertNull(SegmentedDownloadPlanner.plan(SegmentedDownloadPlanner.MIN_SEGMENTED_TOTAL_BYTES - 1))
        assertNull(SegmentedDownloadPlanner.plan(0L))
        assertNull(SegmentedDownloadPlanner.plan(-1L))
        assertTrue(SegmentedDownloadPlanner.plan(SegmentedDownloadPlanner.MIN_SEGMENTED_TOTAL_BYTES) != null)
    }

    @Test
    fun `single connection request is never segmented`() {
        assertNull(SegmentedDownloadPlanner.plan(64L * 1024 * 1024, segmentCount = 1))
    }

    @Test
    fun `total is parsed from Content-Range`() {
        assertEquals(
            268435456L,
            SegmentedDownloadPlanner.parseTotalFromContentRange("bytes 0-1048575/268435456"),
        )
        assertEquals(12345L, SegmentedDownloadPlanner.parseTotalFromContentRange("bytes 0-0/12345"))
        assertNull(SegmentedDownloadPlanner.parseTotalFromContentRange("bytes */*"))
        assertNull(SegmentedDownloadPlanner.parseTotalFromContentRange(null))
        assertNull(SegmentedDownloadPlanner.parseTotalFromContentRange("bytes 0-0/"))
        assertNull(SegmentedDownloadPlanner.parseTotalFromContentRange("bytes 0-0/0"))
    }
}
