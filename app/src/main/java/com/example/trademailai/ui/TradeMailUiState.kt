package com.example.trademailai.ui

import com.example.trademailai.model.CustomerType
import com.example.trademailai.model.FeatureType

data class InputUiState(
    val product: String = "",
    val country: String = "",
    val customerType: CustomerType = CustomerType.IMPORTER,
    val extraNotes: String = "",
    val daysSinceLastContact: String = "",
    val customerReplied: Boolean = false,
    val goal: String = "",
    val customerMessage: String = "",
)

data class ValidationErrors(
    val product: String? = null,
    val country: String? = null,
    val daysSinceLastContact: String? = null,
    val goal: String? = null,
    val customerMessage: String? = null,
) {
    fun hasErrors(): Boolean {
        return listOf(
            product,
            country,
            daysSinceLastContact,
            goal,
            customerMessage,
        ).any { it != null }
    }
}

data class TradeMailUiState(
    val selectedFeature: FeatureType = FeatureType.COLD_EMAIL,
    val inputState: InputUiState = InputUiState(),
    val validationErrors: ValidationErrors = ValidationErrors(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val generatedText: String = "",
    val remainingRequests: Int = 3,
)
