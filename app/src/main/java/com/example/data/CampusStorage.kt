package com.example.data

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "CampusStorage"
private val Context.campusDataStore by preferencesDataStore(name = "campuspulse_prefs")

data class PersistedCampusState(
    val profile: StudentProfile?,
    val studyRooms: List<StudyRoom>,
    val teaMessages: List<TeaMessage>,
    val campusPosts: List<CampusPost>
)

class CampusStorage(private val context: Context) {

    private val stateKey = stringPreferencesKey("campus_state_v1")

    suspend fun loadState(): PersistedCampusState? {
        return try {
            val prefs = context.campusDataStore.data.first()
            val raw = prefs[stateKey] ?: return null
            decodeState(JSONObject(raw))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load persisted campus state", e)
            null
        }
    }

    suspend fun saveState(state: PersistedCampusState) {
        try {
            val encoded = encodeState(state).toString()
            context.campusDataStore.edit { prefs ->
                prefs[stateKey] = encoded
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist campus state", e)
        }
    }

    suspend fun clearState() {
        try {
            context.campusDataStore.edit { prefs ->
                prefs.remove(stateKey)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear persisted campus state", e)
        }
    }

    private fun encodeState(state: PersistedCampusState): JSONObject {
        val root = JSONObject()
        state.profile?.let { p ->
            root.put(
                "profile",
                JSONObject().apply {
                    put("email", p.email)
                    put("displayName", p.displayName)
                    put("anonymousAlias", p.anonymousAlias)
                    put("universityName", p.universityName)
                    put("isDemo", p.isDemo)
                }
            )
        }

        val roomsArr = JSONArray()
        state.studyRooms.forEach { r ->
            val rObj = JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("courseCode", r.courseCode)
                put("topic", r.topic)
                put("activeCount", r.activeCount)
                put("peers", JSONArray().apply {
                    r.peers.forEach { peer ->
                        put(JSONObject().apply {
                            put("id", peer.id)
                            put("name", peer.name)
                            put("initials", peer.initials)
                            put("roleTag", peer.roleTag)
                            put("accentHex", peer.accentHex)
                            put("isSpeaking", peer.isSpeaking)
                            put("isSelf", peer.isSelf)
                        })
                    }
                })
                put("messages", JSONArray().apply {
                    r.messages.filterNot { it.isStreaming }.forEach { m ->
                        put(JSONObject().apply {
                            put("id", m.id)
                            put("senderName", m.senderName)
                            put("senderInitials", m.senderInitials)
                            put("content", m.content)
                            put("timestamp", m.timestamp)
                            put("isAiTutor", m.isAiTutor)
                            put("isVoiceTranscript", m.isVoiceTranscript)
                            put("accentHex", m.accentHex)
                        })
                    }
                })
                put("simulatedLines", JSONArray().apply {
                    r.simulatedLines.forEach { (who, line) ->
                        put(JSONObject().apply {
                            put("who", who)
                            put("line", line)
                        })
                    }
                })
            }
            roomsArr.put(rObj)
        }
        root.put("studyRooms", roomsArr)

        val teaArr = JSONArray()
        state.teaMessages.forEach { t ->
            teaArr.put(JSONObject().apply {
                put("id", t.id)
                put("alias", t.alias)
                put("avatarColorHex", t.avatarColorHex)
                put("content", t.content)
                put("timestamp", t.timestamp)
                put("shieldStatus", t.shieldStatus.name)
                t.redactedReason?.let { put("redactedReason", it) }
                put("redactedCategories", JSONArray(t.redactedCategories))
                put("reactions", JSONObject().apply {
                    t.reactions.forEach { (k, v) -> put(k, v) }
                })
            })
        }
        root.put("teaMessages", teaArr)

        val postsArr = JSONArray()
        state.campusPosts.forEach { p ->
            postsArr.put(JSONObject().apply {
                put("id", p.id)
                put("title", p.title)
                put("body", p.body)
                put("author", p.author)
                put("authorYear", p.authorYear)
                put("flair", p.flair.name)
                put("timestamp", p.timestamp)
                put("upvotes", p.upvotes)
                put("userVote", p.userVote)
                put("comments", encodeComments(p.comments))
            })
        }
        root.put("campusPosts", postsArr)

        return root
    }

    private fun encodeComments(comments: List<CampusComment>): JSONArray {
        val arr = JSONArray()
        comments.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("author", c.author)
                put("authorTag", c.authorTag)
                put("content", c.content)
                put("timestamp", c.timestamp)
                put("upvotes", c.upvotes)
                put("replies", encodeComments(c.replies))
            })
        }
        return arr
    }

    private fun decodeState(root: JSONObject): PersistedCampusState {
        val profile = root.optJSONObject("profile")?.let { p ->
            StudentProfile(
                email = p.getString("email"),
                displayName = p.getString("displayName"),
                anonymousAlias = p.getString("anonymousAlias"),
                universityName = p.getString("universityName"),
                isDemo = p.optBoolean("isDemo", false)
            )
        }

        val rooms = mutableListOf<StudyRoom>()
        val roomsArr = root.optJSONArray("studyRooms")
        if (roomsArr != null) {
            for (i in 0 until roomsArr.length()) {
                val r = roomsArr.getJSONObject(i)
                val peersArr = r.getJSONArray("peers")
                val peers = (0 until peersArr.length()).map { pi ->
                    val po = peersArr.getJSONObject(pi)
                    StudyPeer(
                        id = po.getString("id"),
                        name = po.getString("name"),
                        initials = po.getString("initials"),
                        roleTag = po.getString("roleTag"),
                        accentHex = po.getLong("accentHex"),
                        isSpeaking = po.optBoolean("isSpeaking", false),
                        isSelf = po.optBoolean("isSelf", false)
                    )
                }
                val msgsArr = r.getJSONArray("messages")
                val msgs = (0 until msgsArr.length()).map { mi ->
                    val mo = msgsArr.getJSONObject(mi)
                    StudyMessage(
                        id = mo.getString("id"),
                        senderName = mo.getString("senderName"),
                        senderInitials = mo.getString("senderInitials"),
                        content = mo.getString("content"),
                        timestamp = mo.getString("timestamp"),
                        isAiTutor = mo.optBoolean("isAiTutor", false),
                        isVoiceTranscript = mo.optBoolean("isVoiceTranscript", false),
                        accentHex = mo.optLong("accentHex", 0xFF6366F1)
                    )
                }
                val simArr = r.optJSONArray("simulatedLines")
                val simLines = buildList {
                    if (simArr != null) {
                        for (si in 0 until simArr.length()) {
                            val so = simArr.getJSONObject(si)
                            add(so.getString("who") to so.getString("line"))
                        }
                    }
                }
                rooms.add(
                    StudyRoom(
                        id = r.getString("id"),
                        name = r.getString("name"),
                        courseCode = r.getString("courseCode"),
                        topic = r.getString("topic"),
                        activeCount = r.getInt("activeCount"),
                        peers = peers,
                        messages = msgs,
                        simulatedLines = simLines
                    )
                )
            }
        }

        val teaList = mutableListOf<TeaMessage>()
        val teaArr = root.optJSONArray("teaMessages")
        if (teaArr != null) {
            for (i in 0 until teaArr.length()) {
                val t = teaArr.getJSONObject(i)
                val catsArr = t.optJSONArray("redactedCategories")
                val cats = buildList {
                    if (catsArr != null) {
                        for (ci in 0 until catsArr.length()) add(catsArr.getString(ci))
                    }
                }
                val reactsObj = t.optJSONObject("reactions")
                val reacts = mutableMapOf<String, Int>()
                if (reactsObj != null) {
                    val keys = reactsObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        reacts[k] = reactsObj.optInt(k, 0)
                    }
                }
                teaList.add(
                    TeaMessage(
                        id = t.getString("id"),
                        alias = t.getString("alias"),
                        avatarColorHex = t.getLong("avatarColorHex"),
                        content = t.getString("content"),
                        timestamp = t.getString("timestamp"),
                        shieldStatus = ShieldStatus.valueOf(t.optString("shieldStatus", "SAFE")),
                        redactedReason = if (t.has("redactedReason")) t.getString("redactedReason") else null,
                        redactedCategories = cats,
                        reactions = reacts
                    )
                )
            }
        }

        val postList = mutableListOf<CampusPost>()
        val postsArr = root.optJSONArray("campusPosts")
        if (postsArr != null) {
            for (i in 0 until postsArr.length()) {
                val p = postsArr.getJSONObject(i)
                postList.add(
                    CampusPost(
                        id = p.getString("id"),
                        title = p.getString("title"),
                        body = p.getString("body"),
                        author = p.getString("author"),
                        authorYear = p.getString("authorYear"),
                        flair = PostFlair.valueOf(p.optString("flair", "ACADEMICS")),
                        timestamp = p.getString("timestamp"),
                        upvotes = p.getInt("upvotes"),
                        userVote = p.optInt("userVote", 0),
                        comments = decodeComments(p.optJSONArray("comments"))
                    )
                )
            }
        }

        return PersistedCampusState(
            profile = profile,
            studyRooms = rooms.ifEmpty { CampusSeedData.initialStudyRooms() },
            teaMessages = teaList.ifEmpty { CampusSeedData.initialTeaMessages() },
            campusPosts = postList.ifEmpty { CampusSeedData.initialCampusPosts() }
        )
    }

    private fun decodeComments(arr: JSONArray?): List<CampusComment> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).map { i ->
            val c = arr.getJSONObject(i)
            CampusComment(
                id = c.getString("id"),
                author = c.getString("author"),
                authorTag = c.optString("authorTag", "Student"),
                content = c.getString("content"),
                timestamp = c.getString("timestamp"),
                upvotes = c.optInt("upvotes", 1),
                replies = decodeComments(c.optJSONArray("replies"))
            )
        }
    }
}
