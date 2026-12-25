package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HobbyCatalog
import com.example.data.UserProfile
import com.example.ui.components.ArcadeCard
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.PrivacyMicroBanner
import com.example.ui.components.TagBadge
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkInk
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HotCoral
import com.example.ui.theme.HotCoralDim
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    under18Blocked: Boolean,
    onUnder18: () -> Unit,
    onExitApp: () -> Unit,
    onComplete: (UserProfile) -> Unit,
) {
    if (under18Blocked) {
        Under18ExitScreen(onExitApp = onExitApp)
        return
    }

    var step by remember { mutableIntStateOf(0) } // 0=AgeGate, 1=Profile, 2=Consent, 3=Followups, 4=Privacy
    var ageInput by remember { mutableStateOf("") }
    var ageError by remember { mutableStateOf<String?>(null) }

    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var cityPopText by remember { mutableStateOf("") }
    val selectedHobbies = remember { mutableStateListOf<String>() }
    val customHobbies = remember { mutableStateListOf<String>() }
    var customHobbyInput by remember { mutableStateOf("") }

    var consentPersonalization by remember { mutableStateOf(false) }
    val followUpAnswers = remember { mutableStateMapOf<String, String>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141126), VoidBg, Color(0xFF0A0910)),
                ),
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp),
        ) {
            // Top step progress header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    IconButton(
                        onClick = {
                            step = when (step) {
                                4 -> if (consentPersonalization && selectedHobbies.isNotEmpty()) 3 else 2
                                else -> step - 1
                            }
                        },
                        modifier = Modifier.testTag("onboarding_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val totalDots = if (consentPersonalization) 5 else 4
                    repeat(totalDots) { idx ->
                        val active = idx <= (if (!consentPersonalization && step >= 4) step - 1 else step)
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (active) AcidLime else OutlineSubtle),
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.size(48.dp))
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "onboarding_step",
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (currentStep) {
                        0 -> {
                            // Step 1: Age Gate
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(1.dp, OutlineSubtle, RoundedCornerShape(24.dp)),
                            ) {
                                LocalArtworkImage(
                                    resId = R.drawable.img_onboarding_hero_1798233830897,
                                    contentDescription = stringResource(R.string.cd_onboarding_hero),
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, VoidBg.copy(alpha = 0.85f)),
                                            ),
                                        ),
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    TagBadge("18+ ADULTS ONLY", HotCoral, HotCoralDim)
                                    TagBadge("LOCAL-FIRST", AcidLime, AcidLimeDim)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = stringResource(R.string.app_tagline),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AcidLime,
                                )
                                Text(
                                    text = "A playful, dark-humor habit arcade with streaks, XP, estimates, and cheeky roasts. Zero guilt, zero medical talk, zero cloud spying.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary,
                                )
                            }

                            ArcadeCard(borderColor = HotCoral.copy(alpha = 0.45f)) {
                                Text(
                                    text = "Input your age below",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Strictly 18+ to enter. If under 18, this app exits immediately.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                OutlinedTextField(
                                    value = ageInput,
                                    onValueChange = { raw ->
                                        ageInput = raw.filter { it.isDigit() }.take(3)
                                        ageError = null
                                    },
                                    label = { Text("Your age") },
                                    placeholder = { Text("e.g., 24") },
                                    singleLine = true,
                                    isError = ageError != null,
                                    supportingText = ageError?.let { msg -> { Text(msg) } },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = arcadeTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("age_input_field"),
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        val parsed = ageInput.toIntOrNull()
                                        when {
                                            parsed == null || parsed < 5 -> ageError = "Enter a real age number first."
                                            parsed < 18 -> onUnder18()
                                            parsed > 120 -> ageError = "Unless you're a vampire, try under 120."
                                            else -> step = 1
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AcidLime,
                                        contentColor = DarkInk,
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("age_confirm_button"),
                                ) {
                                    Text("Confirm 18+ & Enter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                                }
                            }
                            PrivacyMicroBanner(stringResource(R.string.privacy_note_short))
                        }

                        1 -> {
                            // Step 2: Basic Profile
                            Text(
                                text = "Player Profile",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "All optional & editable in Settings. Used purely for jokes and population comparisons.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                            )

                            ArcadeCard {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it.take(30) },
                                    label = { Text("Nickname / Name (optional)") },
                                    placeholder = { Text("e.g., Alex") },
                                    singleLine = true,
                                    colors = arcadeTextFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_name_input"),
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it.take(32) },
                                        label = { Text("Your city (optional)") },
                                        placeholder = { Text("e.g., Lagos") },
                                        singleLine = true,
                                        colors = arcadeTextFieldColors(),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .testTag("profile_city_input"),
                                    )
                                    OutlinedTextField(
                                        value = cityPopText,
                                        onValueChange = { cityPopText = it.filter { ch -> ch.isDigit() }.take(9) },
                                        label = { Text("Pop.") },
                                        placeholder = { Text("250000") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = arcadeTextFieldColors(),
                                        modifier = Modifier.weight(0.9f),
                                    )
                                }
                            }

                            ArcadeCard {
                                Text(
                                    text = "Pick your hobbies",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Multi-select for better banter later.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    HobbyCatalog.presets.forEach { preset ->
                                        val selected = preset.id in selectedHobbies
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (selected) AcidLimeDim else SurfaceElevated,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) AcidLime else OutlineSubtle,
                                            ),
                                            modifier = Modifier
                                                .clickable {
                                                    if (selected) selectedHobbies.remove(preset.id)
                                                    else selectedHobbies.add(preset.id)
                                                }
                                                .testTag("hobby_chip_${preset.id}"),
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(preset.emoji)
                                                Text(
                                                    text = preset.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) AcidLime else TextPrimary,
                                                )
                                                if (selected) {
                                                    Icon(
                                                        Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = AcidLime,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    customHobbies.forEach { custom ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = HotCoralDim,
                                            border = BorderStroke(1.dp, HotCoral),
                                            modifier = Modifier.clickable { customHobbies.remove(custom) },
                                        ) {
                                            Text(
                                                text = "$custom ×",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = HotCoral,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = customHobbyInput,
                                        onValueChange = { customHobbyInput = it.take(22) },
                                        label = { Text("Add custom hobby") },
                                        singleLine = true,
                                        colors = arcadeTextFieldColors(),
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = {
                                            val cleaned = customHobbyInput.trim()
                                            if (cleaned.isNotBlank() && cleaned !in customHobbies) {
                                                customHobbies.add(cleaned)
                                                customHobbyInput = ""
                                            }
                                        },
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(SurfaceElevated)
                                            .testTag("add_custom_hobby_button"),
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add custom hobby", tint = AcidLime)
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { step = 2 },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, OutlineSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                ) {
                                    Text("Skip", color = TextSecondary)
                                }
                                Button(
                                    onClick = { step = 2 },
                                    colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1.6f)
                                        .height(52.dp)
                                        .testTag("profile_next_button"),
                                ) {
                                    Text("Next", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                                }
                            }
                        }

                        2 -> {
                            // Step 3: Optional Consent
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(HotCoralDim)
                                    .border(1.dp, HotCoral, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = HotCoral,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Text(
                                text = "Allow Boner Senpai to know you more?",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "If allowed, Senpai asks quick follow-ups about your hobbies to craft cheeky comments when you log offline sessions (like asking if you paused your favorite game). Everything stays 100% on your device.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                            )

                            ArcadeCard(borderColor = AmberGold.copy(alpha = 0.4f)) {
                                Text("Preview Roast Style", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "“Hmm, did you do that while playing GTA 6 with Lucia? 😏”",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "If you skip, you'll still get fun generic comments.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    consentPersonalization = true
                                    step = if (selectedHobbies.isNotEmpty()) 3 else 4
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("consent_allow_button"),
                            ) {
                                Text("Allow Personalization", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    consentPersonalization = false
                                    step = 4
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, OutlineSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("consent_skip_button"),
                            ) {
                                Text("Skip — Keep It Generic", color = TextSecondary)
                            }
                        }

                        3 -> {
                            // Step 3b: Hobby follow-ups
                            Text(
                                text = "Quick Lore Drop",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Answer only what you want. Purely fuel for playful local roasts.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                            )

                            val presets = selectedHobbies.mapNotNull { HobbyCatalog.byId(it) }
                            presets.forEach { preset ->
                                ArcadeCard {
                                    Text(
                                        text = "${preset.emoji}  ${preset.followUpQuestion}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = followUpAnswers[preset.id] ?: "",
                                        onValueChange = { followUpAnswers[preset.id] = it.take(60) },
                                        placeholder = { Text(preset.followUpPlaceholder) },
                                        singleLine = true,
                                        colors = arcadeTextFieldColors(),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }

                            Button(
                                onClick = { step = 4 },
                                colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("followups_next_button"),
                            ) {
                                Text("Continue", fontWeight = FontWeight.Bold)
                            }
                        }

                        4 -> {
                            // Step 4: Privacy & Extension Bridge Intro
                            Text(
                                text = "Privacy Promise",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Minimal permissions, local-first database, zero sneaky tracking.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                            )

                            ArcadeCard(borderColor = ElectricCyan.copy(alpha = 0.45f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = ElectricCyan)
                                    Text("What this app stores locally", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                BulletLine("✓  Only domain name, start time, and duration", AcidLime)
                                BulletLine("✓  Stored in local on-device Room SQLite database", AcidLime)
                                BulletLine("✗  Zero page content, zero keystrokes, zero media", HotCoral)
                                BulletLine("✗  Zero cloud backend, zero ads, zero Accessibility spying", HotCoral)
                            }

                            ArcadeCard {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.Extension, contentDescription = null, tint = AmberGold)
                                    Text("Companion MV3 Extension", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "The Extension tab includes copyable Chrome/Firefox Manifest V3 files. Paste or import its JSON export anytime — or just use quick offline manual logging right here on Android.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }

                            Button(
                                onClick = {
                                    onComplete(
                                        UserProfile(
                                            onboarded = true,
                                            ageConfirmed18Plus = true,
                                            age = ageInput.toIntOrNull(),
                                            name = name.trim(),
                                            city = city.trim(),
                                            cityPopulation = cityPopText.toLongOrNull()?.takeIf { it > 0 } ?: 250_000L,
                                            hobbies = selectedHobbies.toList(),
                                            customHobbies = customHobbies.toList(),
                                            consentPersonalization = consentPersonalization,
                                            followUpAnswers = followUpAnswers.filterValues { it.isNotBlank() }.toMap(),
                                        ),
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = DarkInk),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("launch_dashboard_button"),
                            ) {
                                Text("Enter the Arcade", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = {
                                    onComplete(
                                        UserProfile(onboarded = true, ageConfirmed18Plus = true, age = ageInput.toIntOrNull()),
                                    )
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .testTag("skip_to_app_button"),
                            ) {
                                Text("Skip setup & jump straight in", color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletLine(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = color,
        modifier = Modifier.padding(vertical = 3.dp),
    )
}

@Composable
private fun Under18ExitScreen(onExitApp: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBg)
            .safeDrawingPadding()
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(HotCoralDim)
                    .border(2.dp, HotCoral, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Block, contentDescription = null, tint = HotCoral, modifier = Modifier.size(40.dp))
            }
            Text(
                text = stringResource(R.string.age_gate_exit_title),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.age_gate_exit_body),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onExitApp,
                colors = ButtonDefaults.buttonColors(containerColor = HotCoral, contentColor = DarkInk),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("under18_exit_button"),
            ) {
                Text("Exit App", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun arcadeTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AcidLime,
    unfocusedBorderColor = OutlineSubtle,
    focusedLabelColor = AcidLime,
    unfocusedLabelColor = TextMuted,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = AcidLime,
    focusedContainerColor = SurfaceElevated,
    unfocusedContainerColor = SurfaceCard,
)
