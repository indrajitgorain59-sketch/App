package com.example.data

import com.example.R
import com.example.model.Course
import com.example.model.CourseArtworkKind
import com.example.model.CourseCategory
import com.example.model.CourseLevel
import com.example.model.CourseModule
import com.example.model.Lesson
import com.example.model.LessonType
import com.example.model.QuizQuestion

object CourseCatalog {

    val courses: List<Course> = listOf(
        Course(
            id = "kotlin_compose_mastery",
            title = "Jetpack Compose Mastery",
            subtitle = "Build fluid, adaptive Material 3 interfaces with state hoisting, custom layouts, and spring motion.",
            category = CourseCategory.MOBILE_DEV,
            level = CourseLevel.INTERMEDIATE,
            mentorName = "Ananya Verma",
            mentorRole = "Staff Android Engineer",
            rating = 4.9,
            learnerCount = "14.2k",
            totalHours = "12h 40m",
            artworkKind = CourseArtworkKind.CODE_WIREFRAMES,
            coverResId = R.drawable.img_course_code_1797227156935,
            skillsCovered = listOf("State Hoisting", "Material 3", "Custom Canvas", "Animations"),
            modules = listOf(
                CourseModule(
                    id = "kc_mod_1",
                    title = "Declarative Thinking & State",
                    lessons = listOf(
                        Lesson(
                            id = "kc_1",
                            title = "The Declarative UI Mental Model",
                            type = LessonType.VIDEO,
                            durationMinutes = 14,
                            summary = "Shift from imperative XML view mutation to immutable state-driven UI trees.",
                            keyTakeaways = listOf(
                                "UI is a pure function of state: UI = f(state).",
                                "Recomposition skips unchanged subtrees automatically.",
                                "Keep composables fast, side-effect free, and idempotent."
                            ),
                            articleBody = "In traditional View-based Android, screens evolve by mutating widgets in place—calling setText(), setVisibility(), or notifyDataSetChanged(). Over time, hidden state bugs emerge when two events update different widgets out of order.\n\nJetpack Compose replaces mutation with description. You declare what the interface should look like for a given UiState snapshot. When state updates via StateFlow, Compose intelligently recomposes only the functions whose inputs changed.",
                            practicePrompt = "Sketch a screen with Loading, Empty, and Loaded states as a single sealed interface instead of three separate boolean flags."
                        ),
                        Lesson(
                            id = "kc_2",
                            title = "Unidirectional Data Flow & Hoisting",
                            type = LessonType.READING,
                            durationMinutes = 18,
                            summary = "Structure ViewModel StateFlows and stateless child composables for effortless testing.",
                            keyTakeaways = listOf(
                                "State flows down; events flow up via lambda callbacks.",
                                "Hoist state to the lowest common ancestor that needs it.",
                                "Use collectAsStateWithLifecycle() to respect Android lifecycle."
                            ),
                            articleBody = "State hoisting moves internal remember state out of a composable into two parameters: value: T and onValueChange: (T) -> Unit. Doing this turns your components into predictable, reusable building blocks.\n\nIn MVVM, your ViewModel exposes an immutable StateFlow<UiState>. The screen route collects it with collectAsStateWithLifecycle() and passes plain values down to stateless cards, rows, and sheets.",
                            practicePrompt = "Refactor a search bar composable to accept query: String and onQueryChange: (String) -> Unit rather than holding its own MutableState."
                        ),
                        Lesson(
                            id = "kc_3",
                            title = "Side Effects & LaunchedEffect",
                            type = LessonType.LAB,
                            durationMinutes = 22,
                            summary = "Safely trigger one-shot snackbars, animations, and lifecycle-aware listeners.",
                            keyTakeaways = listOf(
                                "LaunchedEffect runs suspend work tied to composition keys.",
                                "DisposableEffect cleans up observers in onDispose.",
                                "rememberCoroutineScope binds coroutines to user interactions."
                            ),
                            articleBody = "Never launch network calls or show snackbars directly inside a composable body—recomposition can happen on every frame during animations! Instead, Compose provides dedicated effect APIs.\n\nUse LaunchedEffect(key) when work should run automatically when a key enters composition or changes. Use DisposableEffect when registering callbacks that require explicit removal.",
                            practicePrompt = "Implement a DisposableEffect that attaches a listener on enter and removes it cleanly in onDispose."
                        )
                    )
                ),
                CourseModule(
                    id = "kc_mod_2",
                    title = "Visual Polish & Motion",
                    lessons = listOf(
                        Lesson(
                            id = "kc_4",
                            title = "Expressive Material 3 Surfaces",
                            type = LessonType.VIDEO,
                            durationMinutes = 16,
                            summary = "Use tonal elevation, typography hierarchy, and edge-to-edge WindowInsets.",
                            keyTakeaways = listOf(
                                "Prefer tonal surface contrast over heavy drop shadows.",
                                "Call enableEdgeToEdge() and respect WindowInsets.",
                                "Pair a display font with a legible body font."
                            ),
                            articleBody = "Great Android UI feels spacious and calm. Instead of wrapping every item in heavy gray borders, separate sections with generous 16.dp–24.dp vertical breathing room and subtle surfaceContainer tiers.\n\nAlways handle status and navigation bar insets so scrollable lists glide cleanly behind translucent system bars without clipping interactive buttons.",
                            practicePrompt = "Audit your screen padding on an 8.dp grid and replace hardcoded colors with MaterialTheme.colorScheme tokens."
                        ),
                        Lesson(
                            id = "kc_5",
                            title = "Physics-Based Spring Animations",
                            type = LessonType.LAB,
                            durationMinutes = 24,
                            summary = "Craft responsive micro-interactions with animateFloatAsState and AnimatedContent.",
                            keyTakeaways = listOf(
                                "Springs feel natural because they preserve velocity on interruption.",
                                "Keep UI transitions snappy (150ms–300ms).",
                                "Use AnimatedVisibility for progressive disclosure."
                            ),
                            articleBody = "Unlike duration-based tween curves, spring animations react organically when a user interrupts a gesture mid-flight. Combining Spring.DampingRatioMediumBouncy with Spring.StiffnessMediumLow gives cards, progress rings, and tab pills tactile weight.",
                            practicePrompt = "Animate a course progress bar with animateFloatAsState(targetValue = progress, animationSpec = spring())."
                        )
                    )
                ),
                CourseModule(
                    id = "kc_mod_3",
                    title = "Adaptive Layouts & Performance",
                    lessons = listOf(
                        Lesson(
                            id = "kc_6",
                            title = "Foldables, Tablets & Lazy Grids",
                            type = LessonType.READING,
                            durationMinutes = 20,
                            summary = "Design responsive panes with BoxWithConstraints and stable LazyColumn keys.",
                            keyTakeaways = listOf(
                                "Always supply stable key = { it.id } to LazyColumn items.",
                                "Constrain reading line width with widthIn(max = 600.dp).",
                                "Avoid reading fixed screen pixel dimensions."
                            ),
                            articleBody = "Apps shine when they adapt fluidly from compact phones to wide tablets. Use BoxWithConstraints to switch between single-column feeds and two-column grids based on available container width.\n\nIn LazyColumn and LazyRow, providing unique item keys allows Compose to reuse slots and animate item additions without jitter.",
                            practicePrompt = "Add contentType and key lambdas to your catalog LazyColumn for smooth 120fps scrolling."
                        )
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "kc_q1",
                    question = "Which principle best describes state hoisting in Jetpack Compose?",
                    options = listOf(
                        "Storing all MutableState inside global singletons",
                        "Moving state up to a caller and passing value + event callbacks down",
                        "Mutating TextViews directly from background threads",
                        "Disabling recomposition on child composables"
                    ),
                    correctIndex = 1,
                    explanation = "State hoisting passes current state down and exposes event lambdas upward, making composables stateless and reusable."
                ),
                QuizQuestion(
                    id = "kc_q2",
                    question = "Why should LazyColumn items specify a unique `key`?",
                    options = listOf(
                        "It encrypts item data in memory",
                        "It forces every item to recompose on scroll",
                        "It preserves item state and enables smart diffing across list updates",
                        "It is required to use Material 3 Cards"
                    ),
                    correctIndex = 2,
                    explanation = "Stable keys let Compose track item identity across insertions, removals, and reordering."
                ),
                QuizQuestion(
                    id = "kc_q3",
                    question = "Which lifecycle-aware API should collect a ViewModel StateFlow in Compose?",
                    options = listOf(
                        "collectAsStateWithLifecycle()",
                        "runBlocking { flow.first() }",
                        "GlobalScope.launch",
                        "Thread.sleep()"
                    ),
                    correctIndex = 0,
                    explanation = "collectAsStateWithLifecycle() automatically pauses collection when the UI goes to the background, saving battery and preventing leaks."
                )
            )
        ),
        Course(
            id = "material_design_systems",
            title = "Material 3 & Design Systems",
            subtitle = "Architect scalable color tokens, editorial typography scales, and accessible component libraries.",
            category = CourseCategory.UI_DESIGN,
            level = CourseLevel.BEGINNER,
            mentorName = "Kabir Mehta",
            mentorRole = "Principal Product Designer",
            rating = 4.8,
            learnerCount = "9.8k",
            totalHours = "8h 20m",
            artworkKind = CourseArtworkKind.DESIGN_SCULPTURE,
            coverResId = R.drawable.img_course_design_1797227157138,
            skillsCovered = listOf("Color Tokens", "Typography", "Accessibility", "Component Specs"),
            modules = listOf(
                CourseModule(
                    id = "ds_mod_1",
                    title = "Foundations of Visual Hierarchy",
                    lessons = listOf(
                        Lesson(
                            id = "ds_1",
                            title = "Intentional Color Roles & Contrast",
                            type = LessonType.VIDEO,
                            durationMinutes = 15,
                            summary = "Build harmonious light and dark palettes that pass WCAG AA contrast effortlessly.",
                            keyTakeaways = listOf(
                                "Separate surface, container, and accent roles clearly.",
                                "Never rely on color alone to communicate status.",
                                "Test dark mode with muted, comfortable luminance levels."
                            ),
                            articleBody = "Color does more than decorate—it directs attention. A disciplined palette pairs neutral warm or cool surfaces (covering 80% of pixels) with one dominant primary brand color and one sharp secondary accent for calls to action.\n\nAlways pair semantic tokens (`primary` with `onPrimary`, `surfaceVariant` with `onSurfaceVariant`) so contrast remains crisp across themes.",
                            practicePrompt = "Pick one primary brand hue and verify its container pair has at least 4.5:1 text contrast."
                        ),
                        Lesson(
                            id = "ds_2",
                            title = "Editorial Typography & Rhythm",
                            type = LessonType.READING,
                            durationMinutes = 17,
                            summary = "Pair expressive geometric display headings with ultra-legible body copy.",
                            keyTakeaways = listOf(
                                "Limit type scales to 4–5 clear hierarchical steps.",
                                "Use 1.4x–1.5x line height for long-form lesson reading.",
                                "Respect sp units so user font-size preferences scale cleanly."
                            ),
                            articleBody = "Typography is 90% of a mobile interface. Giving headings a distinctive geometric sans or editorial serif while keeping body paragraphs in a calm, high-x-height typeface creates instant visual polish.\n\nWatch line length and letter spacing: tight tracking looks sharp on large headlines, while neutral or slightly open tracking aids small metadata labels.",
                            practicePrompt = "Build a Typography scale pairing Plus Jakarta Sans headings with Inter body text."
                        )
                    )
                ),
                CourseModule(
                    id = "ds_mod_2",
                    title = "Component Ergonomics & Spacing",
                    lessons = listOf(
                        Lesson(
                            id = "ds_3",
                            title = "The 8dp Spatial Grid & Touch Targets",
                            type = LessonType.LAB,
                            durationMinutes = 19,
                            summary = "Create balanced card padding, thumb-friendly 48dp hit targets, and breathing room.",
                            keyTakeaways = listOf(
                                "Keep every tappable target at least 48.dp x 48.dp.",
                                "Use 16.dp–20.dp internal card padding for calm density.",
                                "Group related metadata tightly; separate unrelated sections generously."
                            ),
                            articleBody = "Proximity communicates structure before a user reads a single word. Placing a mentor's name 4.dp below a course title binds them together, while a 24.dp gap separates the hero banner from the catalog grid.\n\nNever shrink icon buttons below 48.dp touch bounds—even if the visible icon glyph is 20.dp or 24.dp.",
                            practicePrompt = "Measure every clickable chip and icon button in your layout to ensure 48.dp minimum touch targets."
                        ),
                        Lesson(
                            id = "ds_4",
                            title = "Empty States, Feedback & Trust",
                            type = LessonType.READING,
                            durationMinutes = 14,
                            summary = "Turn blank screens and loading states into helpful, reassuring moments.",
                            keyTakeaways = listOf(
                                "Every empty list needs a clear illustration, headline, and next action.",
                                "Surface inline errors kindly with a retry option.",
                                "Give every tap immediate ripple or spring feedback."
                            ),
                            articleBody = "First-time users often meet empty states before they create data. A thoughtful empty state explains why the screen is empty and offers a direct path forward rather than showing a cold blank void.",
                            practicePrompt = "Design an encouraging empty state card for Saved Courses and Study Notes."
                        )
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ds_q1",
                    question = "What is the minimum recommended touch target size for interactive elements on Android?",
                    options = listOf("24dp x 24dp", "32dp x 32dp", "48dp x 48dp", "72dp x 72dp"),
                    correctIndex = 2,
                    explanation = "Android accessibility standards require at least 48dp x 48dp for reliable, frustration-free tapping."
                ),
                QuizQuestion(
                    id = "ds_q2",
                    question = "Why are semantic color tokens (like `onSurfaceVariant`) preferred over hardcoded hex colors in UI?",
                    options = listOf(
                        "They automatically adapt across light and dark themes with verified contrast",
                        "They reduce APK file size by 50%",
                        "They disable dynamic theming",
                        "They prevent Compose recomposition"
                    ),
                    correctIndex = 0,
                    explanation = "Semantic tokens keep light and dark themes cohesive and maintainable from a single Theme.kt file."
                ),
                QuizQuestion(
                    id = "ds_q3",
                    question = "What line-height ratio works best for comfortable long-form lesson reading?",
                    options = listOf("1.0x", "1.4x to 1.5x", "2.8x", "0.85x"),
                    correctIndex = 1,
                    explanation = "A 1.4x to 1.5x line-height ratio gives eyes clear horizontal tracking without feeling disconnected."
                )
            )
        ),
        Course(
            id = "applied_ai_engineering",
            title = "Applied AI & Prompt Architecture",
            subtitle = "Design reliable structured outputs, multimodal workflows, and evaluation loops for real products.",
            category = CourseCategory.AI_DATA,
            level = CourseLevel.INTERMEDIATE,
            mentorName = "Dr. Rhea Nair",
            mentorRole = "Lead AI Systems Architect",
            rating = 4.9,
            learnerCount = "18.5k",
            totalHours = "10h 15m",
            artworkKind = CourseArtworkKind.HERO_STUDIO,
            coverResId = R.drawable.img_hero_learning_1797227156633,
            skillsCovered = listOf("Structured JSON", "Evaluation", "Context Design", "Safety"),
            modules = listOf(
                CourseModule(
                    id = "ai_mod_1",
                    title = "Deterministic Prompt Design",
                    lessons = listOf(
                        Lesson(
                            id = "ai_1",
                            title = "Anatomy of a High-Signal System Prompt",
                            type = LessonType.VIDEO,
                            durationMinutes = 16,
                            summary = "Separate role, constraints, context, and output schema for repeatable model behavior.",
                            keyTakeaways = listOf(
                                "Explicit constraints outperform vague adjectives.",
                                "Define failure modes and fallback rules upfront.",
                                "Keep few-shot examples concise and representative."
                            ),
                            articleBody = "Production AI systems treat prompts like code—versioned, modular, and testable. Instead of writing one long paragraph, divide instructions into clear sections: Persona, Task Objective, Grounding Context, Guardrails, and Output Contract.\n\nWhen models know what NOT to invent when information is missing, hallucination rates drop dramatically.",
                            practicePrompt = "Write a prompt contract that requires citations from provided text and returns 'INSUFFICIENT_DATA' otherwise."
                        ),
                        Lesson(
                            id = "ai_2",
                            title = "Schema-First Structured Outputs",
                            type = LessonType.LAB,
                            durationMinutes = 21,
                            summary = "Enforce typed JSON schemas so mobile apps never crash on freeform text.",
                            keyTakeaways = listOf(
                                "Always validate parsed fields before updating UI state.",
                                "Prefer enums and bounded arrays over open-ended keys.",
                                "Handle partial or malformed responses gracefully."
                            ),
                            articleBody = "Apps thrive on predictable data structures. Using response schemas binds model output directly to strongly typed DTOs—powering quizzes, flashcards, and structured summaries without fragile regex parsing.",
                            practicePrompt = "Design a strict JSON schema for a 3-question quiz with question, 4 options, correctIndex, and explanation."
                        )
                    )
                ),
                CourseModule(
                    id = "ai_mod_2",
                    title = "Evaluation & Latency Optimization",
                    lessons = listOf(
                        Lesson(
                            id = "ai_3",
                            title = "Building Golden Evaluation Suites",
                            type = LessonType.READING,
                            durationMinutes = 18,
                            summary = "Measure accuracy, latency, and edge-case regressions before shipping prompt changes.",
                            keyTakeaways = listOf(
                                "Track 20–50 curated golden test cases from real usage.",
                                "Combine deterministic schema checks with rubric scoring.",
                                "Measure p95 latency alongside output quality."
                            ),
                            articleBody = "Never eyeball a single example and declare victory. A tiny wording change can fix one case while quietly breaking ten others. Automated evaluation sets give you confidence to iterate fast.",
                            practicePrompt = "Create 5 tricky edge-case inputs to test your summarizer against truncation and ambiguity."
                        )
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ai_q1",
                    question = "Why are structured JSON schemas crucial in production AI mobile apps?",
                    options = listOf(
                        "They eliminate the need for network connectivity",
                        "They guarantee predictable typed fields that UI components can safely render",
                        "They double the model's context window",
                        "They replace authentication"
                    ),
                    correctIndex = 1,
                    explanation = "Structured schemas prevent fragile string parsing and protect app stability."
                ),
                QuizQuestion(
                    id = "ai_q2",
                    question = "What is the purpose of a golden evaluation dataset?",
                    options = listOf(
                        "To catch regressions across diverse real-world inputs before shipping changes",
                        "To increase font contrast in dark mode",
                        "To store user passwords",
                        "To compress APK assets"
                    ),
                    correctIndex = 0,
                    explanation = "Golden datasets provide consistent benchmarks whenever prompts or models change."
                ),
                QuizQuestion(
                    id = "ai_q3",
                    question = "How can you reduce hallucinations when answering over user documents?",
                    options = listOf(
                        "Remove all constraints from the prompt",
                        "Instruct the model to ground answers strictly in context and allow an explicit 'not found' response",
                        "Set temperature to maximum",
                        "Ask the model to guess confidently"
                    ),
                    correctIndex = 1,
                    explanation = "Giving the model permission to say when evidence is absent prevents fabricated answers."
                )
            )
        ),
        Course(
            id = "product_strategy_analytics",
            title = "Product Strategy & Growth Loops",
            subtitle = "Turn user insights into retention habits, crisp roadmaps, and measurable product metrics.",
            category = CourseCategory.PRODUCT,
            level = CourseLevel.INTERMEDIATE,
            mentorName = "Vikram Malhotra",
            mentorRole = "VP of Product",
            rating = 4.7,
            learnerCount = "7.4k",
            totalHours = "7h 50m",
            artworkKind = CourseArtworkKind.PRODUCT_GEOMETRY,
            coverResId = null,
            skillsCovered = listOf("North Star Metrics", "Retention", "Prioritization", "Discovery"),
            modules = listOf(
                CourseModule(
                    id = "ps_mod_1",
                    title = "Finding Signal Over Noise",
                    lessons = listOf(
                        Lesson(
                            id = "ps_1",
                            title = "Designing Your North Star Metric",
                            type = LessonType.VIDEO,
                            durationMinutes = 15,
                            summary = "Align engineering, design, and growth around value delivered to learners.",
                            keyTakeaways = listOf(
                                "Vanity metrics (total downloads) mask churn.",
                                "A North Star captures recurring value exchange.",
                                "Pair your North Star with 2–3 guardrail metrics."
                            ),
                            articleBody = "Signups feel exciting, but completed outcomes build enduring products. For a learning app, 'weekly lessons completed with quiz mastery' reflects real learner transformation far better than raw app opens.\n\nPair every growth goal with a quality guardrail so teams never game metrics at the expense of user trust.",
                            practicePrompt = "Define one North Star metric and two quality guardrails for an online academy app."
                        ),
                        Lesson(
                            id = "ps_2",
                            title = "Habit Loops & Ethical Engagement",
                            type = LessonType.READING,
                            durationMinutes = 16,
                            summary = "Build intrinsic motivation through clarity, milestones, and achievable daily goals.",
                            keyTakeaways = listOf(
                                "Let learners choose realistic daily study goals (15–30 min).",
                                "Celebrate small wins like finishing a module or taking notes.",
                                "Avoid manipulative dark patterns."
                            ),
                            articleBody = "Sustainable learning happens in calm, consistent sessions—not stressful notification spam. Giving learners ownership of their daily minute target and visible progress rings builds genuine pride and momentum.",
                            practicePrompt = "Map the Trigger -> Action -> Reward -> Investment loop for a 15-minute daily study habit."
                        )
                    )
                ),
                CourseModule(
                    id = "ps_mod_2",
                    title = "Execution & Prioritization",
                    lessons = listOf(
                        Lesson(
                            id = "ps_3",
                            title = "RICE Scoring & Lean Experiments",
                            type = LessonType.LAB,
                            durationMinutes = 19,
                            summary = "Rank competing roadmap ideas objectively using Reach, Impact, Confidence, and Effort.",
                            keyTakeaways = listOf(
                                "Separate confidence from excitement.",
                                "Test risky assumptions with lightweight prototypes first.",
                                "Ship small increments and observe real cohort behavior."
                            ),
                            articleBody = "Every roadmap has ten times more ideas than engineering weeks. Scoring Reach, Impact, Confidence, and Effort forces honest trade-offs—often revealing small, high-confidence UX fixes that beat massive multi-month rewrites.",
                            practicePrompt = "Score 3 candidate features for your app using RICE and identify the highest-leverage bet."
                        )
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ps_q1",
                    question = "What makes a strong North Star metric?",
                    options = listOf(
                        "It tracks only ad impressions",
                        "It measures recurring core value delivered to users",
                        "It never changes regardless of product stage",
                        "It hides churn behind cumulative totals"
                    ),
                    correctIndex = 1,
                    explanation = "A North Star metric anchors teams on genuine, recurring customer value."
                ),
                QuizQuestion(
                    id = "ps_q2",
                    question = "In RICE prioritization, what does the 'C' stand for?",
                    options = listOf("Cost", "Confidence", "Complexity", "Conversion"),
                    correctIndex = 1,
                    explanation = "Confidence accounts for how much evidence supports your Reach and Impact estimates."
                ),
                QuizQuestion(
                    id = "ps_q3",
                    question = "Why pair a North Star metric with guardrail metrics?",
                    options = listOf(
                        "To slow down product releases",
                        "To ensure teams don't optimize engagement at the cost of quality or trust",
                        "To replace user interviews",
                        "To increase crash rates"
                    ),
                    correctIndex = 1,
                    explanation = "Guardrails keep quality, performance, and user satisfaction healthy while growing."
                )
            )
        ),
        Course(
            id = "android_architecture_coroutines",
            title = "Clean Architecture & Coroutines",
            subtitle = "Master structured concurrency, offline-first flows, and resilient repository patterns.",
            category = CourseCategory.MOBILE_DEV,
            level = CourseLevel.ADVANCED,
            mentorName = "Rohan Kulkarni",
            mentorRole = "Principal Mobile Architect",
            rating = 4.9,
            learnerCount = "11.1k",
            totalHours = "11h 10m",
            artworkKind = CourseArtworkKind.CODE_WIREFRAMES,
            coverResId = R.drawable.img_course_code_1797227156935,
            skillsCovered = listOf("Coroutines", "Flow", "Clean MVVM", "Error Handling"),
            modules = listOf(
                CourseModule(
                    id = "ca_mod_1",
                    title = "Structured Concurrency",
                    lessons = listOf(
                        Lesson(
                            id = "ca_1",
                            title = "Cancellation & Exception Propagation",
                            type = LessonType.VIDEO,
                            durationMinutes = 20,
                            summary = "Never swallow CancellationException when wrapping suspend repository calls.",
                            keyTakeaways = listOf(
                                "Always re-throw CancellationException before catching Exception.",
                                "Use NonCancellable only for critical cleanup like sign-out.",
                                "Prefer Result<T> for one-shot mutations."
                            ),
                            articleBody = "Catching broad Exception in Kotlin coroutines silently traps CancellationException, breaking structured concurrency and causing zombie work after screens close.\n\nMake it muscle memory: catch CancellationException -> throw e, then catch Exception -> handle gracefully and return Result.failure(e).",
                            practicePrompt = "Audit a repository write function to verify CancellationException is explicitly re-thrown."
                        ),
                        Lesson(
                            id = "ca_2",
                            title = "StateFlow & WhileSubscribed(5000)",
                            type = LessonType.READING,
                            durationMinutes = 17,
                            summary = "Survive configuration changes seamlessly without keeping listeners alive in background.",
                            keyTakeaways = listOf(
                                "SharingStarted.WhileSubscribed(5000L) bridges rotation gaps.",
                                "Keep upstream Flows cold until the UI subscribes.",
                                "Map errors to UiState.Error before stateIn()."
                            ),
                            articleBody = "When a user rotates their phone, Android briefly destroys and recreates the Activity. A 5-second stop timeout keeps your Firestore snapshot listener warm across rotation without wasting network reads when the user backgrounds the app.",
                            practicePrompt = "Convert a manual listener in a ViewModel into a cold Flow + stateIn(WhileSubscribed(5000))."
                        )
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ca_q1",
                    question = "What happens if a repository catches `Exception` without re-throwing `CancellationException`?",
                    options = listOf(
                        "The app compiles faster",
                        "Structured coroutine cancellation is swallowed, causing leaks or incorrect error states",
                        "Firestore switches to offline mode",
                        "ViewModel survives process death"
                    ),
                    correctIndex = 1,
                    explanation = "CancellationException signals cooperative coroutine cancellation and must always propagate."
                ),
                QuizQuestion(
                    id = "ca_q2",
                    question = "Why use `SharingStarted.WhileSubscribed(5000)` in a ViewModel?",
                    options = listOf(
                        "It delays app launch by 5 seconds",
                        "It keeps upstream flows active briefly across configuration changes while stopping when backgrounded",
                        "It caches images on disk",
                        "It disables dark theme"
                    ),
                    correctIndex = 1,
                    explanation = "The 5-second grace window avoids tearing down and restarting listeners during screen rotation."
                ),
                QuizQuestion(
                    id = "ca_q3",
                    question = "Where should authentication gating happen in a Firebase-backed Compose app?",
                    options = listOf(
                        "Inside each repository method using anonymous fallback",
                        "At the root navigation composable using reactive auth state and key(uid)",
                        "Inside strings.xml",
                        "Only inside unit tests"
                    ),
                    correctIndex = 1,
                    explanation = "Root auth gating ensures feature ViewModels and listeners are never created while unauthenticated."
                )
            )
        ),
        Course(
            id = "motion_ux_craft",
            title = "Micro-Interactions & Motion UX",
            subtitle = "Bring tactile clarity to mobile interfaces through choreography, transitions, and haptic rhythm.",
            category = CourseCategory.UI_DESIGN,
            level = CourseLevel.INTERMEDIATE,
            mentorName = "Tara Sengupta",
            mentorRole = "Design Technologist",
            rating = 4.8,
            learnerCount = "6.3k",
            totalHours = "6h 45m",
            artworkKind = CourseArtworkKind.DESIGN_SCULPTURE,
            coverResId = R.drawable.img_course_design_1797227157138,
            skillsCovered = listOf("Choreography", "Spatial Continuity", "Transitions", "Feedback"),
            modules = listOf(
                CourseModule(
                    id = "mu_mod_1",
                    title = "Purposeful Choreography",
                    lessons = listOf(
                        Lesson(
                            id = "mu_1",
                            title = "Spatial Continuity Across Screens",
                            type = LessonType.VIDEO,
                            durationMinutes = 14,
                            summary = "Orient users seamlessly when navigating from course grids into deep lesson readers.",
                            keyTakeaways = listOf(
                                "Motion should explain where content came from and where it goes.",
                                "Avoid jarring full-screen fades when directional slide fits.",
                                "Keep exit transitions slightly faster than enter transitions."
                            ),
                            articleBody = "Animation is spatial storytelling. When a user taps a course card, sliding forward into the syllabus establishes clear hierarchy; popping back returns smoothly to the exact scroll position.\n\nRestraint is everything—animate the primary focus element rather than bouncing ten widgets at once.",
                            practicePrompt = "Configure directional enter/exit transitions on your NavHost destinations."
                        ),
                        Lesson(
                            id = "mu_2",
                            title = "Designing Tactile Progress Feedback",
                            type = LessonType.LAB,
                            durationMinutes = 18,
                            summary = "Celebrate lesson completions and quiz wins with clean, crisp visual state changes.",
                            keyTakeaways = listOf(
                                "Use AnimatedContent for state badges like 'Enroll' -> 'Enrolled'.",
                                "Smoothly interpolate progress indicators on state updates.",
                                "Maintain legibility during every frame of a transition."
                            ),
                            articleBody = "Rewarding completion doesn't require noisy confetti cannons. A crisp checkmark scale-in, smooth progress bar glide, and updated milestone counter feel refined and deeply satisfying.",
                            practicePrompt = "Add AnimatedContent to a lesson completion toggle button."
                        )
                    )
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "mu_q1",
                    question = "What is the primary job of motion in a mobile product?",
                    options = listOf(
                        "To slow users down so they notice branding",
                        "To clarify spatial relationships, feedback, and state transitions",
                        "To replace text labels",
                        "To maximize battery usage"
                    ),
                    correctIndex = 1,
                    explanation = "Purposeful motion helps users orient themselves and confirms actions immediately."
                ),
                QuizQuestion(
                    id = "mu_q2",
                    question = "How long should most everyday UI micro-transitions take?",
                    options = listOf("150ms to 300ms", "1500ms to 2500ms", "5ms", "5000ms"),
                    correctIndex = 0,
                    explanation = "Transitions under 300ms feel snappy and responsive without blocking user flow."
                ),
                QuizQuestion(
                    id = "mu_q3",
                    question = "Which Compose API cleanly animates swapping between two distinct badge states?",
                    options = listOf("AnimatedContent", "Thread.yield", "Canvas.drawLine", "HorizontalDivider"),
                    correctIndex = 0,
                    explanation = "AnimatedContent cross-fades and resizes smoothly as target state changes."
                )
            )
        )
    )

    fun findCourse(courseId: String): Course? = courses.find { it.id == courseId }

    fun findLesson(courseId: String, lessonId: String): Lesson? =
        findCourse(courseId)?.allLessons?.find { it.id == lessonId }
}
