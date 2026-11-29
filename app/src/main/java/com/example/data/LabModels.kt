package com.example.data

import com.squareup.moshi.JsonClass

enum class StatusLevel { OK, WARN, ERR }

enum class WasteBin(val key: String, val label: String) {
    HIJAU("hijau", "Organik Hijau (N)"),
    COKELAT("cokelat", "Organik Cokelat (C)"),
    ANORGANIK("anorganik", "Anorganik / B3")
}

enum class ComposterWadah(val key: String, val label: String, val shortLabel: String) {
    EMBER("ember", "Ember Cat Bekas 25 L (Tutup & Kran Lindi)", "Ember Cat 25 L + Kran Lindi"),
    TAKAKURA("takakura", "Keranjang Berpori Takakura + Kardus Pelapis", "Keranjang Takakura Berpori"),
    BIOPORI("biopori", "Lubang Resapan Biopori di Kebun Petani", "Lubang Biopori Lahan Tani");

    companion object {
        fun fromKey(key: String): ComposterWadah = entries.firstOrNull { it.key == key } ?: EMBER
    }
}

enum class ComposterAerasi(val key: String, val label: String) {
    PIPA_TENGAH("pipa_tengah", "Pipa PVC Berlubang di Tengah + Aduk 2–3x/minggu"),
    LUBANG_SAMPING("lubang_samping", "Lubang Ventilasi Dinding + Aduk Manual"),
    TERTUTUP_RAPAT("tertutup_rapat", "Ditutup Rapat Tanpa Lubang Udara");

    companion object {
        fun fromKey(key: String): ComposterAerasi = entries.firstOrNull { it.key == key } ?: PIPA_TENGAH
    }
}

enum class ComposterStarter(val key: String, val label: String, val shortLabel: String) {
    KOMPOS_LAMA("kompos_lama", "Campuran Kompos Matang / Tanah Subur (Bibit Alami)", "Kompos Matang"),
    AIR_BERAS("air_beras", "Air Cucian Beras + Gula Merah (MOL Sederhana)", "MOL Air Beras"),
    EM4("em4", "Larutan Bioaktivator EM4 Sesuai Takaran", "EM4");

    companion object {
        fun fromKey(key: String): ComposterStarter = entries.firstOrNull { it.key == key } ?: KOMPOS_LAMA
    }
}

data class StageInfo(
    val id: Int,
    val shortTitle: String,
    val badgeName: String,
    val mascotMessage: String
)

data class SortingItem(
    val id: String,
    val label: String,
    val answer: WasteBin,
    val hint: String
)

data class AlgoStep(
    val id: String,
    val order: Int,
    val text: String
)

data class EvalQuestion(
    val id: String,
    val mapel: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint1: String,
    val hint2: String,
    val explanation: String
)

data class SimulationResult(
    val brownKg: Double,
    val greenKg: Double,
    val cnRatio: Double,
    val moistPct: Int,
    val aerFreq: Int,
    val efficiency: Double,
    val peakTemp: Double,
    val matureDays: Int,
    val finalMassKg: Double,
    val status: String,
    val statusLevel: StatusLevel,
    val isAnaerobic: Boolean,
    val tempCurve: List<Double>
)

@JsonClass(generateAdapter = true)
data class StudentInfo(
    val nama: String = "",
    val kelas: String = "",
    val absen: String = "",
    val tanggal: String = ""
)

@JsonClass(generateAdapter = true)
data class CompostTrial(
    val brownKg: Double,
    val greenKg: Double,
    val cnRatio: Double,
    val moistPct: Int,
    val aerFreq: Int,
    val peakTemp: Double,
    val matureDays: Int,
    val finalMassKg: Double,
    val status: String,
    val statusLevelName: String
) {
    val statusLevel: StatusLevel
        get() = runCatching { StatusLevel.valueOf(statusLevelName) }.getOrDefault(StatusLevel.WARN)
}

@JsonClass(generateAdapter = true)
data class Mission1Data(
    val masalahPilihan: String = "",
    val masalahCheckedCorrect: Boolean = false,
    val pertanyaan: String = "",
    val hipotesis: String = ""
)

@JsonClass(generateAdapter = true)
data class Mission2Data(
    val sorting: Map<String, String> = emptyMap(),
    val sortCheckedCorrect: Boolean = false,
    val algoOrder: List<String> = listOf("a3", "a1", "a5", "a2", "a4"),
    val algoCheckedCorrect: Boolean = false
)

@JsonClass(generateAdapter = true)
data class Mission3Data(
    val brownKg: Double = 2.5,
    val moistPct: Int = 55,
    val aerFreq: Int = 3,
    val trials: List<CompostTrial> = emptyList(),
    val varBebas: String = "",
    val varTerikat: String = "",
    val varKontrol: String = "",
    val catatanLab: String = ""
)

@JsonClass(generateAdapter = true)
data class Mission4Data(
    val mathRasio: String = "",
    val mathSusut: String = "",
    val mathPetani: String = "",
    val mathChecked: Boolean = false,
    val mathScore: Int = 0,
    val interpretasi: String = ""
)

@JsonClass(generateAdapter = true)
data class Mission5Data(
    val namaDesain: String = "",
    val wadahKey: String = ComposterWadah.EMBER.key,
    val aerasiKey: String = ComposterAerasi.PIPA_TENGAH.key,
    val starterKey: String = ComposterStarter.KOMPOS_LAMA.key,
    val alasan: String = "",
    val prediksi: String = "",
    val prosedur: String = ""
)

@JsonClass(generateAdapter = true)
data class Mission6Data(
    val kesimpulan: String = "",
    val kaitanLokal: String = "",
    val refRating: String = "",
    val refTeks: String = ""
)

@JsonClass(generateAdapter = true)
data class Mission7Data(
    val answers: Map<String, Int> = emptyMap(),
    val submitted: Boolean = false,
    val score: Int = 0
)

@JsonClass(generateAdapter = true)
data class MissionState(
    val currentStage: Int = 0,
    val maxUnlocked: Int = 0,
    val points: Int = 0,
    val badgesEarned: List<Int> = emptyList(),
    val fontScale: Float = 1.0f,
    val soundEnabled: Boolean = true,
    val student: StudentInfo = StudentInfo(),
    val m1: Mission1Data = Mission1Data(),
    val m2: Mission2Data = Mission2Data(),
    val m3: Mission3Data = Mission3Data(),
    val m4: Mission4Data = Mission4Data(),
    val m5: Mission5Data = Mission5Data(),
    val m6: Mission6Data = Mission6Data(),
    val m7: Mission7Data = Mission7Data()
)

data class StageReadinessIssue(
    val stageId: Int,
    val stageLabel: String,
    val missingItems: List<String>
)
