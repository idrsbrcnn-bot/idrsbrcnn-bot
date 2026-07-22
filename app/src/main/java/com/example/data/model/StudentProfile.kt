package com.example.data.model

data class StudentProfile(
    val name: String = "Buğlem",
    val grade: String = "8. Sınıf - LGS Hazırlık",
    val targetSchool: String = "Galatasaray Lisesi",
    val dailyTargetHours: Double = 3.5,
    val streakDays: Int = 12,
    val totalStudyMinutes: Int = 1420,
    val completedTasksCount: Int = 48,
    val xpPoints: Int = 2450,
    val email: String = "buglem@akademi.ai",
    val isFirebaseSynced: Boolean = false
)
