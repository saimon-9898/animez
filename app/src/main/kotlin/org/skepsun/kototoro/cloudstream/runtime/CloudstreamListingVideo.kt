package org.skepsun.kototoro.cloudstream.runtime

import org.skepsun.kototoro.cloudstream.model.CloudstreamSource
import org.skepsun.kototoro.core.model.unwrap
import org.skepsun.kototoro.parsers.model.Content
import org.skepsun.kototoro.parsers.model.ContentChapter
import org.skepsun.kototoro.parsers.model.RATING_UNKNOWN

private val LISTING_SECTIONS = setOf("models", "sites", "networks", "categories")

/**
 * True when [ownerUrl] is a CloudStream listing page (model/channel/network/category)
 * and [chapterUrl] is a same-host standalone video page (/videos/<slug>/).
 */
internal fun isListingVideoEpisodeUrl(ownerUrl: String, chapterUrl: String): Boolean {
    if (chapterUrl == ownerUrl) return false
    fun hostAndSegments(u: String): List<String>? {
        val afterScheme = u.substringAfter("://", "")
        if (afterScheme.isBlank()) return null
        return afterScheme.split("/").filter { it.isNotBlank() }
    }
    val current = hostAndSegments(ownerUrl) ?: return false
    val episode = hostAndSegments(chapterUrl) ?: return false
    return current.size >= 3 && episode.size >= 3 &&
        current[0] == episode[0] &&
        current[1] in LISTING_SECTIONS &&
        episode[1] == "videos"
}

/**
 * True when this (CloudStream) content is a listing page and [chapterUrl] is one of
 * its standalone video pages — tapping such an episode should open the video's
 * details page instead of starting playback directly.
 */
internal fun Content.isCloudstreamListingVideoEpisode(chapterUrl: String): Boolean =
    source.unwrap() is CloudstreamSource && isListingVideoEpisodeUrl(url, chapterUrl)

/** Minimal details content for a standalone video episode, for openDetails(). */
internal fun ContentChapter.toCloudstreamVideoContent(owner: Content): Content = Content(
    id = url.hashCode().toLong(),
    title = title ?: owner.title,
    altTitles = emptySet(),
    url = url,
    publicUrl = url,
    rating = RATING_UNKNOWN,
    contentRating = owner.contentRating,
    coverUrl = null,
    tags = emptySet(),
    state = null,
    authors = emptySet(),
    source = owner.source,
)
