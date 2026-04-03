package com.example.trademailai.util

import com.example.trademailai.model.FeatureType
import com.example.trademailai.ui.InputUiState

fun buildPrompt(feature: FeatureType, state: InputUiState): String {
    return when (feature) {
        FeatureType.COLD_EMAIL -> {
            val basePrompt =
                "You are a professional international sales expert in plastic products industry. " +
                    "Write a concise cold email (80-120 words). Product: ${state.product.trim()}, " +
                    "Country: ${state.country.trim()}, Customer type: ${state.customerType.promptValue}"
            if (state.extraNotes.isBlank()) {
                basePrompt
            } else {
                "$basePrompt. Extra Notes: ${state.extraNotes.trim()}"
            }
        }

        FeatureType.FOLLOW_UP_EMAIL -> {
            "Write a polite follow-up email (60-100 words). Days since last contact: " +
                "${state.daysSinceLastContact.trim()}, Customer replied: " +
                "${if (state.customerReplied) "yes" else "no"}, Goal: ${state.goal.trim()}"
        }

        FeatureType.REPLY_GENERATOR -> {
            "Customer message: ${state.customerMessage.trim()}. Goal: ${state.goal.trim()}. " +
                "Write a professional reply under 100 words."
        }
    }
}
