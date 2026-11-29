package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LabContent
import com.example.ui.components.AssumptionCallout
import com.example.ui.components.StageFooterNav
import com.example.ui.components.StageHeader
import com.example.ui.theme.AmberAction
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberText
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MintBorder
import com.example.ui.theme.OkGreenBg
import com.example.ui.theme.OkGreenBorder
import com.example.ui.theme.OkGreenText
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SurfaceEco
import com.example.ui.theme.SurfaceSoft
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextMuted
import com.example.viewmodel.LabUiState
import com.example.viewmodel.LabViewModel

@Composable
fun Stage8RecapScreen(
    uiState: LabUiState,
    viewModel: LabViewModel,
    onSavePdfClick: () -> Unit,
    onSharePdfClick: () -> Unit
) {
    val mission = uiState.mission
    val rank = LabContent.getRankTitle(uiState.progressPercent)
    val issues = viewModel.getAllReadinessIssues()
    val readyForPdf = issues.isEmpty()

    Column(modifier = Modifier.fillMaxWidth()) {
        StageHeader(
            badgeText = "MISI 8 • SERTIFIKAT & EKSPOR LKPD PDF",
            title = "Rekapitulasi Misi Detektif Sains",
            tags = listOf("Portofolio Autentik", "PDF Luring 100% Offline")
        )

        // Final Summary Certificate Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(SurfaceEco, CyanSoftBg)))
                .padding(16.dp)
        ) {
            Text(
                text = "IDENTITAS DETEKTIF",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${mission.student.nama.ifBlank { "-" }} • Kelas ${mission.student.kelas.ifBlank { "-" }} • Absen ${mission.student.absen.ifBlank { "-" }}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = EmeraldDeep
            )
            Text(
                text = "${LabContent.SCHOOL_NAME} • Tanggal: ${mission.student.tanggal}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PERINGKAT AKHIR",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanDark
                    )
                    Text(
                        text = rank,
                        style = MaterialTheme.typography.titleLarge,
                        color = EmeraldDeep
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Skor Evaluasi: ${mission.m7.score}/100",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldDeep
                    )
                    Text(
                        text = "Total Poin: ${mission.points}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 8-Badge Collection Grid (2 columns x 4 rows)
        Text(
            text = "Koleksi Lencana Detektif (${uiState.earnedBadgesCount} / 8)",
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldDeep
        )
        Spacer(modifier = Modifier.height(10.dp))

        val badgeStages = LabContent.STAGES.take(8)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            badgeStages.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { st ->
                        val earned = mission.badgesEarned.contains(st.id)
                        BadgeTile(
                            icon = stageBadgeIcon(st.id),
                            title = st.badgeName,
                            earned = earned,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // PDF Readiness & Export Actions
        Text(
            text = "Status Kelengkapan & Ekspor Laporan PDF",
            style = MaterialTheme.typography.titleMedium,
            color = EmeraldDeep
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (readyForPdf) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = OkGreenBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, OkGreenBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = OkGreenText)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Seluruh misi wajib (Tahap 0–7) telah lengkap! Kamu siap menyimpan atau membagikan Laporan LKPD PDF (bekerja 100% luring).",
                        style = MaterialTheme.typography.bodySmall,
                        color = OkGreenText
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = AmberContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, AmberBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = AmberAction)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Masih ada bagian yang perlu dilengkapi sebelum ekspor PDF:",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    issues.forEach { iss ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• ${iss.stageLabel}: ${iss.missingItems.joinToString("; ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberText,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.goToStage(iss.stageId) }) {
                                Text("Buka", color = EmeraldDeep, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSavePdfClick,
            enabled = readyForPdf,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("btn_download_pdf")
        ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Simpan Laporan PDF (LKPD)", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onSharePdfClick,
            enabled = readyForPdf,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, CyanAccent),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_share_pdf")
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, tint = CyanDark, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Bagikan PDF ke Guru (WhatsApp / Classroom)", style = MaterialTheme.typography.labelLarge, color = CyanDark)
        }

        Spacer(modifier = Modifier.height(18.dp))

        AssumptionCallout(
            title = "Fakta Sains & Sumber Rujukan Umum",
            items = LabContent.REFERENCES
        )

        StageFooterNav(
            showPrev = true,
            prevLabel = "Tinjau Misi 7",
            onPrev = viewModel::goPreviousStage,
            showNext = false,
            onNext = {}
        )
    }
}

@Composable
private fun BadgeTile(
    icon: ImageVector,
    title: String,
    earned: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.alpha(if (earned) 1f else 0.52f),
        color = if (earned) SurfaceEco else SurfaceSoft,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, if (earned) EmeraldPrimary else SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (earned) EmeraldPrimary else Color(0xFF64748B),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (earned) EmeraldDeep else TextMain,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (earned) "Tercapai" else "Belum",
                style = MaterialTheme.typography.bodySmall,
                color = if (earned) EmeraldPrimary else TextMuted
            )
        }
    }
}

private fun stageBadgeIcon(stageId: Int): ImageVector = when (stageId) {
    0 -> Icons.Filled.Badge
    1 -> Icons.Filled.Search
    2 -> Icons.Filled.Psychology
    3 -> Icons.Filled.Science
    4 -> Icons.Filled.Analytics
    5 -> Icons.Filled.Build
    6 -> Icons.Filled.EditNote
    else -> Icons.Filled.EmojiEvents
}
