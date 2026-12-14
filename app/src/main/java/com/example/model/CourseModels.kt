package com.example.model

import androidx.annotation.DrawableRes

enum class CourseCategory(val label: String) {
    ALL("All"),
    MOBILE_DEV("Mobile Dev"),
    UI_DESIGN("UI/UX Design"),
    AI_DATA("AI & Data"),
    PRODUCT("Product")
}

enum class CourseLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class LessonType(val label: String) {
    VIDEO("Video Lesson"),
    READING("Deep Read"),
    LAB("Hands-on Lab")
}

data class Lesson(
    val id: String,
    val title: String,
    val type: LessonType,
    val durationMinutes: Int,
    val summary: String,
    val keyTakeaways: List<String>,
    val articleBody: String,
    val practicePrompt: String
)

data class CourseModule(
    val id: String,
    val title: String,
    val lessons: List<Lesson>
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class CourseArtworkKind {
    HERO_STUDIO,
    CODE_WIREFRAMES,
    DESIGN_SCULPTURE,
    PRODUCT_GEOMETRY
}

data class Course(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: CourseCategory,
    val level: CourseLevel,
    val mentorName: String,
    val mentorRole: String,
    val rating: Double,
    val learnerCount: String,
    val totalHours: String,
    val artworkKind: CourseArtworkKind,
    @DrawableRes val coverResId: Int?,
    val modules: List<CourseModule>,
    val quiz: List<QuizQuestion>,
    val skillsCovered: List<String>
) {
    val allLessons: List<Lesson>
        get() = modules.flatMap { it.lessons }

    val totalLessonsCount: Int
        get() = allLessons.size
}
