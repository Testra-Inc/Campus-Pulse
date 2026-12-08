package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampusComment
import com.example.data.CampusPost
import com.example.data.CampusSeedData
import com.example.data.CampusSpace
import com.example.data.CampusStorage
import com.example.data.FloatingEmojiBurst
import com.example.data.HiveMindAnswer
import com.example.data.PersistedCampusState
import com.example.data.PomodoroMode
import com.example.data.PostFlair
import com.example.data.ShieldStatus
import com.example.data.StudentProfile
import com.example.data.StudyMessage
import com.example.data.StudyNotesData
import com.example.data.StudyRoom
import com.example.data.TeaMessage
import com.example.data.ToastNotice
import com.example.data.ai.CampusAiService
import com.example.data.ai.ModerationDecision
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CampusViewModel"

sealed interface StudyNotesUiState {
    data object Hidden : StudyNotesUiState
    data object Loading : StudyNotesUiState
    data class Ready(val notes: StudyNotesData) : StudyNotesUiState
    data class Error(val message: String) : StudyNotesUiState
}

sealed interface TeaTldrUiState {
    data object Idle : TeaTldrUiState
    data object Loading : TeaTldrUiState
    data class Ready(val bullets: List<String>) : TeaTldrUiState
    data class Error(val message: String) : TeaTldrUiState
}

sealed interface HiveMindUiState {
    data object Idle : HiveMindUiState
    data object Loading : HiveMindUiState
    data class Ready(val answer: HiveMindAnswer) : HiveMindUiState
    data class Error(val message: String) : HiveMindUiState
}

data class CampusUiState(
    val isHydrated: Boolean = false,
    val profile: StudentProfile? = null,
    val activeSpace: CampusSpace = CampusSpace.STUDY_ROOMS,
    val studyRooms: List<StudyRoom> = CampusSeedData.initialStudyRooms(),
    val selectedRoomId: String = "room_ds_c",
    val isMicUnmuted: Boolean = false,
    val liveVoicePartial: String = "",
    val pomodoroMode: PomodoroMode = PomodoroMode.FOCUS,
    val pomodoroSecondsRemaining: Int = PomodoroMode.FOCUS.durationSeconds,
    val isPomodoroRunning: Boolean = false,
    val isTutorThinking: Boolean = false,
    val studyNotesState: StudyNotesUiState = StudyNotesUiState.Hidden,
    val teaMessages: List<TeaMessage> = CampusSeedData.initialTeaMessages(),
    val isShieldScanning: Boolean = false,
    val shieldScanLabel: String = "Gemini AI Shield scanning...",
    val teaTldrState: TeaTldrUiState = TeaTldrUiState.Idle,
    val campusPosts: List<CampusPost> = CampusSeedData.initialCampusPosts(),
    val selectedFlair: PostFlair? = null,
    val expandedPostIds: Set<String> = setOf("post_1"),
    val highlightedPostId: String? = null,
    val hiveMindQuery: String = "",
    val hiveMindState: HiveMindUiState = HiveMindUiState.Idle,
    val isNewPostDialogOpen: Boolean = false,
    val isCommandPaletteOpen: Boolean = false,
    val emojiBursts: List<FloatingEmojiBurst> = emptyList(),
    val toast: ToastNotice? = null
) {
    val activeRoom: StudyRoom
        get() = studyRooms.firstOrNull { it.id == selectedRoomId } ?: studyRooms.first()

    val totalStudentsInStudyRooms: Int
        get() = studyRooms.sumOf { it.activeCount }

    val activeTeaThreadCount: Int
        get() = teaMessages.size.coerceAtLeast(3)

    val livePulseTickerText: String
        get() = "$totalStudentsInStudyRooms students in Study Rooms • Peak Exam Focus • $activeTeaThreadCount Active Tea Threads"
}

class CampusViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = CampusStorage(application.applicationContext)
    private val aiService = CampusAiService()

    private val _uiState = MutableStateFlow(CampusUiState())
    val uiState: StateFlow<CampusUiState> = _uiState.asStateFlow()

    private var pomodoroJob: Job? = null
    private var simPeerIndex = 0
    private var toastJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = storage.loadState()
            if (saved != null) {
                _uiState.update {
                    it.copy(
                        isHydrated = true,
                        profile = saved.profile,
                        studyRooms = saved.studyRooms,
                        selectedRoomId = saved.studyRooms.firstOrNull()?.id ?: "room_ds_c",
                        teaMessages = saved.teaMessages,
                        campusPosts = saved.campusPosts
                    )
                }
            } else {
                _uiState.update { it.copy(isHydrated = true) }
            }
        }
    }

    private fun persistCurrentState() {
        val snap = _uiState.value
        viewModelScope.launch {
            storage.saveState(
                PersistedCampusState(
                    profile = snap.profile,
                    studyRooms = snap.studyRooms,
                    teaMessages = snap.teaMessages,
                    campusPosts = snap.campusPosts
                )
            )
        }
    }

    private fun nowLabel(): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
    }

    fun showToast(title: String, message: String, isError: Boolean = false, isWarning: Boolean = false) {
        val notice = ToastNotice(
            id = System.currentTimeMillis(),
            title = title,
            message = message,
            isError = isError,
            isWarning = isWarning
        )
        _uiState.update { it.copy(toast = notice) }
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(4500L)
            _uiState.update { current ->
                if (current.toast?.id == notice.id) current.copy(toast = null) else current
            }
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toast = null) }
    }

    // --- Onboarding Gate ---

    fun verifyUniversityEmail(rawEmail: String): String? {
        val trimmed = rawEmail.trim().lowercase(Locale.getDefault())
        val validRegex = Regex("^[a-z0-9._%+-]+@[a-z0-9.-]+\\.(edu|ac\\.in)$")
        if (!validRegex.matches(trimmed)) {
            return "Enter a valid university email ending in .edu or .ac.in"
        }
        val localPart = trimmed.substringBefore("@")
        val domain = trimmed.substringAfter("@")
        val displayName = localPart
            .split(".", "_", "-")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString(" ") { part ->
                part.replaceFirstChar { it.uppercaseChar() }
            }
            .ifBlank { "Verified Student" }

        val universityName = domain.substringBefore(".")
            .replaceFirstChar { it.uppercaseChar() } + " University"

        val alias = CampusSeedData.anonymousAliases.random()
        val profile = StudentProfile(
            email = trimmed,
            displayName = displayName,
            anonymousAlias = alias,
            universityName = universityName,
            isDemo = false
        )
        applyVerifiedProfile(profile)
        return null
    }

    fun enterAsDemoStudent() {
        applyVerifiedProfile(CampusSeedData.defaultDemoProfile())
    }

    private fun applyVerifiedProfile(profile: StudentProfile) {
        val initials = profile.displayName.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { "ME" }

        _uiState.update { state ->
            val updatedRooms = state.studyRooms.map { room ->
                room.copy(
                    peers = room.peers.map { peer ->
                        if (peer.isSelf) peer.copy(name = profile.displayName, initials = initials) else peer
                    }
                )
            }
            state.copy(
                profile = profile,
                studyRooms = updatedRooms
            )
        }
        persistCurrentState()
        showToast(
            title = "Campus Verified",
            message = "Welcome to ${profile.universityName}, ${profile.displayName}!"
        )
    }

    // --- Navigation & Global Actions ---

    fun selectSpace(space: CampusSpace) {
        _uiState.update { it.copy(activeSpace = space) }
    }

    fun selectStudyRoom(roomId: String) {
        _uiState.update {
            it.copy(
                activeSpace = CampusSpace.STUDY_ROOMS,
                selectedRoomId = roomId
            )
        }
    }

    fun openCommandPalette() {
        _uiState.update { it.copy(isCommandPaletteOpen = true) }
    }

    fun closeCommandPalette() {
        _uiState.update { it.copy(isCommandPaletteOpen = false) }
    }

    fun resetDemoData() {
        pomodoroJob?.cancel()
        val currentProfile = _uiState.value.profile ?: CampusSeedData.defaultDemoProfile()
        _uiState.update {
            it.copy(
                profile = currentProfile,
                studyRooms = CampusSeedData.initialStudyRooms(currentProfile.displayName),
                selectedRoomId = "room_ds_c",
                isMicUnmuted = false,
                liveVoicePartial = "",
                pomodoroMode = PomodoroMode.FOCUS,
                pomodoroSecondsRemaining = PomodoroMode.FOCUS.durationSeconds,
                isPomodoroRunning = false,
                isTutorThinking = false,
                studyNotesState = StudyNotesUiState.Hidden,
                teaMessages = CampusSeedData.initialTeaMessages(),
                teaTldrState = TeaTldrUiState.Idle,
                campusPosts = CampusSeedData.initialCampusPosts(),
                selectedFlair = null,
                expandedPostIds = setOf("post_1"),
                highlightedPostId = null,
                hiveMindQuery = "",
                hiveMindState = HiveMindUiState.Idle,
                isNewPostDialogOpen = false,
                isCommandPaletteOpen = false
            )
        }
        persistCurrentState()
        showToast(
            title = "Demo Data Reset",
            message = "All study rooms, tea threads, and campus posts restored."
        )
    }

    fun triggerEmojiBurst(emoji: String, teaMessageId: String? = null) {
        val now = System.currentTimeMillis()
        val burstCount = 4
        val newBursts = (0 until burstCount).map { idx ->
            FloatingEmojiBurst(
                id = now + idx + Random.nextLong(1000),
                emoji = emoji,
                xFraction = (0.15f + Random.nextFloat() * 0.70f),
                createdAtMs = now + idx * 90L
            )
        }

        _uiState.update { state ->
            val updatedTea = if (teaMessageId != null) {
                state.teaMessages.map { msg ->
                    if (msg.id == teaMessageId) {
                        val updated = msg.reactions.toMutableMap()
                        updated[emoji] = (updated[emoji] ?: 0) + 1
                        msg.copy(reactions = updated)
                    } else msg
                }
            } else {
                state.teaMessages
            }
            state.copy(
                teaMessages = updatedTea,
                emojiBursts = (state.emojiBursts + newBursts).takeLast(18)
            )
        }
        if (teaMessageId != null) {
            persistCurrentState()
        }
        viewModelScope.launch {
            delay(2100L)
            val ids = newBursts.map { it.id }.toSet()
            _uiState.update { state ->
                state.copy(emojiBursts = state.emojiBursts.filterNot { it.id in ids })
            }
        }
    }

    // --- Study Rooms: Pomodoro, Spatial Table, Voice & @tutor ---

    fun togglePomodoroRunning() {
        val currentlyRunning = _uiState.value.isPomodoroRunning
        if (currentlyRunning) {
            pomodoroJob?.cancel()
            _uiState.update { it.copy(isPomodoroRunning = false) }
        } else {
            _uiState.update { it.copy(isPomodoroRunning = true) }
            pomodoroJob?.cancel()
            pomodoroJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val remaining = _uiState.value.pomodoroSecondsRemaining
                    if (remaining <= 1) {
                        val nextMode = if (_uiState.value.pomodoroMode == PomodoroMode.FOCUS) {
                            PomodoroMode.BREAK
                        } else {
                            PomodoroMode.FOCUS
                        }
                        _uiState.update {
                            it.copy(
                                pomodoroMode = nextMode,
                                pomodoroSecondsRemaining = nextMode.durationSeconds,
                                isPomodoroRunning = false
                            )
                        }
                        showToast(
                            title = "Pomodoro Complete",
                            message = "Switched table timer to ${nextMode.label}."
                        )
                        break
                    } else {
                        _uiState.update { it.copy(pomodoroSecondsRemaining = remaining - 1) }
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        pomodoroJob?.cancel()
        _uiState.update {
            it.copy(
                isPomodoroRunning = false,
                pomodoroSecondsRemaining = it.pomodoroMode.durationSeconds
            )
        }
    }

    fun switchPomodoroMode() {
        pomodoroJob?.cancel()
        _uiState.update { state ->
            val next = if (state.pomodoroMode == PomodoroMode.FOCUS) PomodoroMode.BREAK else PomodoroMode.FOCUS
            state.copy(
                pomodoroMode = next,
                pomodoroSecondsRemaining = next.durationSeconds,
                isPomodoroRunning = false
            )
        }
    }

    fun setMicUnmuted(unmuted: Boolean) {
        _uiState.update { state ->
            val rooms = state.studyRooms.map { room ->
                if (room.id == state.selectedRoomId) {
                    room.copy(
                        peers = room.peers.map { peer ->
                            if (peer.isSelf) peer.copy(isSpeaking = unmuted) else peer
                        }
                    )
                } else room
            }
            state.copy(
                isMicUnmuted = unmuted,
                liveVoicePartial = if (!unmuted) "" else state.liveVoicePartial,
                studyRooms = rooms
            )
        }
    }

    fun updateLiveVoicePartial(partial: String) {
        _uiState.update { it.copy(liveVoicePartial = partial) }
    }

    fun submitVoiceTranscript(transcript: String) {
        val clean = transcript.trim()
        if (clean.isEmpty()) return
        _uiState.update { it.copy(liveVoicePartial = "") }
        sendStudyMessage(clean, isVoiceTranscript = true)
    }

    fun simulatePeerSpeaking() {
        val room = _uiState.value.activeRoom
        val nonSelfPeers = room.peers.filterNot { it.isSelf }
        if (nonSelfPeers.isEmpty()) return

        val (speakerName, line) = if (room.simulatedLines.isNotEmpty()) {
            room.simulatedLines[simPeerIndex % room.simulatedLines.size]
        } else {
            val p = nonSelfPeers[simPeerIndex % nonSelfPeers.size]
            p.name to "Can someone double-check our approach for the next problem?"
        }
        simPeerIndex++

        val speakerPeer = nonSelfPeers.firstOrNull { it.name == speakerName } ?: nonSelfPeers.first()

        // Activate waveform ring around speaking peer
        _uiState.update { state ->
            state.copy(
                studyRooms = state.studyRooms.map { r ->
                    if (r.id == room.id) {
                        r.copy(
                            peers = r.peers.map { p ->
                                p.copy(isSpeaking = p.id == speakerPeer.id || (p.isSelf && state.isMicUnmuted))
                            }
                        )
                    } else r
                }
            )
        }

        // Drop spoken transcript into room chat after brief realistic waveform pulse
        viewModelScope.launch {
            delay(900L)
            val msg = StudyMessage(
                id = "sim_${System.currentTimeMillis()}",
                senderName = speakerPeer.name,
                senderInitials = speakerPeer.initials,
                content = line,
                timestamp = nowLabel(),
                isVoiceTranscript = true,
                accentHex = speakerPeer.accentHex
            )
            _uiState.update { state ->
                state.copy(
                    studyRooms = state.studyRooms.map { r ->
                        if (r.id == room.id) r.copy(messages = r.messages + msg) else r
                    }
                )
            }
            persistCurrentState()
            delay(2200L)
            _uiState.update { state ->
                state.copy(
                    studyRooms = state.studyRooms.map { r ->
                        if (r.id == room.id) {
                            r.copy(peers = r.peers.map { p ->
                                if (p.id == speakerPeer.id) p.copy(isSpeaking = false) else p
                            })
                        } else r
                    }
                )
            }
        }
    }

    fun sendStudyMessage(rawText: String, isVoiceTranscript: Boolean = false) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        val profile = _uiState.value.profile ?: CampusSeedData.defaultDemoProfile()
        val initials = profile.displayName.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { "ME" }

        val roomId = _uiState.value.selectedRoomId
        val userMsg = StudyMessage(
            id = "u_${System.currentTimeMillis()}",
            senderName = profile.displayName,
            senderInitials = initials,
            content = text,
            timestamp = nowLabel(),
            isVoiceTranscript = isVoiceTranscript,
            accentHex = 0xFF22D3EE
        )

        _uiState.update { state ->
            state.copy(
                studyRooms = state.studyRooms.map { r ->
                    if (r.id == roomId) r.copy(messages = r.messages + userMsg) else r
                }
            )
        }
        persistCurrentState()

        if (text.contains("@tutor", ignoreCase = true)) {
            val cleanedQuestion = text.replace(Regex("@tutor", RegexOption.IGNORE_CASE), "").trim()
            askAiTutor(cleanedQuestion.ifBlank { null })
        }
    }

    fun askAiTutor(explicitQuestion: String? = null) {
        if (_uiState.value.isTutorThinking) return
        val room = _uiState.value.activeRoom
        val roomId = room.id
        val recent = room.messages.takeLast(10)
        val placeholderId = "tutor_${System.currentTimeMillis()}"

        val placeholderMsg = StudyMessage(
            id = placeholderId,
            senderName = "@tutor • Gemini TA",
            senderInitials = "AI",
            content = "",
            timestamp = nowLabel(),
            isAiTutor = true,
            isStreaming = true,
            accentHex = 0xFF38BDF8
        )

        _uiState.update { state ->
            state.copy(
                isTutorThinking = true,
                studyRooms = state.studyRooms.map { r ->
                    if (r.id == roomId) r.copy(messages = r.messages + placeholderMsg) else r
                }
            )
        }

        viewModelScope.launch {
            try {
                aiService.streamTutorResponse(
                    roomName = room.name,
                    topic = room.topic,
                    recentMessages = recent,
                    explicitQuestion = explicitQuestion
                ).collect { partial ->
                    _uiState.update { state ->
                        state.copy(
                            studyRooms = state.studyRooms.map { r ->
                                if (r.id == roomId) {
                                    r.copy(
                                        messages = r.messages.map { m ->
                                            if (m.id == placeholderId) m.copy(content = partial) else m
                                        }
                                    )
                                } else r
                            }
                        )
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        isTutorThinking = false,
                        studyRooms = state.studyRooms.map { r ->
                            if (r.id == roomId) {
                                r.copy(
                                    messages = r.messages.map { m ->
                                        if (m.id == placeholderId) m.copy(isStreaming = false) else m
                                    }
                                )
                            } else r
                        }
                    )
                }
                persistCurrentState()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "@tutor timed out", e)
                removeStreamingPlaceholder(roomId, placeholderId)
                showToast("Tutor Timed Out", "Gemini took over 60s. Tap Ask @tutor to retry.", isError = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "@tutor failed", e)
                removeStreamingPlaceholder(roomId, placeholderId)
                showToast(
                    "Gemini @tutor Error",
                    e.localizedMessage ?: "Could not reach Firebase AI Logic.",
                    isError = true
                )
            }
        }
    }

    private fun removeStreamingPlaceholder(roomId: String, placeholderId: String) {
        _uiState.update { state ->
            state.copy(
                isTutorThinking = false,
                studyRooms = state.studyRooms.map { r ->
                    if (r.id == roomId) {
                        r.copy(messages = r.messages.filterNot { it.id == placeholderId && it.content.isBlank() })
                    } else r
                }
            )
        }
    }

    fun generateStudyNotes() {
        val room = _uiState.value.activeRoom
        _uiState.update { it.copy(studyNotesState = StudyNotesUiState.Loading) }
        viewModelScope.launch {
            try {
                val notes = aiService.generateStudyNotes(
                    roomName = room.name,
                    topic = room.topic,
                    messages = room.messages
                )
                _uiState.update { it.copy(studyNotesState = StudyNotesUiState.Ready(notes)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study notes timed out", e)
                _uiState.update {
                    it.copy(studyNotesState = StudyNotesUiState.Error("Study notes timed out after 60s. Please retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Study notes error", e)
                _uiState.update {
                    it.copy(
                        studyNotesState = StudyNotesUiState.Error(
                            e.localizedMessage ?: "Failed to generate study notes."
                        )
                    )
                }
            }
        }
    }

    fun dismissStudyNotes() {
        _uiState.update { it.copy(studyNotesState = StudyNotesUiState.Hidden) }
    }

    // --- Spill the Tea Lounge: Alias, Real-Time Anti-Doxxing Shield & TL;DR ---

    fun rerollAnonymousAlias() {
        val current = _uiState.value.profile ?: return
        val candidates = CampusSeedData.anonymousAliases.filterNot { it == current.anonymousAlias }
        val next = candidates.randomOrNull() ?: "CampusGhost${Random.nextInt(10, 99)}"
        _uiState.update { it.copy(profile = current.copy(anonymousAlias = next)) }
        persistCurrentState()
        showToast("Alias Shuffled", "You're now chatting anonymously as $next.")
    }

    fun submitTeaMessage(rawText: String, onSuccessClear: () -> Unit) {
        val text = rawText.trim()
        if (text.isEmpty() || _uiState.value.isShieldScanning) return

        val profile = _uiState.value.profile ?: CampusSeedData.defaultDemoProfile()
        _uiState.update {
            it.copy(
                isShieldScanning = true,
                shieldScanLabel = "Gemini AI Anti-Doxxing Shield scanning..."
            )
        }

        viewModelScope.launch {
            try {
                val result = aiService.moderateTeaMessage(text)
                when (result.decision) {
                    ModerationDecision.BLOCKED -> {
                        _uiState.update { it.copy(isShieldScanning = false) }
                        showToast(
                            title = "Blocked by AI Safety Shield",
                            message = result.reason.ifBlank {
                                "Message blocked due to severe harassment or targeted cyberbullying."
                            },
                            isError = true
                        )
                    }

                    ModerationDecision.REDACTED -> {
                        val teaMsg = TeaMessage(
                            id = "tea_${System.currentTimeMillis()}",
                            alias = profile.anonymousAlias,
                            avatarColorHex = 0xFFEC4899,
                            content = result.processedText,
                            timestamp = nowLabel(),
                            shieldStatus = ShieldStatus.REDACTED,
                            redactedReason = result.reason,
                            redactedCategories = result.redactedCategories.ifEmpty { listOf("Sensitive PII") },
                            reactions = mapOf("🔥" to 1)
                        )
                        _uiState.update {
                            it.copy(
                                isShieldScanning = false,
                                teaMessages = it.teaMessages + teaMsg
                            )
                        }
                        onSuccessClear()
                        persistCurrentState()
                        showToast(
                            title = "PII Auto-Redacted by AI Shield",
                            message = result.reason,
                            isWarning = true
                        )
                    }

                    ModerationDecision.SAFE -> {
                        val teaMsg = TeaMessage(
                            id = "tea_${System.currentTimeMillis()}",
                            alias = profile.anonymousAlias,
                            avatarColorHex = 0xFFF59E0B,
                            content = text,
                            timestamp = nowLabel(),
                            shieldStatus = ShieldStatus.SAFE,
                            reactions = emptyMap()
                        )
                        _uiState.update {
                            it.copy(
                                isShieldScanning = false,
                                teaMessages = it.teaMessages + teaMsg
                            )
                        }
                        onSuccessClear()
                        persistCurrentState()
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Shield timed out", e)
                _uiState.update { it.copy(isShieldScanning = false) }
                showToast("AI Shield Timeout", "Safety scan timed out after 60s. Please retry.", isError = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Shield error", e)
                _uiState.update { it.copy(isShieldScanning = false) }
                showToast(
                    "AI Shield Error",
                    e.localizedMessage ?: "Failed to scan message via Firebase AI Logic.",
                    isError = true
                )
            }
        }
    }

    fun generateTeaTldr() {
        val msgs = _uiState.value.teaMessages
        if (msgs.isEmpty()) return
        _uiState.update { it.copy(teaTldrState = TeaTldrUiState.Loading) }
        viewModelScope.launch {
            try {
                val bullets = aiService.summarizeTeaLounge(msgs)
                _uiState.update { it.copy(teaTldrState = TeaTldrUiState.Ready(bullets)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tea TL;DR timed out", e)
                _uiState.update { it.copy(teaTldrState = TeaTldrUiState.Error("TL;DR timed out after 60s.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tea TL;DR failed", e)
                _uiState.update {
                    it.copy(
                        teaTldrState = TeaTldrUiState.Error(
                            e.localizedMessage ?: "Could not generate TL;DR summary."
                        )
                    )
                }
            }
        }
    }

    fun dismissTeaTldr() {
        _uiState.update { it.copy(teaTldrState = TeaTldrUiState.Idle) }
    }

    // --- Campus Feed: Votes, Flairs, Nested Comments, New Post & Hive Mind Search ---

    fun selectFlairFilter(flair: PostFlair?) {
        _uiState.update { it.copy(selectedFlair = flair) }
    }

    fun togglePostVote(postId: String, direction: Int) {
        _uiState.update { state ->
            state.copy(
                campusPosts = state.campusPosts.map { post ->
                    if (post.id == postId) {
                        val newVote = if (post.userVote == direction) 0 else direction
                        val delta = newVote - post.userVote
                        post.copy(
                            upvotes = post.upvotes + delta,
                            userVote = newVote
                        )
                    } else post
                }
            )
        }
        persistCurrentState()
    }

    fun togglePostExpanded(postId: String) {
        _uiState.update { state ->
            val updated = state.expandedPostIds.toMutableSet()
            if (postId in updated) updated.remove(postId) else updated.add(postId)
            state.copy(expandedPostIds = updated)
        }
    }

    fun addCommentToPost(postId: String, content: String, parentCommentId: String? = null) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return
        val profile = _uiState.value.profile ?: CampusSeedData.defaultDemoProfile()
        val newComment = CampusComment(
            id = "c_${System.currentTimeMillis()}",
            author = profile.displayName.replace(" ", "_"),
            authorTag = "Verified",
            content = trimmed,
            timestamp = "Just now",
            upvotes = 1
        )
        _uiState.update { state ->
            state.copy(
                campusPosts = state.campusPosts.map { post ->
                    if (post.id == postId) {
                        val updatedComments = if (parentCommentId == null) {
                            post.comments + newComment
                        } else {
                            post.comments.map { comment ->
                                if (comment.id == parentCommentId) {
                                    comment.copy(replies = comment.replies + newComment)
                                } else comment
                            }
                        }
                        post.copy(comments = updatedComments)
                    } else post
                },
                expandedPostIds = state.expandedPostIds + postId
            )
        }
        persistCurrentState()
    }

    fun openNewPostDialog() {
        _uiState.update { it.copy(isNewPostDialogOpen = true) }
    }

    fun closeNewPostDialog() {
        _uiState.update { it.copy(isNewPostDialogOpen = false) }
    }

    fun createCampusPost(title: String, body: String, flair: PostFlair) {
        val cleanTitle = title.trim()
        val cleanBody = body.trim()
        if (cleanTitle.isEmpty() || cleanBody.isEmpty()) return
        val profile = _uiState.value.profile ?: CampusSeedData.defaultDemoProfile()
        val newPost = CampusPost(
            id = "post_${System.currentTimeMillis()}",
            title = cleanTitle,
            body = cleanBody,
            author = if (flair == PostFlair.CONFESSIONS) profile.anonymousAlias else profile.displayName.replace(" ", "_"),
            authorYear = "Verified Student",
            flair = flair,
            timestamp = "Just now",
            upvotes = 1,
            userVote = 1,
            comments = emptyList()
        )
        _uiState.update {
            it.copy(
                campusPosts = listOf(newPost) + it.campusPosts,
                isNewPostDialogOpen = false,
                selectedFlair = null,
                expandedPostIds = it.expandedPostIds + newPost.id
            )
        }
        persistCurrentState()
        showToast("Posted to Campus Feed", "Your thread is now live and indexed by Hive Mind.")
    }

    fun updateHiveMindQuery(query: String) {
        _uiState.update { it.copy(hiveMindQuery = query) }
    }

    fun runHiveMindSearch(explicitQuery: String? = null) {
        val query = (explicitQuery ?: _uiState.value.hiveMindQuery).trim()
        if (query.isEmpty()) return

        _uiState.update {
            it.copy(
                activeSpace = CampusSpace.CAMPUS_FEED,
                hiveMindQuery = query,
                hiveMindState = HiveMindUiState.Loading,
                isCommandPaletteOpen = false
            )
        }

        val allPosts = _uiState.value.campusPosts
        viewModelScope.launch {
            try {
                val answer = aiService.searchHiveMind(query, allPosts)
                _uiState.update { it.copy(hiveMindState = HiveMindUiState.Ready(answer)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Hive Mind timed out", e)
                _uiState.update {
                    it.copy(hiveMindState = HiveMindUiState.Error("Hive Mind search timed out after 60s."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Hive Mind search failed", e)
                _uiState.update {
                    it.copy(
                        hiveMindState = HiveMindUiState.Error(
                            e.localizedMessage ?: "Hive Mind could not reach Gemini AI."
                        )
                    )
                }
            }
        }
    }

    fun clearHiveMindResult() {
        _uiState.update { it.copy(hiveMindState = HiveMindUiState.Idle, highlightedPostId = null) }
    }

    fun jumpToCitedPost(postId: String) {
        _uiState.update {
            it.copy(
                selectedFlair = null,
                expandedPostIds = it.expandedPostIds + postId,
                highlightedPostId = postId
            )
        }
        viewModelScope.launch {
            delay(3200L)
            _uiState.update { state ->
                if (state.highlightedPostId == postId) state.copy(highlightedPostId = null) else state
            }
        }
    }
}
