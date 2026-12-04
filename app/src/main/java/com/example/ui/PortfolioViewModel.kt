package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.CourseworkHighlight
import com.example.data.DeveloperProfile
import com.example.data.EducationInfo
import com.example.data.PortfolioRepository
import com.example.data.ProjectCategory
import com.example.data.ProjectItem
import com.example.data.ResumeData
import com.example.data.SkillGroup
import com.example.domain.WaterJugSolution
import com.example.domain.WaterJugSolver
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ClinicStage(val label: String) {
    WAITING("Waiting"),
    TRIAGE("Triage"),
    IN_CONSULT("In Consult"),
    COMPLETED("Completed")
}

data class ClinicToken(
    val tokenCode: String,
    val reason: String,
    val priority: String,
    val stage: ClinicStage
)

data class WaterJugDemoState(
    val presetIndex: Int = 0,
    val solution: WaterJugSolution = WaterJugSolver.solveBfs(4, 3, 2),
    val currentStepIndex: Int = 0
)

data class ClinicQueueDemoState(
    val tokens: List<ClinicToken> = defaultClinicTokens(),
    val nextCounter: Int = 105
)

data class ContactFormState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val subjectError: String? = null,
    val messageError: String? = null,
    val isSentBannerVisible: Boolean = false
)

data class PortfolioUiState(
    val profile: DeveloperProfile,
    val education: EducationInfo,
    val skillGroups: List<SkillGroup>,
    val allProjects: List<ProjectItem>,
    val filteredProjects: List<ProjectItem>,
    val selectedCategory: ProjectCategory = ProjectCategory.ALL,
    val selectedProjectForDetail: ProjectItem? = null,
    val selectedCoursework: CourseworkHighlight? = null,
    val isResumeSheetOpen: Boolean = false,
    val resumeData: ResumeData,
    val waterJugDemo: WaterJugDemoState = WaterJugDemoState(),
    val clinicQueueDemo: ClinicQueueDemoState = ClinicQueueDemoState(),
    val contactForm: ContactFormState = ContactFormState()
)

sealed interface PortfolioEffect {
    data class LaunchEmailClient(
        val recipient: String,
        val subject: String,
        val body: String
    ) : PortfolioEffect

    data class ShowSnackbar(val message: String) : PortfolioEffect
}

class PortfolioViewModel(
    private val repository: PortfolioRepository = PortfolioRepository()
) : ViewModel() {

    private val presets = listOf(
        Triple(4, 3, 2),
        Triple(5, 3, 4),
        Triple(7, 4, 5)
    )

    private val _uiState = MutableStateFlow(
        run {
            val projects = repository.getProjects()
            PortfolioUiState(
                profile = repository.getProfile(),
                education = repository.getEducation(),
                skillGroups = repository.getSkillGroups(),
                allProjects = projects,
                filteredProjects = projects,
                resumeData = repository.getResumeData()
            )
        }
    )
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<PortfolioEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<PortfolioEffect> = _effects.asSharedFlow()

    fun selectProjectCategory(category: ProjectCategory) {
        _uiState.update { state ->
            val filtered = if (category == ProjectCategory.ALL) {
                state.allProjects
            } else {
                state.allProjects.filter { it.category == category }
            }
            state.copy(
                selectedCategory = category,
                filteredProjects = filtered
            )
        }
    }

    fun openProjectDetail(project: ProjectItem) {
        _uiState.update { it.copy(selectedProjectForDetail = project) }
    }

    fun closeProjectDetail() {
        _uiState.update { it.copy(selectedProjectForDetail = null) }
    }

    fun toggleCoursework(course: CourseworkHighlight) {
        _uiState.update { state ->
            val next = if (state.selectedCoursework?.code == course.code) null else course
            state.copy(selectedCoursework = next)
        }
    }

    fun openResumeSheet() {
        _uiState.update { it.copy(isResumeSheetOpen = true) }
    }

    fun closeResumeSheet() {
        _uiState.update { it.copy(isResumeSheetOpen = false) }
    }

    // Water Jug BFS Interactive Demo Controls
    fun selectWaterJugPreset(index: Int) {
        val (capA, capB, target) = presets.getOrElse(index) { presets.first() }
        val solution = WaterJugSolver.solveBfs(capA, capB, target)
        _uiState.update {
            it.copy(
                waterJugDemo = WaterJugDemoState(
                    presetIndex = index,
                    solution = solution,
                    currentStepIndex = 0
                )
            )
        }
    }

    fun stepWaterJugForward() {
        _uiState.update { state ->
            val maxIndex = state.waterJugDemo.solution.steps.lastIndex
            val nextIdx = (state.waterJugDemo.currentStepIndex + 1).coerceAtMost(maxIndex)
            state.copy(waterJugDemo = state.waterJugDemo.copy(currentStepIndex = nextIdx))
        }
    }

    fun stepWaterJugBack() {
        _uiState.update { state ->
            val prevIdx = (state.waterJugDemo.currentStepIndex - 1).coerceAtLeast(0)
            state.copy(waterJugDemo = state.waterJugDemo.copy(currentStepIndex = prevIdx))
        }
    }

    fun resetWaterJug() {
        _uiState.update { state ->
            state.copy(waterJugDemo = state.waterJugDemo.copy(currentStepIndex = 0))
        }
    }

    // Campus Clinic Queue PRD Simulator Controls
    fun enqueueClinicToken() {
        _uiState.update { state ->
            val nextNum = state.clinicQueueDemo.nextCounter
            val reasons = listOf("Fever Checkup", "Sports Sprain", "Prescription Refill", "Allergy Consult")
            val priorities = listOf("Standard", "Urgent", "Standard", "Follow-up")
            val pick = nextNum % reasons.size
            val newToken = ClinicToken(
                tokenCode = "CC-$nextNum",
                reason = reasons[pick],
                priority = priorities[pick],
                stage = ClinicStage.WAITING
            )
            state.copy(
                clinicQueueDemo = state.clinicQueueDemo.copy(
                    tokens = state.clinicQueueDemo.tokens + newToken,
                    nextCounter = nextNum + 1
                )
            )
        }
    }

    fun advanceClinicToken(tokenCode: String) {
        _uiState.update { state ->
            val updated = state.clinicQueueDemo.tokens.map { token ->
                if (token.tokenCode == tokenCode) {
                    val nextStage = when (token.stage) {
                        ClinicStage.WAITING -> ClinicStage.TRIAGE
                        ClinicStage.TRIAGE -> ClinicStage.IN_CONSULT
                        ClinicStage.IN_CONSULT -> ClinicStage.COMPLETED
                        ClinicStage.COMPLETED -> ClinicStage.COMPLETED
                    }
                    token.copy(stage = nextStage)
                } else {
                    token
                }
            }
            state.copy(clinicQueueDemo = state.clinicQueueDemo.copy(tokens = updated))
        }
    }

    fun resetClinicQueue() {
        _uiState.update { state ->
            state.copy(clinicQueueDemo = ClinicQueueDemoState())
        }
    }

    // Contact Form Validation & Submission
    fun updateContactName(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    name = value,
                    nameError = null,
                    isSentBannerVisible = false
                )
            )
        }
    }

    fun updateContactEmail(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    email = value,
                    emailError = null,
                    isSentBannerVisible = false
                )
            )
        }
    }

    fun updateContactSubject(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    subject = value,
                    subjectError = null,
                    isSentBannerVisible = false
                )
            )
        }
    }

    fun updateContactMessage(value: String) {
        _uiState.update {
            it.copy(
                contactForm = it.contactForm.copy(
                    message = value,
                    messageError = null,
                    isSentBannerVisible = false
                )
            )
        }
    }

    fun submitContactForm() {
        val current = _uiState.value.contactForm
        val trimmedName = current.name.trim()
        val trimmedEmail = current.email.trim()
        val trimmedSubject = current.subject.trim()
        val trimmedMessage = current.message.trim()

        val nameErr = if (trimmedName.isEmpty()) "Please enter your name." else null
        val emailErr = if (!EMAIL_REGEX.matches(trimmedEmail)) "Please enter a valid email address." else null
        val subjectErr = if (trimmedSubject.isEmpty()) "Please add a short subject." else null
        val messageErr = if (trimmedMessage.length < 10) "Message must be at least 10 characters." else null

        if (nameErr != null || emailErr != null || subjectErr != null || messageErr != null) {
            _uiState.update {
                it.copy(
                    contactForm = current.copy(
                        nameError = nameErr,
                        emailError = emailErr,
                        subjectError = subjectErr,
                        messageError = messageErr,
                        isSentBannerVisible = false
                    )
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                contactForm = ContactFormState(
                    isSentBannerVisible = true
                )
            )
        }

        val emailBody = buildString {
            appendLine("From: $trimmedName ($trimmedEmail)")
            appendLine()
            append(trimmedMessage)
        }
        _effects.tryEmit(
            PortfolioEffect.LaunchEmailClient(
                recipient = _uiState.value.profile.email,
                subject = trimmedSubject,
                body = emailBody
            )
        )
    }

    fun notifyMessage(message: String) {
        _effects.tryEmit(PortfolioEffect.ShowSnackbar(message))
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

private fun defaultClinicTokens(): List<ClinicToken> = listOf(
    ClinicToken("CC-101", "Routine Checkup", "Standard", ClinicStage.IN_CONSULT),
    ClinicToken("CC-102", "Acute Headache", "Urgent", ClinicStage.TRIAGE),
    ClinicToken("CC-103", "Medical Certificate", "Standard", ClinicStage.WAITING),
    ClinicToken("CC-104", "Minor Abrasion", "Standard", ClinicStage.WAITING)
)
