package com.skillpocket.app.ui.screens

import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.gson.Gson
import com.skillpocket.app.core.model.BackupPayload
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class BackupFile(val data: BackupPayload?, val photo: String?)

@Composable
fun BackupSection(viewModel: SkillPocketViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val photoFile = remember { File(context.filesDir, "profile_photo.jpg") }
    var message by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf(false) }

    val create = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) scope.launch {
            message = runCatching {
                val payload = viewModel.repository.buildBackupPayload("1.0")
                withContext(Dispatchers.IO) {
                    val photo = if (photoFile.exists()) {
                        Base64.encodeToString(photoFile.readBytes(), Base64.NO_WRAP)
                    } else null
                    val json = Gson().toJson(BackupFile(payload, photo))
                    context.contentResolver.openOutputStream(uri)!!.use {
                        it.write(json.toByteArray())
                    }
                }
                "Backup saved ✓"
            }.getOrElse { "Backup failed: ${it.message}" }
        }
    }

    val open = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            message = runCatching {
                val backup = withContext(Dispatchers.IO) {
                    val json = context.contentResolver.openInputStream(uri)!!.use {
                        it.readBytes().decodeToString()
                    }
                    Gson().fromJson(json, BackupFile::class.java)
                }
                val data = backup?.data ?: error("Not a SkillPocket backup")
                // Gson can leave fields null, so check before erasing anything
                val lists: List<Any?> = listOf(
                    data.skills, data.experiences, data.education, data.projects,
                    data.certificates, data.languages, data.achievements
                )
                require(lists.none { it == null }) { "Backup file is incomplete" }
                viewModel.repository.restoreBackupPayload(data)
                backup.photo?.let {
                    photoFile.writeBytes(Base64.decode(it, Base64.NO_WRAP))
                }
                "Restored ✓ Go back and open this page again"
            }.getOrElse { "Restore failed: ${it.message}" }
        }
    }

    Text(tr("Backup & Restore"), style = MaterialTheme.typography.titleMedium)
    OutlinedButton(
        onClick = { create.launch("SkillPocket-backup.json") },
        modifier = Modifier.fillMaxWidth()
    ) { Text(tr("Backup my data")) }
    OutlinedButton(
        onClick = { confirm = true },
        modifier = Modifier.fillMaxWidth()
    ) { Text(tr("Restore from backup")) }
    Text(tr(message))

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(tr("Restore backup?")) },
            text = { Text(tr("Current data in the app will be replaced.")) },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    open.launch(arrayOf("*/*"))
                }) { Text(tr("Choose file")) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(tr("Cancel")) }
            }
        )
    }
}
