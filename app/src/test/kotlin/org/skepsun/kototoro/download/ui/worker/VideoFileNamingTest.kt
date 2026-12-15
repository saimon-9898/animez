package org.skepsun.kototoro.download.ui.worker

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Flat (no per-series subfolder) video downloads carry the series title in the file name.
 * Two series whose episodes share a title must not collide in the shared download directory.
 */
class VideoFileNamingTest {

    @Test
    fun `same episode title from different series produces different names`() {
        val first = flatVideoFileName("Frieren", "Episode 1", "mp4")
        val second = flatVideoFileName("One Piece", "Episode 1", "mp4")
        assertFalse(first == second, "Flat names from different series must differ: $first vs $second")
        assertEquals("Frieren - Episode_1.mp4", first)
        assertEquals("One_Piece - Episode_1.mp4", second)
    }

    @Test
    fun `illegal filename characters are sanitized in both parts`() {
        val name = flatVideoFileName("Re:Zero! (2024)", "Ep: 1? \"Start\"", "webm")
        assertFalse(name.any { it in ":*!?\"<>()|" }, "Name contains illegal characters: $name")
        assertTrue(name.endsWith(".webm"), "Name must keep the container extension: $name")
    }

    @Test
    fun `long titles are capped in utf-8 bytes`() {
        val longSeries = "测试标题".repeat(60)
        val longEpisode = "Episode ".repeat(40)
        val name = flatVideoFileName(longSeries, longEpisode, "mp4")
        val base = name.substringBeforeLast('.')
        assertTrue(
            base.toByteArray(Charsets.UTF_8).size <= MAX_FLAT_VIDEO_BASE_BYTES,
            "Base name exceeds ${MAX_FLAT_VIDEO_BASE_BYTES} bytes: $base",
        )
        assertTrue(name.endsWith(".mp4"))
        assertFalse(base.endsWith('-') || base.endsWith('_'), "Base name must be trimmed: $base")
    }

    @Test
    fun `fullwidth and blank inputs fall back to untitled`() {
        assertEquals("untitled - Episode_1.mp4", flatVideoFileName("", "Episode 1", "mp4"))
        assertEquals("untitled - untitled.mp4", flatVideoFileName("!!!", "???", "mp4"))
    }

    @Test
    fun `leading dot in extension is normalized`() {
        assertEquals("Show - Ep_2.mkv", flatVideoFileName("Show", "Ep 2", ".mkv"))
        assertEquals("Show - Ep_2.mp4", flatVideoFileName("Show", "Ep 2", ""))
    }
}
