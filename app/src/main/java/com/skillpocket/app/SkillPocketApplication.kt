
package com.skillpocket.app

import android.app.Application
import com.skillpocket.app.core.datastore.PreferencesManager
import com.skillpocket.app.core.export.BackupManager
import com.skillpocket.app.data.local.SkillPocketDatabase
import com.skillpocket.app.data.repository.SkillPocketRepository

class SkillPocketApplication : Application() {

    lateinit var preferencesManager: PreferencesManager
        private set

    lateinit var repository: SkillPocketRepository
        private set

    lateinit var backupManager: BackupManager
        private set

    override fun onCreate() {
        super.onCreate()

        preferencesManager = PreferencesManager(this)

        val database = SkillPocketDatabase.getInstance(this)

        repository = SkillPocketRepository(database.dao())

        backupManager = BackupManager(this)
    }
}
