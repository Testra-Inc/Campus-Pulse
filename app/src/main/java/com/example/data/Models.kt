package com.example.data

enum class CampusSpace(val label: String, val subtitle: String) {
    STUDY_ROOMS("Study", "Spatial study tables & @tutor"),
    SPILL_THE_TEA("Tea Lounge", "Anonymous banter + AI Shield"),
    CAMPUS_FEED("Feed", "Campus forum & Hive Mind")
}

data class StudentProfile(
    val email: String,
    val displayName: String,
    val anonymousAlias: String,
    val universityName: String,
    val isDemo: Boolean = false
)

data class StudyPeer(
    val id: String,
    val name: String,
    val initials: String,
    val roleTag: String,
    val accentHex: Long,
    val isSpeaking: Boolean = false,
    val isSelf: Boolean = false
)

data class StudyMessage(
    val id: String,
    val senderName: String,
    val senderInitials: String,
    val content: String,
    val timestamp: String,
    val isAiTutor: Boolean = false,
    val isStreaming: Boolean = false,
    val isVoiceTranscript: Boolean = false,
    val accentHex: Long = 0xFF6366F1
)

data class StudyFlashcard(
    val front: String,
    val back: String,
    val tag: String
)

data class StudyNotesData(
    val roomName: String,
    val title: String,
    val keyTakeaways: List<String>,
    val formulasAndConcepts: List<String>,
    val flashcards: List<StudyFlashcard>
)

data class StudyRoom(
    val id: String,
    val name: String,
    val courseCode: String,
    val topic: String,
    val activeCount: Int,
    val peers: List<StudyPeer>,
    val messages: List<StudyMessage>,
    val simulatedLines: List<Pair<String, String>>
)

enum class ShieldStatus {
    SAFE,
    REDACTED
}

data class TeaMessage(
    val id: String,
    val alias: String,
    val avatarColorHex: Long,
    val content: String,
    val timestamp: String,
    val shieldStatus: ShieldStatus = ShieldStatus.SAFE,
    val redactedReason: String? = null,
    val redactedCategories: List<String> = emptyList(),
    val reactions: Map<String, Int> = emptyMap()
)

enum class PostFlair(val label: String, val colorHex: Long) {
    ACADEMICS("Academics", 0xFF38BDF8),
    HOSTEL_MESS("Hostel & Mess", 0xFFF59E0B),
    EVENTS("Events", 0xFFEC4899),
    ELECTIVES("Electives", 0xFF10B981),
    CONFESSIONS("Confessions", 0xFFA855F7)
}

data class CampusComment(
    val id: String,
    val author: String,
    val authorTag: String,
    val content: String,
    val timestamp: String,
    val upvotes: Int,
    val replies: List<CampusComment> = emptyList()
)

data class CampusPost(
    val id: String,
    val title: String,
    val body: String,
    val author: String,
    val authorYear: String,
    val flair: PostFlair,
    val timestamp: String,
    val upvotes: Int,
    val userVote: Int = 0, // -1, 0, +1
    val comments: List<CampusComment>
)

data class HiveMindAnswer(
    val query: String,
    val summary: String,
    val keyHighlight: String,
    val citedPostIds: List<String>
)

data class FloatingEmojiBurst(
    val id: Long,
    val emoji: String,
    val xFraction: Float,
    val createdAtMs: Long
)

data class ToastNotice(
    val id: Long,
    val title: String,
    val message: String,
    val isError: Boolean = false,
    val isWarning: Boolean = false
)

enum class PomodoroMode(val label: String, val durationSeconds: Int) {
    FOCUS("Deep Focus", 25 * 60),
    BREAK("Short Break", 5 * 60)
}
