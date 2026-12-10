package com.roundfit.data

import kotlin.test.Test
import kotlin.test.assertEquals

class OnboardingProfileTest {
    @Test
    fun healthContextProducesConservativeTriageWithoutDiagnosis() {
        assertEquals(TriageStatus.CAUTION, OnboardingProfile(healthConditions = "asma controlada").triageStatus)
        assertEquals(TriageStatus.STOP_AND_SEEK_CARE, OnboardingProfile(effortSymptoms = "dor no peito durante esforço").triageStatus)
        assertEquals(TriageStatus.STOP_AND_SEEK_CARE, OnboardingProfile(effortSymptoms = "tontura e falta de ar").triageStatus)
    }

    @Test
    fun selectedDaysAndImpactPreferenceAreRepresentedLocally() {
        val profile = OnboardingProfile(selectedDays = setOf(2, 4), impactPreference = ImpactPreference.LOW_ONLY, availableMinutes = 10)
        assertEquals(setOf(2, 4), profile.selectedDays)
        assertEquals(ImpactPreference.LOW_ONLY, profile.impactPreference)
    }
}
