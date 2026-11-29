package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CompostSimulationModel
import com.example.data.CompostTrial
import com.example.data.LabContent
import com.example.data.LabRepository
import com.example.data.MissionState
import com.example.data.SimulationResult
import com.example.data.StageReadinessIssue
import com.example.data.StatusLevel
import com.example.data.WasteBin
import com.example.util.SoundCue
import com.example.util.SoundEffects
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class FeedbackMessage(
    val level: StatusLevel,
    val message: String
)

data class LabUiState(
    val mission: MissionState = MissionState(),
    val previewSimResult: SimulationResult = CompostSimulationModel.simulate(2.5, 55, 3),
    val simDayShown: Int = 0,
    val isSimRunning: Boolean = false,
    val simCompletedForParams: Boolean = false,
    val stageMissingItems: List<String> = emptyList(),
    val m1QuizFeedback: FeedbackMessage? = null,
    val sortFeedback: FeedbackMessage? = null,
    val sortResults: Map<String, Boolean> = emptyMap(),
    val algoFeedback: FeedbackMessage? = null,
    val mathFeedback: FeedbackMessage? = null,
    val evalSummaryFeedback: FeedbackMessage? = null,
    val activeHints: Map<String, String> = emptyMap(),
    val hintCounters: Map<String, Int> = emptyMap(),
    val showResetDialog: Boolean = false,
    val toastMessage: String? = null,
    val confettiTrigger: Int = 0
) {
    val earnedBadgesCount: Int
        get() = mission.badgesEarned.count { it in 0..7 }

    val progressPercent: Int
        get() = ((earnedBadgesCount / 8.0) * 100.0).toInt().coerceIn(0, 100)
}

class LabViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LabRepository(application)
    private val soundEffects = SoundEffects()
    private var simJob: Job? = null
    private var toastJob: Job? = null

    private val _uiState = MutableStateFlow(createInitialUiState())
    val uiState: StateFlow<LabUiState> = _uiState.asStateFlow()

    private fun createInitialUiState(): LabUiState {
        val loaded = repository.loadState()
        val preview = CompostSimulationModel.simulate(loaded.m3.brownKg, loaded.m3.moistPct, loaded.m3.aerFreq)
        val evalFb = if (loaded.m7.submitted) {
            FeedbackMessage(
                level = if (loaded.m7.score >= 60) StatusLevel.OK else StatusLevel.WARN,
                message = "Skor Evaluasi Detektifmu: ${loaded.m7.score} / 100 (${loaded.m7.score / 20} dari 5 soal benar)."
            )
        } else null
        return LabUiState(
            mission = loaded,
            previewSimResult = preview,
            evalSummaryFeedback = evalFb
        )
    }

    private fun updateMission(transform: (MissionState) -> MissionState) {
        _uiState.update { current ->
            val updated = transform(current.mission)
            repository.saveState(updated)
            current.copy(mission = updated)
        }
    }

    private fun play(cue: SoundCue) {
        soundEffects.play(cue, _uiState.value.mission.soundEnabled)
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2700L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    // === HUD CONTROLS ===
    fun increaseFontScale() {
        updateMission { it.copy(fontScale = (it.fontScale + 0.08f).coerceAtMost(1.24f)) }
        play(SoundCue.POP)
    }

    fun decreaseFontScale() {
        updateMission { it.copy(fontScale = (it.fontScale - 0.08f).coerceAtLeast(0.86f)) }
        play(SoundCue.POP)
    }

    fun toggleSound() {
        val next = !_uiState.value.mission.soundEnabled
        updateMission { it.copy(soundEnabled = next) }
        if (next) soundEffects.play(SoundCue.POP, true)
    }

    fun openResetDialog() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmResetAll() {
        simJob?.cancel()
        val fresh = repository.resetState()
        val preview = CompostSimulationModel.simulate(fresh.m3.brownKg, fresh.m3.moistPct, fresh.m3.aerFreq)
        _uiState.value = LabUiState(mission = fresh, previewSimResult = preview)
        showToast("Semua data telah direset. Selamat memulai misi baru!")
    }

    // === NAVIGATION ===
    fun goToStage(stageId: Int) {
        val maxUnlocked = _uiState.value.mission.maxUnlocked
        if (stageId in 0..8 && stageId <= maxUnlocked) {
            updateMission { it.copy(currentStage = stageId) }
            _uiState.update { it.copy(stageMissingItems = emptyList()) }
        }
    }

    fun goPreviousStage() {
        val cur = _uiState.value.mission.currentStage
        if (cur > 0) {
            goToStage(cur - 1)
        }
    }

    fun attemptNextStage() {
        val cur = _uiState.value.mission.currentStage
        val missing = validateStage(_uiState.value.mission, cur)
        if (missing.isNotEmpty()) {
            play(SoundCue.WARN)
            _uiState.update { it.copy(stageMissingItems = missing) }
            return
        }

        if (cur == 4) {
            checkMission4Math(showToastFeedback = false)
        }

        val currentMission = _uiState.value.mission
        val newlyEarned = cur in 0..7 && !currentMission.badgesEarned.contains(cur)
        val extraCompletionBonus = if (cur == 7 && newlyEarned) 30 else 0
        val nextStage = (cur + 1).coerceAtMost(8)

        updateMission { m ->
            val updatedBadges = if (newlyEarned) m.badgesEarned + cur else m.badgesEarned
            val addedPoints = (if (newlyEarned) 20 else 0) + extraCompletionBonus
            m.copy(
                currentStage = nextStage,
                maxUnlocked = maxOf(m.maxUnlocked, nextStage),
                badgesEarned = updatedBadges,
                points = m.points + addedPoints
            )
        }

        _uiState.update { current ->
            current.copy(
                stageMissingItems = emptyList(),
                confettiTrigger = if (newlyEarned) current.confettiTrigger + 1 else current.confettiTrigger
            )
        }

        if (newlyEarned) {
            play(SoundCue.OK)
            val badgeName = LabContent.STAGES[cur].badgeName
            val pts = 20 + extraCompletionBonus
            showToast("Lencana Baru: $badgeName (+$pts poin)!")
        } else {
            play(SoundCue.POP)
        }
    }

    // === STAGE 0: STUDENT IDENTITY ===
    fun updateStudentName(v: String) = updateMission { it.copy(student = it.student.copy(nama = v)) }
    fun updateStudentClass(v: String) = updateMission { it.copy(student = it.student.copy(kelas = v)) }
    fun updateStudentAbsen(v: String) {
        val digitsOnly = v.filter { it.isDigit() }.take(2)
        updateMission { it.copy(student = it.student.copy(absen = digitsOnly)) }
    }

    // === STAGE 1: PROBLEM & HYPOTHESIS ===
    fun selectM1Choice(choice: String) {
        updateMission { it.copy(m1 = it.m1.copy(masalahPilihan = choice, masalahCheckedCorrect = false)) }
        _uiState.update { it.copy(m1QuizFeedback = null) }
    }

    fun checkM1Choice() {
        val picked = _uiState.value.mission.m1.masalahPilihan
        if (picked.isBlank()) {
            play(SoundCue.WARN)
            _uiState.update {
                it.copy(m1QuizFeedback = FeedbackMessage(StatusLevel.WARN, "Pilih salah satu opsi A, B, atau C terlebih dahulu!"))
            }
            return
        }
        if (picked == "A") {
            updateMission { it.copy(m1 = it.m1.copy(masalahCheckedCorrect = true)) }
            play(SoundCue.OK)
            _uiState.update {
                it.copy(
                    m1QuizFeedback = FeedbackMessage(
                        StatusLevel.OK,
                        "Tepat! Sayuran basah yang ditutup rapat mengalami pembusukan anaerob (tanpa oksigen) sehingga menghasilkan gas berbau menyengat dan cairan lindi."
                    )
                )
            }
        } else {
            updateMission { it.copy(m1 = it.m1.copy(masalahCheckedCorrect = false)) }
            play(SoundCue.WARN)
            _uiState.update {
                it.copy(
                    m1QuizFeedback = FeedbackMessage(
                        StatusLevel.ERR,
                        "Belum tepat. Sayuran yang sudah dipanen tidak perlu berfotosintesis untuk diurai—bakteri justru sangat aktif, namun butuh udara (oksigen). Coba lagi!"
                    )
                )
            }
        }
    }

    fun updateM1Question(v: String) = updateMission { it.copy(m1 = it.m1.copy(pertanyaan = v)) }
    fun updateM1Hypothesis(v: String) = updateMission { it.copy(m1 = it.m1.copy(hipotesis = v)) }

    // === STAGE 2: SORTING & ALGORITHM ===
    fun pickSortingBin(itemId: String, bin: WasteBin) {
        play(SoundCue.POP)
        updateMission { m ->
            m.copy(
                m2 = m.m2.copy(
                    sorting = m.m2.sorting + (itemId to bin.key),
                    sortCheckedCorrect = false
                )
            )
        }
        _uiState.update { it.copy(sortResults = it.sortResults - itemId, sortFeedback = null) }
    }

    fun checkSorting() {
        val sorting = _uiState.value.mission.m2.sorting
        val answered = LabContent.SORTING_ITEMS.count { sorting.containsKey(it.id) }
        val results = mutableMapOf<String, Boolean>()
        var correctCount = 0
        LabContent.SORTING_ITEMS.forEach { item ->
            val picked = sorting[item.id]
            if (picked != null) {
                val ok = picked == item.answer.key
                results[item.id] = ok
                if (ok) correctCount++
            }
        }

        if (answered < LabContent.SORTING_ITEMS.size) {
            play(SoundCue.WARN)
            _uiState.update {
                it.copy(
                    sortResults = results,
                    sortFeedback = FeedbackMessage(
                        StatusLevel.WARN,
                        "Kamu baru memilah $answered dari ${LabContent.SORTING_ITEMS.size} item. Lengkapi semuanya ya!"
                    )
                )
            }
            return
        }

        val allOk = correctCount == LabContent.SORTING_ITEMS.size
        updateMission { it.copy(m2 = it.m2.copy(sortCheckedCorrect = allOk)) }
        play(if (allOk) SoundCue.OK else SoundCue.WARN)
        _uiState.update {
            it.copy(
                sortResults = results,
                sortFeedback = if (allOk) {
                    FeedbackMessage(
                        StatusLevel.OK,
                        "Tepat sekali! Semua 6 item berhasil dipilah dengan benar. Bahan berbahaya/plastik sudah aman disingkirkan!"
                    )
                } else {
                    FeedbackMessage(
                        StatusLevel.ERR,
                        "Masih ada ${LabContent.SORTING_ITEMS.size - correctCount} item yang kurang tepat (ditandai merah). Coba perbaiki lalu cek ulang!"
                    )
                }
            )
        }
    }

    fun moveAlgoStep(index: Int, direction: Int) {
        val list = _uiState.value.mission.m2.algoOrder.toMutableList()
        val target = index + direction
        if (target !in list.indices) return
        val tmp = list[index]
        list[index] = list[target]
        list[target] = tmp
        play(SoundCue.POP)
        updateMission { it.copy(m2 = it.m2.copy(algoOrder = list, algoCheckedCorrect = false)) }
        _uiState.update { it.copy(algoFeedback = null) }
    }

    fun checkAlgoOrder() {
        val correctIds = LabContent.ALGO_STEPS_CORRECT.map { it.id }
        val isRight = _uiState.value.mission.m2.algoOrder == correctIds
        updateMission { it.copy(m2 = it.m2.copy(algoCheckedCorrect = isRight)) }
        play(if (isRight) SoundCue.OK else SoundCue.WARN)
        _uiState.update {
            it.copy(
                algoFeedback = if (isRight) {
                    FeedbackMessage(StatusLevel.OK, "Algoritma pengomposan tersusun sangat logis dari hulu ke hilir! Siap menuju Lab Maya!")
                } else {
                    FeedbackMessage(StatusLevel.WARN, "Urutan algoritma belum tepat. Ingat: pilah & cacah dahulu sebelum dicampur, diatur kelembapannya, diaduk rutin, dan dipanen di akhir.")
                }
            )
        }
    }

    // === STAGE 3: VIRTUAL LAB ===
    fun updateLabParams(brownKg: Double? = null, moistPct: Int? = null, aerFreq: Int? = null) {
        simJob?.cancel()
        val cur = _uiState.value.mission.m3
        val newBrown = brownKg ?: cur.brownKg
        val newMoist = moistPct ?: cur.moistPct
        val newAer = aerFreq ?: cur.aerFreq
        val preview = CompostSimulationModel.simulate(newBrown, newMoist, newAer)

        updateMission {
            it.copy(m3 = it.m3.copy(brownKg = preview.brownKg, moistPct = newMoist, aerFreq = newAer))
        }
        _uiState.update {
            it.copy(
                previewSimResult = preview,
                simDayShown = 0,
                isSimRunning = false,
                simCompletedForParams = false
            )
        }
    }

    fun runLabSimulation() {
        simJob?.cancel()
        val m3 = _uiState.value.mission.m3
        val result = CompostSimulationModel.simulate(m3.brownKg, m3.moistPct, m3.aerFreq)

        _uiState.update {
            it.copy(
                previewSimResult = result,
                simDayShown = 0,
                isSimRunning = true,
                simCompletedForParams = false
            )
        }

        simJob = viewModelScope.launch {
            var day = 0
            while (day < CompostSimulationModel.SIM_DAYS) {
                delay(45L)
                day = (day + 2).coerceAtMost(CompostSimulationModel.SIM_DAYS)
                _uiState.update { it.copy(simDayShown = day) }
            }
            _uiState.update {
                it.copy(
                    simDayShown = CompostSimulationModel.SIM_DAYS,
                    isSimRunning = false,
                    simCompletedForParams = true
                )
            }
            play(if (result.statusLevel == StatusLevel.ERR) SoundCue.WARN else SoundCue.OK)
        }
    }

    fun recordCurrentTrial() {
        val current = _uiState.value
        if (!current.simCompletedForParams) return
        val res = current.previewSimResult
        val existing = current.mission.m3.trials
        val isDuplicate = existing.any {
            it.brownKg == res.brownKg && it.moistPct == res.moistPct && it.aerFreq == res.aerFreq
        }
        if (isDuplicate) {
            play(SoundCue.WARN)
            showToast("Kombinasi variabel ini sudah ada di tabel. Coba ubah slider lain!")
            return
        }
        val trial = CompostTrial(
            brownKg = res.brownKg,
            greenKg = res.greenKg,
            cnRatio = res.cnRatio,
            moistPct = res.moistPct,
            aerFreq = res.aerFreq,
            peakTemp = res.peakTemp,
            matureDays = res.matureDays,
            finalMassKg = res.finalMassKg,
            status = res.status,
            statusLevelName = res.statusLevel.name
        )
        updateMission { m -> m.copy(m3 = m.m3.copy(trials = m.m3.trials + trial)) }
        play(SoundCue.OK)
        showToast("Percobaan #${existing.size + 1} direkam ke tabel!")
    }

    fun deleteTrial(index: Int) {
        updateMission { m ->
            val mutable = m.m3.trials.toMutableList()
            if (index in mutable.indices) mutable.removeAt(index)
            m.copy(m3 = m.m3.copy(trials = mutable))
        }
        showToast("Data percobaan dihapus.")
    }

    fun updateVarBebas(v: String) = updateMission { it.copy(m3 = it.m3.copy(varBebas = v)) }
    fun updateVarTerikat(v: String) = updateMission { it.copy(m3 = it.m3.copy(varTerikat = v)) }
    fun updateVarKontrol(v: String) = updateMission { it.copy(m3 = it.m3.copy(varKontrol = v)) }
    fun updateCatatanLab(v: String) = updateMission { it.copy(m3 = it.m3.copy(catatanLab = v)) }

    // === STAGE 4: DATA & MATH ===
    fun updateMathRasio(v: String) = updateMission { it.copy(m4 = it.m4.copy(mathRasio = v)) }
    fun updateMathSusut(v: String) = updateMission { it.copy(m4 = it.m4.copy(mathSusut = v)) }
    fun updateMathPetani(v: String) = updateMission { it.copy(m4 = it.m4.copy(mathPetani = v)) }
    fun updateInterpretasi(v: String) = updateMission { it.copy(m4 = it.m4.copy(interpretasi = v)) }

    fun checkMission4Math(showToastFeedback: Boolean = true) {
        val m = _uiState.value.mission
        val (_, best) = CompostSimulationModel.pickBestTrial(m.m3.trials)
        val rawRasio = m.m4.mathRasio.trim().replace(',', '.')
        val rawSusut = m.m4.mathSusut.trim().replace(',', '.').replace("%", "")
        val rawPetani = m.m4.mathPetani.trim().replace(',', '.')

        var okCount = 0
        val notes = mutableListOf<String>()

        // 1. Rasio sederhana
        val expectedRatio = best.brownKg / best.greenKg
        val (simpB, simpG) = CompostSimulationModel.simplifiedRatio(best.brownKg, best.greenKg)
        val parts = rawRasio.split(":")
        val p0 = parts.getOrNull(0)?.trim()?.toDoubleOrNull()
        val p1 = parts.getOrNull(1)?.trim()?.toDoubleOrNull()
        if (parts.size == 2 && p0 != null && p1 != null && p1 > 0.0) {
            if (abs((p0 / p1) - expectedRatio) <= 0.03) {
                okCount++
                if (p0.toInt() == simpB && p1.toInt() == simpG) {
                    notes.add("No. 1 Benar ($simpB : $simpG).")
                } else {
                    notes.add("No. 1 Nilainya benar, bentuk paling sederhananya adalah $simpB : $simpG.")
                }
            } else {
                notes.add("No. 1 Belum tepat. Bandingkan ${CompostSimulationModel.formatNumId(best.brownKg, 1)} : ${CompostSimulationModel.formatNumId(best.greenKg, 1)} lalu sederhanakan menjadi $simpB : $simpG.")
            }
        } else {
            notes.add("No. 1 Format rasio gunakan tanda titik dua, misal 1 : 3.")
        }

        // 2. Persentase penyusutan
        val expectedSusut = ((10.0 - best.finalMassKg) / 10.0) * 100.0
        val userSusut = rawSusut.toDoubleOrNull()
        if (userSusut != null && abs(userSusut - expectedSusut) <= 1.5) {
            okCount++
            notes.add("No. 2 Benar! Penyusutan massa sekitar ${CompostSimulationModel.formatNumId(expectedSusut, 1)}%.")
        } else {
            notes.add("No. 2 Belum tepat. Hitung ((10,0 - ${CompostSimulationModel.formatNumId(best.finalMassKg, 2)}) / 10,0) × 100% = ${CompostSimulationModel.formatNumId(expectedSusut, 1)}%.")
        }

        // 3. Tantangan petani (15 kg hijau, rasio 1:3 -> 5 kg cokelat)
        val userPetani = rawPetani.toDoubleOrNull()
        if (userPetani != null && abs(userPetani - 5.0) <= 0.2) {
            okCount++
            notes.add("No. 3 Benar! Petani membutuhkan 5 kg jerami/daun kering.")
        } else {
            notes.add("No. 3 Belum tepat. Rasio 1 : 3 untuk 15 kg bahan hijau memerlukan 15 ÷ 3 = 5 kg bahan cokelat.")
        }

        updateMission { it.copy(m4 = it.m4.copy(mathChecked = true, mathScore = okCount)) }
        if (showToastFeedback) {
            play(if (okCount == 3) SoundCue.OK else SoundCue.WARN)
            _uiState.update {
                it.copy(
                    mathFeedback = FeedbackMessage(
                        level = if (okCount == 3) StatusLevel.OK else StatusLevel.WARN,
                        message = notes.joinToString("\n")
                    )
                )
            }
        }
    }

    // === STAGE 5: PROTOTYPE DESIGNER ===
    fun updateDesainNama(v: String) = updateMission { it.copy(m5 = it.m5.copy(namaDesain = v)) }
    fun updateDesainWadah(key: String) {
        play(SoundCue.POP)
        updateMission { it.copy(m5 = it.m5.copy(wadahKey = key)) }
    }
    fun updateDesainAerasi(key: String) {
        play(if (key == "tertutup_rapat") SoundCue.WARN else SoundCue.POP)
        updateMission { it.copy(m5 = it.m5.copy(aerasiKey = key)) }
    }
    fun updateDesainStarter(key: String) {
        play(SoundCue.POP)
        updateMission { it.copy(m5 = it.m5.copy(starterKey = key)) }
    }
    fun updateDesainAlasan(v: String) = updateMission { it.copy(m5 = it.m5.copy(alasan = v)) }
    fun updateDesainPrediksi(v: String) = updateMission { it.copy(m5 = it.m5.copy(prediksi = v)) }
    fun updateDesainProsedur(v: String) = updateMission { it.copy(m5 = it.m5.copy(prosedur = v)) }

    // === STAGE 6: CONCLUSION & REFLECTION ===
    fun updateKesimpulan(v: String) = updateMission { it.copy(m6 = it.m6.copy(kesimpulan = v)) }
    fun updateKaitanLokal(v: String) = updateMission { it.copy(m6 = it.m6.copy(kaitanLokal = v)) }
    fun updateRefRating(v: String) = updateMission { it.copy(m6 = it.m6.copy(refRating = v)) }
    fun updateRefTeks(v: String) = updateMission { it.copy(m6 = it.m6.copy(refTeks = v)) }

    // === STAGE 7: EVALUATION ===
    fun selectEvalAnswer(questionId: String, optionIndex: Int) {
        play(SoundCue.POP)
        updateMission { m ->
            m.copy(
                m7 = m.m7.copy(
                    answers = m.m7.answers + (questionId to optionIndex),
                    submitted = false
                )
            )
        }
        _uiState.update { it.copy(evalSummaryFeedback = null) }
    }

    fun submitEvaluation() {
        val answers = _uiState.value.mission.m7.answers
        val answeredCount = LabContent.EVAL_QUESTIONS.count { answers.containsKey(it.id) }
        if (answeredCount < LabContent.EVAL_QUESTIONS.size) {
            play(SoundCue.WARN)
            _uiState.update {
                it.copy(
                    evalSummaryFeedback = FeedbackMessage(
                        StatusLevel.WARN,
                        "Kamu baru menjawab $answeredCount dari 5 soal. Lengkapi semua soal dahulu ya!"
                    )
                )
            }
            return
        }

        var score = 0
        LabContent.EVAL_QUESTIONS.forEach { q ->
            if (answers[q.id] == q.correctIndex) score += 20
        }

        val wasSubmittedBefore = _uiState.value.mission.m7.submitted
        updateMission { m ->
            m.copy(
                m7 = m.m7.copy(submitted = true, score = score),
                points = if (!wasSubmittedBefore) m.points + (score / 2) else m.points
            )
        }
        play(if (score >= 60) SoundCue.OK else SoundCue.WARN)
        _uiState.update {
            it.copy(
                evalSummaryFeedback = FeedbackMessage(
                    level = if (score >= 60) StatusLevel.OK else StatusLevel.WARN,
                    message = "Skor Evaluasi Detektifmu: $score / 100 (${score / 20} dari 5 soal benar)."
                )
            )
        }
    }

    // === PROGRESSIVE HINTS ===
    fun requestHint(key: String) {
        val hints = LabContent.HINTS[key] ?: return
        val nextCount = ((_uiState.value.hintCounters[key] ?: 0) % hints.size) + 1
        play(SoundCue.POP)
        _uiState.update {
            it.copy(
                hintCounters = it.hintCounters + (key to nextCount),
                activeHints = it.activeHints + (key to hints[nextCount - 1])
            )
        }
    }

    fun requestEvalHint(questionId: String) {
        val q = LabContent.EVAL_QUESTIONS.firstOrNull { it.id == questionId } ?: return
        val key = "eval_$questionId"
        val nextLevel = if (_uiState.value.hintCounters[key] == 1) 2 else 1
        play(SoundCue.POP)
        _uiState.update {
            it.copy(
                hintCounters = it.hintCounters + (key to nextLevel),
                activeHints = it.activeHints + (key to if (nextLevel == 1) "Petunjuk 1: ${q.hint1}" else "Petunjuk 2: ${q.hint2}")
            )
        }
    }

    // === VALIDATION ===
    fun getAllReadinessIssues(): List<StageReadinessIssue> {
        val m = _uiState.value.mission
        return (0..7).mapNotNull { stageId ->
            val missing = validateStage(m, stageId)
            if (missing.isEmpty()) null
            else StageReadinessIssue(stageId, LabContent.STAGES[stageId].shortTitle, missing)
        }
    }

    private fun validateStage(m: MissionState, stageId: Int): List<String> {
        val missing = mutableListOf<String>()
        when (stageId) {
            0 -> {
                if (m.student.nama.trim().length < 2) missing.add("Nama lengkap siswa (minimal 2 huruf)")
                if (m.student.kelas.isBlank()) missing.add("Pilih kelas VII")
                val absenNum = m.student.absen.toIntOrNull()
                if (absenNum == null || absenNum < 1) missing.add("Nomor absen yang valid (1–45)")
            }
            1 -> {
                if (m.m1.masalahPilihan != "A") missing.add("Pilih dan periksa jawaban analisis masalah (No. 1) hingga tepat")
                if (m.m1.pertanyaan.trim().length < 10) missing.add("Pertanyaan penyelidikan ilmiah (minimal 10 karakter)")
                if (m.m1.hipotesis.trim().length < 10) missing.add("Dugaan awal / hipotesis (minimal 10 karakter)")
            }
            2 -> {
                if (!m.m2.sortCheckedCorrect) missing.add("Selesaikan dan periksa Aktivitas 2A (Pemilahan 6 sampah) sampai benar semua")
                if (!m.m2.algoCheckedCorrect) missing.add("Susun dan cek Aktivitas 2B (Urutan algoritma kompos) sampai benar")
            }
            3 -> {
                if (m.m3.trials.size < 3) missing.add("Rekam minimal 3 percobaan berbeda ke tabel (saat ini baru ${m.m3.trials.size})")
                if (m.m3.varBebas.isBlank()) missing.add("Pilih Variabel Bebas")
                if (m.m3.varTerikat.isBlank()) missing.add("Pilih Variabel Terikat")
                if (m.m3.varKontrol.trim().length < 6) missing.add("Isi Variabel Kontrol")
                if (m.m3.catatanLab.trim().length < 10) missing.add("Isi Catatan Pengamatan Lab (minimal 10 karakter)")
            }
            4 -> {
                if (m.m4.mathRasio.isBlank() || m.m4.mathSusut.isBlank() || m.m4.mathPetani.isBlank()) {
                    missing.add("Lengkapi seluruh 3 jawaban hitungan Matematika")
                }
                if (m.m4.interpretasi.trim().length < 10) missing.add("Isi Interpretasi Pola Grafik (minimal 10 karakter)")
            }
            5 -> {
                if (m.m5.namaDesain.trim().length < 3) missing.add("Nama komposter rancanganmu")
                if (m.m5.aerasiKey == "tertutup_rapat") missing.add("Perbaiki pilihan sistem aerasi (jangan tertutup rapat tanpa oksigen!)")
                if (m.m5.alasan.trim().length < 10) missing.add("Alasan ilmiah pemilihan desain")
                if (m.m5.prediksi.trim().length < 10) missing.add("Prediksi hasil kompos")
                if (m.m5.prosedur.trim().length < 12) missing.add("Teks prosedur langkah penggunaan")
            }
            6 -> {
                if (m.m6.kesimpulan.trim().length < 12) missing.add("Kesimpulan terhadap hipotesis")
                if (m.m6.kaitanLokal.trim().length < 10) missing.add("Kaitan dengan petani & pedagang di Balung")
                if (m.m6.refRating.isBlank()) missing.add("Pilih tingkat kesiapan refleksi diri")
                if (m.m6.refTeks.trim().length < 8) missing.add("Tuliskan hal menarik/menantang pada refleksi")
            }
            7 -> {
                if (!m.m7.submitted) missing.add("Klik tombol \"Nilai Jawaban Evaluasi\" setelah menjawab semua 5 soal")
            }
        }
        return missing
    }

    override fun onCleared() {
        super.onCleared()
        soundEffects.release()
    }
}
