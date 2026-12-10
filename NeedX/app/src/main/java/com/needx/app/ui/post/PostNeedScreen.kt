package com.needx.app.ui.post

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.needx.app.data.KarachiAreas
import com.needx.app.data.NeedCategory
import com.needx.app.data.Pricing
import com.needx.app.ui.formatRs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostNeedScreen(
    onBack: () -> Unit,
    viewModel: PostNeedViewModel = viewModel(factory = PostNeedViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.posted) {
        if (state.posted) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Post a need", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::onTitle,
                label = { Text("What do you need?") },
                placeholder = { Text("e.g. Used office chair under Rs. 2,000") },
                isError = state.showErrors && state.titleError != null,
                supportingText = errorText(state.showErrors, state.titleError),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::onDescription,
                label = { Text("Details") },
                placeholder = { Text("Condition, brand, timing, anything helpers should know") },
                isError = state.showErrors && state.descriptionError != null,
                supportingText = errorText(state.showErrors, state.descriptionError),
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Category", style = MaterialTheme.typography.titleSmall)
            LazyRow(
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(NeedCategory.entries.toList()) { cat ->
                    FilterChip(
                        selected = state.category == cat,
                        onClick = { viewModel.onCategory(cat) },
                        label = { Text(cat.label) }
                    )
                }
            }
            if (state.showErrors && state.categoryError != null) {
                Text(
                    state.categoryError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            AreaDropdown(
                selected = state.area,
                error = if (state.showErrors) state.areaError else null,
                onSelected = viewModel::onArea
            )

            OutlinedTextField(
                value = state.budget,
                onValueChange = viewModel::onBudget,
                label = { Text("Maximum budget (Rs.)") },
                isError = state.showErrors && state.budgetError != null,
                supportingText = errorText(state.showErrors, state.budgetError),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.reward,
                onValueChange = viewModel::onReward,
                label = { Text("Reward for the helper (Rs.)") },
                isError = state.showErrors && state.rewardError != null,
                supportingText = {
                    val reward = state.reward.toIntOrNull() ?: 0
                    if (state.showErrors && state.rewardError != null) {
                        Text(state.rewardError!!)
                    } else if (reward >= Pricing.MIN_REWARD) {
                        Text(
                            "${Pricing.COMMISSION_PERCENT}% platform fee " +
                                "(${formatRs(Pricing.commission(reward))}). " +
                                "Helper receives ${formatRs(Pricing.helperPayout(reward))}."
                        )
                    } else {
                        Text("The reward is separate from your product budget.")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = viewModel::submit,
                enabled = !state.submitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.submitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Post need")
                }
            }
        }
    }
}

private fun errorText(show: Boolean, error: String?): (@Composable () -> Unit)? =
    if (show && error != null) ({ Text(error) }) else null

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AreaDropdown(
    selected: String?,
    error: String?,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Area in Karachi") },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            KarachiAreas.all.forEach { area ->
                DropdownMenuItem(
                    text = { Text(area) },
                    onClick = {
                        onSelected(area)
                        expanded = false
                    }
                )
            }
        }
    }
}
