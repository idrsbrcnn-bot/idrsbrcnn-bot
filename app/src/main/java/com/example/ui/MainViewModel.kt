package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Badge
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.example.data.model.SubjectTopic
import com.example.data.repository.StudyRepository
import com.example.firebase.FirebaseManager
import com.example.notification.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(application)

    val studentProfile: StateFlow<StudentProfile> = repository.studentProfile
    val isDarkMode: StateFlow<Boolean> = repository.isDarkMode

    val allTasks: StateFlow<List<StudyTask>> = repository.allTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected screen route
    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    // Selected Subject for detail screen
    private val _selectedSubject = MutableStateFlow("Matematik")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    // Selected Topic for detail view
    private val _selectedTopic = MutableStateFlow<SubjectTopic?>(null)
    val selectedTopic: StateFlow<SubjectTopic?> = _selectedTopic.asStateFlow()

    // AI Tutor query & response state
    private val _aiQueryText = MutableStateFlow("")
    val aiQueryText: StateFlow<String> = _aiQueryText.asStateFlow()

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _isAILoading = MutableStateFlow(false)
    val isAILoading: StateFlow<Boolean> = _isAILoading.asStateFlow()

    // Pomodoro Timer State
    private val _pomodoroTimerSeconds = MutableStateFlow(25 * 60)
    val pomodoroTimerSeconds: StateFlow<Int> = _pomodoroTimerSeconds.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning: StateFlow<Boolean> = _isPomodoroRunning.asStateFlow()

    private val _isBreakMode = MutableStateFlow(false)
    val isBreakMode: StateFlow<Boolean> = _isBreakMode.asStateFlow()

    private var pomodoroJob: Job? = null

    init {
        // Populate initial default study tasks if empty
        viewModelScope.launch {
            allTasks.collect { tasks ->
                if (tasks.isEmpty()) {
                    val today = repository.getTodayDateString()
                    repository.insertTask(StudyTask(subjectName = "Matematik", title = "Çarpanlar ve Katlar LGS Testi", description = "20 Yeni Nesil Soru Çözümü", durationMinutes = 30, date = today, priority = "Yüksek"))
                    repository.insertTask(StudyTask(subjectName = "Türkçe", title = "Fiilimsiler Konu Özeti & Paragraf", description = "15 Paragraf Sorusu ve Notlar", durationMinutes = 25, date = today, priority = "Yüksek"))
                    repository.insertTask(StudyTask(subjectName = "Fen Bilimleri", title = "DNA ve Genetik Kod Flashcard", description = "Nükleotid Eşleşme Alıştırması", durationMinutes = 20, date = today, priority = "Orta"))
                    repository.insertTask(StudyTask(subjectName = "İngilizce", title = "Unit 1 Friendship Vocabulary", description = "Kelime Ezberleme ve Dinleme", durationMinutes = 15, date = today, priority = "Düşük"))
                }
            }
        }
    }

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    fun selectSubject(subjectName: String) {
        _selectedSubject.value = subjectName
        val topics = repository.getTopicsForSubject(subjectName)
        if (topics.isNotEmpty()) {
            _selectedTopic.value = topics.first()
        }
        _currentScreen.value = "subject_detail"
    }

    fun selectTopic(topic: SubjectTopic) {
        _selectedTopic.value = topic
        _aiResponse.value = null
    }

    fun getTopicsForCurrentSubject(): List<SubjectTopic> {
        return repository.getTopicsForSubject(_selectedSubject.value)
    }

    fun getBadges(): List<Badge> {
        return repository.getBadges()
    }

    fun toggleDarkMode() {
        repository.toggleDarkMode()
    }

    fun updateStudentProfile(name: String, grade: String, targetSchool: String, dailyHours: Double) {
        repository.updateProfile(name, grade, targetSchool, dailyHours)
        FirebaseManager.syncStudentProfileToCloud(studentProfile.value) { success ->
            if (success) {
                NotificationHelper.sendImmediateNotification(
                    getApplication(),
                    "Profil Güncellendi ✨",
                    "Buğlem, yeni hedeflerin başarıyla kaydedildi!"
                )
            }
        }
    }

    fun addTask(subjectName: String, title: String, description: String, durationMinutes: Int, priority: String) {
        viewModelScope.launch {
            val task = StudyTask(
                subjectName = subjectName,
                title = title,
                description = description,
                durationMinutes = durationMinutes,
                date = repository.getTodayDateString(),
                priority = priority
            )
            repository.insertTask(task)
        }
    }

    fun toggleTaskCompletion(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(task: StudyTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Pomodoro timer handlers
    fun startPomodoro() {
        if (_isPomodoroRunning.value) return
        _isPomodoroRunning.value = true
        pomodoroJob = viewModelScope.launch {
            while (_isPomodoroRunning.value && _pomodoroTimerSeconds.value > 0) {
                delay(1000L)
                _pomodoroTimerSeconds.value -= 1
            }
            if (_pomodoroTimerSeconds.value <= 0) {
                _isPomodoroRunning.value = false
                if (!_isBreakMode.value) {
                    NotificationHelper.sendImmediateNotification(
                        getApplication(),
                        "Çalışma Oturumu Tamamlandı! 🎉",
                        "Tebrikler Buğlem! 25 dakikalık odaklanma süresi bitti. 5 dakika mola zamanı!"
                    )
                    _isBreakMode.value = true
                    _pomodoroTimerSeconds.value = 5 * 60
                } else {
                    NotificationHelper.sendImmediateNotification(
                        getApplication(),
                        "Mola Bitti! 💪",
                        "Harika dinlendin. Şimdi tekrar yeni bir verimli çalışma seansına başlayalım!"
                    )
                    _isBreakMode.value = false
                    _pomodoroTimerSeconds.value = 25 * 60
                }
            }
        }
    }

    fun pausePomodoro() {
        _isPomodoroRunning.value = false
        pomodoroJob?.cancel()
    }

    fun resetPomodoro() {
        pausePomodoro()
        _isBreakMode.value = false
        _pomodoroTimerSeconds.value = 25 * 60
    }

    // AI Tutor Query Execution
    fun setAIQueryText(text: String) {
        _aiQueryText.value = text
    }

    fun askAITutor() {
        val query = _aiQueryText.value.ifBlank { "Bu konudaki püf noktaları özetler misin?" }
        val subject = _selectedSubject.value
        val topicName = _selectedTopic.value?.topicName ?: "Genel Konu"

        _isAILoading.value = true
        viewModelScope.launch {
            val response = repository.askAITutor(subject, topicName, query)
            _aiResponse.value = response
            _isAILoading.value = false
        }
    }

    // Notification Test Trigger
    fun sendTestNotification() {
        NotificationHelper.sendImmediateNotification(
            getApplication(),
            "Buğlem AI Akademi Reminders 🔔",
            "Bugünkü 3.5 saatlik çalışma hedefine ulaşmak için 2 dersin kaldı. Harika gidiyorsun!"
        )
    }
}
