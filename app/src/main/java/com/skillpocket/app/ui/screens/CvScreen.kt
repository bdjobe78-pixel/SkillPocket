package com.skillpocket.app.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.skillpocket.app.core.export.CvPdfExporter
import com.skillpocket.app.core.model.CvTemplate
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CvScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val ui by viewModel.uiState.collectAsState()
    val profile by viewModel.profile.collectAsState(initial = null)
    val skills by viewModel.skills.collectAsState(initial = emptyList())
    val experiences by viewModel.experiences.collectAsState(initial = emptyList())
    val education by viewModel.education.collectAsState(initial = emptyList())
    val certificates by viewModel.certificates.collectAsState(initial = emptyList())
    val languages by viewModel.languages.collectAsState(initial = emptyList())
    val achievements by viewModel.achievements.collectAsState(initial = emptyList())

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pdf by remember { mutableStateOf<File?>(null) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val file = pdf
        if (uri != null && file != null) {
            message = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { out ->
                    file.inputStream().use { it.copyTo(out) }
                }
                "Saved ✓"
            }.getOrElse { "Save failed: ${it.message}" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back to Dashboard") }
        Text("Build CV", style = MaterialTheme.typography.headlineMedium)
        Text("Choose a template")

        CvTemplate.entries.forEach { template ->
            FilterChip(
                selected = ui.cvTemplate == template,
                onClick = {
                    viewModel.setCvTemplate(template)
                    pdf = null
                    message = ""
                },
                label = { Text(template.name) }
            )
        }

        Button(
            onClick = {
                busy = true
                scope.launch {
                    message = runCatching {
                        pdf = withContext(Dispatchers.IO) {
                            CvPdfExporter.export(
                                context, ui.cvTemplate, profile, skills, experiences,
                                education, certificates, languages, achievements
                            )
                        }
                        "PDF ready ✓"
                    }.getOrElse { "Failed: ${it.message}" }
                    busy = false
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Create PDF") }

        Text(message)

        pdf?.let { file ->
            Button(
                onClick = { saveLauncher.launch(file.name) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save to phone") }
            OutlinedButton(
                onClick = { sharePdf(context, file) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Share") }
        }
    }
}

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("application/pdf")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, "Share CV"))
}
