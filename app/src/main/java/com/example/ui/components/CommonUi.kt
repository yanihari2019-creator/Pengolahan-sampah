package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StatusLevel
import com.example.ui.theme.AmberAction
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberSoftBg
import com.example.ui.theme.AmberText
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerBorder
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.OkGreenBg
import com.example.ui.theme.OkGreenBorder
import com.example.ui.theme.OkGreenText
import com.example.ui.theme.SkyChipBg
import com.example.ui.theme.SkyChipBorder
import com.example.ui.theme.SkyChipText
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceEco
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextMuted
import com.example.viewmodel.FeedbackMessage

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StageHeader(
    badgeText: String,
    title: String,
    tags: List<String>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = MintContainer,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, MintBorder)
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldDeep,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = EmeraldDeep
        )
        if (tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        color = SkyChipBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SkyChipBorder)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyChipText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
fun InfoCallout(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color = EmeraldPrimary,
    containerColor: Color = SurfaceEco,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .fillMaxWidth()
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        0.0f to accentColor,
                        0.015f to accentColor,
                        0.0151f to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                )
                .padding(start = 16.dp, top = 12.dp, end = 14.dp, bottom = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = EmeraldDeep
            )
            Spacer(modifier = Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
fun AssumptionCallout(
    title: String,
    items: List<String>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AmberSoftBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, AmberBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = AmberAction,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AmberText
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { item ->
                Text(
                    text = "• $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
fun FeedbackBanner(
    feedback: FeedbackMessage?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = feedback != null) {
        if (feedback != null) {
            val (bg, border, textColor, icon) = when (feedback.level) {
                StatusLevel.OK -> Quad(OkGreenBg, OkGreenBorder, OkGreenText, Icons.Filled.CheckCircle)
                StatusLevel.WARN -> Quad(AmberContainer, AmberAction, AmberText, Icons.Filled.Warning)
                StatusLevel.ERR -> Quad(DangerContainer, DangerBorder, DangerText, Icons.Filled.Error)
            }
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                color = bg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = feedback.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

@Composable
fun ValidationErrorBanner(missingItems: List<String>) {
    AnimatedVisibility(visible = missingItems.isNotEmpty()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            color = DangerContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, DangerBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Mohon lengkapi bagian wajib berikut sebelum lanjut:",
                    style = MaterialTheme.typography.titleSmall,
                    color = DangerText
                )
                Spacer(modifier = Modifier.height(6.dp))
                missingItems.forEach { item ->
                    Text(
                        text = "• $item",
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerText,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HintBox(hintText: String?) {
    AnimatedVisibility(visible = !hintText.isNullOrBlank()) {
        if (!hintText.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = SkyChipBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SkyChipBorder)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = SkyChipText,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.bodySmall,
                        color = SkyChipText
                    )
                }
            }
        }
    }
}

@Composable
fun FieldLabel(
    text: String,
    required: Boolean = true,
    helperText: String? = null
) {
    Column(modifier = Modifier.padding(bottom = 6.dp)) {
        Text(
            text = if (required) "$text *" else text,
            style = MaterialTheme.typography.titleSmall,
            color = TextMain
        )
        if (!helperText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
fun LabTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8)) },
        singleLine = singleLine,
        minLines = minLines,
        readOnly = readOnly,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmeraldPrimary,
            unfocusedBorderColor = SlateBorder,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite
        ),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextMain),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabDropdownField(
    selectedLabel: String,
    placeholder: String,
    options: List<Pair<String, String>>,
    onSelect: (String) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedLabel.ifBlank { placeholder },
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite
            ),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = if (selectedLabel.isBlank()) Color(0xFF64748B) else TextMain
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .testTag(testTag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceWhite
        ) {
            options.forEach { (key, label) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMain
                        )
                    },
                    onClick = {
                        onSelect(key)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ChoiceCardOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = if (selected) SurfaceEco else SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 2.dp else 1.5.dp, if (selected) EmeraldPrimary else SlateBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = EmeraldPrimary,
                    unselectedColor = SlateBorder
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = TextMain,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun StageFooterNav(
    showPrev: Boolean,
    prevLabel: String = "Kembali",
    onPrev: () -> Unit,
    showNext: Boolean,
    nextLabel: String = "Lanjut",
    onNext: () -> Unit
) {
    Spacer(modifier = Modifier.height(18.dp))
    HorizontalDivider(color = SlateBorder)
    Spacer(modifier = Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showPrev) {
            OutlinedButton(
                onClick = onPrev,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, SlateBorder),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_stage_prev")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(prevLabel, style = MaterialTheme.typography.labelLarge, color = TextMain)
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (showNext) {
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_stage_next")
            ) {
                Text(nextLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ConfettiOverlay(triggerCount: Int) {
    if (triggerCount <= 0) return
    val progress = remember(triggerCount) { Animatable(0f) }
    var visible by remember(triggerCount) { mutableStateOf(true) }

    LaunchedEffect(triggerCount) {
        visible = true
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1250, easing = LinearEasing))
        visible = false
    }

    if (!visible) return

    val particles = remember(triggerCount) {
        val colors = listOf(EmeraldPrimary, CyanAccent, AmberAction, Color(0xFF34D399), Color(0xFF3B82F6))
        List(26) { i ->
            Triple(
                ((i * 37) % 94 + 3) / 100f,
                ((i * 19) % 25) / 100f,
                colors[i % colors.size]
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        particles.forEach { (xFrac, delayFrac, col) ->
            val localP = ((p - delayFrac) / (1f - delayFrac)).coerceIn(0f, 1f)
            if (localP > 0f && localP < 1f) {
                val x = size.width * xFrac
                val y = -20f + size.height * 0.85f * localP
                drawRect(
                    color = col.copy(alpha = (1f - localP).coerceIn(0f, 1f)),
                    topLeft = Offset(x, y),
                    size = Size(16f, 16f)
                )
            }
        }
    }
}

@Composable
fun ResetConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceWhite,
        title = {
            Text(
                text = "Mulai Ulang Seluruh Misi?",
                style = MaterialTheme.typography.titleLarge,
                color = DangerRed
            )
        },
        text = {
            Text(
                text = "Semua jawaban, data tabel Lab Maya, poin, dan lencana yang sudah tersimpan di perangkat ini akan dihapus dan dimulai dari awal.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMain
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_reset_cancel")) {
                Text("Batal", color = TextMuted)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.testTag("btn_reset_confirm")
            ) {
                Text("Ya, Hapus & Mulai Ulang")
            }
        }
    )
}
