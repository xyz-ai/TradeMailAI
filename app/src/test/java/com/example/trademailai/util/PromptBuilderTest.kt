package com.example.trademailai.util

import com.example.trademailai.model.CustomerType
import com.example.trademailai.model.FeatureType
import com.example.trademailai.ui.InputUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PromptBuilderTest {
    @Test
    fun coldEmailPromptOmitsExtraNotesWhenBlank() {
        val prompt = buildPrompt(
            feature = FeatureType.COLD_EMAIL,
            state = InputUiState(
                product = "PVC granules",
                country = "Vietnam",
                customerType = CustomerType.IMPORTER,
            ),
        )

        assertEquals(
            "You are a professional international sales expert in plastic products industry. " +
                "Write a concise cold email (80-120 words). Product: PVC granules, Country: Vietnam, " +
                "Customer type: importer",
            prompt,
        )
        assertFalse(prompt.contains("Extra Notes"))
    }

    @Test
    fun coldEmailPromptAppendsExtraNotesWhenProvided() {
        val prompt = buildPrompt(
            feature = FeatureType.COLD_EMAIL,
            state = InputUiState(
                product = "Plastic pallets",
                country = "Mexico",
                customerType = CustomerType.WHOLESALER,
                extraNotes = "Mention food-grade certification.",
            ),
        )

        assertEquals(
            "You are a professional international sales expert in plastic products industry. " +
                "Write a concise cold email (80-120 words). Product: Plastic pallets, Country: Mexico, " +
                "Customer type: wholesaler. Extra Notes: Mention food-grade certification.",
            prompt,
        )
    }

    @Test
    fun followUpPromptMatchesTemplate() {
        val prompt = buildPrompt(
            feature = FeatureType.FOLLOW_UP_EMAIL,
            state = InputUiState(
                daysSinceLastContact = "7",
                customerReplied = true,
                goal = "Book a sample call",
            ),
        )

        assertEquals(
            "Write a polite follow-up email (60-100 words). Days since last contact: 7, " +
                "Customer replied: yes, Goal: Book a sample call",
            prompt,
        )
    }

    @Test
    fun replyPromptMatchesTemplate() {
        val prompt = buildPrompt(
            feature = FeatureType.REPLY_GENERATOR,
            state = InputUiState(
                customerMessage = "Can you share MOQ and lead time?",
                goal = "Answer clearly and invite next steps",
            ),
        )

        assertEquals(
            "Customer message: Can you share MOQ and lead time?. Goal: Answer clearly and invite next steps. " +
                "Write a professional reply under 100 words.",
            prompt,
        )
    }
}
