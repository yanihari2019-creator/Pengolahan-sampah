package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LabContent
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanBorder
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HudForestDark
import com.example.ui.theme.HudTealAccent
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.MintGlow
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceEco
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMain
import com.example.viewmodel.LabUiState

@Composable
fun BioTechHudHeader(
    uiState: LabUiState,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit,
    onToggleSound: () -> Unit,
    onResetClick: () -> Unit
) {
    val mission = uiState.mission
    val progressAnim by animateFloatAsState(
        targetValue = uiState.progressPercent / 100f,
        label = "hud_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(HudForestDark, EmeraldDeep, HudTealAccent)
                )
            )
            .border(1.dp, LuminousEmerald.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        // Brand row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EcoTechEmblem(modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MISI DETEKTIF SAINS: PENGOLAHAN SAMPAH",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White,
                    maxLines = 2
                )
                Text(
                    text = "SMPN 3 Balung • Kelas VII (Fase D) • STEM Lintas Mapel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MintGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Controls row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudChipButton(
                label = "A-",
                onClick = onDecreaseFont,
                testTag = "btn_font_dec"
            )
            HudChipButton(
                label = "A+",
                onClick = onIncreaseFont,
                testTag = "btn_font_inc"
            )
            HudChipButton(
                label = if (mission.soundEnabled) "Suara" else "Senyap",
                icon = if (mission.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                onClick = onToggleSound,
                testTag = "btn_sound_toggle"
            )
            Spacer(modifier = Modifier.weight(1f))
            HudChipButton(
                label = "Ulang",
                icon = Icons.Filled.Refresh,
                isDanger = true,
                onClick = onResetClick,
                testTag = "btn_reset_open"
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Stats pills row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val studentDisplay = if (mission.student.nama.isNotBlank()) {
                "${mission.student.nama} (${mission.student.kelas.ifBlank { "-" }})"
            } else {
                "Belum diisi"
            }
            HudStatPill(
                icon = Icons.Filled.Person,
                label = "Detektif",
                value = studentDisplay,
                modifier = Modifier.weight(1.4f)
            )
            HudStatPill(
                icon = Icons.Filled.Star,
                label = "Poin",
                value = mission.points.toString(),
                modifier = Modifier.weight(0.75f)
            )
            HudStatPill(
                icon = Icons.Filled.EmojiEvents,
                label = "Lencana",
                value = "${uiState.earnedBadgesCount}/8",
                modifier = Modifier.weight(0.85f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Progres Misi Petualangan",
                style = MaterialTheme.typography.bodySmall,
                color = MintContainer
            )
            Text(
                text = "${uiState.progressPercent}%",
                style = MaterialTheme.typography.labelSmall,
                color = LuminousEmerald
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.16f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressAnim)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(LuminousEmerald, LuminousCyan)))
            )
        }
    }
}

@Composable
private fun HudChipButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    isDanger: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val borderCol = if (isDanger) Color(0xFFFCA5A5) else MintGlow.copy(alpha = 0.45f)
    val contentCol = if (isDanger) Color(0xFFFECACA) else Color.White

    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderCol)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentCol,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentCol
            )
        }
    }
}

@Composable
private fun HudStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Color.Black.copy(alpha = 0.24f))
            .border(1.dp, LuminousEmerald.copy(alpha = 0.3f), RoundedCornerShape(11.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LuminousEmerald,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MintGlow,
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EcoTechEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = EmeraldDeep, radius = r)
        drawCircle(
            brush = Brush.linearGradient(listOf(LuminousEmerald, LuminousCyan)),
            radius = r - 2.dp.toPx(),
            style = Stroke(width = 2.5.dp.toPx())
        )
        // Stylized Leaf
        val leafPath = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.64f)
            cubicTo(
                size.width * 0.28f, size.height * 0.32f,
                size.width * 0.56f, size.height * 0.24f,
                size.width * 0.74f, size.height * 0.28f
            )
            cubicTo(
                size.width * 0.72f, size.height * 0.56f,
                size.width * 0.52f, size.height * 0.74f,
                size.width * 0.28f, size.height * 0.64f
            )
            close()
        }
        drawPath(
            path = leafPath,
            brush = Brush.linearGradient(listOf(LuminousEmerald, LuminousCyan))
        )
        drawLine(
            color = HudForestDark,
            start = Offset(size.width * 0.30f, size.height * 0.62f),
            end = Offset(size.width * 0.58f, size.height * 0.40f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun MissionStepperBar(
    currentStage: Int,
    maxUnlocked: Int,
    badgesEarned: List<Int>,
    onStageClick: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(currentStage) {
        listState.animateScrollToItem((currentStage - 1).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(LabContent.STAGES, key = { it.id }) { st ->
            val unlocked = st.id <= maxUnlocked
            val done = badgesEarned.contains(st.id)
            val active = st.id == currentStage

            val bgBrush = when {
                active -> Brush.horizontalGradient(listOf(EmeraldPrimary, CyanAccent))
                done -> Brush.horizontalGradient(listOf(MintContainer, MintContainer))
                unlocked -> Brush.horizontalGradient(listOf(SurfaceEco, SurfaceEco))
                else -> Brush.horizontalGradient(listOf(SurfaceWhite, SurfaceWhite))
            }
            val borderCol = when {
                active -> EmeraldDeep
                done -> EmeraldPrimary
                unlocked -> MintBorder
                else -> SlateBorder
            }
            val textCol = when {
                active -> Color.White
                done -> EmeraldDeep
                unlocked -> EmeraldDeep
                else -> Color(0xFF94A3B8)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgBrush)
                    .border(if (active) 2.dp else 1.5.dp, borderCol, RoundedCornerShape(12.dp))
                    .clickable(enabled = unlocked) { onStageClick(st.id) }
                    .padding(horizontal = 12.dp, vertical = 9.dp)
                    .testTag("step_btn_${st.id}")
            ) {
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Terkunci",
                        tint = textCol,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                } else if (done && !active) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selesai",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = st.shortTitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = textCol
                )
            }
        }
    }
}

@Composable
fun DetektifBioMascotCard(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(CyanSoftBg, SurfaceEco)))
            .border(1.5.dp, CyanBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        DetektifBioAvatar(modifier = Modifier.size(50.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "DETEKTIF BIO • PEMANDU LAB",
                style = MaterialTheme.typography.labelSmall,
                color = CyanDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMain
            )
        }
    }
}

@Composable
private fun DetektifBioAvatar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        // Outer badge
        drawCircle(color = EmeraldDeep, radius = w * 0.48f, center = c)
        drawCircle(
            color = LuminousCyan,
            radius = w * 0.46f,
            center = c,
            style = Stroke(width = 2.dp.toPx())
        )
        // Detective hat brim
        drawOval(
            color = Color(0xFF14B8A6),
            topLeft = Offset(w * 0.16f, h * 0.30f),
            size = Size(w * 0.68f, h * 0.12f)
        )
        // Hat dome
        drawArc(
            color = Color(0xFF0D9488),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.24f, h * 0.20f),
            size = Size(w * 0.52f, h * 0.30f)
        )
        // Sprout on hat
        drawOval(
            color = Color(0xFF4ADE80),
            topLeft = Offset(w * 0.48f, h * 0.11f),
            size = Size(w * 0.17f, h * 0.11f)
        )
        // Face
        drawCircle(
            color = Color(0xFFECFDF5),
            radius = w * 0.22f,
            center = Offset(w * 0.5f, h * 0.58f)
        )
        // Futuristic visor
        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(w * 0.29f, h * 0.48f),
            size = Size(w * 0.42f, h * 0.14f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawCircle(color = LuminousEmerald, radius = w * 0.04f, center = Offset(w * 0.41f, h * 0.55f))
        drawCircle(color = LuminousEmerald, radius = w * 0.04f, center = Offset(w * 0.59f, h * 0.55f))
        // Smile
        drawArc(
            color = EmeraldDeep,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.40f, h * 0.62f),
            size = Size(w * 0.20f, h * 0.11f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
