package com.example.trademailai.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trademailai.data.UsageLimitManager
import com.example.trademailai.model.CustomerType
import com.example.trademailai.model.FeatureType

@Composable
fun TradeMailApp(viewModel: TradeMailViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        NavHost(
            navController = navController,
            startDestination = TradeMailRoutes.HOME,
        ) {
            composable(TradeMailRoutes.HOME) {
                HomeScreen(
                    onFeatureSelected = { feature ->
                        navController.navigate(TradeMailRoutes.input(feature))
                    },
                )
            }

            composable(
                route = TradeMailRoutes.INPUT,
                arguments = listOf(navArgument(TradeMailRoutes.FEATURE_ARG) { type = NavType.StringType }),
            ) { backStackEntry ->
                val feature = FeatureType.fromRouteName(
                    backStackEntry.arguments?.getString(TradeMailRoutes.FEATURE_ARG),
                ) ?: FeatureType.COLD_EMAIL

                LaunchedEffect(feature) {
                    viewModel.selectFeature(feature)
                    viewModel.refreshUsageLimit()
                }

                InputScreen(
                    feature = feature,
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onGenerate = {
                        viewModel.generateText {
                            navController.navigate(TradeMailRoutes.RESULT)
                        }
                    },
                    onProductChange = viewModel::updateProduct,
                    onCountryChange = viewModel::updateCountry,
                    onCustomerTypeChange = viewModel::updateCustomerType,
                    onExtraNotesChange = viewModel::updateExtraNotes,
                    onDaysChange = viewModel::updateDaysSinceLastContact,
                    onCustomerRepliedChange = viewModel::updateCustomerReplied,
                    onGoalChange = viewModel::updateGoal,
                    onCustomerMessageChange = viewModel::updateCustomerMessage,
                    onDismissError = viewModel::clearError,
                )
            }

            composable(TradeMailRoutes.RESULT) {
                ResultScreen(
                    feature = uiState.selectedFeature,
                    generatedText = uiState.generatedText,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(onFeatureSelected: (FeatureType) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "TradeMail AI",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Generate concise trade emails for outreach, follow-ups, and replies.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
            )
            Spacer(modifier = Modifier.height(12.dp))
            FeatureType.entries.forEach { feature ->
                Button(
                    onClick = { onFeatureSelected(feature) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(feature.buttonLabel)
                }
            }
        }
    }
}

@Composable
private fun InputScreen(
    feature: FeatureType,
    uiState: TradeMailUiState,
    onBack: () -> Unit,
    onGenerate: () -> Unit,
    onProductChange: (String) -> Unit,
    onCountryChange: (String) -> Unit,
    onCustomerTypeChange: (CustomerType) -> Unit,
    onExtraNotesChange: (String) -> Unit,
    onDaysChange: (String) -> Unit,
    onCustomerRepliedChange: (Boolean) -> Unit,
    onGoalChange: (String) -> Unit,
    onCustomerMessageChange: (String) -> Unit,
    onDismissError: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val isLimitReached = uiState.remainingRequests == 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text("Back")
            }
            Text(
                text = feature.title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Requests left today: ${uiState.remainingRequests}/${UsageLimitManager.DAILY_LIMIT}",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            )
            if (isLimitReached) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Daily limit reached. You can generate up to 3 emails per day.",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
            uiState.errorMessage?.let { message ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onDismissError) {
                    Text("Dismiss")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (feature) {
                        FeatureType.COLD_EMAIL -> ColdEmailFields(
                            uiState = uiState,
                            onProductChange = onProductChange,
                            onCountryChange = onCountryChange,
                            onCustomerTypeChange = onCustomerTypeChange,
                            onExtraNotesChange = onExtraNotesChange,
                        )

                        FeatureType.FOLLOW_UP_EMAIL -> FollowUpFields(
                            uiState = uiState,
                            onDaysChange = onDaysChange,
                            onCustomerRepliedChange = onCustomerRepliedChange,
                            onGoalChange = onGoalChange,
                        )

                        FeatureType.REPLY_GENERATOR -> ReplyFields(
                            uiState = uiState,
                            onCustomerMessageChange = onCustomerMessageChange,
                            onGoalChange = onGoalChange,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onGenerate,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && !isLimitReached,
                shape = RoundedCornerShape(16.dp),
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .height(18.dp)
                            .width(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Generating...")
                } else {
                    Text("Generate")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ColdEmailFields(
    uiState: TradeMailUiState,
    onProductChange: (String) -> Unit,
    onCountryChange: (String) -> Unit,
    onCustomerTypeChange: (CustomerType) -> Unit,
    onExtraNotesChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = uiState.inputState.product,
        onValueChange = onProductChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Product") },
        singleLine = true,
        isError = uiState.validationErrors.product != null,
        supportingText = {
            uiState.validationErrors.product?.let { Text(it) }
        },
    )
    OutlinedTextField(
        value = uiState.inputState.country,
        onValueChange = onCountryChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Country") },
        singleLine = true,
        isError = uiState.validationErrors.country != null,
        supportingText = {
            uiState.validationErrors.country?.let { Text(it) }
        },
    )
    CustomerTypeSelector(
        selectedType = uiState.inputState.customerType,
        onCustomerTypeChange = onCustomerTypeChange,
    )
    OutlinedTextField(
        value = uiState.inputState.extraNotes,
        onValueChange = onExtraNotesChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Extra Notes (Optional)") },
        minLines = 3,
    )
}

@Composable
private fun FollowUpFields(
    uiState: TradeMailUiState,
    onDaysChange: (String) -> Unit,
    onCustomerRepliedChange: (Boolean) -> Unit,
    onGoalChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = uiState.inputState.daysSinceLastContact,
        onValueChange = onDaysChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Days Since Last Contact") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        isError = uiState.validationErrors.daysSinceLastContact != null,
        supportingText = {
            uiState.validationErrors.daysSinceLastContact?.let { Text(it) }
        },
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Customer Replied")
        Switch(
            checked = uiState.inputState.customerReplied,
            onCheckedChange = onCustomerRepliedChange,
        )
    }
    Text(
        text = if (uiState.inputState.customerReplied) "Yes" else "No",
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
    )
    OutlinedTextField(
        value = uiState.inputState.goal,
        onValueChange = onGoalChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Goal") },
        minLines = 2,
        isError = uiState.validationErrors.goal != null,
        supportingText = {
            uiState.validationErrors.goal?.let { Text(it) }
        },
    )
}

@Composable
private fun ReplyFields(
    uiState: TradeMailUiState,
    onCustomerMessageChange: (String) -> Unit,
    onGoalChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = uiState.inputState.customerMessage,
        onValueChange = onCustomerMessageChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Customer Message") },
        minLines = 4,
        isError = uiState.validationErrors.customerMessage != null,
        supportingText = {
            uiState.validationErrors.customerMessage?.let { Text(it) }
        },
    )
    OutlinedTextField(
        value = uiState.inputState.goal,
        onValueChange = onGoalChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Goal") },
        minLines = 2,
        isError = uiState.validationErrors.goal != null,
        supportingText = {
            uiState.validationErrors.goal?.let { Text(it) }
        },
    )
}

@Composable
private fun CustomerTypeSelector(
    selectedType: CustomerType,
    onCustomerTypeChange: (CustomerType) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Customer Type",
            style = MaterialTheme.typography.labelLarge,
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(selectedType.displayName)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                CustomerType.entries.forEach { customerType ->
                    DropdownMenuItem(
                        text = { Text(customerType.displayName) },
                        onClick = {
                            onCustomerTypeChange(customerType)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultScreen(
    feature: FeatureType,
    generatedText: String,
    onBack: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()
    var copiedMessage by remember { mutableStateOf<String?>(null) }
    val hasText = generatedText.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.Start),
            ) {
                Text("Back")
            }
            Text(
                text = "${feature.title} Result",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .verticalScroll(scrollState)
                        .padding(20.dp),
                ) {
                    Text(
                        text = generatedText.ifBlank {
                            "No generated text yet. Go back and generate an email first."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(generatedText))
                    copiedMessage = "Copied to clipboard."
                },
                enabled = hasText,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Copy")
            }
            copiedMessage?.let { message ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private object TradeMailRoutes {
    const val HOME = "home"
    const val RESULT = "result"
    const val FEATURE_ARG = "feature"
    const val INPUT = "input/{$FEATURE_ARG}"

    fun input(feature: FeatureType): String = "input/${feature.routeName}"
}
