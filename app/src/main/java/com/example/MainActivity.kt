package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.LabKomposAppScreen
import com.example.ui.theme.LabKomposTheme
import com.example.util.LkpdPdfGenerator
import com.example.viewmodel.LabViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: LabViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Navigate back across mission stages instead of exiting immediately
            BackHandler(enabled = uiState.mission.currentStage > 0) {
                viewModel.goPreviousStage()
            }

            // Zero-permission SAF PDF document saver
            val savePdfLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/pdf")
            ) { uri ->
                if (uri != null) {
                    val result = LkpdPdfGenerator.writePdfToUri(this, uri, uiState.mission)
                    result.onSuccess {
                        viewModel.showToast("Laporan LKPD PDF berhasil disimpan!")
                    }.onFailure { err ->
                        viewModel.showToast("Gagal menyimpan PDF: ${err.localizedMessage ?: "Kesalahan tidak diketahui"}")
                    }
                }
            }

            LabKomposTheme(fontScaleMultiplier = uiState.mission.fontScale) {
                LabKomposAppScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onSavePdfClick = {
                        val fileName = LkpdPdfGenerator.suggestedFileName(uiState.mission.student.nama)
                        savePdfLauncher.launch(fileName)
                    },
                    onSharePdfClick = {
                        val result = LkpdPdfGenerator.writePdfToShareCache(this, uiState.mission)
                        result.onSuccess { file ->
                            val contentUri = FileProvider.getUriForFile(
                                this,
                                "${packageName}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, contentUri)
                                putExtra(Intent.EXTRA_SUBJECT, "LKPD Lab Maya Pengolahan Sampah - ${uiState.mission.student.nama}")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan LKPD PDF"))
                        }.onFailure { err ->
                            viewModel.showToast("Gagal menyiapkan PDF: ${err.localizedMessage ?: "Kesalahan tidak diketahui"}")
                        }
                    }
                )
            }
        }
    }
}
