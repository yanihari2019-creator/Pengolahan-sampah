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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Storefront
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
import com.example.data.LabContent
import com.example.ui.components.ChoiceCardOption
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.FieldLabel
import com.example.ui.components.HintBox
import com.example.ui.components.InfoCallout
import com.example.ui.components.LabDropdownField
import com.example.ui.components.LabTextField
import com.example.ui.components.StageFooterNav
import com.example.ui.components.StageHeader
import com.example.ui.components.ValidationErrorBanner
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMain
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel

@Composable
fun Stage0IdentityScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val student = uiState.mission.student

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "TAHAP 0 • BRIEFING DETEKTIF",
            title = "Identitas Detektif & Misi Besar",
            tags = listOf("IPA", "Matematika", "Bahasa Indonesia", "Informatika", "Durasi: ${LabContent.DURATION}")
        )

        InfoCallout(title = "Tujuan Pembelajaran") {
            LabContent.OBJECTIVES.forEachIndexed { idx, obj ->
                Text(
                    text = "${idx + 1}. $obj",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMain,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel("Nama Lengkap Siswa")
        LabTextField(
            value = student.nama,
            onValueChange = viewModel::updateStudentName,
            placeholder = "Contoh: Siti Rahmawati",
            testTag = "input_student_name"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("Kelas (${LabContent.SCHOOL_NAME})")
        LabDropdownField(
            selectedLabel = student.kelas,
            placeholder = "-- Pilih Kelas VII --",
            options = LabContent.CLASS_OPTIONS.map { it to it },
            onSelect = viewModel::updateStudentClass,
            testTag = "dropdown_student_class"
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel("Nomor Absen")
                OutlinedTextField(
                    value = student.absen,
                    onValueChange = viewModel::updateStudentAbsen,
                    placeholder = { Text("1–45", color = Color(0xFF94A3B8)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = SlateBorder,
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_student_absen")
                )
            }

            Column(modifier = Modifier.weight(1.4f)) {
                FieldLabel("Tanggal Misi (Otomatis)", required = false)
                LabTextField(
                    value = student.tanggal,
                    onValueChange = {},
                    placeholder = "",
                    readOnly = true,
                    testTag = "input_student_date"
                )
            }
        }

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = false,
            onPrev = {},
            showNext = true,
            nextLabel = "Mulai Petualangan (Misi 1)",
            onNext = viewModel::attemptNextStage
        )
    }
}

@Composable
fun Stage1ProblemScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val m1 = uiState.mission.m1

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 1 • TEMUKAN MASALAH",
            title = "Kasus Pasar & Lahan Pertanian di Sekitar Kita",
            tags = listOf("IPA: Pencemaran & Penguraian", "B. Indonesia: Kalimat Tanya & Hipotesis")
        )

        CaseStudyCard(
            icon = Icons.Filled.Storefront,
            iconTint = EmeraldPrimary,
            title = "Laporan 1: Sisa Sayur Pedagang",
            body = "Di lapak pedagang sayur pasar sekitar Balung, setiap sore terkumpul sisa sawi, kol, dan kulit buah yang lembap. Jika langsung ditumpuk ke dalam plastik atau tong tertutup rapat, dua hari kemudian muncul bau busuk menyengat, cairan lindi, dan belatung."
        )

        Spacer(modifier = Modifier.height(10.dp))

        CaseStudyCard(
            icon = Icons.Filled.Agriculture,
            iconTint = CyanAccent,
            title = "Laporan 2: Jerami & Daun Kering Petani",
            body = "Sementara itu, di lahan petani setelah panen, banyak jerami padi dan daun kering menumpuk. Sebagian warga membakarnya sehingga memicu asap, padahal tanah pertanian sangat membutuhkan pupuk kompos agar tetap gembur."
        )

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel("1. Menurut hasil investigasi awalmu, mengapa tumpukan sisa sayur pedagang yang ditutup rapat di plastik cepat berbau busuk?")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LabContent.M1_PROBLEM_OPTIONS.forEach { (key, label) ->
                ChoiceCardOption(
                    text = label,
                    selected = m1.masalahPilihan == key,
                    onClick = { viewModel.selectM1Choice(key) },
                    testTag = "m1_choice_$key"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = viewModel::checkM1Choice,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_m1_check")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Periksa Jawaban", style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { viewModel.requestHint("m1") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("btn_m1_hint")
            ) {
                Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Petunjuk", style = MaterialTheme.typography.labelMedium)
            }
        }

        HintBox(uiState.activeHints["m1"])
        FeedbackBanner(uiState.m1QuizFeedback)

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel(
            text = "2. Tuliskan 1 Pertanyaan Penyelidikan Ilmiah",
            helperText = "Gunakan kata tanya ilmiah (Bagaimana pengaruh... / Apa yang terjadi jika...). Contoh: Bagaimana perbandingan sampah sayur dan daun kering memengaruhi lama pembuatan kompos?"
        )
        LabTextField(
            value = m1.pertanyaan,
            onValueChange = viewModel::updateM1Question,
            placeholder = "Tuliskan pertanyaan penyelidikanmu di sini...",
            singleLine = false,
            minLines = 3,
            testTag = "input_m1_question"
        )

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel(
            text = "3. Dugaan Awal (Hipotesis)",
            helperText = "Apa yang akan terjadi jika sisa sayur pedagang dicampur daun kering/jerami petani dengan kelembapan pas dan rutin diaduk?"
        )
        LabTextField(
            value = m1.hipotesis,
            onValueChange = viewModel::updateM1Hypothesis,
            placeholder = "Tuliskan dugaan awalmu secara jelas...",
            singleLine = false,
            minLines = 3,
            testTag = "input_m1_hypothesis"
        )

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Lanjut ke Misi 2",
            onNext = viewModel::attemptNextStage
        )
    }
}

@Composable
private fun CaseStudyCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    body: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldDeep
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMain
            )
        }
    }
}
