package com.example.data

import java.util.Locale
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Model Ilmiah & Matematis Lab Maya Pengomposan Aerobik (SMP Kelas VII / Fase D).
 * Mengacu pada neraca massa C:N lokal (SNI 19-7030-2004) dan Hukum Kekekalan Massa.
 */
object CompostSimulationModel {
    const val TOTAL_MASS_KG = 10.0
    const val VOLUME_LITERS = 25
    const val AMBIENT_TEMP_C = 28.0
    const val SIM_DAYS = 42

    // Bahan Hijau (sisa sayur pasar): 80% air, 20% padatan; padatan 45% C, 3.0% N (C:N = 15:1)
    private const val GREEN_C_PER_KG = 90.0
    private const val GREEN_N_PER_KG = 6.0
    private const val GREEN_DRY_FRAC = 0.20

    // Bahan Cokelat (jerami/daun kering): 15% air, 85% padatan; padatan 48% C, 0.6% N (C:N = 80:1)
    private const val BROWN_C_PER_KG = 408.0
    private const val BROWN_N_PER_KG = 5.1
    private const val BROWN_DRY_FRAC = 0.85

    private const val OPT_CN_MIN = 25.0
    private const val OPT_CN_MAX = 30.0
    private const val OPT_MOIST_MIN = 45
    private const val OPT_MOIST_MAX = 60
    private const val OPT_AER_MAX = 4

    fun simulate(brownKgInput: Double, moistPct: Int, aerFreq: Int): SimulationResult {
        val brownKg = roundTo(brownKgInput.coerceIn(0.5, 7.0), 1)
        val greenKg = roundTo(TOTAL_MASS_KG - brownKg, 1)

        // 1. Neraca massa C dan N awal (gram) -> Rasio C:N
        val totalC = greenKg * GREEN_C_PER_KG + brownKg * BROWN_C_PER_KG
        val totalN = greenKg * GREEN_N_PER_KG + brownKg * BROWN_N_PER_KG
        val cnRatio = totalC / totalN

        // 2. Faktor efisiensi variabel pembatas (0..1)
        val fCN = when {
            cnRatio < OPT_CN_MIN -> max(0.55, 1.0 - 0.045 * (OPT_CN_MIN - cnRatio))
            cnRatio > OPT_CN_MAX -> max(0.25, 1.0 - 0.024 * (cnRatio - OPT_CN_MAX))
            else -> 1.0
        }

        val fW = when {
            moistPct < OPT_MOIST_MIN -> max(0.20, 1.0 - 0.035 * (OPT_MOIST_MIN - moistPct))
            moistPct > OPT_MOIST_MAX -> max(0.25, 1.0 - 0.032 * (moistPct - OPT_MOIST_MAX))
            else -> 1.0
        }

        val fA = when {
            aerFreq == 0 -> 0.38
            aerFreq == 1 -> 0.82
            aerFreq > OPT_AER_MAX -> 1.0 - 0.045 * (aerFreq - OPT_AER_MAX)
            else -> 1.0
        }

        val efficiency = fCN * fW * fA

        // 3. Suhu Puncak (°C) & kurva suhu harian t = 0..42
        val heatRetention = 1.0 - max(0, aerFreq - OPT_AER_MAX) * 0.05
        val peakTemp = roundTo(AMBIENT_TEMP_C + 30.0 * efficiency.pow(0.75) * heatRetention, 1)
        val peakDay = 5.0 + 8.0 * (1.0 - efficiency)

        val tempCurve = (0..SIM_DAYS).map { day ->
            if (day == 0) {
                AMBIENT_TEMP_C
            } else {
                val r = day / peakDay
                val temp = AMBIENT_TEMP_C + (peakTemp - AMBIENT_TEMP_C) * r.pow(1.3) * exp(1.3 * (1.0 - r))
                roundTo(temp, 1)
            }
        }

        // 4. Perkiraan lama pematangan (hari)
        val matureDays = min(90, (24.0 / efficiency.pow(0.65)).roundToInt())

        // 5. Kekekalan Massa pada hari ke-42 (padatan kering terurai 38% menjadi CO2 & H2O)
        val initialDryMass = greenKg * GREEN_DRY_FRAC + brownKg * BROWN_DRY_FRAC
        val progress42 = min(1.0, SIM_DAYS.toDouble() / matureDays.toDouble())
        val remainingDryMass = initialDryMass * (1.0 - 0.38 * progress42)

        val isAnaerobic = moistPct > 65 || aerFreq == 0 || cnRatio < 20.0
        val targetWaterFrac = if (isAnaerobic) {
            max(0.48, moistPct / 100.0 - 0.06)
        } else {
            min(0.50, max(0.24, (moistPct / 100.0) * (1.0 - 0.22 * progress42)))
        }
        val finalMassKg = roundTo(remainingDryMass / (1.0 - targetWaterFrac), 2)

        // 6. Status kualitatif kompos
        val (status, statusLevel) = when {
            !isAnaerobic && efficiency >= 0.78 && matureDays <= 30 && moistPct in OPT_MOIST_MIN..OPT_MOIST_MAX ->
                "Aerob Optimal (Matang Gembur, Bau Tanah)" to StatusLevel.OK
            !isAnaerobic && efficiency >= 0.55 && matureDays <= 42 ->
                "Aerob Baik (Matang dalam 6 Minggu)" to StatusLevel.OK
            isAnaerobic ->
                "Anaerob / Berbau Busuk (Kurang O₂ atau Terlalu Basah/N)" to StatusLevel.ERR
            moistPct < 40 ->
                "Terlalu Kering (Mikroba Tidak Aktif, Belum Matang)" to StatusLevel.WARN
            else ->
                "Proses Lambat (Rasio C:N Tinggi, Belum Matang Penuh)" to StatusLevel.WARN
        }

        return SimulationResult(
            brownKg = brownKg,
            greenKg = greenKg,
            cnRatio = roundTo(cnRatio, 1),
            moistPct = moistPct,
            aerFreq = aerFreq,
            efficiency = roundTo(efficiency, 2),
            peakTemp = peakTemp,
            matureDays = matureDays,
            finalMassKg = finalMassKg,
            status = status,
            statusLevel = statusLevel,
            isAnaerobic = isAnaerobic,
            tempCurve = tempCurve
        )
    }

    fun pickBestTrial(trials: List<CompostTrial>): Pair<Int, CompostTrial> {
        if (trials.isEmpty()) {
            val fallback = simulate(2.5, 55, 3)
            return 0 to CompostTrial(
                brownKg = fallback.brownKg,
                greenKg = fallback.greenKg,
                cnRatio = fallback.cnRatio,
                moistPct = fallback.moistPct,
                aerFreq = fallback.aerFreq,
                peakTemp = fallback.peakTemp,
                matureDays = fallback.matureDays,
                finalMassKg = fallback.finalMassKg,
                status = fallback.status,
                statusLevelName = fallback.statusLevel.name
            )
        }
        var bestIdx = 0
        var bestScore = Double.NEGATIVE_INFINITY
        trials.forEachIndexed { idx, trial ->
            val bonus = when (trial.statusLevel) {
                StatusLevel.OK -> 100.0
                StatusLevel.WARN -> 30.0
                StatusLevel.ERR -> 0.0
            }
            val score = bonus - trial.matureDays + trial.peakTemp * 0.3
            if (score > bestScore) {
                bestScore = score
                bestIdx = idx
            }
        }
        return bestIdx to trials[bestIdx]
    }

    fun gcd(a: Int, b: Int): Int {
        var x = kotlin.math.abs(a)
        var y = kotlin.math.abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0) 1 else x
    }

    fun simplifiedRatio(brownKg: Double, greenKg: Double): Pair<Int, Int> {
        val b10 = (brownKg * 10.0).roundToInt()
        val g10 = (greenKg * 10.0).roundToInt()
        val d = gcd(b10, g10)
        return (b10 / d) to (g10 / d)
    }

    fun formatNumId(value: Double, decimals: Int = 1): String {
        return String.format(Locale.US, "%.${decimals}f", value).replace('.', ',')
    }

    private fun roundTo(value: Double, decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return (value * factor).roundToInt() / factor
    }
}
