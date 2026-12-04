package com.example

import com.example.data.ProjectCategory
import com.example.domain.WaterJugSolver
import com.example.ui.ClinicStage
import com.example.ui.PortfolioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PortfolioViewModelTest {

    @Test
    fun waterJugBfsFindsOptimalGoalState() {
        val solution = WaterJugSolver.solveBfs(4, 3, 2)
        val last = solution.steps.last()
        assertTrue(last.jugA == 2 || last.jugB == 2)
        assertTrue(solution.steps.size <= 7)
    }

    @Test
    fun projectCategoryFilteringUpdatesVisibleProjects() {
        val vm = PortfolioViewModel()
        assertEquals(4, vm.uiState.value.filteredProjects.size)

        vm.selectProjectCategory(ProjectCategory.ALGORITHMS_AI)
        assertEquals(1, vm.uiState.value.filteredProjects.size)
        assertEquals("water_jug_ai", vm.uiState.value.filteredProjects.first().id)

        vm.selectProjectCategory(ProjectCategory.ALL)
        assertEquals(4, vm.uiState.value.filteredProjects.size)
    }

    @Test
    fun contactFormValidationCatchesInvalidAndAcceptsValid() {
        val vm = PortfolioViewModel()
        vm.updateContactName("")
        vm.updateContactEmail("invalid-email")
        vm.updateContactSubject("")
        vm.updateContactMessage("short")
        vm.submitContactForm()

        val errors = vm.uiState.value.contactForm
        assertNotNull(errors.nameError)
        assertNotNull(errors.emailError)
        assertNotNull(errors.subjectError)
        assertNotNull(errors.messageError)

        vm.updateContactName("Recruiter")
        vm.updateContactEmail("recruiter@example.com")
        vm.updateContactSubject("Internship Chat")
        vm.updateContactMessage("Hi Vikram, we would like to schedule a technical chat.")
        vm.submitContactForm()

        val submitted = vm.uiState.value.contactForm
        assertNull(submitted.nameError)
        assertNull(submitted.emailError)
        assertTrue(submitted.isSentBannerVisible)
    }

    @Test
    fun clinicQueueSimulatorAdvancesTokenStages() {
        val vm = PortfolioViewModel()
        val waitingToken = vm.uiState.value.clinicQueueDemo.tokens.first { it.stage == ClinicStage.WAITING }
        vm.advanceClinicToken(waitingToken.tokenCode)
        val updated = vm.uiState.value.clinicQueueDemo.tokens.first { it.tokenCode == waitingToken.tokenCode }
        assertEquals(ClinicStage.TRIAGE, updated.stage)
    }
}
