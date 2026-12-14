package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CourseCatalog
import com.example.data.LearningRepository
import com.example.data.authStateFlow
import com.example.data.signOut
import com.example.model.UiState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.LessonPlayerScreen
import com.example.ui.screens.MyLearningScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.SkilloraTheme
import com.example.ui.viewmodel.LearningViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_DISCOVER = "discover"
const val ROUTE_MY_LEARNING = "my_learning"
const val ROUTE_SAVED = "saved"
const val ROUTE_PROFILE = "profile"
const val ROUTE_COURSE_DETAIL = "course/{courseId}"
const val ROUTE_LESSON_PLAYER = "course/{courseId}/lesson/{lessonId}"
const val ROUTE_QUIZ = "course/{courseId}/quiz"

private data class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelTabs = listOf(
    TopLevelTab(
        route = ROUTE_DISCOVER,
        labelRes = R.string.nav_discover,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_discover"
    ),
    TopLevelTab(
        route = ROUTE_MY_LEARNING,
        labelRes = R.string.nav_my_learning,
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_my_learning"
    ),
    TopLevelTab(
        route = ROUTE_SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_saved"
    ),
    TopLevelTab(
        route = ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkilloraTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: "Learner"
        val email = user.email ?: ""
        key(uid) {
            SkilloraMainShell(
                currentUserId = uid,
                displayName = displayName,
                email = email
            )
        }
    }
}

@Composable
private fun SkilloraMainShell(
    currentUserId: String,
    displayName: String,
    email: String
) {
    val viewModel: LearningViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LearningViewModel(
                    repository = LearningRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialEmail = email
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val filteredCourses by viewModel.filteredCourses.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelTabs.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openCourseDetail: (String) -> Unit = { courseId ->
        navController.navigate("course/${Uri.encode(courseId)}")
    }

    val openLessonPlayer: (String, String) -> Unit = { courseId, lessonId ->
        CourseCatalog.findCourse(courseId)?.let { course ->
            viewModel.recordLessonVisit(course, lessonId)
        }
        navController.navigate("course/${Uri.encode(courseId)}/lesson/${Uri.encode(lessonId)}")
    }

    val openQuiz: (String) -> Unit = { courseId ->
        navController.navigate("course/${Uri.encode(courseId)}/quiz")
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = if (showTopLevelNav) {
                WindowInsets.safeDrawing
            } else {
                WindowInsets(0, 0, 0, 0)
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(id = tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(id = tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(id = tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(id = tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_DISCOVER,
                    modifier = Modifier.weight(1f),
                    enterTransition = { EnterTransition.None },
                    exitTransition = { ExitTransition.None }
                ) {
                    composable(ROUTE_DISCOVER) {
                        DiscoverScreen(
                            dashboardState = dashboardState,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            filteredCourses = filteredCourses,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::selectCategory,
                            onCourseClick = { course -> openCourseDetail(course.id) },
                            onResumeCourse = { course, lessonId ->
                                openLessonPlayer(course.id, lessonId)
                            },
                            onToggleBookmark = viewModel::toggleBookmark
                        )
                    }

                    composable(ROUTE_MY_LEARNING) {
                        MyLearningScreen(
                            dashboardState = dashboardState,
                            onExploreCourses = { navigateToTab(ROUTE_DISCOVER) },
                            onOpenCourse = { course -> openCourseDetail(course.id) },
                            onResumeLesson = { course, lessonId ->
                                openLessonPlayer(course.id, lessonId)
                            },
                            onTakeQuiz = { course -> openQuiz(course.id) },
                            onUpdateNote = { course, lesson, note, newContent ->
                                viewModel.saveNote(course, lesson, newContent, note.id)
                            },
                            onDeleteNote = viewModel::deleteNote
                        )
                    }

                    composable(ROUTE_SAVED) {
                        SavedScreen(
                            dashboardState = dashboardState,
                            onExploreCourses = { navigateToTab(ROUTE_DISCOVER) },
                            onCourseClick = { course -> openCourseDetail(course.id) },
                            onToggleBookmark = viewModel::toggleBookmark
                        )
                    }

                    composable(ROUTE_PROFILE) {
                        ProfileScreen(
                            dashboardState = dashboardState,
                            fallbackName = displayName,
                            fallbackEmail = email,
                            onUpdateDailyGoal = viewModel::updateDailyGoal,
                            onSignOutClick = {
                                signOut(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }

                    composable(
                        route = ROUTE_COURSE_DETAIL,
                        arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
                        val course = CourseCatalog.findCourse(courseId)
                        if (course != null) {
                            val data = (dashboardState as? UiState.Success)?.data
                            val enrollment = data?.enrollmentsByCourseId?.get(course.id)
                            val isBookmarked = data?.bookmarkedCourseIds?.contains(course.id) == true
                            CourseDetailScreen(
                                course = course,
                                enrollment = enrollment,
                                isBookmarked = isBookmarked,
                                onBackClick = { navController.popBackStack() },
                                onToggleBookmark = { viewModel.toggleBookmark(course.id, isBookmarked) },
                                onEnrollClick = { viewModel.enroll(course) },
                                onOpenLesson = { lesson -> openLessonPlayer(course.id, lesson.id) },
                                onStartQuiz = { openQuiz(course.id) }
                            )
                        }
                    }

                    composable(
                        route = ROUTE_LESSON_PLAYER,
                        arguments = listOf(
                            navArgument("courseId") { type = NavType.StringType },
                            navArgument("lessonId") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
                        val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
                        val course = CourseCatalog.findCourse(courseId)
                        val lesson = CourseCatalog.findLesson(courseId, lessonId)
                        if (course != null && lesson != null) {
                            val data = (dashboardState as? UiState.Success)?.data
                            val enrollment = data?.enrollmentsByCourseId?.get(course.id)
                            val lessonNotes = data?.notes?.filter {
                                it.courseId == course.id && it.lessonId == lesson.id
                            } ?: emptyList()

                            LessonPlayerScreen(
                                course = course,
                                lesson = lesson,
                                enrollment = enrollment,
                                lessonNotes = lessonNotes,
                                onBackClick = { navController.popBackStack() },
                                onToggleComplete = {
                                    viewModel.toggleLessonComplete(course, lesson, enrollment)
                                },
                                onNavigateLesson = { targetLesson ->
                                    viewModel.recordLessonVisit(course, targetLesson.id)
                                    navController.navigate(
                                        "course/${Uri.encode(course.id)}/lesson/${Uri.encode(targetLesson.id)}"
                                    ) {
                                        popUpTo(ROUTE_LESSON_PLAYER) { inclusive = true }
                                    }
                                },
                                onStartQuiz = { openQuiz(course.id) },
                                onSaveNote = { content, onSaved ->
                                    viewModel.saveNote(course, lesson, content, null, onSaved)
                                },
                                onDeleteNote = viewModel::deleteNote
                            )
                        }
                    }

                    composable(
                        route = ROUTE_QUIZ,
                        arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
                        val course = CourseCatalog.findCourse(courseId)
                        if (course != null) {
                            val data = (dashboardState as? UiState.Success)?.data
                            val enrollment = data?.enrollmentsByCourseId?.get(course.id)
                            QuizScreen(
                                course = course,
                                onBackClick = { navController.popBackStack() },
                                onQuizCompleted = { scorePercent ->
                                    viewModel.submitQuizScore(course, scorePercent, enrollment)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
