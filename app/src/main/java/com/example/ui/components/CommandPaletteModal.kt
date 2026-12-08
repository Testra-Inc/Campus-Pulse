package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CampusSpace
import com.example.data.StudyRoom
import com.example.ui.theme.AiCyan
import com.example.ui.theme.FeedEmerald
import com.example.ui.theme.FeedViolet
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceHigh
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.StudyCyan
import com.example.ui.theme.StudyIndigo
import com.example.ui.theme.TeaAmber
import com.example.ui.theme.TeaMagenta
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class CommandAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val accent: Color,
    val icon: ImageVector,
    val onRun: () -> Unit
)

@Composable
fun CommandPaletteModal(
    studyRooms: List<StudyRoom>,
    onDismiss: () -> Unit,
    onSelectSpace: (CampusSpace) -> Unit,
    onSelectRoom: (String) -> Unit,
    onTriggerTutor: (String?) -> Unit,
    onGenerateNotes: () -> Unit,
    onTriggerTeaTldr: () -> Unit,
    onAskHiveMind: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val baseActions = remember(studyRooms) {
        buildList {
            add(
                CommandAction(
                    id = "cmd_tutor",
                    title = "Summon @tutor in Active Study Room",
                    subtitle = "Analyze last 10 messages & drop a Gemini unblock hint",
                    badge = "AI TA",
                    accent = AiCyan,
                    icon = Icons.Filled.AutoAwesome,
                    onRun = {
                        onSelectSpace(CampusSpace.STUDY_ROOMS)
                        onDismiss()
                        onTriggerTutor(null)
                    }
                )
            )
            add(
                CommandAction(
                    id = "cmd_notes",
                    title = "Generate Study Notes & 3D Flashcards",
                    subtitle = "Synthesize current room into Bento takeaways + cards",
                    badge = "NOTES",
                    accent = StudyIndigo,
                    icon = Icons.Filled.Description,
                    onRun = {
                        onSelectSpace(CampusSpace.STUDY_ROOMS)
                        onDismiss()
                        onGenerateNotes()
                    }
                )
            )
            add(
                CommandAction(
                    id = "cmd_tldr",
                    title = "Spill the Tea: Catch Me Up (TL;DR)",
                    subtitle = "Summarize all lounge drama into 3 punchy bullets",
                    badge = "TL;DR",
                    accent = TeaAmber,
                    icon = Icons.Filled.Summarize,
                    onRun = {
                        onSelectSpace(CampusSpace.SPILL_THE_TEA)
                        onDismiss()
                        onTriggerTeaTldr()
                    }
                )
            )
            studyRooms.forEach { room ->
                add(
                    CommandAction(
                        id = "cmd_room_${room.id}",
                        title = "Jump to ${room.name}",
                        subtitle = "${room.courseCode} • ${room.activeCount} students studying",
                        badge = "ROOM",
                        accent = StudyCyan,
                        icon = Icons.Filled.School,
                        onRun = {
                            onSelectRoom(room.id)
                            onDismiss()
                        }
                    )
                )
            }
            add(
                CommandAction(
                    id = "cmd_space_tea",
                    title = "Open Spill the Tea Lounge",
                    subtitle = "Anonymous banter with Real-Time AI Anti-Doxxing Shield",
                    badge = "SPACE",
                    accent = TeaMagenta,
                    icon = Icons.Filled.LocalFireDepartment,
                    onRun = {
                        onSelectSpace(CampusSpace.SPILL_THE_TEA)
                        onDismiss()
                    }
                )
            )
            add(
                CommandAction(
                    id = "cmd_space_feed",
                    title = "Open Campus Feed & Hive Mind",
                    subtitle = "Forum posts, nested discussions & cited AI search",
                    badge = "SPACE",
                    accent = FeedViolet,
                    icon = Icons.Filled.Forum,
                    onRun = {
                        onSelectSpace(CampusSpace.CAMPUS_FEED)
                        onDismiss()
                    }
                )
            )
        }
    }

    val trimmed = query.trim()
    val filtered = remember(trimmed, baseActions) {
        if (trimmed.isEmpty()) baseActions
        else baseActions.filter {
            it.title.contains(trimmed, ignoreCase = true) ||
                it.subtitle.contains(trimmed, ignoreCase = true) ||
                it.badge.contains(trimmed, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(26.dp),
            containerColor = GlassSurfaceHigh,
            glowAccent = AiCyan.copy(alpha = 0.7f)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = AiCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "CampusPulse AI Command",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_command_palette")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Command Palette",
                            tint = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            "Jump to room, type @tutor, or ask Hive Mind...",
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = AiCyan
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (trimmed.isNotEmpty()) {
                                if (trimmed.startsWith("@tutor", ignoreCase = true)) {
                                    val q = trimmed.removePrefix("@tutor").trim()
                                    onSelectSpace(CampusSpace.STUDY_ROOMS)
                                    onDismiss()
                                    onTriggerTutor(q.ifBlank { null })
                                } else {
                                    onAskHiveMind(trimmed)
                                }
                            }
                        }
                    ),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AiCyan,
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianBase.copy(alpha = 0.72f),
                        unfocusedContainerColor = ObsidianBase.copy(alpha = 0.52f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("command_palette_input")
                )

                // Direct AI actions when user types a freeform question
                if (trimmed.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { onAskHiveMind(trimmed) },
                            shape = RoundedCornerShape(14.dp),
                            color = FeedEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, FeedEmerald.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("cmd_ask_hive_mind")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = FeedEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ask Hive Mind",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                onSelectSpace(CampusSpace.STUDY_ROOMS)
                                onDismiss()
                                onTriggerTutor(trimmed.replace("@tutor", "", ignoreCase = true).trim())
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = StudyCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, StudyCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("cmd_ask_tutor_direct")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.School,
                                    contentDescription = null,
                                    tint = StudyCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ask @tutor",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { action ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlassSurface.copy(alpha = 0.65f))
                                .clickable { action.onRun() }
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag(action.id),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(action.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = action.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = action.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = action.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = action.accent.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = action.badge,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = action.accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
