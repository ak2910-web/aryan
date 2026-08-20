package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "interventions")
data class InterventionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: String,
    val studentName: String,
    val date: Long = System.currentTimeMillis(),
    val actionType: String, // "Attendance Mentoring", "Tutoring Program", "Study Plan Restructure", "Parent Conference", "Counseling Session"
    val status: String, // "Planned", "In Progress", "Completed", "Under Review"
    val notes: String,
    val priority: String = "High", // "High", "Medium", "Low"
    val assignedStaff: String = "Academic Advisor"
)
