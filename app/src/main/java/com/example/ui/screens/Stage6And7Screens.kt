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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LabContent
import com.example.data.StatusLevel
import com.example.ui.components.ChoiceCardOption
import com.example.ui.components.FeedbackBanner
import com.example.ui.components.FieldLabel
import com.example.ui.components.HintBox
import com.example.ui.components.InfoCallout
import com.example.ui.components.LabTextField
import com.example.ui.components.StageFooterNav
import com.example.ui.components.StageHeader
import com.example.ui.components.ValidationErrorBanner
import com.example.ui.theme.AmberAction
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SkyChipBg
import com.example.ui.theme.SkyChipBorder
import com.example.ui.theme.SkyChipText
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceSoft
import com.example.ui.theme.TextMain
import com.example.viewmodel.FeedbackMessage
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel

@Composable
fun Stage6ReflectionScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val m6 = uiState.mission.m6
    val hypo = uiState.mission.m1.hipotesis

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 6 • SIMPULKAN & REFLEKSI",
            title = "Kesimpulan Berbasis Bukti & Aksi Nyata",
            tags = listOf("IPA: Kesimpulan Ilmiah", "Bahasa Indonesia & P5: Refleksi")
        )

        InfoCallout(title = "Ingat kembali Hipotesis Awalmu di Misi 1:") {
            Text(
                text = if (hypo.isNotBlank()) "\"$hypo\"" else "(Belum ada hipotesis di Misi 1)",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = EmeraldDeep
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        FieldLabel("1. Kesimpulan terhadap Hipotesis: Apakah dugaan awalmu terbukti oleh data Lab Maya? Jelaskan kondisi optimal pembuatan kompos sederhana (rasio C:N, kelembapan, & pengadukan)!")
        LabTextField(
            value = m6.kesimpulan,
            onValueChange = viewModel::updateKesimpulan,
            placeholder = "Tuliskan kesimpulan lengkap berdasarkan data percobaanmu...",
            singleLine = false,
            minLines = 3,
            testTag = "input_m6_kesimpulan"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("2. Manfaat Bagi Petani & Pedagang di Balung: Bagaimana kolaborasi pedagang sayur dan petani jerami melalui komposter sederhana bisa memberi manfaat ekonomi dan lingkungan?")
        LabTextField(
            value = m6.kaitanLokal,
            onValueChange = viewModel::updateKaitanLokal,
            placeholder = "Contoh: Pedagang tidak lagi membuang sampah berbau, sedangkan petani mendapat pupuk organik hemat biaya tanpa membakar jerami...",
            singleLine = false,
            minLines = 3,
            testTag = "input_m6_kaitan_lokal"
        )

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("3. Refleksi Diri: Seberapa siap kamu mempraktikkan pembuatan komposter sederhana di rumah atau sekolah?")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LabContent.REFLECTION_OPTIONS.forEachIndexed { idx, (value, display) ->
                ChoiceCardOption(
                    text = display,
                    selected = m6.refRating == value,
                    onClick = { viewModel.updateRefRating(value) },
                    testTag = "m6_ref_$idx"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        FieldLabel("4. Hal paling menarik atau menantang yang kamu pelajari hari ini:")
        LabTextField(
            value = m6.refTeks,
            onValueChange = viewModel::updateRefTeks,
            placeholder = "Tuliskan refleksi jujurmu...",
            singleLine = false,
            minLines = 3,
            testTag = "input_m6_refleksi"
        )

        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Uji Evaluasi (Misi 7)",
            onNext = viewModel::attemptNextStage
        )
    }
}

@Composable
fun Stage7EvaluationScreen(
    uiState: LabUiState,
    viewModel: LabViewModel
) {
    val m7 = uiState.mission.m7

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 7 • UJI EVALUASI DETEKTIF",
            title = "Evaluasi Lintas Mapel (5 Soal Analitis)",
            tags = listOf("IPA", "Matematika", "Informatika", "Bahasa Indonesia")
        )

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            LabContent.EVAL_QUESTIONS.forEachIndexed { idx, q ->
                val selectedIdx = m7.answers[q.id]

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SlateBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Soal ${idx + 1}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldDeep
                            )
                            Surface(
                                color = SkyChipBg,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SkyChipBorder)
                            ) {
                                Text(
                                    text = q.mapel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SkyChipText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextMain
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            q.options.forEachIndexed { optIdx, optText ->
                                ChoiceCardOption(
                                    text = optText,
                                    selected = selectedIdx == optIdx,
                                    onClick = { viewModel.selectEvalAnswer(q.id, optIdx) },
                                    testTag = "eval_${q.id}_$optIdx"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { viewModel.requestEvalHint(q.id) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .testTag("btn_eval_hint_${q.id}")
                        ) {
                            Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Petunjuk Bertingkat", style = MaterialTheme.typography.labelMedium)
                        }

                        HintBox(uiState.activeHints["eval_${q.id}"])

                        if (m7.submitted) {
                            val isCorrect = selectedIdx == q.correctIndex
                            val fb = if (isCorrect) {
                                FeedbackMessage(StatusLevel.OK, "Benar! ${q.explanation}")
                            } else {
                                FeedbackMessage(
                                    StatusLevel.ERR,
                                    "Kurang tepat. Jawaban benar: ${q.options[q.correctIndex]}\nPembahasan: ${q.explanation}"
                                )
                            }
                            FeedbackBanner(fb)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = viewModel::submitEvaluation,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AmberAction),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("btn_submit_eval")
        ) {
            Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Nilai Jawaban Evaluasi", style = MaterialTheme.typography.labelLarge)
        }

        FeedbackBanner(uiState.evalSummaryFeedback)
        ValidationErrorBanner(uiState.stageMissingItems)

        StageFooterNav(
            showPrev = true,
            onPrev = viewModel::goPreviousStage,
            showNext = true,
            nextLabel = "Rekap & Unduh PDF (Misi 8)",
            onNext = viewModel::attemptNextStage
        )
    }
}
