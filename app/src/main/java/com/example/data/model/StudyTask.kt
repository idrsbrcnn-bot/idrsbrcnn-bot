package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String, // Matematik, Türkçe, Fen Bilimleri, Sosyal Bilgiler, İngilizce, Din Kültürü
    val title: String,
    val description: String = "",
    val durationMinutes: Int = 25,
    val isCompleted: Boolean = false,
    val date: String, // YYYY-MM-DD
    val priority: String = "Orta" // Yüksek, Orta, Düşük
)
