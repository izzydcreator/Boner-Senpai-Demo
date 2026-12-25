package com.example.data

enum class SessionSource(val label: String) {
    MANUAL("Offline / Manual"),
    EXTENSION("Web Extension"),
}

data class HobbyPreset(
    val id: String,
    val label: String,
    val emoji: String,
    val followUpQuestion: String,
    val followUpPlaceholder: String,
)

object HobbyCatalog {
    val presets: List<HobbyPreset> = listOf(
        HobbyPreset("gaming", "Gaming", "🎮", "What games do you play?", "e.g., GTA 6, Elden Ring, Valorant"),
        HobbyPreset("gardening", "Gardening", "🌿", "What plants do you garden?", "e.g., Monstera, tomatoes, cacti"),
        HobbyPreset("gym", "Gym", "🏋️", "What do you train?", "e.g., Push/pull/legs, deadlifts, cardio"),
        HobbyPreset("anime", "Anime", "🍜", "What do you watch?", "e.g., Jujutsu Kaisen, One Piece, Berserk"),
        HobbyPreset("music", "Music", "🎧", "What do you listen to?", "e.g., Afrobeats, lo-fi, phonk, rock"),
        HobbyPreset("cooking", "Cooking", "🍳", "What's your signature dish?", "e.g., Jollof rice, ramen, burnt toast"),
        HobbyPreset("coding", "Coding", "💻", "What do you build?", "e.g., Side projects, bugs, Android apps"),
        HobbyPreset("sports", "Sports", "⚽", "What do you follow or play?", "e.g., Football, basketball, F1"),
        HobbyPreset("other", "Anything else?", "✨", "Anything else you're weirdly into?", "e.g., Chess, LEGO, late-night Wikipedia"),
    )

    fun byId(id: String): HobbyPreset? = presets.find { it.id == id }
}

data class RegionPopulation(
    val id: String,
    val name: String,
    val population: Long,
    val vibeNote: String,
    val isUserCity: Boolean = false,
)

object DefaultConfig {
    const val DEFAULT_BASE_LIVES = 100
    const val DEFAULT_EXTRA_PER_10_MIN_PERCENT = 50
    const val DEFAULT_SESSION_CAP = 500
    const val QUOTE_UNLOCK_DAYS = 7

    val DEFAULT_DOMAINS: List<String> = listOf(
        "pornhub.com",
        "xvideos.com",
        "xnxx.com",
        "redtube.com",
        "xhamster.com",
        "onlyfans.com",
        "chaturbate.com",
        "rule34.xxx",
    )

    val DEFAULT_REGIONS: List<RegionPopulation> = listOf(
        RegionPopulation("vatican", "Vatican City", 825L, "Tiny, dramatic, zero parking."),
        RegionPopulation("tuvalu", "Tuvalu", 11_000L, "Island nation status unlocked."),
        RegionPopulation("iceland", "Iceland", 390_000L, "Cold climate, fiery imagination."),
        RegionPopulation("malta", "Malta", 550_000L, "Sunny Mediterranean chaos."),
        RegionPopulation("wyoming", "Wyoming, USA", 580_000L, "Mostly wind and questionable Wi-Fi."),
        RegionPopulation("luxembourg", "Luxembourg", 672_000L, "Small country, huge energy."),
        RegionPopulation("lagos", "Lagos, Nigeria", 16_000_000L, "Mega-city traffic energy."),
        RegionPopulation("tokyo", "Tokyo Metro, Japan", 37_000_000L, "Final boss metropolitan energy."),
    )
}

data class UserProfile(
    val onboarded: Boolean = false,
    val ageConfirmed18Plus: Boolean = false,
    val age: Int? = null,
    val name: String = "",
    val city: String = "",
    val cityPopulation: Long = 250_000L,
    val hobbies: List<String> = emptyList(),
    val customHobbies: List<String> = emptyList(),
    val consentPersonalization: Boolean = false,
    val followUpAnswers: Map<String, String> = emptyMap(),
    val baseLivesPerSession: Int = DefaultConfig.DEFAULT_BASE_LIVES,
    val extraPer10MinPercent: Int = DefaultConfig.DEFAULT_EXTRA_PER_10_MIN_PERCENT,
    val sessionLivesCap: Int = DefaultConfig.DEFAULT_SESSION_CAP,
    val lastExtensionSyncMs: Long? = null,
    val previewQuotesEnabled: Boolean = false,
)

data class TrackedSession(
    val id: Long = 0L,
    val source: SessionSource,
    val label: String,
    val domain: String? = null,
    val startTimeMs: Long,
    val durationMinutes: Int,
    val estimatedLives: Int,
    val note: String = "",
    val cheekyComment: String = "",
    val isDemo: Boolean = false,
)

data class BadgeState(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val unlocked: Boolean,
    val progressLabel: String,
    val progressFraction: Float,
    val xpReward: Int,
)

data class PopulationComparison(
    val region: RegionPopulation,
    val percentOfRegion: Double,
    val lagosRegion: RegionPopulation,
    val lagosPercent: Double,
    val nextMilestoneRegion: RegionPopulation,
)

data class DarkQuote(
    val id: String,
    val text: String,
    val regionName: String,
    val isSimulationPreview: Boolean = false,
)

data class DashboardMetrics(
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val totalSessions: Int = 0,
    val totalMinutes: Int = 0,
    val totalEstimatedLives: Long = 0L,
    val manualSessions: Int = 0,
    val extensionSessions: Int = 0,
    val totalXp: Int = 0,
    val level: Int = 1,
    val levelTitle: String = "Rookie Sprout",
    val xpIntoLevel: Int = 0,
    val xpForNextLevel: Int = 250,
    val quotesUnlocked: Boolean = false,
    val daysUntilQuoteUnlock: Int = DefaultConfig.QUOTE_UNLOCK_DAYS,
    val lastSessionMs: Long? = null,
    val comparison: PopulationComparison? = null,
    val badges: List<BadgeState> = emptyList(),
)

data class PendingOverlap(
    val incomingSource: SessionSource,
    val incomingLabel: String,
    val incomingDomain: String?,
    val incomingStartMs: Long,
    val incomingDurationMinutes: Int,
    val incomingNote: String,
    val existing: TrackedSession,
)

data class ExtensionFileAsset(
    val fileName: String,
    val title: String,
    val content: String,
)
