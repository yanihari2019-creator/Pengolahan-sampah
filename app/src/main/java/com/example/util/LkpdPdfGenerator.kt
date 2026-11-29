package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.CompostSimulationModel
import com.example.data.CompostTrial
import com.example.data.ComposterAerasi
import com.example.data.ComposterStarter
import com.example.data.ComposterWadah
import com.example.data.LabContent
import com.example.data.MissionState
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import kotlin.math.max

/**
 * Generator PDF LKPD 100% Luring (Offline) berbasis Android PdfDocument.
 * Menghasilkan dokumen A4 lengkap beserta tabel data simulasi & grafik batang perbandingan.
 */
object LkpdPdfGenerator {
    private const val PAGE_WIDTH = 595   // A4 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    fun suggestedFileName(studentName: String): String {
        val clean = studentName.trim().ifEmpty { "Siswa" }
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return "LKPD_Pengolahan_Sampah_${clean}.pdf"
    }

    fun writePdfToUri(context: Context, uri: Uri, state: MissionState): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            buildPdf(state, out)
        } ?: error("Tidak dapat membuka berkas tujuan PDF.")
    }

    fun writePdfToShareCache(context: Context, state: MissionState): Result<File> = runCatching {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val outFile = File(dir, suggestedFileName(state.student.nama))
        FileOutputStream(outFile).use { out ->
            buildPdf(state, out)
        }
        outFile
    }

    private fun buildPdf(state: MissionState, outputStream: OutputStream) {
        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        val headerBgPaint = Paint().apply { color = Color.rgb(6, 78, 59) }
        val sectionBgPaint = Paint().apply { color = Color.rgb(209, 250, 229) }
        val tableHeaderBgPaint = Paint().apply { color = Color.rgb(6, 78, 59) }
        val tableAltBgPaint = Paint().apply { color = Color.rgb(240, 253, 244) }
        val borderPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 13.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(209, 250, 229)
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(6, 78, 59)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 41, 34)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(30, 41, 59)
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val footnotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - MARGIN) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN
            }
        }

        fun drawWrappedLines(text: String, paint: Paint, x: Float, maxW: Float, lineH: Float) {
            val lines = wrapText(text.ifBlank { "-" }, paint, maxW)
            for (line in lines) {
                ensureSpace(lineH + 2f)
                canvas.drawText(line, x, y + lineH - 2f, paint)
                y += lineH
            }
        }

        fun addSection(title: String) {
            ensureSpace(26f)
            y += 4f
            canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + 19f, sectionBgPaint)
            canvas.drawText(title, MARGIN + 6f, y + 13.5f, sectionTextPaint)
            y += 24f
        }

        fun addQA(label: String, value: String) {
            ensureSpace(28f)
            drawWrappedLines(label, labelPaint, MARGIN, CONTENT_WIDTH, 13f)
            drawWrappedLines(value, bodyPaint, MARGIN + 6f, CONTENT_WIDTH - 6f, 12.5f)
            y += 5f
        }

        // === HEADER BANNER ===
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 74f, headerBgPaint)
        canvas.drawText("LAPORAN LKPD LAB MAYA STEM: PENGOLAHAN SAMPAH", MARGIN, 28f, titlePaint)
        canvas.drawText("${LabContent.SCHOOL_NAME} | ${LabContent.GRADE_PHASE} | ${LabContent.SUBJECT}", MARGIN, 45f, subtitlePaint)
        canvas.drawText("Tanggal Misi: ${state.student.tanggal} | Detektif Bio Virtual Lab (Mode Luring)", MARGIN, 60f, subtitlePaint)
        y = 86f

        // === A. IDENTITAS & TUJUAN ===
        addSection("A. IDENTITAS SISWA & TUJUAN PEMBELAJARAN")
        addQA(
            "Identitas Siswa:",
            "Nama: ${state.student.nama.ifBlank { "-" }} | Kelas: ${state.student.kelas.ifBlank { "-" }} | No. Absen: ${state.student.absen.ifBlank { "-" }} | Tanggal: ${state.student.tanggal}"
        )
        addQA(
            "Tujuan Pembelajaran:",
            LabContent.OBJECTIVES.mapIndexed { idx, obj -> "${idx + 1}. $obj" }.joinToString("\n")
        )

        // === B. MISI 1 ===
        addSection("B. MISI 1 - IDENTIFIKASI MASALAH & HIPOTESIS")
        val m1Ans = if (state.m1.masalahPilihan == "A") {
            "Pilihan A (Pembusukan anaerob karena kekurangan O2 dan kelebihan air) [Benar]"
        } else {
            state.m1.masalahPilihan.ifBlank { "-" }
        }
        addQA("Analisis Penyebab Bau Tumpukan Sayur Tertutup:", m1Ans)
        addQA("Pertanyaan Penyelidikan Ilmiah:", state.m1.pertanyaan)
        addQA("Dugaan Awal (Hipotesis):", state.m1.hipotesis)

        // === C. MISI 2 ===
        addSection("C. MISI 2 - PEMILAHAN SAMPAH & ALGORITMA PENGOMPOSAN")
        val sortSummary = LabContent.SORTING_ITEMS.joinToString("\n") { item ->
            val picked = (state.m2.sorting[item.id] ?: "-").uppercase()
            "- ${item.label} => Kategori: $picked"
        }
        addQA("Hasil Pemilahan 6 Jenis Sampah:", sortSummary)
        val algoSummary = state.m2.algoOrder.mapIndexed { i, id ->
            val stepText = LabContent.ALGO_STEPS_CORRECT.firstOrNull { it.id == id }?.text ?: id
            "${i + 1}. $stepText"
        }.joinToString("\n")
        addQA("Urutan Algoritma Pengomposan:", algoSummary)

        // === D. MISI 3 ===
        addSection("D. MISI 3 - DATA EKSPERIMEN LAB MAYA (DATA SIMULASI)")
        addQA(
            "Identifikasi Variabel:",
            "Variabel Bebas: ${state.m3.varBebas.ifBlank { "-" }}\nVariabel Terikat: ${state.m3.varTerikat.ifBlank { "-" }}\nVariabel Kontrol: ${state.m3.varKontrol.ifBlank { "-" }}"
        )

        // Tabel Data Percobaan
        val colWidths = floatArrayOf(28f, 44f, 44f, 42f, 34f, 36f, 48f, 44f, 52f, CONTENT_WIDTH - 372f)
        val headers = listOf("Uji", "Cokelat", "Hijau", "C:N", "Air", "Aduk", "T Puncak", "Matang", "Massa", "Status (SIMULASI)")
        val tblHeaderText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 7.6f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val tblCellText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 41, 34)
            textSize = 7.4f
        }

        ensureSpace(26f)
        canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + 17f, tableHeaderBgPaint)
        var colX = MARGIN
        headers.forEachIndexed { idx, h ->
            canvas.drawText(h, colX + 3f, y + 11.5f, tblHeaderText)
            colX += colWidths[idx]
        }
        y += 17f

        state.m3.trials.forEachIndexed { idx, tr ->
            val cells = listOf(
                "#${idx + 1}",
                "${CompostSimulationModel.formatNumId(tr.brownKg, 1)} kg",
                "${CompostSimulationModel.formatNumId(tr.greenKg, 1)} kg",
                "${CompostSimulationModel.formatNumId(tr.cnRatio, 1)}:1",
                "${tr.moistPct}%",
                "${tr.aerFreq}x",
                "${CompostSimulationModel.formatNumId(tr.peakTemp, 1)} °C",
                "${tr.matureDays} hr",
                "${CompostSimulationModel.formatNumId(tr.finalMassKg, 2)} kg",
                tr.status
            )
            val statusLines = wrapText(tr.status, tblCellText, colWidths.last() - 6f)
            val rowH = max(16f, statusLines.size * 9.5f + 6f)
            ensureSpace(rowH + 4f)
            if (idx % 2 == 1) {
                canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + rowH, tableAltBgPaint)
            }
            canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + rowH, borderPaint)

            var cx = MARGIN
            cells.forEachIndexed { cIdx, text ->
                if (cIdx == cells.lastIndex) {
                    statusLines.forEachIndexed { lIdx, line ->
                        canvas.drawText(line, cx + 3f, y + 10.5f + lIdx * 9.5f, tblCellText)
                    }
                } else {
                    canvas.drawText(text, cx + 3f, y + 11f, tblCellText)
                }
                cx += colWidths[cIdx]
            }
            y += rowH
        }
        y += 8f
        addQA("Catatan Pengamatan Lab Maya:", state.m3.catatanLab)

        // === E. MISI 4: GRAFIK & HITUNGAN ===
        addSection("E. MISI 4 - OLAH DATA GRAFIK & PERHITUNGAN MATEMATIKA")
        if (state.m3.trials.isNotEmpty()) {
            val chartH = 165f
            ensureSpace(chartH + 12f)
            drawComparisonChartOnPdf(canvas, RectF(MARGIN, y, MARGIN + CONTENT_WIDTH, y + chartH), state.m3.trials)
            y += chartH + 10f
        }
        addQA("1. Perbandingan Sederhana Bahan Cokelat : Hijau:", state.m4.mathRasio)
        addQA("2. Persentase Penyusutan Massa (%):", "${state.m4.mathSusut}%")
        addQA("3. Kebutuhan Bahan Cokelat untuk 15 kg Sayur (1:3):", "${state.m4.mathPetani} kg")
        addQA("4. Interpretasi Pola Grafik:", state.m4.interpretasi)

        // === F. MISI 5 ===
        addSection("F. MISI 5 - RANCANGAN KOMPOSTER SEDERHANA & TEKS PROSEDUR")
        val wadah = ComposterWadah.fromKey(state.m5.wadahKey).label
        val aerasi = ComposterAerasi.fromKey(state.m5.aerasiKey).label
        val starter = ComposterStarter.fromKey(state.m5.starterKey).label
        addQA(
            "Nama & Spesifikasi Purwarupa:",
            "Nama: ${state.m5.namaDesain.ifBlank { "-" }}\nWadah: $wadah\nAerasi: $aerasi\nStarter: $starter"
        )
        addQA("Alasan Ilmiah Desain:", state.m5.alasan)
        addQA("Prediksi Hasil & Ciri Kompos Matang:", state.m5.prediksi)
        addQA("Teks Prosedur Langkah Penggunaan:", state.m5.prosedur)

        // === G. MISI 6 & 7 ===
        addSection("G. MISI 6 & 7 - KESIMPULAN, REFLEKSI & EVALUASI")
        addQA("Kesimpulan Terhadap Hipotesis:", state.m6.kesimpulan)
        addQA("Kaitan dengan Masyarakat Petani & Pedagang:", state.m6.kaitanLokal)
        addQA("Refleksi Diri Siswa:", "${state.m6.refRating.ifBlank { "-" }}\nCatatan: ${state.m6.refTeks.ifBlank { "-" }}")

        val pct = ((state.badgesEarned.count { it in 0..7 } / 8.0) * 100.0).toInt()
        val badgesText = state.badgesEarned.mapNotNull { id -> LabContent.STAGES.getOrNull(id)?.badgeName }.joinToString(", ")
        addQA(
            "Skor Evaluasi & Capaian Lencana:",
            "Skor Evaluasi: ${state.m7.score}/100 | Total Poin: ${state.points} | Peringkat: ${LabContent.getRankTitle(pct)}\nLencana Diraih: ${badgesText.ifBlank { "-" }}"
        )

        // Footnote
        ensureSpace(28f)
        drawWrappedLines(
            "Catatan: Tabel & grafik eksperimen di atas merupakan DATA SIMULASI model edukasi SMP berdasarkan prinsip pengomposan aerobik (Buku Teks IPA SMP Kelas VII Kurikulum Merdeka & SNI 19-7030-2004).",
            footnotePaint,
            MARGIN,
            CONTENT_WIDTH,
            11f
        )

        doc.finishPage(page)
        doc.writeTo(outputStream)
        doc.close()
    }

    private fun drawComparisonChartOnPdf(canvas: Canvas, bounds: RectF, trials: List<CompostTrial>) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        val borderPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(bounds, 6f, 6f, bgPaint)
        canvas.drawRoundRect(bounds, 6f, 6f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(6, 78, 59)
            textSize = 9f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            "Perbandingan Suhu Puncak (°C) & Lama Matang (Hari) — DATA SIMULASI",
            bounds.centerX(),
            bounds.top + 14f,
            titlePaint
        )

        val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 41, 34)
            textSize = 7.5f
        }
        val emeraldPaint = Paint().apply { color = Color.rgb(5, 150, 105) }
        val cyanPaint = Paint().apply { color = Color.rgb(8, 145, 178) }

        canvas.drawRect(bounds.left + 120f, bounds.top + 20f, bounds.left + 130f, bounds.top + 28f, emeraldPaint)
        canvas.drawText("Suhu Puncak (°C)", bounds.left + 134f, bounds.top + 27f, legendPaint)
        canvas.drawRect(bounds.left + 250f, bounds.top + 20f, bounds.left + 260f, bounds.top + 28f, cyanPaint)
        canvas.drawText("Waktu Matang (Hari)", bounds.left + 264f, bounds.top + 27f, legendPaint)

        val plotL = bounds.left + 36f
        val plotR = bounds.right - 16f
        val plotT = bounds.top + 38f
        val plotB = bounds.bottom - 26f
        val plotW = plotR - plotL
        val plotH = plotB - plotT

        val maxVal = max(90.0, trials.maxOf { max(it.peakTemp, it.matureDays.toDouble()) })
        val gridPaint = Paint().apply { color = Color.rgb(226, 232, 240); strokeWidth = 0.7f }
        val axisLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 7f
            textAlign = Paint.Align.RIGHT
        }

        for (v in 0..90 step 30) {
            val yy = plotB - (v / maxVal).toFloat() * plotH
            canvas.drawLine(plotL, yy, plotR, yy, gridPaint)
            canvas.drawText(v.toString(), plotL - 5f, yy + 2.5f, axisLabelPaint)
        }

        val axisPaint = Paint().apply { color = Color.rgb(100, 116, 139); strokeWidth = 1f }
        canvas.drawLine(plotL, plotT, plotL, plotB, axisPaint)
        canvas.drawLine(plotL, plotB, plotR, plotB, axisPaint)

        val groupW = plotW / trials.size
        val barW = minOf(22f, groupW * 0.28f)
        val valLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 41, 34)
            textSize = 7f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        trials.forEachIndexed { idx, tr ->
            val cx = plotL + groupW * idx + groupW / 2f
            val hTemp = (tr.peakTemp / maxVal).toFloat() * plotH
            val hDays = (tr.matureDays / maxVal).toFloat() * plotH

            canvas.drawRect(cx - barW - 2f, plotB - hTemp, cx - 2f, plotB, emeraldPaint)
            canvas.drawText("${CompostSimulationModel.formatNumId(tr.peakTemp, 0)}°", cx - barW / 2f - 2f, plotB - hTemp - 3f, valLabelPaint)

            canvas.drawRect(cx + 2f, plotB - hDays, cx + barW + 2f, plotB, cyanPaint)
            canvas.drawText("${tr.matureDays}h", cx + barW / 2f + 2f, plotB - hDays - 3f, valLabelPaint)

            canvas.drawText("Uji #${idx + 1}", cx, plotB + 11f, valLabelPaint)
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(100, 116, 139)
                textSize = 6.2f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "${CompostSimulationModel.formatNumId(tr.brownKg, 1)}:${CompostSimulationModel.formatNumId(tr.greenKg, 1)} | ${tr.moistPct}%",
                cx,
                plotB + 20f,
                subPaint
            )
        }
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        for (paragraph in text.split("\n")) {
            if (paragraph.isBlank()) {
                result.add("")
                continue
            }
            val words = paragraph.split(" ")
            var current = ""
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = candidate
                } else {
                    if (current.isNotEmpty()) result.add(current)
                    current = word
                }
            }
            if (current.isNotEmpty()) result.add(current)
        }
        return result
    }
}
