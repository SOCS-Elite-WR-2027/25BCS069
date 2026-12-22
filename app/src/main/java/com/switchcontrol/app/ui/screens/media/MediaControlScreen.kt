package com.switchcontrol.app.ui.screens.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AccessibleCard
import com.switchcontrol.app.ui.components.ScanStatusBar
import com.switchcontrol.app.ui.components.ScreenScaffold
import com.switchcontrol.app.ui.components.SectionCard
import com.switchcontrol.app.utils.ServiceLocator

private data class MediaAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val perform: () -> Unit
)

@Composable
fun MediaControlScreen(
    settings: AppSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val media = remember(context) { ServiceLocator.mediaController }
    val maxVolume = remember(media) { media.maxVolume() ?: 0 }
    var volume by remember(media) { mutableIntStateOf(media.currentVolume() ?: 0) }
    var message by remember { mutableStateOf<String?>(null) }

    val actions = listOf(
        MediaAction("Play / Pause", "Active media app", Icons.Rounded.Pause) { media.playPause() },
        MediaAction("Next track", "Active media app", Icons.Rounded.SkipNext) { media.next() },
        MediaAction("Previous track", "Active media app", Icons.Rounded.SkipPrevious) { media.previous() },
        MediaAction("Volume up", "Media volume", Icons.Rounded.VolumeUp) {
            volume = media.volumeUp() ?: volume
            message = "Media volume: $volume of $maxVolume"
        },
        MediaAction("Volume down", "Media volume", Icons.Rounded.VolumeDown) {
            volume = media.volumeDown() ?: volume
            message = "Media volume: $volume of $maxVolume"
        }
    )

    val scanner = rememberSwitchScanner(
        itemCount = actions.size,
        enabled = settings.appScanningEnabled,
        settings = settings,
        labels = actions.map { it.title },
        onSelect = { index -> actions.getOrNull(index)?.perform?.invoke() }
    )

    ScreenScaffold(title = "Media control", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard(title = "Volume", icon = Icons.Rounded.VolumeUp) {
                    LinearProgressIndicator(
                        progress = { if (maxVolume == 0) 0f else volume.toFloat() / maxVolume },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "$volume of $maxVolume",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item { ScanStatusBar(scanner = scanner, labels = actions.map { it.title }) }

            itemsIndexed(actions) { index, action ->
                AccessibleCard(
                    index = index,
                    scanner = scanner,
                    title = action.title,
                    subtitle = action.subtitle,
                    icon = action.icon,
                    onClick = action.perform
                )
            }

            if (message != null) {
                item {
                    SectionCard {
                        Text(message!!, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Text(
                    "Play, pause and track controls are sent as standard media keys to whichever app owns the active media session. If nothing is playing, Android ignores them. Volume is adjusted directly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
