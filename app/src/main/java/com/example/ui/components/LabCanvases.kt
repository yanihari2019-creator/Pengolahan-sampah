package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.data.CompostSimulationModel
import com.example.data.CompostTrial
import com.example.data.ComposterAerasi
import com.example.data.ComposterWadah
import com.example.data.SimulationResult
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HudForestDark
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.LuminousEmerald
import com.example.ui.theme.SlateBorder
import kotlin.math.max
import kotlin.math.min

/**
 * Kanvas 2D Lab Maya: Visualisasi Komposter 25L + Termometer Live + Grafik Kurva Suhu 42 Hari.
 */
@Composable
fun ComposterSimCanvas(
    result: SimulationResult,
    dayShown: Int,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(265.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, LuminousEmerald.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
    ) {
        val w = size.width
        val h = size.height

        // Dark Bio-Lab gradient background
        drawRect(
            brush = Brush.linearGradient(listOf(Color(0xFF022C22), EmeraldDeep)),
            size = size
        )

        // Subtle lab grid
        val gridStep = 28.dp.toPx()
        var gx = gridStep
        while (gx < w) {
            drawLine(LuminousEmerald.copy(alpha = 0.09f), Offset(gx, 0f), Offset(gx, h), 1f)
            gx += gridStep
        }
        var gy = gridStep
        while (gy < h) {
            drawLine(LuminousEmerald.copy(alpha = 0.09f), Offset(0f, gy), Offset(w, gy), 1f)
            gy += gridStep
        }

        val progress = dayShown.toFloat() / CompostSimulationModel.SIM_DAYS.toFloat()
        val curTemp = result.tempCurve.getOrElse(dayShown.coerceIn(0, result.tempCurve.lastIndex)) { 28.0 }

        // === LEFT: 25L COMPOSTER BIN (0..31% width) ===
        val binX = w * 0.04f
        val binY = h * 0.22f
        val binW = w * 0.24f
        val binH = h * 0.58f

        drawRoundRect(
            color = Color.White.copy(alpha = 0.08f),
            topLeft = Offset(binX, binY),
            size = Size(binW, binH),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = LuminousEmerald,
            topLeft = Offset(binX, binY),
            size = Size(binW, binH),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 2.4.dp.toPx())
        )

        // Aeration center PVC pipe if aerFreq > 0
        if (result.aerFreq > 0) {
            val pipeW = binW * 0.11f
            drawRect(
                color = Color(0xFF94A3B8),
                topLeft = Offset(binX + binW / 2f - pipeW / 2f, binY - 8.dp.toPx()),
                size = Size(pipeW, binH + 6.dp.toPx())
            )
            var py = binY + 14.dp.toPx()
            while (py < binY + binH - 12.dp.toPx()) {
                drawCircle(
                    color = Color(0xFF0F172A),
                    radius = 2.dp.toPx(),
                    center = Offset(binX + binW / 2f, py)
                )
                py += 16.dp.toPx()
            }
        }

        // Dynamic Compost Mass Fill (shrinks & darkens to rich humus)
        val shrinkFactor = 1f - 0.34f * progress * min(1f, 42f / result.matureDays.toFloat())
        val fillH = max(binH * 0.38f, (binH - 10.dp.toPx()) * shrinkFactor)
        val fillY = binY + binH - fillH - 3.dp.toPx()

        val compostColor = if (result.isAnaerobic) {
            if (progress > 0.3f) Color(0xFF3F6212) else Color(0xFF4D7C0F)
        } else {
            val rCol = (101 - 45 * progress).toInt()
            val gCol = (163 - 115 * progress).toInt()
            val bCol = (13 + 12 * progress).toInt()
            Color(rCol, gCol, bCol)
        }

        drawRoundRect(
            color = compostColor,
            topLeft = Offset(binX + 4.dp.toPx(), fillY),
            size = Size(binW - 8.dp.toPx(), fillH),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Organic particles inside compost
        for (i in 0 until 14) {
            val px = binX + 8.dp.toPx() + ((i * 29) % max(1, (binW - 20.dp.toPx()).toInt()))
            val py = fillY + 8.dp.toPx() + ((i * 23) % max(1, (fillH - 18.dp.toPx()).toInt()))
            drawRect(
                color = if (i % 2 == 0) Color(0xFFFEF3C7).copy(alpha = 0.45f) else Color(0xFFBBF7D0).copy(alpha = 0.38f),
                topLeft = Offset(px, py),
                size = Size(5.dp.toPx(), 2.5.dp.toPx())
            )
        }

        // Rising thermal steam wisps (> 42°C)
        if (dayShown > 0 && curTemp > 42.0) {
            for (i in 0 until 3) {
                val wx = binX + binW * (0.25f + i * 0.25f)
                val steamPath = Path().apply {
                    moveTo(wx, fillY - 3.dp.toPx())
                    quadraticTo(wx - 6.dp.toPx(), fillY - 14.dp.toPx(), wx + 4.dp.toPx(), fillY - 24.dp.toPx())
                }
                drawPath(
                    path = steamPath,
                    color = Color(0xFFFBBF24).copy(alpha = 0.85f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        // === MIDDLE: LIVE THERMOMETER (31..37% width) ===
        val tX = w * 0.31f
        val tY = h * 0.24f
        val tW = 12.dp.toPx()
        val tH = h * 0.56f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.14f),
            topLeft = Offset(tX, tY),
            size = Size(tW, tH),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = SlateBorder,
            topLeft = Offset(tX, tY),
            size = Size(tW, tH),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 1.2.dp.toPx())
        )
        val tRatio = ((curTemp - 20.0) / 45.0).toFloat().coerceIn(0f, 1f)
        val mercH = tH * tRatio
        val mercCol = when {
            curTemp >= 45.0 -> Color(0xFFF59E0B)
            curTemp >= 36.0 -> LuminousEmerald
            else -> Color(0xFF38BDF8)
        }
        drawRoundRect(
            color = mercCol,
            topLeft = Offset(tX + 2.dp.toPx(), tY + tH - mercH),
            size = Size(tW - 4.dp.toPx(), mercH),
            cornerRadius = CornerRadius(5f, 5f)
        )

        // === RIGHT: 42-DAY TEMPERATURE CURVE (43..96% width) ===
        val gX = w * 0.45f
        val gY = h * 0.16f
        val gW = w * 0.51f
        val gH = h * 0.66f

        drawRoundRect(
            color = Color.Black.copy(alpha = 0.26f),
            topLeft = Offset(gX, gY),
            size = Size(gW, gH),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = LuminousEmerald.copy(alpha = 0.4f),
            topLeft = Offset(gX, gY),
            size = Size(gW, gH),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        fun tempToY(t: Double): Float = gY + gH - (((t - 20.0) / 45.0).toFloat().coerceIn(0f, 1f) * gH)

        // Highlighted Thermophilic Zone (45 - 60°C)
        val y60 = tempToY(60.0)
        val y45 = tempToY(45.0)
        drawRect(
            color = Color(0xFFF59E0B).copy(alpha = 0.17f),
            topLeft = Offset(gX + 2f, y60),
            size = Size(gW - 4f, y45 - y60)
        )

        // Horizontal Y lines
        listOf(25.0, 35.0, 45.0, 55.0, 65.0).forEach { tv ->
            val yy = tempToY(tv)
            drawLine(Color.White.copy(alpha = 0.1f), Offset(gX, yy), Offset(gX + gW, yy), 1f)
        }

        // Temperature Curve Path
        if (dayShown >= 1) {
            val curvePath = Path()
            for (d in 0..dayShown.coerceAtMost(result.tempCurve.lastIndex)) {
                val px = gX + (d.toFloat() / CompostSimulationModel.SIM_DAYS.toFloat()) * gW
                val py = tempToY(result.tempCurve[d])
                if (d == 0) curvePath.moveTo(px, py) else curvePath.lineTo(px, py)
            }
            drawPath(
                path = curvePath,
                color = if (result.isAnaerobic) Color(0xFFF87171) else LuminousCyan,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )
            val cx = gX + (dayShown.toFloat() / CompostSimulationModel.SIM_DAYS.toFloat()) * gW
            val cy = tempToY(curTemp)
            drawCircle(color = Color.White, radius = 4.dp.toPx(), center = Offset(cx, cy))
        }

        // Native text labels for sharp readability
        val nc = drawContext.canvas.nativeCanvas
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 10.dp.toPx()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(167, 243, 208)
            textSize = 9.dp.toPx()
            textAlign = Paint.Align.CENTER
        }
        val thermoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(252, 211, 77)
            textSize = 8.5.dp.toPx()
            textAlign = Paint.Align.LEFT
        }

        nc.drawText("Komposter 25 L", binX + binW / 2f, binY + binH + 16.dp.toPx(), labelPaint)
        nc.drawText(
            if (result.aerFreq == 0) "Tanpa Aduk" else "Aduk ${result.aerFreq}x/mgg",
            binX + binW / 2f,
            binY + binH + 28.dp.toPx(),
            subPaint
        )
        if (dayShown > 3 && result.isAnaerobic) {
            val warnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(248, 113, 113)
                textSize = 9.5.dp.toPx()
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            nc.drawText("Gas Bau NH3!", binX + binW / 2f, binY - 12.dp.toPx(), warnPaint)
        }

        nc.drawText("${CompostSimulationModel.formatNumId(curTemp, 1)}°C", tX + tW / 2f, tY - 8.dp.toPx(), labelPaint)
        nc.drawText("Kurva Suhu 42 Hari (Simulasi)", gX + gW / 2f, gY - 10.dp.toPx(), labelPaint)
        nc.drawText("Zona Termofilik (45–60°C)", gX + 6.dp.toPx(), y60 + 11.dp.toPx(), thermoPaint)

        // Y-axis temp ticks
        val yTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(167, 243, 208)
            textSize = 8.5.dp.toPx()
            textAlign = Paint.Align.RIGHT
        }
        listOf(25, 35, 45, 55, 65).forEach { tv ->
            nc.drawText("$tv°", gX - 5.dp.toPx(), tempToY(tv.toDouble()) + 3.dp.toPx(), yTickPaint)
        }

        // X-axis day ticks
        listOf(0, 14, 28, 42).forEach { dv ->
            val xx = gX + (dv / 42f) * gW
            nc.drawText("H-$dv", xx, gY + gH + 14.dp.toPx(), subPaint)
        }
    }
}

/**
 * Grafik Batang Perbandingan Otomatis (Misi 4): Suhu Puncak (°C) vs Waktu Matang (Hari).
 */
@Composable
fun TrialComparisonChartCanvas(
    trials: List<CompostTrial>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.5.dp, SlateBorder, RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        val nc = drawContext.canvas.nativeCanvas

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(6, 78, 59)
            textSize = 11.dp.toPx()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        if (trials.isEmpty()) {
            nc.drawText("Belum ada data percobaan di Misi 3.", w / 2f, h / 2f, titlePaint)
            return@Canvas
        }

        nc.drawText("Suhu Puncak (°C) & Lama Matang (Hari) — DATA SIMULASI", w / 2f, 20.dp.toPx(), titlePaint)

        // Legend
        val legY = 30.dp.toPx()
        val legPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(15, 41, 34)
            textSize = 9.5.dp.toPx()
        }
        drawRect(EmeraldPrimary, Offset(w * 0.14f, legY), Size(12.dp.toPx(), 10.dp.toPx()))
        nc.drawText("Suhu Puncak (°C)", w * 0.14f + 16.dp.toPx(), legY + 9.dp.toPx(), legPaint)
        drawRect(CyanAccent, Offset(w * 0.54f, legY), Size(12.dp.toPx(), 10.dp.toPx()))
        nc.drawText("Waktu Matang (Hr)", w * 0.54f + 16.dp.toPx(), legY + 9.dp.toPx(), legPaint)

        val padL = 38.dp.toPx()
        val padR = 16.dp.toPx()
        val padT = 56.dp.toPx()
        val padB = 46.dp.toPx()
        val plotW = w - padL - padR
        val plotH = h - padT - padB

        val maxVal = max(90.0, trials.maxOf { max(it.peakTemp, it.matureDays.toDouble()) })

        val yTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(71, 85, 105)
            textSize = 9.dp.toPx()
            textAlign = Paint.Align.RIGHT
        }
        for (v in 0..90 step 30) {
            val yy = padT + plotH - (v / maxVal).toFloat() * plotH
            drawLine(Color(0xFFE2E8F0), Offset(padL, yy), Offset(w - padR, yy), 1.dp.toPx())
            nc.drawText("$v", padL - 6.dp.toPx(), yy + 3.dp.toPx(), yTickPaint)
        }

        drawLine(Color(0xFF64748B), Offset(padL, padT), Offset(padL, padT + plotH), 1.5.dp.toPx())
        drawLine(Color(0xFF64748B), Offset(padL, padT + plotH), Offset(w - padR, padT + plotH), 1.5.dp.toPx())

        val groupW = plotW / trials.size
        val barW = min(26.dp.toPx(), groupW * 0.30f)
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(6, 78, 59)
            textSize = 9.5.dp.toPx()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subXPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(71, 85, 105)
            textSize = 8.dp.toPx()
            textAlign = Paint.Align.CENTER
        }

        trials.forEachIndexed { idx, tr ->
            val cx = padL + groupW * idx + groupW / 2f
            val hTemp = (tr.peakTemp / maxVal).toFloat() * plotH
            val hDays = (tr.matureDays / maxVal).toFloat() * plotH

            drawRoundRect(
                color = EmeraldPrimary,
                topLeft = Offset(cx - barW - 2.dp.toPx(), padT + plotH - hTemp),
                size = Size(barW, hTemp),
                cornerRadius = CornerRadius(4f, 4f)
            )
            nc.drawText(
                "${CompostSimulationModel.formatNumId(tr.peakTemp, 0)}°",
                cx - barW / 2f - 2.dp.toPx(),
                padT + plotH - hTemp - 4.dp.toPx(),
                valPaint
            )

            drawRoundRect(
                color = CyanAccent,
                topLeft = Offset(cx + 2.dp.toPx(), padT + plotH - hDays),
                size = Size(barW, hDays),
                cornerRadius = CornerRadius(4f, 4f)
            )
            nc.drawText(
                "${tr.matureDays}h",
                cx + barW / 2f + 2.dp.toPx(),
                padT + plotH - hDays - 4.dp.toPx(),
                valPaint
            )

            nc.drawText("Uji #${idx + 1}", cx, padT + plotH + 15.dp.toPx(), valPaint)
            nc.drawText(
                "${CompostSimulationModel.formatNumId(tr.brownKg, 1)}:${CompostSimulationModel.formatNumId(tr.greenKg, 1)} | ${tr.moistPct}%",
                cx,
                padT + plotH + 28.dp.toPx(),
                subXPaint
            )
        }
    }
}

/**
 * Sketsa Purwarupa Komposter Dinamis (Misi 5).
 */
@Composable
fun PrototypeSketchCanvas(
    wadah: ComposterWadah,
    aerasi: ComposterAerasi,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        when (wadah) {
            ComposterWadah.EMBER -> {
                val bw = 104.dp.toPx()
                val bh = 112.dp.toPx()
                val bx = cx - bw / 2f
                val by = 32.dp.toPx()
                drawRoundRect(EmeraldPrimary, Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f))
                drawRoundRect(EmeraldDeep, Offset(bx, by), Size(bw, bh), CornerRadius(10f, 10f), style = Stroke(3.dp.toPx()))
                // Lid
                drawRoundRect(Color(0xFF047857), Offset(bx - 6.dp.toPx(), by - 10.dp.toPx()), Size(bw + 12.dp.toPx(), 13.dp.toPx()), CornerRadius(6f, 6f))
                // Leachate tap
                val tapPath = Path().apply {
                    moveTo(bx + bw, by + bh - 18.dp.toPx())
                    lineTo(bx + bw + 16.dp.toPx(), by + bh - 18.dp.toPx())
                    lineTo(bx + bw + 16.dp.toPx(), by + bh - 10.dp.toPx())
                }
                drawPath(tapPath, Color(0xFF0F172A), style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
            }
            ComposterWadah.TAKAKURA -> {
                val bw = 108.dp.toPx()
                val bh = 104.dp.toPx()
                val bx = cx - bw / 2f
                val by = 38.dp.toPx()
                drawRoundRect(Color(0xFFD97706), Offset(bx, by), Size(bw, bh), CornerRadius(12f, 12f))
                drawRoundRect(Color(0xFF78350F), Offset(bx, by), Size(bw, bh), CornerRadius(12f, 12f), style = Stroke(3.dp.toPx()))
                drawRoundRect(
                    color = Color(0xFFFEF3C7),
                    topLeft = Offset(bx + 8.dp.toPx(), by + 8.dp.toPx()),
                    size = Size(bw - 16.dp.toPx(), bh - 16.dp.toPx()),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFFB45309),
                    topLeft = Offset(bx + 8.dp.toPx(), by + 8.dp.toPx()),
                    size = Size(bw - 16.dp.toPx(), bh - 16.dp.toPx()),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                )
            }
            ComposterWadah.BIOPORI -> {
                // Soil block
                drawRect(Color(0xFF78350F).copy(alpha = 0.22f), Offset(cx - 86.dp.toPx(), 54.dp.toPx()), Size(172.dp.toPx(), 98.dp.toPx()))
                // Biopore cylinder
                val pw = 54.dp.toPx()
                drawRect(Color(0xFFA8A29E), Offset(cx - pw / 2f, 34.dp.toPx()), Size(pw, 118.dp.toPx()))
                drawRect(Color(0xFF44403C), Offset(cx - pw / 2f, 34.dp.toPx()), Size(pw, 118.dp.toPx()), style = Stroke(2.5.dp.toPx()))
                // Cap
                drawRoundRect(Color(0xFF0F766E), Offset(cx - pw / 2f - 5.dp.toPx(), 26.dp.toPx()), Size(pw + 10.dp.toPx(), 10.dp.toPx()), CornerRadius(4f, 4f))
            }
        }

        // Aeration overlay
        val statusText: String
        val statusColor: Int
        when (aerasi) {
            ComposterAerasi.PIPA_TENGAH -> {
                val pipeW = 12.dp.toPx()
                drawRect(Color(0xFFE2E8F0), Offset(cx - pipeW / 2f, 16.dp.toPx()), Size(pipeW, 128.dp.toPx()))
                drawRect(Color(0xFF334155), Offset(cx - pipeW / 2f, 16.dp.toPx()), Size(pipeW, 128.dp.toPx()), style = Stroke(1.8.dp.toPx()))
                listOf(58f, 86f, 114f).forEach { yDp ->
                    drawCircle(Color(0xFF0F172A), 2.2.dp.toPx(), Offset(cx, yDp.dp.toPx()))
                }
                statusText = "O2 Masuk Lancar (Aerob)"
                statusColor = android.graphics.Color.rgb(6, 95, 70)
            }
            ComposterAerasi.LUBANG_SAMPING -> {
                listOf(-38f, 38f).forEach { dx ->
                    listOf(64f, 96f, 122f).forEach { dy ->
                        drawCircle(Color(0xFFECFEFF), 4.dp.toPx(), Offset(cx + dx.dp.toPx(), dy.dp.toPx()))
                        drawCircle(EmeraldDeep, 4.dp.toPx(), Offset(cx + dx.dp.toPx(), dy.dp.toPx()), style = Stroke(1.2.dp.toPx()))
                    }
                }
                statusText = "Lubang Dinding + Aduk Rutin"
                statusColor = android.graphics.Color.rgb(6, 95, 70)
            }
            ComposterAerasi.TERTUTUP_RAPAT -> {
                drawLine(DangerRed, Offset(cx - 56.dp.toPx(), 22.dp.toPx()), Offset(cx + 56.dp.toPx(), 148.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
                drawLine(DangerRed, Offset(cx + 56.dp.toPx(), 22.dp.toPx()), Offset(cx - 56.dp.toPx(), 148.dp.toPx()), 4.dp.toPx(), StrokeCap.Round)
                statusText = "Kedap Udara (Risiko Anaerob!)"
                statusColor = android.graphics.Color.rgb(220, 38, 38)
            }
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = statusColor
            textSize = 11.dp.toPx()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        drawContext.canvas.nativeCanvas.drawText(statusText, cx, h - 12.dp.toPx(), labelPaint)
    }
}
