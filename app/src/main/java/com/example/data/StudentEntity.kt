package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: String,
    val name: String,
    val gradeLevel: String, // e.g. "Grade 10", "Grade 11", "Grade 12"
    val section: String, // e.g. "A", "B", "C"
    val attendancePct: Double, // 0 - 100
    val studyHoursPerWeek: Double, // 0 - 35
    val midtermScore: Double, // 0 - 100
    val assignmentScore: Double, // 0 - 100
    val quizScore: Double, // 0 - 100
    val mathScore: Double, // 0 - 100
    val scienceScore: Double, // 0 - 100
    val englishScore: Double, // 0 - 100
    val historyScore: Double, // 0 - 100
    val extracurricularLevel: String, // "Low", "Medium", "High"
    val parentalEducation: String, // "High School", "Some College", "Bachelor's", "Master's/PhD"
    val socioEconomicStatus: String, // "Low", "Middle", "High"
    val internetAccess: Boolean,
    val previousTermGpa: Double, // 0.0 - 4.0
    val notes: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)
