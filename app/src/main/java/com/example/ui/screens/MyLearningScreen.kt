package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseCatalog
import com.example.model.Course
import com.example.model.CourseEnrollment
import com.example.model.Lesson
import com.example.model.StudyNote
import com.example.model.UiState
import com.example.ui.components.CourseCoverArt
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.LearningDashboardData

@Composable
fun MyLearningScreen(
    dashboardState: UiState<LearningDashboardData>,
    onExploreCourses: () -> Unit,
    onOpenCourse: (Course) -> Unit,
    onResumeLesson: (Course, String) -> Unit,
    onTakeQuiz: (Course) -> Unit,
    onUpdateNote: (Course, Lesson, StudyNote, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }
    var editedContent by remember { mutableStateOf("") }

    when (dashboardState) {
        is UiState.Loading -> {
            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Syncing your learning desk…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        is UiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Outlined.School,
                    title = "Couldn't load your courses",
                    subtitle = dashboardState.message
                )
            }
        }

        is UiState.Success -> {
            val data = dashboardState.data
            val enrollments = data.enrollmentsByCourseId.values
                .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            val completedLessonsTotal = enrollments.sumOf { it.completedLessonIds.size }
            val bestQuizAvg = enrollments
                .filter { it.quizAttempts > 0L }
                .map { it.quizBestScore }
                .takeIf { it.isNotEmpty() }
                ?.average()
                ?.toInt()

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "title") {
                    Text(
                        text = stringResource(id = R.string.nav_my_learning),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Overview Stats Row
                item(key = "stats_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LearningStatPill(
                            label = "Courses",
                            value = "${enrollments.size}",
                            modifier = Modifier.weight(1f)
                        )
                        LearningStatPill(
                            label = "Lessons Done",
                            value = "$completedLessonsTotal",
                            modifier = Modifier.weight(1f)
                        )
                        LearningStatPill(
                            label = "Avg Quiz",
                            value = if (bestQuizAvg != null) "$bestQuizAvg%" else "—",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Segmented Switcher: Enrolled Courses | Study Notes
                item(key = "tab_switcher") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("tab_enrolled_courses")
                        ) {
                            Text("Courses (${enrollments.size})")
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("tab_study_notes")
                        ) {
                            Text("Notes (${data.notes.size})")
                        }
                    }
                }

                if (selectedTab == 0) {
                    if (enrollments.isEmpty()) {
                        item(key = "empty_enrolled") {
                            EmptyStateCard(
                                icon = Icons.Outlined.School,
                                title = stringResource(id = R.string.empty_enrolled_title),
                                subtitle = stringResource(id = R.string.empty_enrolled_subtitle),
                                actionLabel = "Browse Courses",
                                onActionClick = onExploreCourses
                            )
                        }
                    } else {
                        items(enrollments, key = { it.courseId }) { enrollment ->
                            val course = CourseCatalog.findCourse(enrollment.courseId)
                            if (course != null) {
                                EnrolledCourseCard(
                                    course = course,
                                    enrollment = enrollment,
                                    onOpenCourse = { onOpenCourse(course) },
                                    onResumeClick = {
                                        val nextLessonId = course.allLessons
                                            .firstOrNull { it.id !in enrollment.completedLessonIds }
                                            ?.id
                                            ?: enrollment.lastLessonId.ifBlank {
                                                course.allLessons.firstOrNull()?.id ?: ""
                                            }
                                        onResumeLesson(course, nextLessonId)
                                    },
                                    onQuizClick = { onTakeQuiz(course) }
                                )
                            }
                        }
                    }
                } else {
                    if (data.notes.isEmpty()) {
                        item(key = "empty_notes") {
                            EmptyStateCard(
                                icon = Icons.Outlined.Description,
                                title = stringResource(id = R.string.empty_notes_title),
                                subtitle = stringResource(id = R.string.empty_notes_subtitle),
                                actionLabel = "Explore Lessons",
                                onActionClick = onExploreCourses
                            )
                        }
                    } else {
                        items(data.notes, key = { it.id }) { note ->
                            StudyNoteCard(
                                note = note,
                                onEditClick = {
                                    editingNote = note
                                    editedContent = note.content
                                },
                                onDeleteClick = { onDeleteNote(note.id) },
                                onOpenLesson = {
                                    CourseCatalog.findCourse(note.courseId)?.let { course ->
                                        onResumeLesson(course, note.lessonId)
                                    }
                                }
                            )
                        }
                    }
                }

                item(key = "spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    val activeEdit = editingNote
    if (activeEdit != null) {
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text("Edit Study Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${activeEdit.courseTitle} • ${activeEdit.lessonTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = editedContent,
                        onValueChange = { if (it.length <= 1000) editedContent = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        label = { Text("Note content") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val course = CourseCatalog.findCourse(activeEdit.courseId)
                        val lesson = CourseCatalog.findLesson(activeEdit.courseId, activeEdit.lessonId)
                        if (course != null && lesson != null && editedContent.isNotBlank()) {
                            onUpdateNote(course, lesson, activeEdit, editedContent)
                            editingNote = null
                        }
                    },
                    enabled = editedContent.trim().isNotEmpty()
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNote = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LearningStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EnrolledCourseCard(
    course: Course,
    enrollment: CourseEnrollment,
    onOpenCourse: () -> Unit,
    onResumeClick: () -> Unit,
    onQuizClick: () -> Unit
) {
    val isDone = enrollment.progressPercent >= 100L

    Card(
        onClick = onOpenCourse,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("enrolled_card_${course.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    CourseCoverArt(course = course, modifier = Modifier.fillMaxSize())
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = course.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Course completed",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${enrollment.completedLessonIds.size} of ${course.totalLessonsCount} lessons completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { (enrollment.progressPercent.toFloat() / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${enrollment.progressPercent}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (enrollment.quizAttempts > 0L) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "Best Quiz Score: ${enrollment.quizBestScore}% (${enrollment.quizAttempts} attempts)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onResumeClick,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoStories,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isDone) "Review" else "Resume")
                }

                OutlinedButton(
                    onClick = onQuizClick,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Quiz")
                }
            }
        }
    }
}

@Composable
private fun StudyNoteCard(
    note: StudyNote,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onOpenLesson: () -> Unit
) {
    Card(
        onClick = onOpenLesson,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.courseTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = note.lessonTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Edit note",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete note",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
