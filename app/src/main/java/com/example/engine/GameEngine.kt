package com.example.engine

import com.example.data.BadgeState
import com.example.data.DarkQuote
import com.example.data.DashboardMetrics
import com.example.data.DefaultConfig
import com.example.data.HobbyCatalog
import com.example.data.PopulationComparison
import com.example.data.RegionPopulation
import com.example.data.SessionSource
import com.example.data.TrackedSession
import com.example.data.UserProfile
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

object GameEngine {

    private val LEVEL_TITLES = listOf(
        "Rookie Sprout",
        "Discipline Dabbler",
        "Impulse Dodger",
        "Boner Bouncer",
        "Scroll Samurai",
        "Zen Gremlin",
        "Iron Sprout",
        "Chaos Tamer",
        "Mythic Monk",
        "Senpai Supreme",
    )

    private data class QuoteTemplate(val id: String, val text: String)

    private val QUOTE_BANK = listOf(
        QuoteTemplate(
            "q_lagos_classic",
            "Do you know, with a {streak}-day streak and ~{lives} estimated lives on the books, you could practically start a whole district in {region}?",
        ),
        QuoteTemplate(
            "q_mayor",
            "Plot twist: at {streak} clean days and ~{lives} playful estimate lives, {region} is nervously checking its zoning permits.",
        ),
        QuoteTemplate(
            "q_census",
            "Census bureau update: your lifetime estimate (~{lives} lives) just filed paperwork to annex a coffee shop in {region}.",
        ),
        QuoteTemplate(
            "q_birth_whole",
            "With your streak count ({streak}d) and habit stats, legend says you could birth the whole of {region} — purely in arcade math, of course.",
        ),
        QuoteTemplate(
            "q_traffic",
            "Fun fake fact: ~{lives} estimated lives is still fewer characters than one rush-hour queue in {region}.",
        ),
        QuoteTemplate(
            "q_anthem",
            "If every estimated session life bought a tiny hat, {region} would look extremely fashionable right now ({lives} hats and counting).",
        ),
        QuoteTemplate(
            "q_senpai_nod",
            "Day {streak} unlocked. Senpai nods slowly while {region} wonders why it's suddenly on your leaderboard.",
        ),
        QuoteTemplate(
            "q_wifi",
            "Your {streak}-day discipline streak hits harder than bad Wi-Fi in {region}. Estimated lives tracked: ~{lives}.",
        ),
        QuoteTemplate(
            "q_parliament",
            "Breaking news: ~{lives} imaginary arcade sprouts have demanded observer status in {region}.",
        ),
        QuoteTemplate(
            "q_monument",
            "Keep that {streak}-day streak rolling and {region} owes you a tiny bronze statue of a winking bean.",
        ),
    )

    private val GENERIC_COMMENTS = listOf(
        "Stealth mode logged. Senpai didn't see anything... except the timestamp. 😏",
        "Plot twist accepted. Honesty XP +25, eyebrow raise +100.",
        "Logged offline! Your browser stays innocent, your app knows the plot.",
        "Classic freestyle session. No extension required for pure imagination.",
        "Another entry for the imaginary census. Keep it cheeky, rookie.",
        "Respect for the honesty tax. Streak reset, dignity weirdly intact.",
        "Recorded! Strictly domain + time vibes — zero spoilers stored.",
        "Offline detour confirmed. Senpai salutes your brutal transparency.",
    )

    fun calculateEstimatedLives(
        durationMinutes: Int,
        baseLives: Int = DefaultConfig.DEFAULT_BASE_LIVES,
        extraPer10MinPercent: Int = DefaultConfig.DEFAULT_EXTRA_PER_10_MIN_PERCENT,
        cap: Int = DefaultConfig.DEFAULT_SESSION_CAP,
    ): Int {
        val safeMinutes = durationMinutes.coerceAtLeast(1)
        val extraBlocks = ((safeMinutes - 1) / 10).coerceAtLeast(0)
        val multiplier = 1.0 + (extraBlocks * (extraPer10MinPercent / 100.0))
        val raw = (baseLives * multiplier).roundToInt()
        val safeCap = cap.coerceAtLeast(baseLives)
        return raw.coerceIn(baseLives, safeCap)
    }

    fun calculateEstimatedLives(durationMinutes: Int, profile: UserProfile): Int =
        calculateEstimatedLives(
            durationMinutes = durationMinutes,
            baseLives = profile.baseLivesPerSession,
            extraPer10MinPercent = profile.extraPer10MinPercent,
            cap = profile.sessionLivesCap,
        )

    fun computeMetrics(
        sessions: List<TrackedSession>,
        profile: UserProfile,
        nowMs: Long = System.currentTimeMillis(),
    ): DashboardMetrics {
        val today = DateHelper.todayKey(nowMs)
        val sessionDates = sessions
            .map { DateHelper.dayKeyOf(it.startTimeMs) }
            .toSet()

        val sortedDates = sessionDates.sorted()

        val currentStreak = computeCurrentStreak(sessionDates, today)
        val bestStreak = computeBestStreak(sortedDates, today, currentStreak)

        val totalSessions = sessions.size
        val totalMinutes = sessions.sumOf { it.durationMinutes }
        val totalLives = sessions.sumOf { it.estimatedLives.toLong() }
        val manualSessions = sessions.count { it.source == SessionSource.MANUAL }
        val extensionSessions = sessions.count { it.source == SessionSource.EXTENSION }
        val lastSessionMs = sessions.maxOfOrNull { it.startTimeMs }

        val comparison = computePopulationComparison(totalLives, profile)
        val badges = computeBadges(
            sessions = sessions,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            totalLives = totalLives,
            manualSessions = manualSessions,
            extensionSessions = extensionSessions,
        )

        val badgeXp = badges.filter { it.unlocked }.sumOf { it.xpReward }
        val totalXp = (currentStreak * 120) + (bestStreak * 30) + (totalSessions * 25) + badgeXp
        val xpPerLevel = 250
        val level = (totalXp / xpPerLevel) + 1
        val xpIntoLevel = totalXp % xpPerLevel
        val levelTitle = LEVEL_TITLES[(level - 1).coerceIn(0, LEVEL_TITLES.lastIndex)]

        val quotesUnlocked = currentStreak >= DefaultConfig.QUOTE_UNLOCK_DAYS || profile.previewQuotesEnabled
        val daysRemaining = (DefaultConfig.QUOTE_UNLOCK_DAYS - currentStreak).coerceAtLeast(0)

        return DashboardMetrics(
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            totalSessions = totalSessions,
            totalMinutes = totalMinutes,
            totalEstimatedLives = totalLives,
            manualSessions = manualSessions,
            extensionSessions = extensionSessions,
            totalXp = totalXp,
            level = level,
            levelTitle = levelTitle,
            xpIntoLevel = xpIntoLevel,
            xpForNextLevel = xpPerLevel,
            quotesUnlocked = quotesUnlocked,
            daysUntilQuoteUnlock = daysRemaining,
            lastSessionMs = lastSessionMs,
            comparison = comparison,
            badges = badges,
        )
    }

    private fun computeCurrentStreak(sessionDates: Set<DateHelper.DayKey>, today: DateHelper.DayKey): Int {
        if (sessionDates.isEmpty()) return 0
        if (sessionDates.contains(today)) return 0
        val lastLogged = sessionDates.maxOrNull() ?: return 0
        val daysSince = DateHelper.daysBetween(lastLogged, today)
        return max(0, daysSince - 1)
    }

    private fun computeBestStreak(
        sortedDates: List<DateHelper.DayKey>,
        today: DateHelper.DayKey,
        currentStreak: Int,
    ): Int {
        if (sortedDates.isEmpty()) return currentStreak
        var best = currentStreak
        for (i in 0 until sortedDates.size - 1) {
            val gap = DateHelper.daysBetween(sortedDates[i], sortedDates[i + 1]) - 1
            if (gap > best) best = gap
        }
        val tailGap = DateHelper.daysBetween(sortedDates.last(), today) - 1
        if (tailGap > best) best = tailGap
        return max(0, best)
    }

    fun getRegions(profile: UserProfile): List<RegionPopulation> {
        val base = DefaultConfig.DEFAULT_REGIONS
        return if (profile.city.isNotBlank() && profile.cityPopulation > 0L) {
            val userRegion = RegionPopulation(
                id = "user_city",
                name = profile.city.trim(),
                population = profile.cityPopulation,
                vibeNote = "Home turf bonus comparison.",
                isUserCity = true,
            )
            (base + userRegion).sortedBy { it.population }
        } else {
            base.sortedBy { it.population }
        }
    }

    private fun computePopulationComparison(
        totalLives: Long,
        profile: UserProfile,
    ): PopulationComparison {
        val regions = getRegions(profile)
        val lagos = regions.find { it.id == "lagos" } ?: DefaultConfig.DEFAULT_REGIONS.first { it.id == "lagos" }
        val activeTarget = regions.firstOrNull { it.population >= totalLives.coerceAtLeast(1L) } ?: regions.last()
        val nextMilestone = regions.firstOrNull { it.population > totalLives } ?: regions.last()
        val percent = ((totalLives.toDouble() / activeTarget.population.toDouble()) * 100.0).coerceAtMost(9999.0)
        val lagosPct = (totalLives.toDouble() / lagos.population.toDouble()) * 100.0
        return PopulationComparison(
            region = activeTarget,
            percentOfRegion = percent,
            lagosRegion = lagos,
            lagosPercent = lagosPct,
            nextMilestoneRegion = nextMilestone,
        )
    }

    private fun computeBadges(
        sessions: List<TrackedSession>,
        currentStreak: Int,
        bestStreak: Int,
        totalLives: Long,
        manualSessions: Int,
        extensionSessions: Int,
    ): List<BadgeState> {
        val hasNightOwl = sessions.any { s ->
            DateHelper.hourOf(s.startTimeMs) in 0..4
        }
        val maxDuration = sessions.maxOfOrNull { it.durationMinutes } ?: 0

        return listOf(
            BadgeState(
                id = "first_log",
                title = "Honesty Tax Paid",
                subtitle = "Log your very first session with zero excuses.",
                iconKey = "bolt",
                unlocked = sessions.isNotEmpty(),
                progressLabel = "${sessions.size.coerceAtMost(1)}/1",
                progressFraction = if (sessions.isNotEmpty()) 1f else 0f,
                xpReward = 50,
            ),
            BadgeState(
                id = "manual_honest",
                title = "Analog Maverick",
                subtitle = "Log an offline session outside web tracking.",
                iconKey = "edit",
                unlocked = manualSessions >= 1,
                progressLabel = "${manualSessions.coerceAtMost(1)}/1",
                progressFraction = if (manualSessions >= 1) 1f else 0f,
                xpReward = 60,
            ),
            BadgeState(
                id = "extension_link",
                title = "Bridge Engineer",
                subtitle = "Import at least one Manifest V3 extension session.",
                iconKey = "hub",
                unlocked = extensionSessions >= 1,
                progressLabel = "${extensionSessions.coerceAtMost(1)}/1",
                progressFraction = if (extensionSessions >= 1) 1f else 0f,
                xpReward = 80,
            ),
            BadgeState(
                id = "streak_3",
                title = "Three-Day Spark",
                subtitle = "Hold a clean streak for 3 consecutive days.",
                iconKey = "flame",
                unlocked = bestStreak >= 3,
                progressLabel = "${bestStreak.coerceAtMost(3)}/3d",
                progressFraction = (bestStreak / 3f).coerceIn(0f, 1f),
                xpReward = 75,
            ),
            BadgeState(
                id = "streak_7",
                title = "Dark Oracle",
                subtitle = "Reach 7 clean days and unlock the Dark Quote Vault.",
                iconKey = "crown",
                unlocked = bestStreak >= 7,
                progressLabel = "${bestStreak.coerceAtMost(7)}/7d",
                progressFraction = (bestStreak / 7f).coerceIn(0f, 1f),
                xpReward = 150,
            ),
            BadgeState(
                id = "streak_14",
                title = "Iron Sprout",
                subtitle = "Two full weeks of arcade discipline.",
                iconKey = "shield",
                unlocked = bestStreak >= 14,
                progressLabel = "${bestStreak.coerceAtMost(14)}/14d",
                progressFraction = (bestStreak / 14f).coerceIn(0f, 1f),
                xpReward = 220,
            ),
            BadgeState(
                id = "streak_30",
                title = "Final Boss Monk",
                subtitle = "30 clean days. Senpai officially bows.",
                iconKey = "star",
                unlocked = bestStreak >= 30,
                progressLabel = "${bestStreak.coerceAtMost(30)}/30d",
                progressFraction = (bestStreak / 30f).coerceIn(0f, 1f),
                xpReward = 400,
            ),
            BadgeState(
                id = "night_owl",
                title = "Midnight Gremlin",
                subtitle = "Log a session between 12:00 AM and 4:59 AM.",
                iconKey = "moon",
                unlocked = hasNightOwl,
                progressLabel = if (hasNightOwl) "Unlocked" else "0/1",
                progressFraction = if (hasNightOwl) 1f else 0f,
                xpReward = 70,
            ),
            BadgeState(
                id = "five_logs",
                title = "Plot Thickens",
                subtitle = "Record 5 total sessions (honesty counts!).",
                iconKey = "layers",
                unlocked = sessions.size >= 5,
                progressLabel = "${sessions.size.coerceAtMost(5)}/5",
                progressFraction = (sessions.size / 5f).coerceIn(0f, 1f),
                xpReward = 90,
            ),
            BadgeState(
                id = "vatican_rival",
                title = "Vatican Rival",
                subtitle = "Hit ~825 estimated playful lives tracked.",
                iconKey = "globe",
                unlocked = totalLives >= 825L,
                progressLabel = "${totalLives.coerceAtMost(825L)}/825",
                progressFraction = (totalLives / 825f).coerceIn(0f, 1f),
                xpReward = 140,
            ),
            BadgeState(
                id = "marathon",
                title = "Side Quest Mode",
                subtitle = "Log a single session lasting 25+ minutes.",
                iconKey = "timer",
                unlocked = maxDuration >= 25,
                progressLabel = "${maxDuration.coerceAtMost(25)}/25m",
                progressFraction = (maxDuration / 25f).coerceIn(0f, 1f),
                xpReward = 65,
            ),
            BadgeState(
                id = "comeback",
                title = "Zero Content Club",
                subtitle = "Keep local-only privacy active with 3+ day streak.",
                iconKey = "lock",
                unlocked = currentStreak >= 3,
                progressLabel = "${currentStreak.coerceAtMost(3)}/3d",
                progressFraction = (currentStreak / 3f).coerceIn(0f, 1f),
                xpReward = 100,
            ),
        )
    }

    fun pickNextQuote(
        profile: UserProfile,
        metrics: DashboardMetrics,
        seenIds: Set<String>,
        excludeId: String? = null,
    ): DarkQuote {
        val unseen = QUOTE_BANK.filter { it.id !in seenIds && it.id != excludeId }
        val pool = unseen.ifEmpty { QUOTE_BANK.filter { it.id != excludeId }.ifEmpty { QUOTE_BANK } }
        val chosen = pool[Random.nextInt(pool.size)]

        val regions = getRegions(profile)
        val region = when {
            Random.nextInt(100) < 40 -> regions.find { it.id == "lagos" } ?: regions.last()
            else -> regions[Random.nextInt(regions.size)]
        }

        val rendered = chosen.text
            .replace("{region}", region.name)
            .replace("{streak}", metrics.currentStreakDays.coerceAtLeast(if (profile.previewQuotesEnabled) 7 else 0).toString())
            .replace("{lives}", formatCompactNumber(metrics.totalEstimatedLives.coerceAtLeast(100L)))

        return DarkQuote(
            id = chosen.id,
            text = rendered,
            regionName = region.name,
            isSimulationPreview = metrics.currentStreakDays < DefaultConfig.QUOTE_UNLOCK_DAYS && profile.previewQuotesEnabled,
        )
    }

    fun generateCheekyComment(
        profile: UserProfile,
        source: SessionSource,
        durationMinutes: Int,
        startTimeMs: Long,
        previousStreakDays: Int,
    ): String {
        val timeOfDay = timeOfDayLabel(startTimeMs)
        val displayName = profile.name.trim().ifBlank { "champ" }
        val canPersonalize = profile.consentPersonalization && (
            profile.name.isNotBlank() ||
                profile.hobbies.isNotEmpty() ||
                profile.customHobbies.isNotEmpty() ||
                profile.followUpAnswers.values.any { it.isNotBlank() }
            )

        if (!canPersonalize) {
            val generic = GENERIC_COMMENTS[Random.nextInt(GENERIC_COMMENTS.size)]
            return if (durationMinutes >= 25) {
                "$generic ($durationMinutes min? That's a whole boss fight.)"
            } else {
                generic
            }
        }

        val templates = mutableListOf<String>()

        val game = profile.followUpAnswers["gaming"]?.trim().orEmpty()
        if (game.isNotBlank()) {
            templates.add("Hmm, $displayName... did you do that while playing $game? 😏")
            templates.add("Pause screen MVP! Hope your squad in $game didn't notice the $durationMinutes-min AFK.")
        }

        val plants = profile.followUpAnswers["gardening"]?.trim().orEmpty()
        if (plants.isNotBlank()) {
            templates.add("Be honest, $displayName — were you misting your $plants at $timeOfDay, or taking a detour? 🌿")
            templates.add("Your $plants asked why they got skipped during that $durationMinutes-min side quest.")
        }

        val gym = profile.followUpAnswers["gym"]?.trim().orEmpty()
        if (gym.isNotBlank()) {
            templates.add("Cardio doesn't replace $gym, $displayName — nice try though. 😏")
            templates.add("Rest day unlocked? Senpai doubts $gym approves of a $timeOfDay bonus set.")
        }

        val anime = profile.followUpAnswers["anime"]?.trim().orEmpty()
        if (anime.isNotBlank()) {
            templates.add("Did a filler episode of $anime leave you with $durationMinutes spare minutes, $displayName?")
        }

        val music = profile.followUpAnswers["music"]?.trim().orEmpty()
        if (music.isNotBlank()) {
            templates.add("Imagine logging a $timeOfDay session while $music plays in the background. Pure cinema, $displayName.")
        }

        val dish = profile.followUpAnswers["cooking"]?.trim().orEmpty()
        if (dish.isNotBlank()) {
            templates.add("Hope the $dish didn't burn on the stove during those $durationMinutes minutes, Chef $displayName. 🍳")
        }

        val code = profile.followUpAnswers["coding"]?.trim().orEmpty()
        if (code.isNotBlank()) {
            templates.add("Compiling $code really takes $durationMinutes minutes, huh? Senpai sees your $timeOfDay commit history. 💻")
        }

        val sports = profile.followUpAnswers["sports"]?.trim().orEmpty()
        if (sports.isNotBlank()) {
            templates.add("Halftime entertainment during $sports? Bold strategy, $displayName.")
        }

        val other = profile.followUpAnswers["other"]?.trim().orEmpty()
        if (other.isNotBlank()) {
            templates.add("Interesting combo, $displayName: $other and a $timeOfDay check-in. You keep life unpredictable.")
        }

        val hobbyLabel = (profile.hobbies.mapNotNull { HobbyCatalog.byId(it)?.label } + profile.customHobbies)
            .firstOrNull { it.isNotBlank() }

        if (hobbyLabel != null) {
            templates.add("Stealth $timeOfDay session logged for $displayName — definitely not part of your $hobbyLabel training arc.")
        }

        if (previousStreakDays >= 3) {
            templates.add("RIP to that $previousStreakDays-day streak, $displayName. Gone too soon, honored forever.")
        }

        if (source == SessionSource.EXTENSION) {
            templates.add("Caught in 4K domain-only metadata, $displayName. Zero content stored, maximum cheek preserved.")
        }

        templates.addAll(GENERIC_COMMENTS)
        return templates[Random.nextInt(templates.size)]
    }

    private fun timeOfDayLabel(timeMs: Long): String {
        return when (DateHelper.hourOf(timeMs)) {
            in 0..4 -> "late-night goblin hour"
            in 5..11 -> "morning"
            in 12..16 -> "afternoon"
            in 17..20 -> "evening"
            else -> "midnight"
        }
    }

    fun formatCompactNumber(value: Long): String {
        return when {
            value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
            value >= 1_000L -> String.format("%.1fK", value / 1_000.0)
            else -> value.toString()
        }
    }

    fun formatPercent(pct: Double): String {
        return when {
            pct <= 0.0 -> "0%"
            pct < 0.01 -> "<0.01%"
            pct < 1.0 -> String.format("%.2f%%", pct)
            pct < 10.0 -> String.format("%.1f%%", pct)
            else -> "${floor(pct).toLong()}%"
        }
    }

    fun formatDuration(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return when {
            hours == 0 -> "${mins}m"
            mins == 0 -> "${hours}h"
            else -> "${hours}h ${mins}m"
        }
    }

    fun intervalsOverlap(
        startAMs: Long,
        durationAMin: Int,
        startBMs: Long,
        durationBMin: Int,
        graceMinutes: Int = 5,
    ): Boolean {
        val graceMs = graceMinutes * 60_000L
        val endAMs = startAMs + durationAMin * 60_000L
        val endBMs = startBMs + durationBMin * 60_000L
        return startAMs <= endBMs + graceMs && startBMs <= endAMs + graceMs
    }
}
