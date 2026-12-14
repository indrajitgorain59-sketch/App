package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CourseCatalog
import com.example.data.LearningRepository
import com.example.model.Course
import com.example.model.CourseBookmark
import com.example.model.CourseCategory
import com.example.model.CourseEnrollment
import com.example.model.Lesson
import com.example.model.StudyNote
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LearningDashboardData(
    val profile: UserProfile?,
    val enrollmentsByCourseId: Map<String, CourseEnrollment>,
    val bookmarkedCourseIds: Set<String>,
    val notes: List<StudyNote>
)

class LearningViewModel(
    private val repository: LearningRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(CourseCategory.ALL)
    val selectedCategory: StateFlow<CourseCategory> = _selectedCategory.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val dashboardState: StateFlow<UiState<LearningDashboardData>> = combine(
        repository.observeUserProfile(currentUserId),
        repository.observeEnrollments(currentUserId),
        repository.observeBookmarks(currentUserId),
        repository.observeNotes(currentUserId)
    ) { profile, enrollments, bookmarks, notes ->
        val sortedNotes = notes.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
        UiState.Success(
            LearningDashboardData(
                profile = profile,
                enrollmentsByCourseId = enrollments.associateBy { it.courseId },
                bookmarkedCourseIds = bookmarks.map { it.courseId }.toSet(),
                notes = sortedNotes
            )
        ) as UiState<LearningDashboardData>
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing learning data", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync your learning workspace"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val filteredCourses: StateFlow<List<Course>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, category ->
        val q = query.trim().lowercase()
        CourseCatalog.courses.filter { course ->
            val matchesCategory = category == CourseCategory.ALL || course.category == category
            val matchesQuery = q.isEmpty() ||
                course.title.lowercase().contains(q) ||
                course.subtitle.lowercase().contains(q) ||
                course.mentorName.lowercase().contains(q) ||
                course.skillsCovered.any { it.lowercase().contains(q) }
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CourseCatalog.courses
    )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName, initialEmail)
                .onFailure {
                    Log.w(TAG, "Unable to initialize user profile: ${it.localizedMessage}")
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: CourseCategory) {
        _selectedCategory.value = category
    }

    fun enroll(course: Course) {
        viewModelScope.launch {
            repository.enrollInCourse(currentUserId, course)
                .onSuccess {
                    _snackbarEvents.tryEmit("Enrolled in ${course.title}")
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Could not enroll right now. Please try again.")
                }
        }
    }

    fun toggleBookmark(courseId: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(currentUserId, courseId, currentlyBookmarked)
                .onSuccess { nowSaved ->
                    _snackbarEvents.tryEmit(if (nowSaved) "Saved to bookmarks" else "Removed from bookmarks")
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Could not update bookmark")
                }
        }
    }

    fun toggleLessonComplete(course: Course, lesson: Lesson, enrollment: CourseEnrollment?) {
        viewModelScope.launch {
            repository.toggleLessonCompletion(currentUserId, course, lesson, enrollment)
                .onSuccess { nowDone ->
                    _snackbarEvents.tryEmit(if (nowDone) "Lesson marked complete!" else "Lesson marked incomplete")
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Failed to update lesson progress")
                }
        }
    }

    fun recordLessonVisit(course: Course, lessonId: String) {
        viewModelScope.launch {
            repository.recordLastOpenedLesson(currentUserId, course, lessonId)
        }
    }

    fun submitQuizScore(course: Course, scorePercent: Int, enrollment: CourseEnrollment?) {
        viewModelScope.launch {
            repository.recordQuizScore(currentUserId, course, scorePercent, enrollment)
                .onSuccess {
                    _snackbarEvents.tryEmit("Quiz score saved: $scorePercent%")
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Could not save quiz score")
                }
        }
    }

    fun saveNote(
        course: Course,
        lesson: Lesson,
        content: String,
        existingNoteId: String? = null,
        onSaved: () -> Unit = {}
    ) {
        val trimmed = content.trim()
        if (trimmed.isEmpty() || trimmed.length > 1000) {
            _snackbarEvents.tryEmit("Note must be 1 to 1000 characters")
            return
        }
        viewModelScope.launch {
            repository.saveStudyNote(currentUserId, course, lesson, trimmed, existingNoteId)
                .onSuccess {
                    _snackbarEvents.tryEmit(if (existingNoteId == null) "Study note saved" else "Study note updated")
                    onSaved()
                }
                .onFailure {
                    _snackbarEvents.tryEmit("Failed to save study note")
                }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteStudyNote(currentUserId, noteId)
                .onSuccess { _snackbarEvents.tryEmit("Note deleted") }
                .onFailure { _snackbarEvents.tryEmit("Failed to delete note") }
        }
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyGoal(currentUserId, minutes)
                .onSuccess { _snackbarEvents.tryEmit("Daily goal updated to $minutes min") }
                .onFailure { _snackbarEvents.tryEmit("Could not update daily goal") }
        }
    }

    private companion object {
        const val TAG = "LearningVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
