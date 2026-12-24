
package com.skillpocket.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val fullName: String = "",
    val headline: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val website: String = "",
    val summary: String = "",
    val avatarPath: String? = null
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String = "",
    val category: String = "",
    val levelPercent: Int = 0
)

@Entity(tableName = "experiences")
data class ExperienceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val role: String = "",
    val company: String = "",
    val period: String = "",
    val description: String = ""
)

@Entity(tableName = "education")
data class EducationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val degree: String = "",
    val institution: String = "",
    val period: String = "",
    val grade: String = ""
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val role: String = "",
    val summary: String = "",
    val techStack: String = "",
    val link: String = "",
    val highlights: String = "",
    val imagePath: String? = null
)

@Entity(tableName = "certificates")
data class CertificateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val issuer: String = "",
    val year: String = "",
    val credentialId: String = ""
)

@Entity(tableName = "languages")
data class LanguageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val language: String = "",
    val proficiency: String = ""
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val year: String = "",
    val details: String = ""
)
