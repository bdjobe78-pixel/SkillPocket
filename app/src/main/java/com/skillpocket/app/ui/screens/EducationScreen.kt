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
import com.skillpocket.app.data.local.EducationEntity
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import kotlinx.coroutines.launch

@Composable
fun EducationScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val items by viewModel.education.collectAsState(initial = emptyList())
    var form by remember { mutableStateOf(EducationEntity()) }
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
        Text("Education", style = MaterialTheme.typography.headlineMedium)

        Input("Degree / Exam", form.degree) { form = form.copy(degree = it) }
        Input("Institution", form.institution) { form = form.copy(institution = it) }
        Input("Year (e.g. 2022)", form.period) { form = form.copy(period = it) }
        Input("Result / GPA", form.grade) { form = form.copy(grade = it) }

        Button(
            onClick = {
                val item = form
                form = EducationEntity()
                scope.launch { viewModel.repository.addOrUpdateEducation(item) }
            },
            enabled = form.degree.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (form.id == EducationEntity().id) "Add Education" else "Update Education") }

        items.forEach { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.degree, style = MaterialTheme.typography.titleMedium)
                        Text(
                            listOf(item.institution, item.period, item.grade)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                        )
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
                            if (form.id == item.id) form = EducationEntity()
                            scope.launch { viewModel.repository.deleteEducation(item) }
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
