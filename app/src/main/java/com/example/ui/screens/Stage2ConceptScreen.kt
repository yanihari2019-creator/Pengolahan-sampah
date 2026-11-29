package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LabContent
import com.example.data.WasteBin
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.FieldLabel
import com.example.ui.components.HintBox
import com.example.ui.components.StageFooterNav
import com.example.ui.components.StageHeader
import com.example.ui.components.ValidationErrorBanner
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerBorder
import com.example.ui.theme.DangerSoftBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceEco
import com.example.ui.theme.SurfaceSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMain
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Stage2ConceptScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val m2 = uiState.mission.m2

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 2 • PELAJARI KONSEP & ALGORITMA",
            title = "Bekal Sains Kompos & Logika Pemilahan",
            tags = listOf("IPA: Klasifikasi & Dekomposisi", "Informatika: Algoritma & Percabangan")
        )

        // Concept Tabs
        val tabs = listOf("1. Jenis Bahan", "2. 4 Syarat Sukses", "3. Logika JIKA–MAKA")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { idx, title ->
                val active = selectedTab == idx
                Surface(
                    onClick = { selectedTab = idx },
                    color = if (active) EmeraldDeep else SurfaceSoft,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.5.dp, if (active) EmeraldDeep else SlateBorder),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("m2_tab_$idx")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (active) Color.White else TextMain
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tab Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceSoft,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (selectedTab) {
                    0 -> {
                        Text(
                            text = "Prinsip Dasar: Kompos sehat tercipta dari keseimbangan bahan Hijau dan bahan Cokelat, serta bebas dari plastik/logam/B3.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldDeep
                        )
                        ConceptGlossaryCard(
                            title = "Bahan Hijau (Sumber Nitrogen / N)",
                            body = "Contoh: Sisa sayur pasar, kulit buah, rumput segar. Kaya nitrogen (protein bagi mikroba) dan air (±80%). Rasio C:N rendah (±15:1)."
                        )
                        ConceptGlossaryCard(
                            title = "Bahan Cokelat (Sumber Karbon / C)",
                            body = "Contoh: Daun kering, jerami padi, sekam, kardus polos tanpa plastik. Kaya karbon (energi mikroba) dan menciptakan rongga udara. Rasio C:N tinggi (±60–80:1)."
                        )
                        ConceptGlossaryCard(
                            title = "Anorganik & B3 (Dilarang Masuk!)",
                            body = "Contoh: Botol plastik, kaca, karet, kaleng, baterai. Tidak dapat diuraikan mikroba komposter dan berisiko mencemari tanah pertanian."
                        )
                    }
                    1 -> {
                        Text(
                            text = "Mengapa mikroba dekomposer bisa bekerja cepat tanpa bau?",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldDeep
                        )
                        ConceptGlossaryCard(
                            title = "Rasio C:N Awal (25–30 : 1)",
                            body = "Terlalu rendah (<20:1) memicu gas amonia berbau; terlalu tinggi (>35:1) membuat proses sangat lambat. Karena daun kering ringan dan padat karbon, ~2–2,5 kg daun kering berbanding 7,5–8 kg sayur basah sudah menyeimbangkan C:N!"
                        )
                        ConceptGlossaryCard(
                            title = "Kelembapan (45%–60%)",
                            body = "Seperti spons yang diperas: terasa lembap tetapi tidak meneteskan air. Kadar air >65% menutup pori udara dan memicu pembusukan anaerob (tanpa oksigen)."
                        )
                        ConceptGlossaryCard(
                            title = "Aerasi & Suhu Termofilik (45–60°C)",
                            body = "Pengadukan 2–3 kali/minggu memasok O₂ bagi mikroba aerob. Respirasi mikroba menaikkan suhu hingga 45–60°C yang mematikan patogen & gulma, lalu turun ke ±28–30°C saat matang (SNI 19-7030-2004)."
                        )
                    }
                    else -> {
                        Text(
                            text = "Informatika dalam Komposter (Logika Kontrol JIKA–MAKA):",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldDeep
                        )
                        ConceptGlossaryCard(
                            title = "JIKA becek & berbau menyengat (amonia)",
                            body = "MAKA tambahkan bahan cokelat kering (sekam/daun kering) dan aduk untuk menambah pasokan oksigen.",
                            isMono = true
                        )
                        ConceptGlossaryCard(
                            title = "JIKA kering seperti debu & tidak menghangat",
                            body = "MAKA semprotkan air secukupnya (45–60%) dan tambahkan sedikit bahan hijau segar.",
                            isMono = true
                        )
                        ConceptGlossaryCard(
                            title = "JIKA cokelat kehitaman, gembur, suhu normal, bau tanah",
                            body = "MAKA kompos telah matang dan siap dipanen untuk lahan pertanian!",
                            isMono = true
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Activity 2A: Sorting 6 waste items
        FieldLabel(
            text = "Aktivitas 2A — Klasifikasi Sampah Lapangan",
            helperText = "Pilih kategori yang tepat untuk keenam temuan sampah dari pasar dan lahan tani berikut:"
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LabContent.SORTING_ITEMS.forEach { item ->
                val picked = m2.sorting[item.id]
                val checkStatus = uiState.sortResults[item.id]
                val cardBg = when (checkStatus) {
                    true -> SurfaceEco
                    false -> DangerSoftBg
                    null -> SurfaceWhite
                }
                val cardBorder = when (checkStatus) {
                    true -> EmeraldPrimary
                    false -> DangerBorder
                    null -> SlateBorder
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = cardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, cardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextMain
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WasteBin.entries.forEach { bin ->
                                val isPicked = picked == bin.key
                                Surface(
                                    onClick = { viewModel.pickSortingBin(item.id, bin) },
                                    color = if (isPicked) EmeraldPrimary else SurfaceSoft,
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(1.5.dp, if (isPicked) EmeraldDeep else SlateBorder),
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("sort_${item.id}_${bin.key}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = bin.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isPicked) Color.White else TextMain
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = viewModel::checkSorting,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_check_sort")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Periksa Pemilahan", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { viewModel.requestHint("sort") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_hint_sort")
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Petunjuk", style = MaterialTheme.typography.labelMedium)
            }
        }
        HintBox(uiState.activeHints["sort"])
        FeedbackBanner(uiState.sortFeedback)

        Spacer(modifier = Modifier.height(22.dp))

        // Activity 2B: Algorithm ordering
        FieldLabel(
            text = "Aktivitas 2B — Susun Algoritma Pembuatan Kompos Sederhana",
            helperText = "Gunakan tombol panah atas/bawah untuk mengurutkan 5 langkah dari awal hingga panen kompos:"
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            m2.algoOrder.forEachIndexed { idx, stepId ->
                val step = LabContent.ALGO_STEPS_CORRECT.first { it.id == stepId }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (m2.algoCheckedCorrect) SurfaceEco else SurfaceWhite,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, if (m2.algoCheckedCorrect) EmeraldPrimary else SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(CyanAccent)
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = step.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMain,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.moveAlgoStep(idx, -1) },
                            enabled = idx > 0,
                            modifier = Modifier.testTag("algo_up_$idx")
                        ) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = "Pindah langkah ${idx + 1} ke atas")
                        }
                        IconButton(
                            onClick = { viewModel.moveAlgoStep(idx, 1) },
                            enabled = idx < m2.algoOrder.lastIndex,
                            modifier = Modifier.testTag("algo_down_$idx")
                        ) {
                            Icon(Icons.Filled.ArrowDownward, contentDescription = "Pindah langkah ${idx + 1} ke bawah")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = viewModel::checkAlgoOrder,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_check_algo")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cek Algoritma", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { viewModel.requestHint("algo") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_hint_algo")
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Petunjuk", style = MaterialTheme.typography.labelMedium)
            }
        }
        HintBox(uiState.activeHints["algo"])
        FeedbackBanner(uiState.algoFeedback)

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Masuk ke Lab Maya (Misi 3)",
            onNext = viewModel::attemptNextStage
        )
    }
}

@Composable
private fun ConceptGlossaryCard(
    title: String,
    body: String,
    isMono: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.dp, MintBorder)
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = if (isMono) MonoFontFamily else MaterialTheme.typography.titleSmall.fontFamily
                ),
                color = EmeraldDeep
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = TextMain
            )
        }
    }
}
