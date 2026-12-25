package com.skillpocket.app.core.model

enum class AppThemeMode(val storageValue: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun from(value: String?): AppThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    BENGALI("bn");

    companion object {
        fun from(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}

enum class CvTemplate(val key: String) {
    MODERN("modern"),
    EXECUTIVE("executive"),
    MINIMAL("minimal");

    companion object {
        fun from(key: String?): CvTemplate =
            entries.firstOrNull { it.key == key } ?: MODERN
    }
}

data class BackupPayload(
    val exportedAtEpochMs: Long,
    val appVersion: String,
    val profile: com.skillpocket.app.data.local.ProfileEntity?,
    val skills: List<com.skillpocket.app.data.local.SkillEntity>,
    val experiences: List<com.skillpocket.app.data.local.ExperienceEntity>,
    val education: List<com.skillpocket.app.data.local.EducationEntity>,
    val projects: List<com.skillpocket.app.data.local.ProjectEntity>,
    val certificates: List<com.skillpocket.app.data.local.CertificateEntity>,
    val languages: List<com.skillpocket.app.data.local.LanguageEntity>,
    val achievements: List<com.skillpocket.app.data.local.AchievementEntity>
)
