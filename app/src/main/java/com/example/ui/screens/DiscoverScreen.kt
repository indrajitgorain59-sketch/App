package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseCatalog
import com.example.model.Course
import com.example.model.CourseCategory
import com.example.model.UiState
import com.example.ui.components.ContinueLearningCard
import com.example.ui.components.CourseCatalogCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.viewmodel.LearningDashboardData

@Composable
fun DiscoverScreen(
    dashboardState: UiState<LearningDashboardData>,
    searchQuery: String,
    selectedCategory: CourseCategory,
    filteredCourses: List<Course>,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (CourseCategory) -> Unit,
    onCourseClick: (Course) -> Unit,
    onResumeCourse: (Course, String) -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val dashboard = (dashboardState as? UiState.Success)?.data
    val firstName = dashboard?.profile?.displayName
        ?.trim()
        ?.split(" ")
        ?.firstOrNull()
        ?.takeIf { it.isNotEmpty() }
        ?: "Learner"
    val streakDays = dashboard?.profile?.streakDays ?: 1L
    val enrollmentsMap = dashboard?.enrollmentsByCourseId ?: emptyMap()
    val bookmarkedIds = dashboard?.bookmarkedCourseIds ?: emptySet()

    val activeEnrollmentCourse = enrollmentsMap.values
        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
        .firstOrNull { it.progressPercent < 100L }
        ?.let { enrollment ->
            CourseCatalog.findCourse(enrollment.courseId)?.let { it to enrollment }
        }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Greeting & Streak Pill
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome back, $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = R.string.tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = "Learning streak",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${streakDays}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Search Input
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_courses_input"),
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.search_courses_hint),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            // Category Filter Chips
            item(key = "categories") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CourseCategory.entries, key = { it.name }) { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { onCategorySelected(category) },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("category_chip_${category.name}"),
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            // Continue Learning Spotlight if active
            if (activeEnrollmentCourse != null && searchQuery.isBlank() && selectedCategory == CourseCategory.ALL) {
                val (course, enrollment) = activeEnrollmentCourse
                item(key = "continue_learning") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(id = R.string.continue_learning),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        ContinueLearningCard(
                            course = course,
                            enrollment = enrollment,
                            onResumeClick = {
                                val targetLessonId = enrollment.lastLessonId.ifBlank {
                                    course.allLessons.firstOrNull()?.id ?: ""
                                }
                                onResumeCourse(course, targetLessonId)
                            }
                        )
                    }
                }
            }

            // Featured Editorial Hero Card when browsing default view
            if (searchQuery.isBlank() && selectedCategory == CourseCategory.ALL) {
                val spotlightCourse = CourseCatalog.courses.first()
                item(key = "featured_hero") {
                    FeaturedStudioHeroBanner(
                        course = spotlightCourse,
                        onExploreClick = { onCourseClick(spotlightCourse) }
                    )
                }
            }

            // Catalog Section Title
            item(key = "catalog_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == CourseCategory.ALL) {
                            stringResource(id = R.string.all_courses)
                        } else {
                            "${selectedCategory.label} Courses"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${filteredCourses.size} available",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (filteredCourses.isEmpty()) {
                item(key = "empty_search") {
                    EmptyStateCard(
                        icon = Icons.Outlined.SearchOff,
                        title = "No matching courses",
                        subtitle = "Try another keyword or switch back to All categories.",
                        actionLabel = "Reset Filters",
                        onActionClick = {
                            onSearchQueryChange("")
                            onCategorySelected(CourseCategory.ALL)
                        }
                    )
                }
            } else if (isWide) {
                val rows = filteredCourses.chunked(2)
                items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        pair.forEach { course ->
                            CourseCatalogCard(
                                course = course,
                                enrollment = enrollmentsMap[course.id],
                                isBookmarked = course.id in bookmarkedIds,
                                onCourseClick = { onCourseClick(course) },
                                onToggleBookmark = {
                                    onToggleBookmark(course.id, course.id in bookmarkedIds)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filteredCourses, key = { it.id }) { course ->
                    CourseCatalogCard(
                        course = course,
                        enrollment = enrollmentsMap[course.id],
                        isBookmarked = course.id in bookmarkedIds,
                        onCourseClick = { onCourseClick(course) },
                        onToggleBookmark = {
                            onToggleBookmark(course.id, course.id in bookmarkedIds)
                        }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun FeaturedStudioHeroBanner(
    course: Course,
    onExploreClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onExploreClick)
            .testTag("featured_hero_card"),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_learning_1797227156633),
                contentDescription = "Featured course spotlight",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0A1D22).copy(alpha = 0.90f),
                                Color(0xFF0A1D22).copy(alpha = 0.52f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(20.dp)
                    .fillMaxWidth(0.75f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = "EDITOR'S PICK",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "${course.totalHours} • ${course.totalLessonsCount} studio lessons",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}
