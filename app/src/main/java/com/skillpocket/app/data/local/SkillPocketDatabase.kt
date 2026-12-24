
package com.skillpocket.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        ProfileEntity::class,
        SkillEntity::class,
        ExperienceEntity::class,
        EducationEntity::class,
        ProjectEntity::class,
        CertificateEntity::class,
        LanguageEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class SkillPocketDatabase : RoomDatabase() {

    abstract fun dao(): SkillPocketDao

    companion object {

        @Volatile
        private var INSTANCE: SkillPocketDatabase? = null

        fun getInstance(context: Context): SkillPocketDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SkillPocketDatabase::class.java,
                    "skillpocket_database"
                )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
