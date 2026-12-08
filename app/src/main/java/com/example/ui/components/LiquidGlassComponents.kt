package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CampusSpace
import com.example.data.FloatingEmojiBurst
import com.example.data.ToastNotice
import com.example.ui.theme.AiCyan
import com.example.ui.theme.AiViolet
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.FeedEmerald
import com.example.ui.theme.FeedViolet
import com.example.ui.theme.GlassBorderSpecular
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassHighlightTop
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceHigh
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.StudyCyan
import com.example.ui.theme.StudyIndigo
import com.example.ui.theme.TeaAmber
import com.example.ui.theme.TeaMagenta
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun spacePrimaryColor(space: CampusSpace): Color = when (space) {
    CampusSpace.STUDY_ROOMS -> StudyIndigo
    CampusSpace.SPILL_THE_TEA -> TeaMagenta
    CampusSpace.CAMPUS_FEED -> FeedViolet
}

fun spaceSecondaryColor(space: CampusSpace): Color = when (space) {
    CampusSpace.STUDY_ROOMS -> StudyCyan
    CampusSpace.SPILL_THE_TEA -> TeaAmber
    CampusSpace.CAMPUS_FEED -> FeedEmerald
}

/**
 * Deep obsidian base (#090B10) layered beneath a slow-moving ambient mesh gradient
 * that smoothly transitions hue based on the active CampusSpace.
 */
@Composable
fun AmbientAuraBackground(
    activeSpace: CampusSpace,
    modifier: Modifier = Modifier
) {
    val primaryAura by animateColorAsState(
        targetValue = spacePrimaryColor(activeSpace),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "primary_aura"
    )
    val secondaryAura by animateColorAsState(
        targetValue = spaceSecondaryColor(activeSpace),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "secondary_aura"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "mesh_drift")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mesh_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBase)
    ) {
        val w = size.width
        val h = size.height

        val orb1Center = Offset(
            x = w * (0.18f + 0.12f * cos(phase)),
            y = h * (0.16f + 0.08f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryAura.copy(alpha = 0.30f), Color.Transparent),
                center = orb1Center,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = orb1Center
        )

        val orb2Center = Offset(
            x = w * (0.84f + 0.10f * sin(phase * 0.8f)),
            y = h * (0.72f + 0.10f * cos(phase * 0.9f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryAura.copy(alpha = 0.24f), Color.Transparent),
                center = orb2Center,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orb2Center
        )

        val orb3Center = Offset(
            x = w * (0.52f + 0.14f * cos(phase * 0.6f + 1.4f)),
            y = h * (0.44f + 0.07f * sin(phase * 0.7f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryAura.copy(alpha = 0.12f), Color.Transparent),
                center = orb3Center,
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = orb3Center
        )
    }
}

/**
 * Translucent liquid glass card with 1px inner-glow border and top specular highlight.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = GlassSurface,
    glowAccent: Color? = null,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = if (glowAccent != null) {
        Brush.linearGradient(
            colors = listOf(
                glowAccent.copy(alpha = 0.65f),
                GlassBorderSpecular.copy(alpha = 0.25f),
                glowAccent.copy(alpha = 0.30f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                GlassHighlightTop,
                GlassBorderSubtle,
                Color(0x12FFFFFF)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        containerColor.copy(alpha = (containerColor.alpha + 0.08f).coerceAtMost(0.95f)),
                        containerColor
                    )
                )
            )
            .border(width = borderWidth, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Glowing AI Scanline bar displayed whenever Gemini is analyzing, redacting, or synthesizing.
 */
@Composable
fun AiScanlineBar(
    label: String,
    accentColor: Color = AiCyan,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ai_scanline")
    val progress by transition.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_pos"
    )

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        containerColor = GlassSurfaceHigh,
        glowAccent = accentColor
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val beamX = size.width * progress
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.32f),
                            AiViolet.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        startX = beamX - 110f,
                        endX = beamX + 110f
                    )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GlassShimmerSkeleton(
    modifier: Modifier = Modifier,
    height: Dp = 84.dp
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(18.dp))
            .background(GlassSurface)
            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(18.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val x = size.width * offset
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    startX = x - 160f,
                    endX = x + 160f
                )
            )
        }
    }
}

/**
 * Top bar featuring the glowing Live "Campus Pulse" Activity Ticker,
 * Global AI Command Palette trigger (⌘K), and Reset Demo button.
 */
@Composable
fun CampusPulseTopBar(
    activeSpace: CampusSpace,
    tickerText: String,
    universityName: String,
    onOpenCommandPalette: () -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = spaceSecondaryColor(activeSpace)
    val pulseTransition = rememberInfiniteTransition(label = "pulse_dot")
    val dotScale by pulseTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .graphicsLayer {
                            scaleX = dotScale
                            scaleY = dotScale
                        }
                        .clip(CircleShape)
                        .background(accent)
                )
                Column {
                    Text(
                        text = "CampusPulse",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = universityName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Global AI Command Palette trigger (⌘K)
                Surface(
                    onClick = onOpenCommandPalette,
                    shape = RoundedCornerShape(50),
                    color = GlassSurfaceHigh,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("command_palette_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Open AI Command Palette",
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "⌘K",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }

                // Reset Demo Data button
                Surface(
                    onClick = onResetDemo,
                    shape = RoundedCornerShape(50),
                    color = GlassSurface,
                    border = BorderStroke(1.dp, GlassBorderSubtle),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("reset_demo_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Reset Demo Data",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Live "Campus Pulse" Activity Ticker Pill
        LiquidGlassCard(
            shape = RoundedCornerShape(50),
            containerColor = GlassSurface.copy(alpha = 0.72f),
            glowAccent = accent.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(ShieldEmerald)
                )
                Text(
                    text = "LIVE PULSE",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = tickerText,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Floating Liquid Glass Pill Dock for mobile bottom navigation.
 */
@Composable
fun FloatingGlassNavDock(
    activeSpace: CampusSpace,
    onSelectSpace: (CampusSpace) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            shape = RoundedCornerShape(30.dp),
            containerColor = GlassSurfaceHigh,
            glowAccent = spacePrimaryColor(activeSpace).copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CampusSpace.entries.forEach { space ->
                    val selected = space == activeSpace
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) spacePrimaryColor(space).copy(alpha = 0.30f) else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) spaceSecondaryColor(space).copy(alpha = 0.65f) else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_border"
                    )
                    val icon = when (space) {
                        CampusSpace.STUDY_ROOMS -> if (selected) Icons.Filled.School else Icons.Outlined.School
                        CampusSpace.SPILL_THE_TEA -> if (selected) Icons.Filled.LocalFireDepartment else Icons.Outlined.LocalFireDepartment
                        CampusSpace.CAMPUS_FEED -> if (selected) Icons.Filled.Forum else Icons.Outlined.Forum
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
                            .clickable { onSelectSpace(space) }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("nav_${space.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = space.label,
                            tint = if (selected) spaceSecondaryColor(space) else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = space.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) TextPrimary else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating Liquid Glass Rail for medium/expanded tablets and landscape screens.
 */
@Composable
fun FloatingGlassNavRail(
    activeSpace: CampusSpace,
    onSelectSpace: (CampusSpace) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 12.dp, top = 16.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            shape = RoundedCornerShape(28.dp),
            containerColor = GlassSurfaceHigh,
            glowAccent = spacePrimaryColor(activeSpace).copy(alpha = 0.6f)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CampusSpace.entries.forEach { space ->
                    val selected = space == activeSpace
                    val icon = when (space) {
                        CampusSpace.STUDY_ROOMS -> if (selected) Icons.Filled.School else Icons.Outlined.School
                        CampusSpace.SPILL_THE_TEA -> if (selected) Icons.Filled.LocalFireDepartment else Icons.Outlined.LocalFireDepartment
                        CampusSpace.CAMPUS_FEED -> if (selected) Icons.Filled.Forum else Icons.Outlined.Forum
                    }
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) spacePrimaryColor(space).copy(alpha = 0.28f) else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) spaceSecondaryColor(space).copy(alpha = 0.6f) else Color.Transparent,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onSelectSpace(space) }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                            .testTag("rail_${space.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = space.label,
                            tint = if (selected) spaceSecondaryColor(space) else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = space.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) TextPrimary else TextMuted
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders floating emoji bursts rising upward like a live stream.
 */
@Composable
fun FloatingEmojiOverlay(
    bursts: List<FloatingEmojiBurst>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        bursts.forEach { burst ->
            FloatingEmojiItem(burst = burst)
        }
    }
}

@Composable
private fun BoxScope.FloatingEmojiItem(burst: FloatingEmojiBurst) {
    val progress = remember(burst.id) { Animatable(0f) }
    LaunchedEffect(burst.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
        )
    }
    val p = progress.value
    val sway = sin(p * 3f * PI.toFloat()) * 22f
    val alpha = when {
        p < 0.15f -> p / 0.15f
        p > 0.72f -> (1f - p) / 0.28f
        else -> 1f
    }.coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth(burst.xFraction)
            .offset {
                IntOffset(
                    x = sway.roundToInt(),
                    y = (-120f - p * 540f).roundToInt()
                )
            }
            .alpha(alpha),
        contentAlignment = Alignment.BottomEnd
    ) {
        Text(
            text = burst.emoji,
            fontSize = (24 + (1f - p) * 10).sp
        )
    }
}

@Composable
fun GlassToastBanner(
    toast: ToastNotice?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        toast?.let { notice ->
            val accent = when {
                notice.isError -> DangerCrimson
                notice.isWarning -> WarningAmber
                else -> ShieldEmerald
            }
            LiquidGlassCard(
                shape = RoundedCornerShape(18.dp),
                containerColor = GlassSurfaceHigh,
                glowAccent = accent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = notice.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = notice.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_toast_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss notification",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
