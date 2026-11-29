package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CompostSimulationModel
import com.example.data.ComposterAerasi
import com.example.data.ComposterStarter
import com.example.data.ComposterWadah
import com.example.data.StatusLevel
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.FieldLabel
import com.example.ui.components.HintBox
import com.example.ui.components.InfoCallout
import com.example.ui.components.LabDropdownField
import com.example.ui.components.LabTextField
import com.example.ui.components.PrototypeSketchCanvas
import com.example.ui.components.StageFooterNav
import com.example.ui.components.StageHeader
import com.example.ui.components.TrialComparisonChartCanvas
import com.example.ui.components.ValidationErrorBanner
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.SkyChipBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceEco
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextMuted
import com.example.viewmodel.FeedbackMessage
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel

@Composable
fun Stage4DataMathScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val trials = uiState.mission.m3.trials
    val (bestIdx, bestTrial) = CompostSimulationModel.pickBestTrial(trials)
    val m4 = uiState.mission.m4

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 4 • OLAH DATA & MATEMATIKA",
            title = "Analisis Grafik & Perhitungan Rasio Petani–Pedagang",
            tags = listOf("Matematika: Perbandingan/Rasio & Persentase", "Matematika: Interpretasi Grafik")
        )

        InfoCallout(title = "Ringkasan Data Percobaanmu (DATA SIMULASI)") {
            Text(
                text = "Grafik batang di bawah dibuat otomatis dari tabel percobaan Lab Mayamu di Misi 3.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMain
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TrialComparisonChartCanvas(trials = trials)

        Spacer(modifier = Modifier.height(12.dp))

        InfoCallout(
            title = "Data Acuan Percobaan Terbaikmu (Percobaan #${bestIdx + 1})",
            accentColor = CyanAccent,
            containerColor = SkyChipBg
        ) {
            Text(
                text = "Bahan Cokelat = ${CompostSimulationModel.formatNumId(bestTrial.brownKg, 1)} kg | " +
                    "Bahan Hijau = ${CompostSimulationModel.formatNumId(bestTrial.greenKg, 1)} kg | " +
                    "Kelembapan = ${bestTrial.moistPct}% | Pengadukan = ${bestTrial.aerFreq}x/mgg\n" +
                    "Hasil: Suhu Puncak = ${CompostSimulationModel.formatNumId(bestTrial.peakTemp, 1)} °C, " +
                    "Waktu Matang = ${bestTrial.matureDays} hari, Massa Akhir = ${CompostSimulationModel.formatNumId(bestTrial.finalMassKg, 2)} kg",
                style = MaterialTheme.typography.bodySmall,
                color = TextMain
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Math 1
        FieldLabel(
            text = "1. Dari Percobaan #${bestIdx + 1}, tuliskan perbandingan paling sederhana Massa Bahan Cokelat : Massa Bahan Hijau",
            helperText = "Format contoh: 1 : 3 atau 1 : 4"
        )
        LabTextField(
            value = m4.mathRasio,
            onValueChange = viewModel::updateMathRasio,
            placeholder = "Contoh: 1 : 3",
            testTag = "input_math_rasio"
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = { viewModel.requestHint("math1") },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 42.dp).testTag("btn_hint_math1")
        ) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Petunjuk Rasio", style = MaterialTheme.typography.labelMedium)
        }
        HintBox(uiState.activeHints["math1"])

        Spacer(modifier = Modifier.height(16.dp))

        // Math 2
        FieldLabel(
            text = "2. Berapa persentase penyusutan massa (%) dari 10,0 kg bahan awal menjadi massa akhir pada Percobaan #${bestIdx + 1}?",
            helperText = "Rumus: ((10,0 - Massa Akhir) / 10,0) × 100%"
        )
        LabTextField(
            value = m4.mathSusut,
            onValueChange = viewModel::updateMathSusut,
            placeholder = "Contoh: 60,6",
            testTag = "input_math_susut"
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = { viewModel.requestHint("math2") },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 42.dp).testTag("btn_hint_math2")
        ) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Petunjuk Persentase", style = MaterialTheme.typography.labelMedium)
        }
        HintBox(uiState.activeHints["math2"])

        Spacer(modifier = Modifier.height(16.dp))

        // Math 3
        FieldLabel(
            text = "3. Tantangan Kontekstual Pedagang & Petani: Seorang pedagang sayur menyumbang 15 kg sisa sayuran (bahan hijau). Agar sesuai rasio ideal 1 : 3 (1 bagian cokelat : 3 bagian hijau), berapa kg jerami/daun kering yang harus disiapkan petani?"
        )
        OutlinedTextField(
            value = m4.mathPetani,
            onValueChange = viewModel::updateMathPetani,
            placeholder = { Text("Masukkan angka dalam kg", color = Color(0xFF94A3B8)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_math_petani")
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { viewModel.checkMission4Math(true) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_check_math")
            ) {
                Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Periksa Semua Hitungan", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { viewModel.requestHint("math3") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_hint_math3")
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Petunjuk", style = MaterialTheme.typography.labelMedium)
            }
        }
        HintBox(uiState.activeHints["math3"])
        FeedbackBanner(uiState.mathFeedback)

        Spacer(modifier = Modifier.height(16.dp))

        // Interpretation
        FieldLabel("4. Interpretasi Pola Grafik: Jelaskan hubungan antara rasio C:N / kelembapan / aerasi terhadap suhu puncak dan waktu matang pada grafikmu!")
        LabTextField(
            value = m4.interpretasi,
            onValueChange = viewModel::updateInterpretasi,
            placeholder = "Tuliskan pola yang tampak pada grafik percobaanmu...",
            singleLine = false,
            minLines = 3,
            testTag = "input_m4_interpretasi"
        )

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Rancang Solusi (Misi 5)",
            onNext = viewModel::attemptNextStage
        )
    }
}

@Composable
fun Stage5PrototypeScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val m5 = uiState.mission.m5
    val wadah = ComposterWadah.fromKey(m5.wadahKey)
    val aerasi = ComposterAerasi.fromKey(m5.aerasiKey)
    val starter = ComposterStarter.fromKey(m5.starterKey)

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 5 • RANCANG SOLUSI (REKAYASA STEM)",
            title = "Purwarupa Komposter Sederhana Untuk Masyarakat Balung",
            tags = listOf("Rekayasa / Teknologi Tepat Guna", "Bahasa Indonesia: Teks Prosedur")
        )

        // Dynamic Blueprint Preview Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceEco,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MintBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sketsa Purwarupa Otomatis",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldDeep
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrototypeSketchCanvas(wadah = wadah, aerasi = aerasi)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${wadah.shortLabel} • Starter: ${starter.shortLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // Dynamic scientific feedback on aeration choice
        val designFb = if (aerasi == ComposterAerasi.TERTUTUP_RAPAT) {
            FeedbackMessage(
                StatusLevel.ERR,
                "Peringatan Detektif Bio: Wadah tertutup rapat tanpa lubang udara dan pengadukan akan menghambat oksigen (anaerob), menimbulkan bau busuk dan belatung! Pilih sistem yang memiliki ventilasi."
            )
        } else {
            FeedbackMessage(
                StatusLevel.OK,
                "Desain purwarupamu sudah mendukung sirkulasi oksigen (pengomposan aerob) dan memanfaatkan alat yang mudah dijangkau warga Balung!"
            )
        }
        FeedbackBanner(designFb)

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel("1. Nama Komposter Rancanganmu")
        LabTextField(
            value = m5.namaDesain,
            onValueChange = viewModel::updateDesainNama,
            placeholder = "Contoh: Komposter Ember Aerasi Balung Sehat (KEABS)",
            testTag = "input_desain_nama"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("2. Pilih Jenis Wadah")
        LabDropdownField(
            selectedLabel = wadah.label,
            placeholder = "Pilih wadah",
            options = ComposterWadah.entries.map { it.key to it.label },
            onSelect = viewModel::updateDesainWadah,
            testTag = "dropdown_desain_wadah"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("3. Sistem Sirkulasi Udara (Aerasi)")
        LabDropdownField(
            selectedLabel = aerasi.label,
            placeholder = "Pilih aerasi",
            options = ComposterAerasi.entries.map { it.key to it.label },
            onSelect = viewModel::updateDesainAerasi,
            testTag = "dropdown_desain_aerasi"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("4. Bioaktivator / Pemercepat Mikroba")
        LabDropdownField(
            selectedLabel = starter.label,
            placeholder = "Pilih bioaktivator",
            options = ComposterStarter.entries.map { it.key to it.label },
            onSelect = viewModel::updateDesainStarter,
            testTag = "dropdown_desain_starter"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("5. Alasan Ilmiah Pemilihan Desain (hubungkan dengan kebutuhan O₂, kelembapan, & bahan lokal petani/pedagang)")
        LabTextField(
            value = m5.alasan,
            onValueChange = viewModel::updateDesainAlasan,
            placeholder = "Jelaskan mengapa pilihan wadah dan sistem aerasimu efektif mencegah bau dan mempercepat pengomposan...",
            singleLine = false,
            minLines = 3,
            testTag = "input_desain_alasan"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("6. Prediksi Hasil (Perkiraan hari matang & ciri fisik kompos matang yang siap dipakai petani)")
        LabTextField(
            value = m5.prediksi,
            onValueChange = viewModel::updateDesainPrediksi,
            placeholder = "Contoh: Diperkirakan matang dalam 24–28 hari, berwarna cokelat kehitaman, gembur, suhu normal, dan berbau tanah...",
            singleLine = false,
            minLines = 3,
            testTag = "input_desain_prediksi"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("7. Teks Prosedur Singkat (Tuliskan 3–4 langkah penggunaan komposter memakai kalimat perintah yang jelas!)")
        LabTextField(
            value = m5.prosedur,
            onValueChange = viewModel::updateDesainProsedur,
            placeholder = "1. Pilah sisa sayur dari plastik lalu cacah kecil...\n2. Campurkan bahan hijau dan daun kering dengan rasio...\n3. ...",
            singleLine = false,
            minLines = 4,
            testTag = "input_desain_prosedur"
        )

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Simpulkan (Misi 6)",
            onNext = viewModel::attemptNextStage
        )
    }
}
