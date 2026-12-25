package com.example.data

import com.example.engine.ExtensionAssets
import com.example.engine.GameEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class AppRepository(private val db: AppDatabase) {

    private val profileDao = db.profileDao()
    private val sessionDao = db.sessionDao()
    private val domainDao = db.domainRuleDao()
    private val quoteDao = db.quoteHistoryDao()

    val profileFlow: Flow<UserProfile> = profileDao.observeProfile().map { entity ->
        entity?.toDomain() ?: UserProfile()
    }

    val sessionsFlow: Flow<List<TrackedSession>> = sessionDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val domainsFlow: Flow<List<String>> = domainDao.observeAll().map { list ->
        list.map { it.domain }
    }

    val seenQuoteIdsFlow: Flow<Set<String>> = quoteDao.observeAll().map { list ->
        list.map { it.quoteId }.toSet()
    }

    suspend fun ensureDefaultDomainsSeeded() {
        if (domainDao.getAllOnce().isEmpty()) {
            domainDao.insertAll(DefaultConfig.DEFAULT_DOMAINS.map { DomainRuleEntity(it) })
        }
    }

    suspend fun saveProfile(profile: UserProfile) {
        profileDao.upsert(profile.toEntity())
    }

    suspend fun addDomain(raw: String) {
        val cleaned = raw.trim()
            .lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore("/")
        if (cleaned.isNotBlank() && cleaned.contains(".")) {
            domainDao.insert(DomainRuleEntity(cleaned))
        }
    }

    suspend fun removeDomain(domain: String) {
        domainDao.deleteByDomain(domain)
    }

    suspend fun resetDefaultDomains() {
        domainDao.clearAll()
        domainDao.insertAll(DefaultConfig.DEFAULT_DOMAINS.map { DomainRuleEntity(it) })
    }

    suspend fun findOverlappingSession(startMs: Long, durationMinutes: Int): TrackedSession? {
        return sessionDao.getAllOnce()
            .map { it.toDomain() }
            .firstOrNull { existing ->
                GameEngine.intervalsOverlap(
                    startAMs = startMs,
                    durationAMin = durationMinutes,
                    startBMs = existing.startTimeMs,
                    durationBMin = existing.durationMinutes,
                )
            }
    }

    suspend fun insertSession(session: TrackedSession): Long {
        return sessionDao.insert(session.toEntity())
    }

    suspend fun mergeIntoExisting(
        existing: TrackedSession,
        incomingSource: SessionSource,
        incomingDomain: String?,
        incomingStartMs: Long,
        incomingDurationMinutes: Int,
        incomingNote: String,
        profile: UserProfile,
    ): TrackedSession {
        val mergedStart = minOf(existing.startTimeMs, incomingStartMs)
        val existingEnd = existing.startTimeMs + existing.durationMinutes * 60_000L
        val incomingEnd = incomingStartMs + incomingDurationMinutes * 60_000L
        val mergedEnd = maxOf(existingEnd, incomingEnd)
        val spanMinutes = ((mergedEnd - mergedStart) / 60_000L).toInt().coerceAtLeast(
            maxOf(existing.durationMinutes, incomingDurationMinutes),
        )
        val mergedLives = GameEngine.calculateEstimatedLives(spanMinutes, profile)
        val combinedNote = listOf(existing.note, incomingNote)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" • ")
        val mergedDomain = existing.domain ?: incomingDomain
        val mergedLabel = when {
            existing.source != incomingSource -> "Merged (${mergedDomain ?: "Web + Offline"})"
            else -> existing.label
        }
        val merged = existing.copy(
            label = mergedLabel,
            domain = mergedDomain,
            startTimeMs = mergedStart,
            durationMinutes = spanMinutes,
            estimatedLives = mergedLives,
            note = combinedNote,
        )
        sessionDao.insert(merged.toEntity())
        return merged
    }

    suspend fun deleteSession(id: Long) {
        sessionDao.deleteById(id)
    }

    suspend fun markQuoteSeen(quoteId: String) {
        quoteDao.markSeen(QuoteHistoryEntity(quoteId = quoteId, shownAtMs = System.currentTimeMillis()))
    }

    suspend fun clearQuoteHistory() {
        quoteDao.clearAll()
    }

    suspend fun importExtensionLogs(
        rawJson: String,
        profile: UserProfile,
    ): Result<Int> {
        val parsed = ExtensionAssets.parseImportJson(rawJson)
        return parsed.map { entries ->
            var count = 0
            entries.forEach { entry ->
                val lives = GameEngine.calculateEstimatedLives(entry.durationMinutes, profile)
                val comment = GameEngine.generateCheekyComment(
                    profile = profile,
                    source = SessionSource.EXTENSION,
                    durationMinutes = entry.durationMinutes,
                    startTimeMs = entry.startTimeMs,
                    previousStreakDays = 0,
                )
                sessionDao.insert(
                    SessionEntity(
                        source = SessionSource.EXTENSION.name,
                        label = entry.domain,
                        domain = entry.domain,
                        startTimeMs = entry.startTimeMs,
                        durationMinutes = entry.durationMinutes,
                        estimatedLives = lives,
                        note = "Imported via MV3 bridge (domain + duration only)",
                        cheekyComment = comment,
                        isDemo = false,
                    ),
                )
                count++
            }
            profileDao.upsert(profile.copy(lastExtensionSyncMs = System.currentTimeMillis()).toEntity())
            count
        }
    }

    suspend fun loadDemoData(profile: UserProfile) {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val demoSessions = listOf(
            SessionEntity(
                source = SessionSource.EXTENSION.name,
                label = "pornhub.com",
                domain = "pornhub.com",
                startTimeMs = now - 8 * dayMs,
                durationMinutes = 18,
                estimatedLives = GameEngine.calculateEstimatedLives(18, profile),
                note = "Demo sample session",
                cheekyComment = "Demo log imported cleanly — domain + duration only.",
                isDemo = true,
            ),
            SessionEntity(
                source = SessionSource.MANUAL.name,
                label = "Offline Session",
                domain = null,
                startTimeMs = now - 9 * dayMs - 3_600_000L,
                durationMinutes = 12,
                estimatedLives = GameEngine.calculateEstimatedLives(12, profile),
                note = "Demo offline entry",
                cheekyComment = "Demo roast: honesty XP unlocked!",
                isDemo = true,
            ),
            SessionEntity(
                source = SessionSource.MANUAL.name,
                label = "Offline Session",
                domain = null,
                startTimeMs = now - 15 * dayMs,
                durationMinutes = 26,
                estimatedLives = GameEngine.calculateEstimatedLives(26, profile),
                note = "Demo longer session",
                cheekyComment = "26 minutes? That's a whole side quest.",
                isDemo = true,
            ),
        )
        sessionDao.clearDemoSessions()
        sessionDao.insertAll(demoSessions)
        profileDao.upsert(
            profile.copy(
                lastExtensionSyncMs = now - 8 * dayMs,
            ).toEntity(),
        )
    }

    suspend fun clearDemoData() {
        sessionDao.clearDemoSessions()
    }

    suspend fun resetAllData() {
        sessionDao.clearAll()
        quoteDao.clearAll()
        profileDao.clearAll()
        domainDao.clearAll()
        domainDao.insertAll(DefaultConfig.DEFAULT_DOMAINS.map { DomainRuleEntity(it) })
    }

    private fun ProfileEntity.toDomain(): UserProfile {
        val hobbies = jsonToStringList(hobbiesJson)
        val custom = jsonToStringList(customHobbiesJson)
        val answers = jsonToStringMap(followUpAnswersJson)
        return UserProfile(
            onboarded = onboarded,
            ageConfirmed18Plus = ageConfirmed18Plus,
            age = age,
            name = name,
            city = city,
            cityPopulation = cityPopulation,
            hobbies = hobbies,
            customHobbies = custom,
            consentPersonalization = consentPersonalization,
            followUpAnswers = answers,
            baseLivesPerSession = baseLivesPerSession,
            extraPer10MinPercent = extraPer10MinPercent,
            sessionLivesCap = sessionLivesCap,
            lastExtensionSyncMs = lastExtensionSyncMs,
            previewQuotesEnabled = previewQuotesEnabled,
        )
    }

    private fun UserProfile.toEntity(): ProfileEntity {
        return ProfileEntity(
            id = 1,
            onboarded = onboarded,
            ageConfirmed18Plus = ageConfirmed18Plus,
            age = age,
            name = name,
            city = city,
            cityPopulation = cityPopulation,
            hobbiesJson = JSONArray(hobbies).toString(),
            customHobbiesJson = JSONArray(customHobbies).toString(),
            consentPersonalization = consentPersonalization,
            followUpAnswersJson = JSONObject(followUpAnswers).toString(),
            baseLivesPerSession = baseLivesPerSession,
            extraPer10MinPercent = extraPer10MinPercent,
            sessionLivesCap = sessionLivesCap,
            lastExtensionSyncMs = lastExtensionSyncMs,
            previewQuotesEnabled = previewQuotesEnabled,
        )
    }

    private fun SessionEntity.toDomain(): TrackedSession {
        return TrackedSession(
            id = id,
            source = runCatching { SessionSource.valueOf(source) }.getOrDefault(SessionSource.MANUAL),
            label = label,
            domain = domain,
            startTimeMs = startTimeMs,
            durationMinutes = durationMinutes,
            estimatedLives = estimatedLives,
            note = note,
            cheekyComment = cheekyComment,
            isDemo = isDemo,
        )
    }

    private fun TrackedSession.toEntity(): SessionEntity {
        return SessionEntity(
            id = id,
            source = source.name,
            label = label,
            domain = domain,
            startTimeMs = startTimeMs,
            durationMinutes = durationMinutes,
            estimatedLives = estimatedLives,
            note = note,
            cheekyComment = cheekyComment,
            isDemo = isDemo,
        )
    }

    private fun jsonToStringList(json: String): List<String> = runCatching {
        val arr = JSONArray(json)
        List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
    }.getOrDefault(emptyList())

    private fun jsonToStringMap(json: String): Map<String, String> = runCatching {
        val obj = JSONObject(json)
        buildMap {
            obj.keys().forEach { key ->
                val value = obj.optString(key, "")
                if (value.isNotBlank()) put(key, value)
            }
        }
    }.getOrDefault(emptyMap())
}
