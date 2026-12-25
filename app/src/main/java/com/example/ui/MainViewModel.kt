package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.DarkQuote
import com.example.data.DashboardMetrics
import com.example.data.PendingOverlap
import com.example.data.SessionSource
import com.example.data.TrackedSession
import com.example.data.UserProfile
import com.example.engine.GameEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val route: String, val label: String) {
    HOME("dashboard", "Home"),
    HISTORY("history", "History"),
    BADGES("badges", "Badges"),
    BRIDGE("bridge", "Extension"),
    SETTINGS("settings", "Settings"),
}

data class MainUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val sessions: List<TrackedSession> = emptyList(),
    val domains: List<String> = emptyList(),
    val metrics: DashboardMetrics = DashboardMetrics(),
    val seenQuoteIds: Set<String> = emptySet(),
    val activeQuote: DarkQuote? = null,
    val selectedTab: AppTab = AppTab.HOME,
    val showManualSheet: Boolean = false,
    val pendingOverlap: PendingOverlap? = null,
    val roastBannerText: String? = null,
    val statusSnackbar: String? = null,
    val under18Blocked: Boolean = false,
    val historyFilter: SessionSource? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(AppDatabase.getInstance(application))
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultDomainsSeeded()
        }
        viewModelScope.launch {
            combine(
                repository.profileFlow,
                repository.sessionsFlow,
                repository.domainsFlow,
                repository.seenQuoteIdsFlow,
            ) { profile, sessions, domains, seenIds ->
                val metrics = GameEngine.computeMetrics(sessions, profile)
                Quad(profile, sessions, domains, Pair(metrics, seenIds))
            }.collect { (profile, sessions, domains, meta) ->
                val (metrics, seenIds) = meta
                _uiState.update { current ->
                    val quote = when {
                        !metrics.quotesUnlocked -> null
                        current.activeQuote != null -> current.activeQuote.copy(
                            isSimulationPreview = metrics.currentStreakDays < 7 && profile.previewQuotesEnabled,
                        )
                        else -> GameEngine.pickNextQuote(profile, metrics, seenIds)
                    }
                    current.copy(
                        isLoading = false,
                        profile = profile,
                        sessions = sessions,
                        domains = domains,
                        metrics = metrics,
                        seenQuoteIds = seenIds,
                        activeQuote = quote,
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setHistoryFilter(source: SessionSource?) {
        _uiState.update { it.copy(historyFilter = source) }
    }

    fun openManualSheet() {
        _uiState.update { it.copy(showManualSheet = true) }
    }

    fun closeManualSheet() {
        _uiState.update { it.copy(showManualSheet = false) }
    }

    fun dismissRoastBanner() {
        _uiState.update { it.copy(roastBannerText = null) }
    }

    fun dismissSnackbar() {
        _uiState.update { it.copy(statusSnackbar = null) }
    }

    fun markUnder18() {
        _uiState.update { it.copy(under18Blocked = true) }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveProfile(
                profile.copy(
                    onboarded = true,
                    ageConfirmed18Plus = true,
                ),
            )
        }
    }

    fun updateProfile(transform: (UserProfile) -> UserProfile) {
        viewModelScope.launch {
            val next = transform(_uiState.value.profile)
            repository.saveProfile(next)
            _uiState.update { it.copy(statusSnackbar = "Saved locally.") }
        }
    }

    fun toggleQuotePreview(enabled: Boolean) {
        viewModelScope.launch {
            val next = _uiState.value.profile.copy(previewQuotesEnabled = enabled)
            repository.saveProfile(next)
        }
    }

    fun rotateQuote() {
        val state = _uiState.value
        if (!state.metrics.quotesUnlocked) return
        val next = GameEngine.pickNextQuote(
            profile = state.profile,
            metrics = state.metrics,
            seenIds = state.seenQuoteIds,
            excludeId = state.activeQuote?.id,
        )
        _uiState.update { it.copy(activeQuote = next) }
        viewModelScope.launch {
            repository.markQuoteSeen(next.id)
        }
    }

    fun submitManualSession(
        startTimeMs: Long,
        durationMinutes: Int,
        note: String,
    ) {
        viewModelScope.launch {
            val overlap = repository.findOverlappingSession(startTimeMs, durationMinutes)
            if (overlap != null) {
                _uiState.update {
                    it.copy(
                        showManualSheet = false,
                        pendingOverlap = PendingOverlap(
                            incomingSource = SessionSource.MANUAL,
                            incomingLabel = "Offline Session",
                            incomingDomain = null,
                            incomingStartMs = startTimeMs,
                            incomingDurationMinutes = durationMinutes,
                            incomingNote = note,
                            existing = overlap,
                        ),
                    )
                }
            } else {
                commitNewSession(
                    source = SessionSource.MANUAL,
                    label = "Offline Session",
                    domain = null,
                    startTimeMs = startTimeMs,
                    durationMinutes = durationMinutes,
                    note = note,
                )
            }
        }
    }

    fun resolveOverlapMerge() {
        val pending = _uiState.value.pendingOverlap ?: return
        val state = _uiState.value
        viewModelScope.launch {
            val merged = repository.mergeIntoExisting(
                existing = pending.existing,
                incomingSource = pending.incomingSource,
                incomingDomain = pending.incomingDomain,
                incomingStartMs = pending.incomingStartMs,
                incomingDurationMinutes = pending.incomingDurationMinutes,
                incomingNote = pending.incomingNote,
                profile = state.profile,
            )
            val comment = GameEngine.generateCheekyComment(
                profile = state.profile,
                source = pending.incomingSource,
                durationMinutes = merged.durationMinutes,
                startTimeMs = merged.startTimeMs,
                previousStreakDays = state.metrics.currentStreakDays,
            )
            _uiState.update {
                it.copy(
                    pendingOverlap = null,
                    roastBannerText = comment,
                    statusSnackbar = "Merged into ${merged.durationMinutes} min session.",
                )
            }
        }
    }

    fun resolveOverlapKeepSeparate() {
        val pending = _uiState.value.pendingOverlap ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(pendingOverlap = null) }
            commitNewSession(
                source = pending.incomingSource,
                label = pending.incomingLabel,
                domain = pending.incomingDomain,
                startTimeMs = pending.incomingStartMs,
                durationMinutes = pending.incomingDurationMinutes,
                note = pending.incomingNote,
            )
        }
    }

    fun cancelOverlap() {
        _uiState.update { it.copy(pendingOverlap = null) }
    }

    private suspend fun commitNewSession(
        source: SessionSource,
        label: String,
        domain: String?,
        startTimeMs: Long,
        durationMinutes: Int,
        note: String,
    ) {
        val state = _uiState.value
        val lives = GameEngine.calculateEstimatedLives(durationMinutes, state.profile)
        val comment = GameEngine.generateCheekyComment(
            profile = state.profile,
            source = source,
            durationMinutes = durationMinutes,
            startTimeMs = startTimeMs,
            previousStreakDays = state.metrics.currentStreakDays,
        )
        repository.insertSession(
            TrackedSession(
                source = source,
                label = label,
                domain = domain,
                startTimeMs = startTimeMs,
                durationMinutes = durationMinutes,
                estimatedLives = lives,
                note = note.trim(),
                cheekyComment = comment,
            ),
        )
        _uiState.update {
            it.copy(
                showManualSheet = false,
                roastBannerText = comment,
            )
        }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deleteSession(id)
            _uiState.update { it.copy(statusSnackbar = "Session removed.") }
        }
    }

    fun addDomain(domain: String) {
        viewModelScope.launch {
            repository.addDomain(domain)
            _uiState.update { it.copy(statusSnackbar = "Domain rule updated.") }
        }
    }

    fun removeDomain(domain: String) {
        viewModelScope.launch {
            repository.removeDomain(domain)
        }
    }

    fun resetDefaultDomains() {
        viewModelScope.launch {
            repository.resetDefaultDomains()
            _uiState.update { it.copy(statusSnackbar = "Default domain list restored.") }
        }
    }

    fun importExtensionJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importExtensionLogs(rawJson, _uiState.value.profile)
            result.onSuccess { count ->
                val comment = GameEngine.generateCheekyComment(
                    profile = _uiState.value.profile,
                    source = SessionSource.EXTENSION,
                    durationMinutes = 10,
                    startTimeMs = System.currentTimeMillis(),
                    previousStreakDays = _uiState.value.metrics.currentStreakDays,
                )
                _uiState.update {
                    it.copy(
                        statusSnackbar = "Imported $count extension session(s) locally.",
                        roastBannerText = comment,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusSnackbar = err.message ?: "Could not parse extension JSON.")
                }
            }
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            repository.loadDemoData(_uiState.value.profile)
            _uiState.update { it.copy(statusSnackbar = "Demo 7-day streak loaded.") }
        }
    }

    fun clearDemoData() {
        viewModelScope.launch {
            repository.clearDemoData()
            _uiState.update { it.copy(statusSnackbar = "Demo sessions cleared.") }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            _uiState.update {
                MainUiState(
                    isLoading = false,
                    statusSnackbar = "All local data wiped.",
                )
            }
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
