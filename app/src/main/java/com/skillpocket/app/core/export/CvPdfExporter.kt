package com.skillpocket.app.core.export

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.skillpocket.app.core.model.BackupPayload
import java.io.File
import java.io.FileOutputStream

class BackupManager(private val context: Context) {

    private val gson = Gson()

    fun createLocalBackupFile(payload: BackupPayload): File {
        val backupDir = File(context.filesDir, "backups").apply { mkdirs() }
        val file = File(backupDir, "skillpocket_backup_${System.currentTimeMillis()}.json")
        FileOutputStream(file).use { out ->
            out.write(gson.toJson(payload).toByteArray(Charsets.UTF_8))
        }
        return file
    }

    fun exportBackupToUri(uri: Uri, payload: BackupPayload): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(gson.toJson(payload).toByteArray(Charsets.UTF_8))
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readBackupFromUri(uri: Uri): BackupPayload? {
        return try {
            val json = context.contentResolver.openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                ?: return null
            gson.fromJson(json, BackupPayload::class.java)
        } catch (_: Exception) {
            null
        }
    }
}
