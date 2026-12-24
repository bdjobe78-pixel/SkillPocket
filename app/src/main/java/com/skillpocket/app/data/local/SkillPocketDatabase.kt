package com.skillpocket.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillPocketDao {

    @Query("SELECT * FROM profile WHERE id = 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun getProfileOnce(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("SELECT * FROM skills ORDER BY id DESC")
    fun observeSkills(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills ORDER BY id DESC")
    suspend fun getSkillsOnce(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(skill: SkillEntity)

    @Delete
    suspend fun deleteSkill(skill: SkillEntity)

    @Query("SELECT * FROM experiences ORDER BY id DESC")
    fun observeExperiences(): Flow<List<ExperienceEntity>>

    @Query("SELECT * FROM experiences ORDER BY id DESC")
    suspend fun getExperiencesOnce(): List<ExperienceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExperience(experience: ExperienceEntity)

    @Delete
    suspend fun deleteExperience(experience: ExperienceEntity)

    @Query("SELECT * FROM education ORDER BY id DESC")
    fun observeEducation(): Flow<List<EducationEntity>>

    @Query("SELECT * FROM education ORDER BY id DESC")
    suspend fun getEducationOnce(): List<EducationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEducation(education: EducationEntity)

    @Delete
    suspend fun deleteEducation(education: EducationEntity)

    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY id DESC")
    suspend fun getProjectsOnce(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("SELECT * FROM certificates ORDER BY id DESC")
    fun observeCertificates(): Flow<List<CertificateEntity>>

    @Query("SELECT * FROM certificates ORDER BY id DESC")
    suspend fun getCertificatesOnce(): List<CertificateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificate(certificate: CertificateEntity)

    @Delete
    suspend fun deleteCertificate(certificate: CertificateEntity)

    @Query("SELECT * FROM languages ORDER BY id DESC")
    fun observeLanguages(): Flow<List<LanguageEntity>>

    @Query("SELECT * FROM languages ORDER BY id DESC")
    suspend fun getLanguagesOnce(): List<LanguageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLanguage(language: LanguageEntity)

    @Delete
    suspend fun deleteLanguage(language: LanguageEntity)

    @Query("SELECT * FROM achievements ORDER BY id DESC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements ORDER BY id DESC")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Delete
    suspend fun deleteAchievement(achievement: AchievementEntity)

    @Query("DELETE FROM skills")
    suspend fun clearSkills()

    @Query("DELETE FROM experiences")
    suspend fun clearExperiences()

    @Query("DELETE FROM education")
    suspend fun clearEducation()

    @Query("DELETE FROM projects")
    suspend fun clearProjects()

    @Query("DELETE FROM certificates")
    suspend fun clearCertificates()

    @Query("DELETE FROM languages")
    suspend fun clearLanguages()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Transaction
    suspend fun replaceAllData(
        profile: ProfileEntity?,
        skills: List<SkillEntity>,
        experiences: List<ExperienceEntity>,
        education: List<EducationEntity>,
        projects: List<ProjectEntity>,
        certificates: List<CertificateEntity>,
        languages: List<LanguageEntity>,
        achievements: List<AchievementEntity>
    ) {
        clearSkills()
        clearExperiences()
        clearEducation()
        clearProjects()
        clearCertificates()
        clearLanguages()
        clearAchievements()
        profile?.let { upsertProfile(it.copy(id = 1)) }
        skills.forEach { upsertSkill(it.copy(id = 0)) }
        experiences.forEach { upsertExperience(it.copy(id = 0)) }
        education.forEach { upsertEducation(it.copy(id = 0)) }
        projects.forEach { upsertProject(it.copy(id = 0)) }
        certificates.forEach { upsertCertificate(it.copy(id = 0)) }
        languages.forEach { upsertLanguage(it.copy(id = 0)) }
        achievements.forEach { upsertAchievement(it.copy(id = 0)) }
    }
}
