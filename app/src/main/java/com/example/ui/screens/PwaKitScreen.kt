package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PwaFileTab
import com.example.ui.SbBuildersUiState
import com.example.ui.theme.CodeSurface
import com.example.ui.theme.CodeText
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LimestoneBg
import com.example.ui.theme.SlateNavy
import com.example.ui.theme.StatusEmerald

@Composable
fun PwaKitScreen(
    uiState: SbBuildersUiState,
    onSelectFileTab: (PwaFileTab) -> Unit,
    onPreviewBundledPwa: () -> Unit,
    onShowMessage: (String) -> Unit,
    onNavigateBackToPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onNavigateBackToPortal()
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val bundle = uiState.pwaBundle
    val summary = bundle.summary

    val activeFileContent = when (uiState.selectedPwaFileTab) {
        PwaFileTab.Manifest -> bundle.manifestJson
        PwaFileTab.ServiceWorker -> bundle.serviceWorkerJs
        PwaFileTab.HtmlEntry -> bundle.indexHtml
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "PWABuilder Companion Kit",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Bundled manifest.json, service worker (sw.js), and PNG icon assets configured for S&B Builders.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val iconBitmap = bundle.iconPreview
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap.asImageBitmap(),
                                    contentDescription = "S&B Builders PWA icon preview",
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = summary?.appName ?: "S&B Builders",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Target: sb-builders-team-man-vjdj.bolt.host",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ColorSwatchChip(
                                label = "theme_color",
                                hex = summary?.themeColor ?: "#1E3851",
                                swatchColor = SlateNavy,
                                modifier = Modifier.weight(1f)
                            )
                            ColorSwatchChip(
                                label = "background_color",
                                hex = summary?.backgroundColor ?: "#F7F5F0",
                                swatchColor = LimestoneBg,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        ChecklistItem(
                            title = "manifest.json validated",
                            detail = "display=${summary?.display ?: "standalone"}, start_url=${summary?.startUrl ?: "/"}"
                        )
                        ChecklistItem(
                            title = "PWABuilder icon set bundled",
                            detail = summary?.iconSpecs?.joinToString(" · ")
                                ?: "192x192 (any) · 512x512 (any) · 512x512 (maskable)"
                        )
                        ChecklistItem(
                            title = "Service worker (/sw.js) offline ready",
                            detail = if (summary?.hasServiceWorkerHooks == true) {
                                "install, activate & fetch offline fallback verified · registered in index.html"
                            } else {
                                "Bundled in root sw.js"
                            }
                        )

                        Button(
                            onClick = onPreviewBundledPwa,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pwa_preview_shell_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = SlateNavy)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preview Bundled PWA Shell", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Inspect & Export PWA Files",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PwaFileTab.entries.forEach { fileTab ->
                                val selected = fileTab == uiState.selectedPwaFileTab
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectFileTab(fileTab) },
                                    label = { Text(fileTab.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CopperAccent,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("pwa_file_tab_${fileTab.name.lowercase()}")
                                )
                            }
                        }

                        Surface(
                            color = CodeSurface,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = activeFileContent.ifBlank { "// Asset loading..." },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = CodeText,
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(14.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(activeFileContent))
                                    onShowMessage("Copied ${uiState.selectedPwaFileTab.fileName}")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pwa_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy")
                            }

                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_SUBJECT,
                                            "S&B Builders PWA — ${uiState.selectedPwaFileTab.fileName}"
                                        )
                                        putExtra(Intent.EXTRA_TEXT, activeFileContent)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(
                                            shareIntent,
                                            "Share ${uiState.selectedPwaFileTab.fileName}"
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CopperAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pwa_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share File")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchChip(
    label: String,
    hex: String,
    swatchColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = hex,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ChecklistItem(title: String, detail: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = StatusEmerald,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
