package com.example.data.model

data class SampleQuestion(
    val id: Int,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

data class SubjectTopic(
    val id: String,
    val subjectName: String,
    val topicName: String,
    val isCompleted: Boolean = false,
    val progressPercentage: Int = 0,
    val summaryNotes: String,
    val sampleQuestions: List<SampleQuestion> = emptyList()
)
