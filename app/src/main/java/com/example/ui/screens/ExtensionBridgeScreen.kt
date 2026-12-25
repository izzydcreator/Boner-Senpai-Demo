package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserProfile
import com.example.engine.DateHelper
import com.example.engine.ExtensionAssets
import com.example.ui.components.ArcadeCard
import com.example.ui.components.PrivacyMicroBanner
import com.example.ui.components.TagBadge
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkInk
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDim
import com.example.ui.theme.HotCoral
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Suppress("DEPRECATION")
@Composable
fun ExtensionBridgeScreen(
    profile: UserProfile,
    domains: List<String>,
    extensionSessionCount: Int,
    onImportJson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val bundle = remember(domains) { ExtensionAssets.buildBundle(domains) }
    var selectedFileIdx by remember { mutableIntStateOf(0) }
    var jsonInput by remember { mutableStateOf("") }
    var copiedBanner by remember { mutableStateOf<String?>(null) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let { content ->
                jsonInput = content
                onImportJson(content)
            }
        }
    }

    val lastSyncLabel = remember(profile.lastExtensionSyncMs) {
        val ms = profile.lastExtensionSyncMs ?: return@remember "No import yet"
        DateHelper.formatShortDateTime(ms)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("extension_bridge_list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "MV3 Extension Bridge",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Chrome & Firefox Manifest V3 companion synced via zero-permission JSON import.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
            }
        }

        // Status Card
        item {
            ArcadeCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricCyanDim),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Extension, contentDescription = null, tint = ElectricCyan)
                        }
                        Column {
                            Text("Bridge Status", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("Last import: $lastSyncLabel", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                    TagBadge(
                        text = if (extensionSessionCount > 0) "$extensionSessionCount LOGGED" else "READY",
                        color = if (extensionSessionCount > 0) AcidLime else ElectricCyan,
                        backgroundColor = if (extensionSessionCount > 0) AcidLimeDim else ElectricCyanDim,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${domains.size} tracked domains configured", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text("Local-only", style = MaterialTheme.typography.labelSmall, color = AcidLime)
                }
                Spacer(modifier = Modifier.height(10.dp))
                PrivacyMicroBanner(
                    "Android Creator-Program safe: zero AccessibilityService, zero screen reading, zero browser spying. Import only domain + duration + timestamp.",
                )
            }
        }

        // Import JSON Panel
        item {
            ArcadeCard {
                Text("Import Extension Export JSON", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Click 'Copy Export JSON' in the browser extension popup, then paste or open the file below.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("Extension JSON payload") },
                    placeholder = { Text("{\"sessions\":[{\"domain\":\"...\",\"durationSeconds\":600}]}") },
                    minLines = 4,
                    maxLines = 8,
                    colors = arcadeTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extension_json_input"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onImportJson(jsonInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("import_extension_json_button"),
                    ) {
                        Text("Import Logs", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { openDocLauncher.launch(arrayOf("application/json", "text/plain")) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.height(50.dp),
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open File", color = ElectricCyan)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = { jsonInput = ExtensionAssets.buildSamplePayload(domains) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("fill_sample_json_button"),
                ) {
                    Text("Fill Sample Payload (Test Parser)", color = TextSecondary)
                }
            }
        }

        // Manifest V3 Source Bundle Viewer
        item {
            val activeFile = bundle[selectedFileIdx.coerceIn(bundle.indices)]
            ArcadeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Desktop Extension Package", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Load unpacked in Chrome/Firefox (tabs + storage + alarms only).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    }
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = AmberGold)
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    bundle.forEachIndexed { idx, file ->
                        val selected = idx == selectedFileIdx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ElectricCyanDim else SurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) ElectricCyan else OutlineSubtle),
                            modifier = Modifier.clickable {
                                selectedFileIdx = idx
                                copiedBanner = null
                            },
                        ) {
                            Text(
                                text = file.fileName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) ElectricCyan else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkInk)
                        .padding(12.dp),
                ) {
                    Text(
                        text = activeFile.content,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = AcidLime.copy(alpha = 0.9f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(activeFile.content))
                        copiedBanner = "Copied ${activeFile.fileName}!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = DarkInk),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("copy_extension_file_button"),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(copiedBanner ?: "Copy ${activeFile.fileName}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
