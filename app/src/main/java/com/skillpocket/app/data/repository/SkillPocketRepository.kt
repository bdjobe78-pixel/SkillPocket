
package com.skillpocket.app.data.repository

import com.skillpocket.app.data.local.AchievementEntity
import com.skillpocket.app.data.local.CertificateEntity
import com.skillpocket.app.data.local.EducationEntity
import com.skillpocket.app.data.local.ExperienceEntity
import com.skillpocket.app.data.local.LanguageEntity
import com.skillpocket.app.data.local.ProfileEntity
import com.skillpocket.app.data.local.ProjectEntity
import com.skillpocket.app.data.local.SkillEntity
import com.skillpocket.app.data.local.SkillPocketDao

class SkillPocketRepository(
    private val dao: SkillPocketDao
) {

    // Profile

    val profile = dao.getProfile()

    suspend fun saveProfile(profile: ProfileEntity) {
        dao.saveProfile(profile)
    }

    suspend fun updateProfile(profile: ProfileEntity) {
        dao.updateProfile(profile)
    }

    // Skills

    val skills = dao.getAllSkills()

    suspend fun insertSkill(skill: SkillEntity) {
        dao.insertSkill(skill)
    }

    suspend fun updateSkill(skill: SkillEntity) {
        dao.updateSkill(skill)
    }

    suspend fun deleteSkill(skill: SkillEntity) {
        dao.deleteSkill(skill)
    }

    // Experiences

    val experiences = dao.getAllExperiences()

    suspend fun insertExperience(experience: ExperienceEntity) {
        dao.insertExperience(experience)
    }

    suspend fun updateExperience(experience: ExperienceEntity) {
        dao.updateExperience(experience)
    }

    suspend fun deleteExperience(experience: ExperienceEntity) {
        dao.deleteExperience(experience)
    }

    // Education

    val education = dao.getAllEducation()

    suspend fun insertEducation(item: EducationEntity) {
        dao.insertEducation(item)
    }

    suspend fun updateEducation(item: EducationEntity) {
        dao.updateEducation(item)
    }

    suspend fun deleteEducation(item: EducationEntity) {
        dao.deleteEducation(item)
    }

    // Projects

    val projects = dao.getAllProjects()

    suspend fun insertProject(project: ProjectEntity) {
        dao.insertProject(project)
    }

    suspend fun updateProject(project: ProjectEntity) {
        dao.updateProject(project)
    }

    suspend fun deleteProject(project: ProjectEntity) {
        dao.deleteProject(project)
    }

    // Certificates

    val certificates = dao.getAllCertificates()

    suspend fun insertCertificate(certificate: CertificateEntity) {
        dao.insertCertificate(certificate)
    }

    suspend fun updateCertificate(certificate: CertificateEntity) {
        dao.updateCertificate(certificate)
    }

    suspend fun deleteCertificate(certificate: CertificateEntity) {
        dao.deleteCertificate(certificate)
    }

    // Languages

    val languages = dao.getAllLanguages()

    suspend fun insertLanguage(language: LanguageEntity) {
        dao.insertLanguage(language)
    }

    suspend fun updateLanguage(language: LanguageEntity) {
        dao.updateLanguage(language)
    }

    suspend fun deleteLanguage(language: LanguageEntity) {
        dao.deleteLanguage(language)
    }

    // Achievements

    val achievements = dao.getAllAchievements()

    suspend fun insertAchievement(achievement: AchievementEntity) {
        dao.insertAchievement(achievement)
    }

    suspend fun updateAchievement(achievement: AchievementEntity) {
        dao.updateAchievement(achievement)
    }

    suspend fun deleteAchievement(achievement: AchievementEntity) {
        dao.deleteAchievement(achievement)
    }
}
