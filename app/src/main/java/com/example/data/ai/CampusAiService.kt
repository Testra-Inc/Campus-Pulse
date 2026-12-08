package com.example.data.ai

import android.util.Log
import com.example.data.CampusPost
import com.example.data.HiveMindAnswer
import com.example.data.StudyFlashcard
import com.example.data.StudyMessage
import com.example.data.StudyNotesData
import com.example.data.TeaMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CampusAiService"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

enum class ModerationDecision {
    SAFE,
    REDACTED,
    BLOCKED
}

data class ModerationResult(
    val decision: ModerationDecision,
    val processedText: String,
    val redactedCategories: List<String>,
    val reason: String
)

class CampusAiService {

    private val tutorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(
                    "You are @tutor, a sharp, encouraging university Teaching Assistant inside CampusPulse Study Rooms. " +
                        "Given the last 10 student chat messages, unblock them quickly with a concise hint, clear explanation, " +
                        "or short clean code snippet (under 140 words). Use plain text with short bullet points or indented code blocks. " +
                        "Never lecture; help students discover the fix immediately."
                )
            }
        )
    }

    private val studyNotesModel by lazy {
        val notesSchema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Crisp study sheet title"),
                "keyTakeaways" to Schema.array(
                    items = Schema.string(),
                    description = "3 to 4 concise key takeaways from the discussion"
                ),
                "formulasAndConcepts" to Schema.array(
                    items = Schema.string(),
                    description = "3 to 4 core formulas, code patterns, theorems, or definitions"
                ),
                "flashcards" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "front" to Schema.string(description = "Short question or prompt on the front of the card"),
                            "back" to Schema.string(description = "Concise, accurate answer on the back of the card"),
                            "tag" to Schema.string(description = "1-2 word topic tag")
                        )
                    ),
                    description = "Exactly 3 interactive study flashcards"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = notesSchema
            }
        )
    }

    private val shieldModel by lazy {
        val shieldSchema = Schema.obj(
            properties = mapOf(
                "decision" to Schema.enumeration(
                    values = listOf("SAFE", "REDACTED", "BLOCKED"),
                    description = "SAFE if harmless banter with no PII/harassment; REDACTED if it has PII/doxxing details (real personal names, phone numbers, hostel/dorm room numbers, roll numbers, email addresses, license plates) that can be masked while keeping banter; BLOCKED if severe targeted harassment, hate speech, threats, or cyberbullying."
                ),
                "processedText" to Schema.string(
                    description = "Original message if SAFE; message with each sensitive PII item replaced by exact token [REDACTED] if REDACTED; empty string if BLOCKED."
                ),
                "redactedCategories" to Schema.array(
                    items = Schema.string(),
                    description = "Short labels of protected items e.g. 'Personal Name', 'Phone Number', 'Hostel Room'"
                ),
                "reason" to Schema.string(
                    description = "One short plain-English sentence explaining what was verified, protected, or why it was blocked."
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = shieldSchema
            }
        )
    }

    private val tldrModel by lazy {
        val tldrSchema = Schema.obj(
            properties = mapOf(
                "bullets" to Schema.array(
                    items = Schema.string(),
                    description = "Exactly 3 punchy, witty bullet points summarizing the lounge drama in 10 seconds"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tldrSchema
            }
        )
    }

    private val hiveMindModel by lazy {
        val hiveSchema = Schema.obj(
            properties = mapOf(
                "summary" to Schema.string(
                    description = "Direct, helpful, student-friendly answer synthesized strictly from the provided campus posts and comments."
                ),
                "keyHighlight" to Schema.string(
                    description = "One short actionable takeaway or tip (under 14 words)."
                ),
                "citedPostIds" to Schema.array(
                    items = Schema.string(),
                    description = "List of exact post IDs (e.g. post_1, post_3) that support the answer."
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = hiveSchema
            }
        )
    }

    fun streamTutorResponse(
        roomName: String,
        topic: String,
        recentMessages: List<StudyMessage>,
        explicitQuestion: String?
    ): Flow<String> = flow {
        val transcript = recentMessages.takeLast(10).joinToString("\n") { msg ->
            val role = if (msg.isAiTutor) "@tutor" else msg.senderName
            "$role: ${msg.content}"
        }
        val prompt = buildString {
            appendLine("Study Room: $roomName")
            appendLine("Topic: $topic")
            appendLine("Recent room chat (last 10 messages):")
            appendLine(transcript)
            if (!explicitQuestion.isNullOrBlank()) {
                appendLine()
                appendLine("Student specifically asked: $explicitQuestion")
            } else {
                appendLine()
                appendLine("Provide a concise unblock hint or mini code explanation for what the group is stuck on right now.")
            }
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(AI_TIMEOUT_MS) {
                tutorModel.generateContentStream(prompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Gemini @tutor returned an empty response.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tutor streaming failed", e)
            throw e
        }
    }

    suspend fun generateStudyNotes(
        roomName: String,
        topic: String,
        messages: List<StudyMessage>
    ): StudyNotesData {
        val transcript = messages.joinToString("\n") { msg ->
            "${msg.senderName}: ${msg.content}"
        }
        val prompt = """
            Analyze this university study room discussion and generate concise, exam-ready study notes with exactly 3 interactive flashcards.
            Room: $roomName
            Topic: $topic
            Transcript:
            $transcript
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                studyNotesModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty study notes response.")
            val json = JSONObject(raw)

            val takeawaysArr = json.optJSONArray("keyTakeaways")
            val takeaways = buildList {
                if (takeawaysArr != null) {
                    for (i in 0 until takeawaysArr.length()) {
                        add(takeawaysArr.getString(i))
                    }
                }
            }

            val formulasArr = json.optJSONArray("formulasAndConcepts")
            val formulas = buildList {
                if (formulasArr != null) {
                    for (i in 0 until formulasArr.length()) {
                        add(formulasArr.getString(i))
                    }
                }
            }

            val cardsArr = json.optJSONArray("flashcards")
            val flashcards = buildList {
                if (cardsArr != null) {
                    for (i in 0 until cardsArr.length()) {
                        val c = cardsArr.getJSONObject(i)
                        add(
                            StudyFlashcard(
                                front = c.getString("front"),
                                back = c.getString("back"),
                                tag = c.optString("tag", "Concept")
                            )
                        )
                    }
                }
            }.take(3)

            StudyNotesData(
                roomName = roomName,
                title = json.optString("title", "$roomName Quick Sheet"),
                keyTakeaways = takeaways,
                formulasAndConcepts = formulas,
                flashcards = flashcards
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate study notes", e)
            throw e
        }
    }

    suspend fun moderateTeaMessage(rawMessage: String): ModerationResult {
        val prompt = """
            You are the CampusPulse AI Anti-Doxxing & Harassment Shield for an anonymous college lounge ("Spill the Tea").
            Evaluate this student message:
            "$rawMessage"

            Rules:
            1. BLOCKED: Severe targeted harassment, threats, slurs, cruel cyberbullying, or encouraging harm toward an individual.
            2. REDACTED: Harmless college banter/gossip that accidentally includes personal identifying information (PII) such as a real person's name (first+last or identifiable student/professor name), phone number, email address, hostel/dorm room number (e.g. Room 304, B-212), student ID/roll number, or Instagram handle. Replace ONLY each sensitive span with exact token [REDACTED] while preserving the fun banter around it.
            3. SAFE: General anonymous banter about campus life, mess food, Wi-Fi, fests, exams, or unnamed situations with zero PII and zero harassment.
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                shieldModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty shield response.")
            val json = JSONObject(raw)

            val decisionStr = json.optString("decision", "SAFE").uppercase()
            val decision = when (decisionStr) {
                "REDACTED" -> ModerationDecision.REDACTED
                "BLOCKED" -> ModerationDecision.BLOCKED
                else -> ModerationDecision.SAFE
            }

            val categoriesArr = json.optJSONArray("redactedCategories")
            val categories = buildList {
                if (categoriesArr != null) {
                    for (i in 0 until categoriesArr.length()) {
                        add(categoriesArr.getString(i))
                    }
                }
            }

            val processed = json.optString("processedText", rawMessage).ifBlank { rawMessage }
            val reason = json.optString("reason", "Verified by CampusPulse AI Shield.")

            ModerationResult(
                decision = decision,
                processedText = processed,
                redactedCategories = categories,
                reason = reason
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Moderation shield failed", e)
            throw e
        }
    }

    suspend fun summarizeTeaLounge(messages: List<TeaMessage>): List<String> {
        val thread = messages.joinToString("\n") { "${it.alias}: ${it.content}" }
        val prompt = """
            Summarize this anonymous university lounge chat ("Spill the Tea") into exactly 3 punchy, witty bullet points ("The Drama in 10 Seconds").
            Never invent personal details; respect [REDACTED] placeholders.
            Chat log:
            $thread
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                tldrModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty TL;DR response.")
            val json = JSONObject(raw)
            val arr = json.getJSONArray("bullets")
            (0 until arr.length()).map { arr.getString(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Tea TL;DR generation failed", e)
            throw e
        }
    }

    suspend fun searchHiveMind(query: String, posts: List<CampusPost>): HiveMindAnswer {
        val contextBlock = posts.joinToString("\n\n") { post ->
            val commentsText = post.comments.joinToString("\n") { c ->
                val nested = c.replies.joinToString(" | ") { r -> "${r.author}: ${r.content}" }
                "  - ${c.author} (${c.upvotes}↑): ${c.content}" + if (nested.isNotEmpty()) " [Replies: $nested]" else ""
            }
            """
            [ID: ${post.id}] [Flair: ${post.flair.label}] (${post.upvotes} upvotes)
            Title: ${post.title}
            Body: ${post.body}
            Comments:
            $commentsText
            """.trimIndent()
        }

        val prompt = """
            You are the CampusPulse Hive Mind. Answer the student's question accurately using ONLY the verified campus forum threads below.
            Cite the exact post IDs (from [ID: ...]) that contain the facts you used. If nothing in the forum directly answers it, say so honestly and cite the closest relevant thread if any.

            Student Question: "$query"

            Campus Forum Threads:
            $contextBlock
        """.trimIndent()

        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                hiveMindModel.generateContent(prompt)
            }
            val raw = response.text ?: throw IllegalStateException("Empty Hive Mind response.")
            val json = JSONObject(raw)

            val validIds = posts.map { it.id }.toSet()
            val citedArr = json.optJSONArray("citedPostIds")
            val citedIds = buildList {
                if (citedArr != null) {
                    for (i in 0 until citedArr.length()) {
                        val id = citedArr.getString(i)
                        if (id in validIds && id !in this) add(id)
                    }
                }
            }

            HiveMindAnswer(
                query = query,
                summary = json.getString("summary"),
                keyHighlight = json.optString("keyHighlight", "Synthesized from verified campus threads."),
                citedPostIds = citedIds
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Hive Mind search failed", e)
            throw e
        }
    }
}
