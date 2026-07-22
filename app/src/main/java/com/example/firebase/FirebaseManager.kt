package com.example.firebase

import android.util.Log
import com.example.data.model.StudentProfile
import com.example.data.model.StudyTask
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FirebaseManager {
    private const val TAG = "FirebaseManager"

    private val _isFirebaseConfigured = MutableStateFlow(false)
    val isFirebaseConfigured: StateFlow<Boolean> = _isFirebaseConfigured.asStateFlow()

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    init {
        try {
            val auth = FirebaseAuth.getInstance()
            val user = auth.currentUser
            _currentUserId.value = user?.uid
            _isFirebaseConfigured.value = true
            Log.d(TAG, "Firebase initialized successfully. User: ${user?.email ?: "Guest"}")
        } catch (e: Exception) {
            _isFirebaseConfigured.value = false
            Log.w(TAG, "Firebase configuration unavailable or google-services.json not provided. Running in local mode.")
        }
    }

    fun signInStudent(
        email: String,
        pass: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (!_isFirebaseConfigured.value) {
            onSuccess("local_guest_uid_buglem")
            return
        }

        try {
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: "uid_buglem"
                    _currentUserId.value = uid
                    onSuccess(uid)
                }
                .addOnFailureListener { exception ->
                    onError(exception.localizedMessage ?: "Giriş başarısız oldu")
                }
        } catch (e: Exception) {
            onSuccess("local_guest_uid_buglem")
        }
    }

    fun syncStudentProfileToCloud(profile: StudentProfile, onComplete: (Boolean) -> Unit) {
        if (!_isFirebaseConfigured.value) {
            onComplete(true)
            return
        }

        try {
            val uid = _currentUserId.value ?: "guest_buglem"
            val db = FirebaseFirestore.getInstance()
            val data = mapOf(
                "name" to profile.name,
                "grade" to profile.grade,
                "targetSchool" to profile.targetSchool,
                "streakDays" to profile.streakDays,
                "xpPoints" to profile.xpPoints,
                "completedTasksCount" to profile.completedTasksCount,
                "lastUpdated" to System.currentTimeMillis()
            )

            db.collection("students").document(uid).set(data)
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(false) }
        } catch (e: Exception) {
            onComplete(false)
        }
    }
}
