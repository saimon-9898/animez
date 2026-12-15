package org.skepsun.kototoro.details.ui

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.skepsun.kototoro.cloudstream.runtime.isListingVideoEpisodeUrl

class SameEntityVariantUrlTest {

    @Test
    fun `model category and sort variants of the same model match`() {
        val base = "https://www.wowxxx.to/models/giselle-palmer/"
        assertTrue(isSameEntityVariantUrl(base, "https://www.wowxxx.to/models/giselle-palmer/facial/"))
        assertTrue(
            isSameEntityVariantUrl(base, "https://www.wowxxx.to/models/giselle-palmer/facial/latest-updates/"),
        )
        assertTrue(isSameEntityVariantUrl(base, "https://www.wowxxx.to/models/giselle-palmer/top-rated/2/"))
        assertTrue(
            isSameEntityVariantUrl(
                "https://www.wowxxx.to/models/giselle-palmer/facial/latest-updates/",
                "https://www.wowxxx.to/models/giselle-palmer/pov/top-rated/",
            ),
        )
    }

    @Test
    fun `site network and category sort variants match`() {
        assertTrue(
            isSameEntityVariantUrl(
                "https://www.wowxxx.to/sites/nubile-films/",
                "https://www.wowxxx.to/sites/nubile-films/most-popular/",
            ),
        )
        assertTrue(
            isSameEntityVariantUrl(
                "https://www.wowxxx.to/networks/tushy-com/",
                "https://www.wowxxx.to/networks/tushy-com/latest-updates/",
            ),
        )
        assertTrue(
            isSameEntityVariantUrl(
                "https://www.wowxxx.to/categories/pov/",
                "https://www.wowxxx.to/categories/pov/top-rated/",
            ),
        )
    }

    @Test
    fun `different entity different host and non-listing sections do not match`() {
        val base = "https://www.wowxxx.to/models/giselle-palmer/"
        assertFalse(isSameEntityVariantUrl(base, "https://www.wowxxx.to/models/haley-reed/"))
        assertFalse(isSameEntityVariantUrl(base, "https://www.wowxxx.to/sites/giselle-palmer/"))
        assertFalse(isSameEntityVariantUrl(base, "https://example.com/models/giselle-palmer/facial/"))
        assertFalse(
            isSameEntityVariantUrl(
                "https://www.wowxxx.to/videos/some-video/",
                "https://www.wowxxx.to/videos/other-video/",
            ),
        )
        assertFalse(isSameEntityVariantUrl(base, "models/giselle-palmer/facial/"))
        assertFalse(isSameEntityVariantUrl(base, "https://www.wowxxx.to/models/"))
    }

    @Test
    fun `listing pages treat same-host video pages as detail episodes`() {
        assertTrue(
            isListingVideoEpisodeUrl(
                "https://www.wowxxx.to/models/giselle-palmer/",
                "https://www.wowxxx.to/videos/fuck-my-uncle/",
            ),
        )
        assertTrue(
            isListingVideoEpisodeUrl(
                "https://www.wowxxx.to/networks/mom-lover/",
                "https://www.wowxxx.to/videos/some-video/",
            ),
        )
        assertTrue(
            isListingVideoEpisodeUrl(
                "https://www.wowxxx.to/categories/pov/latest-updates/",
                "https://www.wowxxx.to/videos/some-video/",
            ),
        )
    }

    @Test
    fun `non-listing pages and non-video episodes keep direct playback`() {
        assertFalse(
            isListingVideoEpisodeUrl(
                "https://www.wowxxx.to/videos/some-video/",
                "https://www.wowxxx.to/videos/other-video/",
            ),
        )
        assertFalse(
            isListingVideoEpisodeUrl(
                "https://www.wowxxx.to/models/giselle-palmer/",
                "https://example.com/videos/fuck-my-uncle/",
            ),
        )
        assertFalse(
            isListingVideoEpisodeUrl(
                "https://www.wowxxx.to/models/giselle-palmer/",
                "https://www.wowxxx.to/models/haley-reed/",
            ),
        )
    }
}
