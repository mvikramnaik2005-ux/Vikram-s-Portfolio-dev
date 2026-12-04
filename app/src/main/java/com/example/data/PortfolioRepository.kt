package com.example.data

class PortfolioRepository {

    fun getProfile(): DeveloperProfile = DeveloperProfile(
        fullName = "M Vikram Naik",
        title = "First-Year B.Tech CSE · AI&ML & Software Dev",
        statusBadge = "B.Tech CSE · First Year 2026",
        bio = "First-year Computer Science & Engineering student building deep problem-solving skills in C, Python 3, Data Structures & Algorithms, Graph Theory, and SQL while crafting clean web interfaces and exploring AI&ML workflows.",
        email = "mvikramnaik2005@gmail.com",
        githubHandle = "github.com/mvikramnaik",
        githubUrl = "https://github.com/mvikramnaik",
        location = "India",
        focusHighlights = listOf("C & Python 3", "DSA & Graph Theory", "SQL & Web Dev", "AI&ML Foundations")
    )

    fun getEducation(): EducationInfo = EducationInfo(
        degree = "Bachelor of Technology (B.Tech) in Computer Science and Engineering",
        timeline = "First Year · 2026",
        focusTrack = "Core CS, Algorithms & AI/ML Exploration",
        overview = "Establishing strong mathematical and programmatic rigor across procedural systems programming, discrete graph algorithms, relational databases, and foundational artificial intelligence.",
        coursework = listOf(
            CourseworkHighlight(
                code = "CS101",
                title = "Programming in C & Python 3",
                summary = "Memory-safe C fundamentals, pointers, modular decomposition, and rapid algorithmic scripting in Python 3.",
                tags = listOf("C", "Python 3", "Problem Solving")
            ),
            CourseworkHighlight(
                code = "CS102",
                title = "Data Structures & Graph Theory",
                summary = "Arrays, stacks, queues, trees, adjacency representations, BFS/DFS traversals, and shortest-path modeling.",
                tags = listOf("DSA", "Graph Theory", "BFS/DFS")
            ),
            CourseworkHighlight(
                code = "CS103",
                title = "Database Management & SQL",
                summary = "Entity-relationship design, relational algebra, multi-table joins, constraints, and normalized query design.",
                tags = listOf("SQL", "Schema Design", "Queries")
            ),
            CourseworkHighlight(
                code = "AI101",
                title = "AI & Machine Learning Foundations",
                summary = "State-space search formulation, heuristic reasoning, and rapid AI prototyping using modern developer tools.",
                tags = listOf("AI&ML", "State Search", "Google AI Studio")
            )
        )
    )

    fun getSkillGroups(): List<SkillGroup> = listOf(
        SkillGroup(
            id = "core_cs",
            title = "Languages & Core CS",
            subtitle = "Foundational programming and algorithmic reasoning",
            skills = listOf(
                "Python 3",
                "C",
                "Data Structures & Algorithms",
                "Graph Theory",
                "SQL"
            )
        ),
        SkillGroup(
            id = "web_tools",
            title = "Web & Developer Tools",
            subtitle = "Frontend fundamentals, version control, and cloud deployment",
            skills = listOf(
                "HTML / CSS / JS",
                "Git",
                "GitHub",
                "Vercel"
            )
        ),
        SkillGroup(
            id = "ai_prototyping",
            title = "AI & Prototyping",
            subtitle = "Applied AI exploration and rapid UI/UX ideation",
            skills = listOf(
                "AI&ML Fundamentals",
                "Google AI Studio",
                "Google Stitch"
            )
        )
    )

    fun getProjects(): List<ProjectItem> = listOf(
        ProjectItem(
            id = "water_jug_ai",
            title = "Water Jug State-Space Search",
            subtitle = "AI Search & Graph Theory Analysis",
            category = ProjectCategory.ALGORITHMS_AI,
            summary = "Formulated the classic two-jug capacity problem as an explicit state-space graph and implemented a Breadth-First Search (BFS) solver in Python 3 to guarantee minimum-step pouring sequences without revisiting states.",
            highlights = listOf(
                "Modeled states as ordered pairs (jugA, jugB) with 6 transition operators (fill, empty, pour).",
                "Verified shortest path discovery via BFS queue and O(1) visited-state hashing.",
                "Analyzed branching factor and state-space reachability graphs."
            ),
            techTags = listOf("Python 3", "Graph Theory", "BFS", "AI Search"),
            githubUrl = "https://github.com/mvikramnaik/water-jug-state-space-bfs",
            demoUrl = null,
            interactiveDemoType = InteractiveDemoType.WATER_JUG_BFS
        ),
        ProjectItem(
            id = "ipl_booking",
            title = "IPL Ticket Booking Platform",
            subtitle = "Repository Exploration & Architecture Fork",
            category = ProjectCategory.WEB_DEV,
            summary = "Forked and analyzed an IPL match ticket booking web repository to study front-end seat selection flows, schedule filtering, SQL relational booking tables, and Vercel static deployment pipelines.",
            highlights = listOf(
                "Mapped match-day seat tier availability and booking confirmation UI states.",
                "Designed normalized SQL tables for stadiums, fixtures, users, and ticket reservations.",
                "Practiced clean Git branching, commit hygiene, and Vercel preview deployments."
            ),
            techTags = listOf("HTML/CSS/JS", "SQL", "Git", "GitHub", "Vercel"),
            githubUrl = "https://github.com/mvikramnaik/ipl-ticket-booking-exploration",
            demoUrl = "https://vercel.com",
            interactiveDemoType = InteractiveDemoType.NONE
        ),
        ProjectItem(
            id = "campus_clinic_prd",
            title = "Campus Clinic Queue Management",
            subtitle = "Product Requirements Document (PRD)",
            category = ProjectCategory.UI_UX_PRODUCT,
            summary = "Authored a structured PRD for a campus health clinic queue system reducing student wait uncertainty through digital token issuance, nurse triage priority states, and live wait-time telemetry.",
            highlights = listOf(
                "Defined user personas (Student, Triage Nurse, Physician) and end-to-end token lifecycle.",
                "Specified priority queue state transitions: Waiting -> Triage -> In Consult -> Completed.",
                "Outlined SQL audit schema and edge-case recovery for missed or urgent walk-in tokens."
            ),
            techTags = listOf("Product PRD", "Queue Modeling", "SQL", "UX Flows"),
            githubUrl = "https://github.com/mvikramnaik/campus-clinic-queue-prd",
            demoUrl = null,
            interactiveDemoType = InteractiveDemoType.CLINIC_QUEUE_PRD
        ),
        ProjectItem(
            id = "stitch_prototypes",
            title = "Google Stitch UI/UX Explorations",
            subtitle = "Component & Interface Prototyping",
            category = ProjectCategory.UI_UX_PRODUCT,
            summary = "Created rapid dark-slate developer dashboards and student utility wireframes using Google Stitch and Google AI Studio, translating component layouts into responsive HTML/CSS/JS prototypes.",
            highlights = listOf(
                "Iterated high-contrast card grids, navigation bars, and accessible form states.",
                "Exported clean layout specifications and tested responsive breakpoints.",
                "Connected AI-assisted ideation workflows with semantic HTML/CSS structure."
            ),
            techTags = listOf("Google Stitch", "Google AI Studio", "HTML/CSS/JS", "UI/UX"),
            githubUrl = "https://github.com/mvikramnaik/stitch-ui-explorations",
            demoUrl = "https://stitch.withgoogle.com",
            interactiveDemoType = InteractiveDemoType.NONE
        )
    )

    fun getResumeData(): ResumeData {
        val profile = getProfile()
        val education = getEducation()
        val skills = getSkillGroups()
        val projects = getProjects()

        return ResumeData(
            fullName = profile.fullName,
            headline = profile.title,
            email = profile.email,
            githubUrl = profile.githubUrl,
            educationLine = "${education.degree} (${education.timeline})",
            educationDetails = "Coursework: C, Python 3, Data Structures & Algorithms, Graph Theory, SQL, AI&ML Foundations",
            coreSkillLines = skills.map { it.title to it.skills.joinToString(" · ") },
            projectHighlights = projects.map { project ->
                project.title to "${project.subtitle} — ${project.techTags.joinToString(", ")}"
            }
        )
    }
}
