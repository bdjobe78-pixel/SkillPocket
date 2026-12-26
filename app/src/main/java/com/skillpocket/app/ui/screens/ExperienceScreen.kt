package com.skillpocket.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.skillpocket.app.data.local.ExperienceEntity
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import kotlinx.coroutines.launch

@Composable
fun ExperienceScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val items by viewModel.experiences.collectAsState(initial = emptyList())
    var form by remember { mutableStateOf(ExperienceEntity()) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(scroll)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Back to Dashboard") }
        Text("Experience", style = MaterialTheme.typography.headlineMedium)

        Input("Job title", form.role) { form = form.copy(role = it) }
        Input("Company", form.company) { form = form.copy(company = it) }
        Input("Period (e.g. 2023 - 2025)", form.period) { form = form.copy(period = it) }
        Input("Description", form.description, 3) { form = form.copy(description = it) }

        Button(
            onClick = {
                val item = form
                form = ExperienceEntity()
                scope.launch { viewModel.repository.addOrUpdateExperience(item) }
            },
            enabled = form.role.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (form.id == ExperienceEntity().id) "Add Experience" else "Update Experience") }

        items.forEach { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.role, style = MaterialTheme.typography.titleMedium)
                        Text(
                            listOf(item.company, item.period)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                        )
                        if (item.description.isNotBlank()) Text(item.description)
                    }
                    Column {
                    TextButton(
                        onClick = {
                            form = item
                            scope.launch { scroll.animateScrollTo(0) }
                        }
                    ) { Text("Edit") }
                    TextButton(
                        onClick = {
                            if (form.id == item.id) form = ExperienceEntity()
                            scope.launch { viewModel.repository.deleteExperience(item) }
                        }
                    ) { Text("Delete") }
                    }
                }
            }
        }
    }
}

@Composable
private fun Input(
    label: String,
    value: String,
    lines: Int = 1,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = lines == 1,
        minLines = lines,
        modifier = Modifier.fillMaxWidth()
    )
}
