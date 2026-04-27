package com.fridgetrack.feature.profile.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fridgetrack.R
import com.fridgetrack.core.domain.model.TastePreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPreferencesScreen(
    viewModel: UserPreferencesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.preferences_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PreferenceCard(title = stringResource(R.string.preferences_taste_profile_title)) {
                    TastePreference.entries.forEach { pref ->
                        FilterChip(
                            selected = pref in uiState.tastePreferences,
                            onClick = { viewModel.onTastePreferenceToggled(pref) },
                            label = { Text(pref.displayName) },
                            modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
                        )
                    }
                }
            }

            item {
                PreferenceCard(
                    title = stringResource(
                        R.string.preferences_notification_lead_time_title,
                        uiState.expiryWarningDays
                    )
                ) {
                    Slider(
                        value = uiState.expiryWarningDays.toFloat(),
                        onValueChange = { value ->
                            viewModel.onExpiryWarningDaysChanged(value.toInt())
                        },
                        valueRange = 1f..14f,
                        steps = 12
                    )
                    Text(
                        text = stringResource(R.string.preferences_notification_lead_time_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                PreferenceCard(title = stringResource(R.string.preferences_notifications_title)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.preferences_enable_expiry_notifications))
                        Switch(
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = viewModel::onNotificationsEnabledChanged
                        )
                    }
                }
            }

            item {
                PreferenceCard(title = stringResource(R.string.preferences_recipe_personalization_title)) {
                    OutlinedTextField(
                        value = uiState.preferredCuisine,
                        onValueChange = viewModel::onPreferredCuisineChanged,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.preferences_preferred_cuisine_label)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = uiState.allergies,
                        onValueChange = viewModel::onAllergiesChanged,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        label = { Text(stringResource(R.string.preferences_allergies_label)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = uiState.dislikedIngredients,
                        onValueChange = viewModel::onDislikedIngredientsChanged,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        label = { Text(stringResource(R.string.preferences_disliked_ingredients_label)) },
                        singleLine = true
                    )
                    CookingSkillDropdown(
                        selectedSkill = uiState.cookingSkillLevel,
                        onSkillSelected = viewModel::onSkillLevelChanged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }

            item {
                Button(
                    onClick = viewModel::savePreferences,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (uiState.isSaving) {
                            stringResource(R.string.preferences_saving)
                        } else {
                            stringResource(R.string.preferences_save)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CookingSkillDropdown(
    selectedSkill: String,
    onSkillSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val skillOptions = listOf(
        "Any" to stringResource(R.string.skill_any),
        "Beginner" to stringResource(R.string.skill_beginner),
        "Intermediate" to stringResource(R.string.skill_intermediate),
        "Advanced" to stringResource(R.string.skill_advanced)
    )
    val selectedSkillLabel = skillOptions.firstOrNull { it.first == selectedSkill }?.second
        ?: selectedSkill
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = selectedSkillLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.preferences_cooking_skill_label)) },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 1.dp)
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            skillOptions.forEach { (skillValue, skillLabel) ->
                DropdownMenuItem(
                    text = { Text(skillLabel) },
                    onClick = {
                        onSkillSelected(skillValue)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PreferenceCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall
            )
            content()
        }
    }
}
