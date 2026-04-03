package com.example.trademailai.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.trademailai.data.DeepSeekClient
import com.example.trademailai.data.UsageLimitManager
import com.example.trademailai.model.CustomerType
import com.example.trademailai.model.FeatureType
import com.example.trademailai.util.buildPrompt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class TradeMailViewModel(application: Application) : AndroidViewModel(application) {
    private val deepSeekClient = DeepSeekClient()
    private val usageLimitManager = UsageLimitManager(application.applicationContext)

    private val _uiState = MutableStateFlow(
        TradeMailUiState(
            remainingRequests = usageLimitManager.refreshForToday().remainingRequests,
        ),
    )
    val uiState: StateFlow<TradeMailUiState> = _uiState.asStateFlow()

    fun selectFeature(feature: FeatureType) {
        val usageStatus = usageLimitManager.refreshForToday()
        _uiState.update { current ->
            current.copy(
                selectedFeature = feature,
                validationErrors = ValidationErrors(),
                errorMessage = null,
                generatedText = "",
                remainingRequests = usageStatus.remainingRequests,
            )
        }
    }

    fun refreshUsageLimit() {
        val usageStatus = usageLimitManager.refreshForToday()
        _uiState.update { current ->
            current.copy(remainingRequests = usageStatus.remainingRequests)
        }
    }

    fun updateProduct(value: String) {
        updateInputState(
            transformInput = { copy(product = value) },
            transformErrors = { copy(product = null) },
        )
    }

    fun updateCountry(value: String) {
        updateInputState(
            transformInput = { copy(country = value) },
            transformErrors = { copy(country = null) },
        )
    }

    fun updateCustomerType(value: CustomerType) {
        updateInputState(transformInput = { copy(customerType = value) })
    }

    fun updateExtraNotes(value: String) {
        updateInputState(transformInput = { copy(extraNotes = value) })
    }

    fun updateDaysSinceLastContact(value: String) {
        updateInputState(
            transformInput = { copy(daysSinceLastContact = value.filter(Char::isDigit)) },
            transformErrors = { copy(daysSinceLastContact = null) },
        )
    }

    fun updateCustomerReplied(value: Boolean) {
        updateInputState(transformInput = { copy(customerReplied = value) })
    }

    fun updateGoal(value: String) {
        updateInputState(
            transformInput = { copy(goal = value) },
            transformErrors = { copy(goal = null) },
        )
    }

    fun updateCustomerMessage(value: String) {
        updateInputState(
            transformInput = { copy(customerMessage = value) },
            transformErrors = { copy(customerMessage = null) },
        )
    }

    fun clearError() {
        _uiState.update { current -> current.copy(errorMessage = null) }
    }

    fun generateText(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val feature = currentState.selectedFeature
        val validationErrors = validate(feature, currentState.inputState)
        if (validationErrors.hasErrors()) {
            _uiState.update { current ->
                current.copy(validationErrors = validationErrors, errorMessage = null)
            }
            return
        }

        val usageStatus = usageLimitManager.refreshForToday()
        if (usageStatus.isLimitReached) {
            _uiState.update { current ->
                current.copy(
                    remainingRequests = usageStatus.remainingRequests,
                    errorMessage = "Daily limit reached. You can generate up to 3 emails per day.",
                )
            }
            return
        }

        val prompt = buildPrompt(feature, currentState.inputState)
        _uiState.update { current ->
            current.copy(
                isLoading = true,
                errorMessage = null,
                validationErrors = ValidationErrors(),
                remainingRequests = usageStatus.remainingRequests,
            )
        }

        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    deepSeekClient.generateText(prompt)
                }
            }.onSuccess { generatedText ->
                val updatedUsageStatus = usageLimitManager.recordSuccess()
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        generatedText = generatedText,
                        remainingRequests = updatedUsageStatus.remainingRequests,
                        errorMessage = null,
                    )
                }
                onSuccess()
            }.onFailure { throwable ->
                val refreshedUsageStatus = usageLimitManager.refreshForToday()
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        errorMessage = throwable.toUserMessage(),
                        remainingRequests = refreshedUsageStatus.remainingRequests,
                    )
                }
            }
        }
    }

    private fun updateInputState(
        transformInput: InputUiState.() -> InputUiState,
        transformErrors: ValidationErrors.() -> ValidationErrors = { this },
    ) {
        _uiState.update { current ->
            current.copy(
                inputState = current.inputState.transformInput(),
                validationErrors = current.validationErrors.transformErrors(),
                errorMessage = null,
            )
        }
    }

    private fun validate(feature: FeatureType, inputState: InputUiState): ValidationErrors {
        return when (feature) {
            FeatureType.COLD_EMAIL -> ValidationErrors(
                product = inputState.product.takeIf { it.isBlank() }?.let {
                    "Product is required."
                },
                country = inputState.country.takeIf { it.isBlank() }?.let {
                    "Country is required."
                },
            )

            FeatureType.FOLLOW_UP_EMAIL -> ValidationErrors(
                daysSinceLastContact = validateDaysSinceLastContact(inputState.daysSinceLastContact),
                goal = inputState.goal.takeIf { it.isBlank() }?.let {
                    "Goal is required."
                },
            )

            FeatureType.REPLY_GENERATOR -> ValidationErrors(
                goal = inputState.goal.takeIf { it.isBlank() }?.let {
                    "Goal is required."
                },
                customerMessage = inputState.customerMessage.takeIf { it.isBlank() }?.let {
                    "Customer message is required."
                },
            )
        }
    }

    private fun validateDaysSinceLastContact(value: String): String? {
        if (value.isBlank()) {
            return "Days since last contact is required."
        }
        val parsedValue = value.toIntOrNull()
        return if (parsedValue == null || parsedValue < 0) {
            "Enter a valid number of days."
        } else {
            null
        }
    }

    private fun Throwable.toUserMessage(): String {
        return when (this) {
            is IllegalStateException -> message ?: "DeepSeek configuration is invalid."
            is IOException -> message ?: "Unable to reach DeepSeek right now."
            else -> "Something went wrong while generating your email."
        }
    }
}
