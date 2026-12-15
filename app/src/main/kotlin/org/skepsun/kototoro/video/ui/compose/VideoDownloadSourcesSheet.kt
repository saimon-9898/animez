package org.skepsun.kototoro.video.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.skepsun.kototoro.R
import org.skepsun.kototoro.core.util.FileSize

/** One downloadable source shown in [VideoDownloadSourcesSheet]. */
data class VideoDownloadSourceItem(
    val url: String,
    val title: String,
    val resolution: Int? = null,
    val kindLabel: String = "",
    val headers: Map<String, String> = emptyMap(),
    val subtitleCount: Int = 0,
    val isDirectFile: Boolean = false,
)

/** UI state for the download-sources popup. [sizes] is filled in by background probing. */
data class VideoDownloadSourcesUiState(
    val isLoading: Boolean = false,
    val items: List<VideoDownloadSourceItem> = emptyList(),
    val sizes: Map<String, Long> = emptyMap(),
    val error: String? = null,
)

/**
 * Popup listing every download source resolved for the current video page.
 * Opens automatically when resolution finishes (once per chapter) and can be
 * reopened from the floating download button or the overflow menu. The refresh
 * button hard-refreshes: sources are re-resolved from the source, bypassing the
 * list captured during playback preparation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDownloadSourcesSheet(
    state: VideoDownloadSourcesUiState,
    onDismissRequest: () -> Unit,
    onRefresh: () -> Unit,
    onDownload: (VideoDownloadSourceItem) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.download_video_sources),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                }
                IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.refresh_download_sources),
                    )
                }
            }
            when {
                state.isLoading && state.items.isEmpty() -> {
                    Row(
                        modifier = Modifier.padding(vertical = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(
                            text = stringResource(R.string.loading_),
                            modifier = Modifier.padding(start = 12.dp),
                        )
                    }
                }

                state.items.isEmpty() -> {
                    Column(modifier = Modifier.padding(vertical = 16.dp)) {
                        Text(
                            text = state.error ?: stringResource(R.string.no_download_sources),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onRefresh,
                            modifier = Modifier.padding(top = 12.dp),
                        ) {
                            Text(text = stringResource(R.string.retry))
                        }
                    }
                }

                else -> {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(state.items, key = { it.url }) { item ->
                            VideoDownloadSourceRow(
                                item = item,
                                sizeBytes = state.sizes[item.url],
                                onClick = { onDownload(item) },
                            )
                        }
                    }
                }
            }
            Spacer(
                modifier = Modifier
                    .height(8.dp)
                    .navigationBarsPadding(),
            )
        }
    }
}

@Composable
private fun VideoDownloadSourceRow(
    item: VideoDownloadSourceItem,
    sizeBytes: Long?,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val quality = item.resolution?.takeIf { it > 0 }?.let { "${it}p" }
        ?: item.title.ifBlank { item.kindLabel.ifBlank { stringResource(R.string.video_quality) } }
    val subtitleParts = listOfNotNull(
        item.kindLabel.takeIf { it.isNotBlank() },
        sizeBytes?.let { FileSize.BYTES.format(context, it) },
        item.subtitleCount.takeIf { it > 0 }?.let { count ->
            stringResource(R.string.download_subtitles_count, count)
        },
        item.title.takeIf { it.isNotBlank() && it != quality },
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = quality,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitleParts.isNotEmpty()) {
                Text(
                    text = subtitleParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onClick) {
            Icon(
                painter = painterResource(R.drawable.ic_download),
                contentDescription = stringResource(R.string.downloads),
            )
        }
    }
}
