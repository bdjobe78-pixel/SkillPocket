
package com.skillpocket.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillPocketDao {

    // Profile

    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    // Skills

    @Query("SELECT * FROM skills ORDER BY id DESC")
    fun observeSkills(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills ORDER BY id DESC")
    suspend fun getSkillsOnce(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(skill: SkillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkills(skills: List<SkillEntity>)

    @Delete
    suspend fun deleteSkill(skill: SkillEntity)

    // Experiences

    @Query("SELECT * FROM experiences ORDER BY id DESC")
    fun observeExperiences(): Flow<List<ExperienceEntity>>

    @Query("SELECT * FROM experiences ORDER BY id DESC")
    suspend fun getExperiencesOnce(): List<ExperienceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExperience(item: ExperienceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExperiences(items: List<ExperienceEntity>)

    @Delete
    suspend fun deleteExperience(item: ExperienceEntity)

    // Education

    @Query("SELECT * FROM education ORDER BY id DESC")
    fun observeEducation(): Flow<List<EducationEntity>>

    @Query("SELECT * FROM education ORDER BY id DESC")
    suspend fun getEducationOnce(): List<EducationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEducation(item: EducationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEducations(items: List<EducationEntity>)

    @Delete
    suspend fun deleteEducation(item: EducationEntity)

    // Projects

    @Query("SELECT * FROM projects ORDER BY id DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY id DESC")
    suspend fun getProjectsOnce(): List<ProjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(item: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjects(items: List<ProjectEntity>)

    @Delete
    suspend fun deleteProject(item: ProjectEntity)

    // Certificates

    @Query("SELECT * FROM certificates ORDER BY id DESC")
    fun observeCertificates(): Flow<List<CertificateEntity>>

    @Query("SELECT * FROM certificates ORDER BY id DESC")
    suspend fun getCertificatesOnce(): List<CertificateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificate(item: CertificateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertificates(items: List<CertificateEntity>)

    @Delete
    suspend fun deleteCertificate(item: CertificateEntity)

    // Languages

    @Query("SELECT * FROM languages ORDER BY id DESC")
    fun observeLanguages(): Flow<List<LanguageEntity>>

    @Query("SELECT * FROM languages ORDER BY id DESC")
    suspend fun getLanguagesOnce(): List<LanguageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLanguage(item: LanguageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLanguages(items: List<LanguageEntity>)

    @Delete
    suspend fun deleteLanguage(item: LanguageEntity)

    // Achievements

    @Query("SELECT * FROM achievements ORDER BY id DESC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements ORDER BY id DESC")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(item: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    @Delete
    suspend fun deleteAchievement(item: AchievementEntity)

    // Clear all tables

    @Query("DELETE FROM profile")
    suspend fun clearProfile()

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

    // Restore complete backup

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
        clearProfile()
        clearSkills()
        clearExperiences()
        clearEducation()
        clearProjects()
        clearCertificates()
        clearLanguages()
        clearAchievements()

        if (profile != null) upsertProfile(profile)

        if (skills.isNotEmpty()) upsertSkills(skills)
        if (experiences.isNotEmpty()) upsertExperiences(experiences)
        if (education.isNotEmpty()) upsertEducations(education)
        if (projects.isNotEmpty()) upsertProjects(projects)
        if (certificates.isNotEmpty()) upsertCertificates(certificates)
        if (languages.isNotEmpty()) upsertLanguages(languages)
        if (achievements.isNotEmpty()) upsertAchievements(achievements)
    }
}
