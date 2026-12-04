package com.example.data

enum class PortfolioSection(val label: String, val itemIndex: Int) {
    OVERVIEW("Overview", 0),
    EDUCATION("Education", 1),
    SKILLS("Skills", 2),
    PROJECTS("Projects", 3),
    RESUME("Resume", 4),
    CONTACT("Contact", 5)
}

enum class ProjectCategory(val label: String) {
    ALL("All"),
    ALGORITHMS_AI("Algorithms & AI"),
    WEB_DEV("Web & Tools"),
    UI_UX_PRODUCT("UI/UX & Product")
}

enum class InteractiveDemoType {
    NONE,
    WATER_JUG_BFS,
    CLINIC_QUEUE_PRD
}

data class DeveloperProfile(
    val fullName: String,
    val title: String,
    val statusBadge: String,
    val bio: String,
    val email: String,
    val githubHandle: String,
    val githubUrl: String,
    val location: String,
    val focusHighlights: List<String>
)

data class CourseworkHighlight(
    val code: String,
    val title: String,
    val summary: String,
    val tags: List<String>
)

data class EducationInfo(
    val degree: String,
    val timeline: String,
    val focusTrack: String,
    val overview: String,
    val coursework: List<CourseworkHighlight>
)

data class SkillGroup(
    val id: String,
    val title: String,
    val subtitle: String,
    val skills: List<String>
)

data class ProjectItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ProjectCategory,
    val summary: String,
    val highlights: List<String>,
    val techTags: List<String>,
    val githubUrl: String,
    val demoUrl: String?,
    val interactiveDemoType: InteractiveDemoType = InteractiveDemoType.NONE
)

data class ResumeData(
    val fullName: String,
    val headline: String,
    val email: String,
    val githubUrl: String,
    val educationLine: String,
    val educationDetails: String,
    val coreSkillLines: List<Pair<String, String>>,
    val projectHighlights: List<Pair<String, String>>
)
