package com.switchcontrol.app.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.scanner.rememberSwitchScanner
import com.switchcontrol.app.ui.components.AppLogo
import com.switchcontrol.app.ui.components.LargeActionButton
import com.switchcontrol.app.ui.components.ScanStatusBar

private data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val body: String
)

/**
 * Three page introduction. Everything on it can be driven by the single
 * switch: the primary and secondary actions are a two-item scan.
 */
@Composable
fun OnboardingScreen(
    settings: AppSettings,
    onFinish: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                Icons.Rounded.TouchApp,
                "Built for one switch",
                "Use a Bluetooth switch, a keyboard key, or any device that acts like a keyboard. No gestures, no tiny targets."
            ),
            OnboardingPage(
                Icons.Rounded.Radar,
                "Automatic scanning",
                "Options light up one at a time. Press your switch when the one you want is highlighted."
            ),
            OnboardingPage(
                Icons.Rounded.Call,
                "Calls, messages and more",
                "Reach contacts, send preset messages, control media, manage your smart home and call for help."
            )
        )
    }
    var index by remember { mutableIntStateOf(0) }
    val page = pages[index]
    val isLast = index == pages.lastIndex

    val primaryLabel = if (isLast) "Start setup" else "Next"
    val secondaryLabel = if (index == 0) "Skip" else "Back"

    val scanner = rememberSwitchScanner(
        itemCount = 2,
        enabled = true,
        settings = settings,
        labels = listOf(primaryLabel, secondaryLabel),
        onSelect = { selected ->
            if (selected == 0) {
                if (isLast) onFinish() else index++
            } else {
                if (index == 0) onFinish() else index--
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLogo(size = 44.dp)
            TextButton(onClick = onFinish) {
                Text("Skip")
            }
        }

        Spacer(Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(Modifier.height(32.dp))
            Text(
                text = page.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = page.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            pages.indices.forEach { dot ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (dot == index) 12.dp else 8.dp)
                        .background(
                            if (dot == index) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            CircleShape
                        )
                )
            }
        }

        ScanStatusBar(scanner = scanner, labels = listOf(primaryLabel, secondaryLabel))
        Spacer(Modifier.height(12.dp))
        LargeActionButton(
            index = 0,
            scanner = scanner,
            label = primaryLabel,
            icon = if (isLast) Icons.Rounded.TouchApp else null,
            onClick = { if (isLast) onFinish() else index++ }
        )
        Spacer(Modifier.height(10.dp))
        LargeActionButton(
            index = 1,
            scanner = scanner,
            label = secondaryLabel,
            onClick = { if (index == 0) onFinish() else index-- },
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
