package com.example

import com.example.data.provider.GuidanceContextState
import com.example.data.provider.SheruGuidanceRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun sheruGuidance_returnsContextualScreenSpecificGuides() {
        val navGuide = SheruGuidanceRepository.getGuidanceForScreen(
            screenId = "Navigation",
            contextState = GuidanceContextState(isNavigatingActive = true),
        )
        assertTrue(navGuide.shortSummary.contains("Navigation is active", ignoreCase = true))
        assertTrue(navGuide.steps.any { it.title.contains("Voice", ignoreCase = true) })

        val offlineGuide = SheruGuidanceRepository.getGuidanceForScreen(
            screenId = "OfflineMaps",
            contextState = GuidanceContextState(isOffline = true, downloadedPacksCount = 0),
        )
        assertTrue(offlineGuide.shortSummary.contains("No offline maps are saved yet", ignoreCase = true))
    }

    @Test
    fun sheruGuidance_neverContainsForbiddenTerms() {
        val forbidden = listOf(
            Regex("\\bAI\\b"),
            Regex("Artificial Intelligence", RegexOption.IGNORE_CASE),
            Regex("Computerized", RegexOption.IGNORE_CASE),
            Regex("Rule-Based", RegexOption.IGNORE_CASE),
            Regex("chatbot", RegexOption.IGNORE_CASE),
        )
        SheruGuidanceRepository.allScreenGuideIds.forEach { (id, _) ->
            val guide = SheruGuidanceRepository.getGuidanceForScreen(id)
            val combined = buildString {
                append(guide.headline).append(' ')
                append(guide.shortSummary).append(' ')
                guide.steps.forEach { append(it.title).append(' ').append(it.detail).append(' ') }
            }
            forbidden.forEach { rx ->
                assertFalse("Forbidden match in $id: ${rx.pattern}", rx.containsMatchIn(combined))
            }
        }
        SheruGuidanceRepository.offlineTutorials.forEach { tut ->
            val combined = tut.title + " " + tut.summary + " " + tut.steps.joinToString(" ")
            forbidden.forEach { rx ->
                assertFalse("Forbidden match in tutorial ${tut.id}", rx.containsMatchIn(combined))
            }
        }
    }
}
