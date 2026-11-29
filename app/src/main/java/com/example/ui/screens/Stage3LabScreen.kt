package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CompostSimulationModel
import com.example.data.LabContent
import com.example.data.StatusLevel
import com.example.ui.components.AssumptionCallout
import com.example.ui.components.ComposterSimCanvas
import com.example.ui.components.FieldLabel
import com.example.ui.components.LabDropdownField
import com.example.ui.components.LabTextField
import com.example.ui.components.StageFooterNav
import com.example.ui.components.StageHeader
import com.example.ui.components.ValidationErrorBanner
import com.example.ui.theme.AmberAction
import com.example.ui.theme.CyanDark
import com.example.ui.theme.DangerBorder
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HudForestDark
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintGlow
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceEco
import com.example.ui.theme.SurfaceSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextMuted
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel
import kotlin.math.roundToInt

@Composable
fun Stage3LabScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val m3 = uiState.mission.m3
    val res = uiState.previewSimResult

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 3 • LAB MAYA EKSPERIMEN KOMPOSTER",
            title = "Simulator Komposter Bio-Tech (42 Hari)",
            tags = listOf("IPA: Eksperimen Terkontrol", "Informatika: Simulasi Model")
        )

        AssumptionCallout(
            title = "Asumsi & Keterbatasan Simulasi (Penting Dibaca)",
            items = listOf(
                "Variabel Kontrol: Total massa campuran awal dijaga tetap 10,0 kg, volume wadah komposter berventilasi 25 L, bahan dicacah (±2–4 cm), suhu lingkungan 28,0°C, bebas plastik/logam.",
                "Penyederhanaan: Nilai kelembapan (%) diasumsikan dijaga konstan oleh pengelola sepanjang proses pengomposan.",
                "Label Data: Seluruh angka luaran adalah DATA SIMULASI model pembelajaran SMP untuk melihat pola hubungan variabel, bukan pengganti uji laboratorium SNI."
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Control Sliders Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceEco,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MintBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Kontrol Variabel Bebas",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldDeep
                )

                // Slider 1: Brown Mass (0.5..7.0 step 0.5)
                SliderControlCard(
                    label = "Bahan Cokelat (Jerami/Daun Kering)",
                    badgeText = "${CompostSimulationModel.formatNumId(m3.brownKg, 1)} kg",
                    helperText = "Otomatis Bahan Hijau (Sisa Sayur): ${CompostSimulationModel.formatNumId(res.greenKg, 1)} kg (Total Tetap = 10,0 kg)",
                    value = m3.brownKg.toFloat(),
                    valueRange = 0.5f..7.0f,
                    steps = 12,
                    onValueChange = { raw ->
                        val snapped = ((raw * 2f).roundToInt() / 2.0).coerceIn(0.5, 7.0)
                        viewModel.updateLabParams(brownKg = snapped)
                    },
                    testTag = "slider_brown_kg"
                )

                // Slider 2: Moisture (25..80% step 5)
                SliderControlCard(
                    label = "Kelembapan Tumpukan",
                    badgeText = "${m3.moistPct} %",
                    helperText = "Rentang optimal mikroba aerob: 45% – 60%",
                    value = m3.moistPct.toFloat(),
                    valueRange = 25f..80f,
                    steps = 10,
                    onValueChange = { raw ->
                        val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(25, 80)
                        viewModel.updateLabParams(moistPct = snapped)
                    },
                    testTag = "slider_moisture"
                )

                // Slider 3: Aeration (0..7 / week)
                SliderControlCard(
                    label = "Frekuensi Pengadukan (Aerasi)",
                    badgeText = "${m3.aerFreq} kali/mgg",
                    helperText = "0 = tidak diaduk (anaerob); 2–4 = pasokan O₂ seimbang",
                    value = m3.aerFreq.toFloat(),
                    valueRange = 0f..7f,
                    steps = 6,
                    onValueChange = { raw ->
                        val snapped = raw.roundToInt().coerceIn(0, 7)
                        viewModel.updateLabParams(aerFreq = snapped)
                    },
                    testTag = "slider_aeration"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = viewModel::runLabSimulation,
                        enabled = !uiState.isSimRunning,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_run_sim")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (uiState.isSimRunning) "Berjalan..." else "Jalankan (42 Hr)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = viewModel::recordCurrentTrial,
                        enabled = uiState.simCompletedForParams,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberAction),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_record_trial")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rekam ke Tabel", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Text(
                    text = "Tips Detektif: Cobalah minimal 3 kondisi berbeda (misal: terlalu basah tanpa aduk, terlalu kering/banyak cokelat, dan kondisi seimbang) lalu rekam semuanya!",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldDeep
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bio-Tech Simulation Stage Panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(HudForestDark)
                .border(2.dp, EmeraldPrimary, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CyanDark,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = "DATA SIMULASI",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = when {
                        uiState.isSimRunning -> "Hari ke-${uiState.simDayShown} / 42 • Mengamati..."
                        uiState.simCompletedForParams -> "Hari ke-42 / 42 • Simulasi Selesai"
                        else -> "Hari ke-0 / 42 • Siap Diuji"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MintGlow
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            ComposterSimCanvas(
                result = res,
                dayShown = uiState.simDayShown
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4 Metric Readout Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(
                    title = "Rasio C:N Awal",
                    value = "${CompostSimulationModel.formatNumId(res.cnRatio, 1)} : 1",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "Suhu Puncak",
                    value = if (uiState.simCompletedForParams) "${CompostSimulationModel.formatNumId(res.peakTemp, 1)} °C" else "-- °C",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricTile(
                    title = "Waktu Matang",
                    value = if (uiState.simCompletedForParams) {
                        if (res.matureDays >= 60) ">60 hr (${res.matureDays})" else "${res.matureDays} hari"
                    } else "-- hari",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    title = "Massa Akhir (Hr-42)",
                    value = if (uiState.simCompletedForParams) "${CompostSimulationModel.formatNumId(res.finalMassKg, 2)} kg" else "-- kg",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val statusAccent = when {
                !uiState.simCompletedForParams -> MintGlow
                res.statusLevel == StatusLevel.OK -> LuminousEmerald
                res.statusLevel == StatusLevel.ERR -> DangerBorder
                else -> Color(0xFFFBBF24)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.09f))
                    .border(1.dp, statusAccent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Science, contentDescription = null, tint = statusAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (uiState.simCompletedForParams) {
                        "Status Kompos: ${res.status}"
                    } else {
                        "Atur slider lalu tekan Jalankan (42 Hr) untuk melihat hasil simulasi."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Recorded Trials Table
        FieldLabel(
            text = "Tabel Data Hasil Eksperimen Lab Maya — DATA SIMULASI (Minimal 3 Percobaan)",
            helperText = "Geser tabel ke samping untuk melihat seluruh kolom data percobaanmu."
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceWhite,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, SlateBorder)
        ) {
            if (m3.trials.isEmpty()) {
                Text(
                    text = "Belum ada data terekam. Jalankan simulasi lalu tekan \"Rekam ke Tabel\" (minimal 3 variasi percobaan).",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .background(EmeraldDeep)
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("No", 38.dp, Color.White, bold = true)
                        TableCell("Cokelat", 62.dp, Color.White, bold = true)
                        TableCell("Hijau", 56.dp, Color.White, bold = true)
                        TableCell("C:N", 56.dp, Color.White, bold = true)
                        TableCell("Air", 44.dp, Color.White, bold = true)
                        TableCell("Aduk", 48.dp, Color.White, bold = true)
                        TableCell("T Puncak", 64.dp, Color.White, bold = true)
                        TableCell("Matang", 56.dp, Color.White, bold = true)
                        TableCell("Massa", 62.dp, Color.White, bold = true)
                        TableCell("Status Kompos", 175.dp, Color.White, bold = true)
                        TableCell("Hapus", 48.dp, Color.White, bold = true)
                    }
                    m3.trials.forEachIndexed { idx, tr ->
                        Row(
                            modifier = Modifier
                                .background(if (idx % 2 == 0) SurfaceWhite else SurfaceSoft)
                                .padding(vertical = 6.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableCell("#${idx + 1}", 38.dp, EmeraldDeep, bold = true)
                            TableCell("${CompostSimulationModel.formatNumId(tr.brownKg, 1)} kg", 62.dp, TextMain)
                            TableCell("${CompostSimulationModel.formatNumId(tr.greenKg, 1)} kg", 56.dp, TextMain)
                            TableCell("${CompostSimulationModel.formatNumId(tr.cnRatio, 1)}:1", 56.dp, TextMain)
                            TableCell("${tr.moistPct}%", 44.dp, TextMain)
                            TableCell("${tr.aerFreq}x", 48.dp, TextMain)
                            TableCell("${CompostSimulationModel.formatNumId(tr.peakTemp, 1)}°C", 64.dp, TextMain)
                            TableCell("${tr.matureDays} hr", 56.dp, TextMain)
                            TableCell("${CompostSimulationModel.formatNumId(tr.finalMassKg, 2)} kg", 62.dp, TextMain)
                            TableCell(tr.status, 175.dp, TextMain)
                            Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                                IconButton(
                                    onClick = { viewModel.deleteTrial(idx) },
                                    modifier = Modifier.testTag("btn_delete_trial_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Hapus percobaan ${idx + 1}",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scientific Variables Identification
        FieldLabel("Variabel Bebas (yang kamu ubah-ubah)")
        LabDropdownField(
            selectedLabel = m3.varBebas,
            placeholder = "-- Pilih yang tepat --",
            options = LabContent.VAR_BEBAS_OPTIONS.map { it to it },
            onSelect = viewModel::updateVarBebas,
            testTag = "dropdown_var_bebas"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("Variabel Terikat (hasil yang diukur/diamati)")
        LabDropdownField(
            selectedLabel = m3.varTerikat,
            placeholder = "-- Pilih yang tepat --",
            options = LabContent.VAR_TERIKAT_OPTIONS.map { it to it },
            onSelect = viewModel::updateVarTerikat,
            testTag = "dropdown_var_terikat"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("Variabel Kontrol (yang dibuat sama di setiap percobaan)")
        LabTextField(
            value = m3.varKontrol,
            onValueChange = viewModel::updateVarKontrol,
            placeholder = "Contoh: Total massa awal (10 kg), wadah 25 L, ukuran cacahan, suhu ruang 28°C",
            testTag = "input_var_kontrol"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("Catatan Pengamatan Pola Percobaanmu")
        LabTextField(
            value = m3.catatanLab,
            onValueChange = viewModel::updateCatatanLab,
            placeholder = "Jelaskan pola yang kamu temukan dari variasi kelembapan, aerasi, dan bahan cokelat...",
            singleLine = false,
            minLines = 3,
            testTag = "input_catatan_lab"
        )

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Olah Data (Misi 4)",
            onNext = viewModel::attemptNextStage
        )
    }
}

@Composable
private fun SliderControlCard(
    label: String,
    badgeText: String,
    helperText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextMain,
                    modifier = Modifier.weight(1f)
                )
                Surface(color = EmeraldDeep, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                colors = SliderDefaults.colors(
                    thumbColor = EmeraldPrimary,
                    activeTrackColor = EmeraldPrimary,
                    inactiveTrackColor = MintGlow
                ),
                modifier = Modifier.testTag(testTag)
            )
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, LuminousEmerald.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MintGlow
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )
    }
}

@Composable
private fun TableCell(
    text: String,
    width: Dp,
    color: Color,
    bold: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        ),
        color = color,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
    )
}
