package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.UpscCurriculumData
import com.example.data.firebase.UpscPulseRepository
import com.example.data.model.CountryNewsItem
import com.example.data.model.CurrentAffair
import com.example.data.model.FollowRecord
import com.example.data.model.GlobeCountry
import com.example.data.model.PublicProfile
import com.example.data.model.QuizAttemptRecord
import com.example.data.model.ReadAffairRecord
import com.example.data.model.StudySessionRecord
import com.example.data.model.currentUtcDateString
import com.example.data.news.DailyNewsRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class UpscPulseViewModel(
    private val repository: UpscPulseRepository,
    private val currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    private val dailyNewsRepository: DailyNewsRepository = DailyNewsRepository(),
) : ViewModel() {

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _activeSessionSeconds = MutableStateFlow(0)
    val activeSessionSeconds: StateFlow<Int> = _activeSessionSeconds.asStateFlow()

    private val _affairsState = MutableStateFlow(UpscCurriculumData.currentAffairs)
    val affairsState: StateFlow<List<CurrentAffair>> = _affairsState.asStateFlow()

    private val _isRefreshingNews = MutableStateFlow(false)
    val isRefreshingNews: StateFlow<Boolean> = _isRefreshingNews.asStateFlow()

    private val _lastNewsSyncLabel = MutableStateFlow("Daily Wire • Syncing...")
    val lastNewsSyncLabel: StateFlow<String> = _lastNewsSyncLabel.asStateFlow()

    private val _liveCountryNewsState = MutableStateFlow<Map<String, List<CountryNewsItem>>>(emptyMap())
    val liveCountryNewsState: StateFlow<Map<String, List<CountryNewsItem>>> = _liveCountryNewsState.asStateFlow()

    private var lastSyncedNewsDate: String? = null
    private var activeTopic: String = "Daily Current Affairs"
    private var studyTimerJob: Job? = null

    val myProfileState: StateFlow<UiState<PublicProfile?>> =
        repository.observeMyProfile(currentUserId)
            .map<PublicProfile?, UiState<PublicProfile?>> { UiState.Success(it) }
            .catch { error -> emit(unwrapStreamError("profile", error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val discoverableProfilesState: StateFlow<UiState<List<PublicProfile>>> =
        repository.observeDiscoverableProfiles()
            .map<List<PublicProfile>, UiState<List<PublicProfile>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapStreamError("aspirants", error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val followingState: StateFlow<UiState<List<FollowRecord>>> =
        repository.observeFollowing(currentUserId)
            .map<List<FollowRecord>, UiState<List<FollowRecord>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapStreamError("following", error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val readAffairsState: StateFlow<UiState<List<ReadAffairRecord>>> =
        repository.observeReadAffairs(currentUserId)
            .map<List<ReadAffairRecord>, UiState<List<ReadAffairRecord>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapStreamError("readAffairs", error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val quizAttemptsState: StateFlow<UiState<List<QuizAttemptRecord>>> =
        repository.observeQuizAttempts(currentUserId)
            .map<List<QuizAttemptRecord>, UiState<List<QuizAttemptRecord>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapStreamError("quizAttempts", error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val studySessionsState: StateFlow<UiState<List<StudySessionRecord>>> =
        repository.observeStudySessions(currentUserId)
            .map<List<StudySessionRecord>, UiState<List<StudySessionRecord>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapStreamError("studySessions", error)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserInitialized(
                userId = currentUserId,
                displayName = userDisplayName,
                email = userEmail
            )
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to initialize profile"
            }
        }
        refreshDailyNews(force = false)
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun refreshDailyNews(force: Boolean = false) {
        val today = currentUtcDateString()
        if (!force && lastSyncedNewsDate == today && _affairsState.value.size > UpscCurriculumData.currentAffairs.size) {
            return
        }
        if (_isRefreshingNews.value) return
        viewModelScope.launch {
            _isRefreshingNews.value = true
            try {
                val result = dailyNewsRepository.fetchDailyAffairs(forceRefresh = force)
                if (result.items.isNotEmpty()) {
                    lastSyncedNewsDate = result.utcDate
                    _affairsState.value = (result.items + UpscCurriculumData.currentAffairs)
                        .distinctBy { it.title.trim().lowercase() }
                        .distinctBy { it.memeMediaUrl ?: it.id }
                        .distinctBy { it.topicTag.trim().lowercase() }
                    _lastNewsSyncLabel.value = "Live • ${result.utcDate} • Updated Today"
                    if (force) {
                        _statusBanner.value = "Updated with ${result.items.size} fresh daily headlines!"
                    }
                } else {
                    _lastNewsSyncLabel.value = "Daily Briefs • Curated ($today)"
                    if (force) {
                        _statusBanner.value = "Live wire offline — showing curated UPSC briefs."
                    }
                }
            } finally {
                _isRefreshingNews.value = false
            }
        }
    }

    fun loadLiveCountryNews(country: GlobeCountry) {
        if (_liveCountryNewsState.value.containsKey(country.id)) return
        viewModelScope.launch {
            val liveItems = dailyNewsRepository.fetchLiveCountryNews(country.name, country.id)
            if (liveItems.isNotEmpty()) {
                _liveCountryNewsState.value = _liveCountryNewsState.value + (country.id to liveItems)
            }
        }
    }

    fun setStudyTrackingActive(isActiveForeground: Boolean, topic: String) {
        activeTopic = topic.trim().take(120).ifBlank { "Daily Current Affairs" }
        if (!isActiveForeground) {
            studyTimerJob?.cancel()
            studyTimerJob = null
            return
        }
        if (studyTimerJob?.isActive == true) return
        studyTimerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val nextSec = _activeSessionSeconds.value + 1
                if (nextSec >= 60) {
                    _activeSessionSeconds.value = 0
                    repository.recordVerifiedStudyTime(
                        userId = currentUserId,
                        minutesDelta = 1L,
                        topic = activeTopic
                    )
                } else {
                    _activeSessionSeconds.value = nextSec
                }
            }
        }
    }

    fun markAffairCompleted(affair: CurrentAffair) {
        val currentProfile = (myProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val result = repository.markAffairCompleted(
                userId = currentUserId,
                affairId = affair.id,
                title = affair.title,
                paper = affair.paper,
                xpReward = affair.xpReward,
                currentProfile = currentProfile
            )
            result.onSuccess {
                _statusBanner.value = "+${affair.xpReward} XP earned for completing ${affair.paper} brief!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not save reading progress"
            }
        }
    }

    fun markGlobeTopicRead(countryId: String, newsTitle: String, paperTag: String) {
        val currentProfile = (myProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val result = repository.markAffairCompleted(
                userId = currentUserId,
                affairId = "globe_${countryId}",
                title = newsTitle,
                paper = paperTag,
                xpReward = 15L,
                currentProfile = currentProfile
            )
            result.onSuccess {
                _statusBanner.value = "+15 XP earned for exploring $newsTitle"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not save topic completion"
            }
        }
    }

    fun submitQuizCompletion(score: Int, totalQuestions: Int, xpEarned: Long) {
        val currentProfile = (myProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val result = repository.recordQuizCompletion(
                userId = currentUserId,
                quizId = "daily_upsc_quiz",
                score = score,
                totalQuestions = totalQuestions,
                xpEarned = xpEarned,
                currentProfile = currentProfile
            )
            result.onSuccess {
                _statusBanner.value = "Quiz complete! +$xpEarned XP added to your UPSC Rank."
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not record quiz score"
            }
        }
    }

    fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        examsPreparing: List<String>,
        currentlyStudying: String,
        avatarBase64: String,
        onSaved: () -> Unit,
    ) {
        val cleanHandle = com.example.data.model.sanitizeUsername(username)
        if (cleanHandle.length !in 3..24) {
            _statusBanner.value = "Username must be 3–24 characters (a-z, 0-9, _ or .)."
            return
        }
        val existingPeers = (discoverableProfilesState.value as? UiState.Success)?.data.orEmpty()
        val handleTaken = existingPeers.any {
            it.userId != currentUserId && it.username.equals(cleanHandle, ignoreCase = true)
        }
        if (handleTaken) {
            _statusBanner.value = "@$cleanHandle is already taken by another aspirant."
            return
        }

        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = repository.updateProfileDetails(
                userId = currentUserId,
                displayName = displayName,
                username = cleanHandle,
                bio = bio,
                examsPreparing = examsPreparing,
                currentlyStudying = currentlyStudying,
                avatarBase64 = avatarBase64
            )
            _isSavingProfile.value = false
            result.onSuccess {
                _statusBanner.value = "Profile & @$cleanHandle updated!"
                onSaved()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to update profile"
            }
        }
    }

    fun toggleFollow(target: PublicProfile, isCurrentlyFollowing: Boolean) {
        viewModelScope.launch {
            val result = if (isCurrentlyFollowing) {
                repository.unfollowUser(currentUserId, target.userId)
            } else {
                repository.followUser(currentUserId, target.userId, target.displayName)
            }
            result.onSuccess {
                _statusBanner.value = if (isCurrentlyFollowing) {
                    "Unfollowed ${target.displayName}"
                } else {
                    "Following ${target.displayName}!"
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not update follow status"
            }
        }
    }

    fun followByCode(studyCode: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.followByStudyCode(currentUserId, studyCode)
            result.onSuccess { name ->
                _statusBanner.value = "Now following $name!"
                onSuccess()
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Could not find aspirant"
            }
        }
    }

    fun getAllCurrentAffairs() = UpscCurriculumData.currentAffairs
    fun getDailyQuiz() = UpscCurriculumData.dailyQuizQuestions
    fun getGlobeCountries() = UpscCurriculumData.globeCountries

    private fun <T> unwrapStreamError(streamName: String, error: Throwable): UiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        return UiState.Error(rootError.localizedMessage ?: "Failed to load $streamName")
    }

    private companion object {
        const val TAG = "UpscPulseVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
