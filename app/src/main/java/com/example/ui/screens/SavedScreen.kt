package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseCatalog
import com.example.model.Course
import com.example.model.UiState
import com.example.ui.components.CourseCatalogCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.LearningDashboardData

@Composable
fun SavedScreen(
    dashboardState: UiState<LearningDashboardData>,
    onExploreCourses: () -> Unit,
    onCourseClick: (Course) -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    when (dashboardState) {
        is UiState.Loading -> {
            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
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
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "Couldn't load saved courses",
                    subtitle = dashboardState.message
                )
            }
        }

        is UiState.Success -> {
            val data = dashboardState.data
            val savedCourses = CourseCatalog.courses.filter { it.id in data.bookmarkedCourseIds }

            BoxWithConstraints(modifier = modifier.fillMaxSize()) {
                val isWide = maxWidth >= 680.dp

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.nav_saved),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${savedCourses.size} saved",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (savedCourses.isEmpty()) {
                        item(key = "empty") {
                            EmptyStateCard(
                                icon = Icons.Outlined.BookmarkBorder,
                                title = stringResource(id = R.string.empty_saved_title),
                                subtitle = stringResource(id = R.string.empty_saved_subtitle),
                                actionLabel = "Discover Courses",
                                onActionClick = onExploreCourses
                            )
                        }
                    } else if (isWide) {
                        val rows = savedCourses.chunked(2)
                        items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                pair.forEach { course ->
                                    CourseCatalogCard(
                                        course = course,
                                        enrollment = data.enrollmentsByCourseId[course.id],
                                        isBookmarked = true,
                                        onCourseClick = { onCourseClick(course) },
                                        onToggleBookmark = { onToggleBookmark(course.id, true) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        items(savedCourses, key = { it.id }) { course ->
                            CourseCatalogCard(
                                course = course,
                                enrollment = data.enrollmentsByCourseId[course.id],
                                isBookmarked = true,
                                onCourseClick = { onCourseClick(course) },
                                onToggleBookmark = { onToggleBookmark(course.id, true) }
                            )
                        }
                    }
                }
            }
        }
    }
}
