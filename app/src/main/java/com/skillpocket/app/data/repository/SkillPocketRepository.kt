
package com.skillpocket.app.data.repository

import com.skillpocket.app.core.model.BackupPayload
import com.skillpocket.app.data.local.*
import kotlinx.coroutines.flow.Flow

class SkillPocketRepository(private val dao: SkillPocketDao) {

    // Observe data

    fun observeProfile(): Flow<ProfileEntity?> =
        dao.observeProfile()

    fun observeSkills(): Flow<List<SkillEntity>> =
        dao.observeSkills()

    fun observeExperiences(): Flow<List<ExperienceEntity>> =
        dao.observeExperiences()

    fun observeEducation(): Flow<List<EducationEntity>> =
        dao.observeEducation()

    fun observeProjects(): Flow<List<ProjectEntity>> =
        dao.observeProjects()

    fun observeCertificates(): Flow<List<CertificateEntity>> =
        dao.observeCertificates()

    fun observeLanguages(): Flow<List<LanguageEntity>> =
        dao.observeLanguages()

    fun observeAchievements(): Flow<List<AchievementEntity>> =
        dao.observeAchievements()

    // Profile

    suspend fun saveProfile(profile: ProfileEntity) {
        dao.upsertProfile(profile.copy(id = 1))
    }

    // Skills

    suspend fun addOrUpdateSkill(item: SkillEntity) =
        dao.upsertSkill(item)

    suspend fun deleteSkill(item: SkillEntity) =
        dao.deleteSkill(item)

    // Experiences

    suspend fun addOrUpdateExperience(item: ExperienceEntity) =
        dao.upsertExperience(item)

    suspend fun deleteExperience(item: ExperienceEntity) =
        dao.deleteExperience(item)

    // Education

    suspend fun addOrUpdateEducation(item: EducationEntity) =
        dao.upsertEducation(item)

    suspend fun deleteEducation(item: EducationEntity) =
        dao.deleteEducation(item)

    // Projects

    suspend fun addOrUpdateProject(item: ProjectEntity) =
        dao.upsertProject(item)

    suspend fun deleteProject(item: ProjectEntity) =
        dao.deleteProject(item)

    // Certificates

    suspend fun addOrUpdateCertificate(item: CertificateEntity) =
        dao.upsertCertificate(item)

    suspend fun deleteCertificate(item: CertificateEntity) =
        dao.deleteCertificate(item)

    // Languages

    suspend fun addOrUpdateLanguage(item: LanguageEntity) =
        dao.upsertLanguage(item)

    suspend fun deleteLanguage(item: LanguageEntity) =
        dao.deleteLanguage(item)

    // Achievements

    suspend fun addOrUpdateAchievement(item: AchievementEntity) =
        dao.upsertAchievement(item)

    suspend fun deleteAchievement(item: AchievementEntity) =
        dao.deleteAchievement(item)

    // Create backup

    suspend fun buildBackupPayload(
        appVersion: String
    ): BackupPayload = BackupPayload(
        exportedAtEpochMs = System.currentTimeMillis(),
        appVersion = appVersion,
        profile = dao.getProfileOnce(),
        skills = dao.getSkillsOnce(),
        experiences = dao.getExperiencesOnce(),
        education = dao.getEducationOnce(),
        projects = dao.getProjectsOnce(),
        certificates = dao.getCertificatesOnce(),
        languages = dao.getLanguagesOnce(),
        achievements = dao.getAchievementsOnce()
    )

    // Restore backup

    suspend fun restoreBackupPayload(payload: BackupPayload) {
        dao.replaceAllData(
            profile = payload.profile,
            skills = payload.skills,
            experiences = payload.experiences,
            education = payload.education,
            projects = payload.projects,
            certificates = payload.certificates,
            languages = payload.languages,
            achievements = payload.achievements
        )
    }
}
