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
import com.skillpocket.app.core.export.PortfolioPdfExporter
import com.skillpocket.app.data.local.ProfileEntity
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PortfolioScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val profile by viewModel.profile.collectAsState(initial = null)
    val projects by viewModel.projects.collectAsState(initial = emptyList())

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
        TextButton(onClick = onBack) { Text(tr("← Back to Dashboard")) }
        Header3D("Portfolio")
        Text("${if (Lang.bengali) "প্রজেক্ট সংখ্যা" else "Projects included"}: ${projects.size}")

        Button3D(
            onClick = {
                busy = true
                scope.launch {
                    message = runCatching {
                        pdf = withContext(Dispatchers.IO) {
                            PortfolioPdfExporter.export(
                                context, profile ?: ProfileEntity(), projects
                            )
                        }
                        "PDF ready ✓"
                    }.getOrElse { "Failed: ${it.message}" }
                    busy = false
                }
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text(tr("Create PDF")) }

        Text(tr(message))

        pdf?.let { file ->
            Button3D(
                onClick = { saveLauncher.launch(file.name) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(tr("Save to phone")) }
            OutlinedButton(
                onClick = { sharePdf(context, file) },
                modifier = Modifier.fillMaxWidth()
            ) { Text(tr("Share")) }
        }
    }
}

private fun sharePdf(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND)
        .setType("application/pdf")
        .putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, "Share Portfolio"))
}
