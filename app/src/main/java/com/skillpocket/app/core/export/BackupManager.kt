
package com.skillpocket.app.core.export

import android.content.Context
import com.skillpocket.app.core.model.BackupPayload
import com.skillpocket.app.data.local.SkillPocketDatabase
import com.skillpocket.app.data.repository.SkillPocketRepository

class BackupManager(context: Context) {

    private val database =
        SkillPocketDatabase.getInstance(context.applicationContext)

    private val repository =
        SkillPocketRepository(database.dao())

    suspend fun createBackup(appVersion: String): BackupPayload {
        return repository.buildBackupPayload(appVersion)
    }

    suspend fun restoreBackup(payload: BackupPayload) {
        repository.restoreBackupPayload(payload)
    }
}
