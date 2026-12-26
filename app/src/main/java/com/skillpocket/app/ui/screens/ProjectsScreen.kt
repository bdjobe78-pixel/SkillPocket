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
import com.skillpocket.app.data.local.ProjectEntity
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import kotlinx.coroutines.launch

@Composable
fun ProjectsScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val items by viewModel.projects.collectAsState(initial = emptyList())
    var form by remember { mutableStateOf(ProjectEntity()) }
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
        Text("Projects", style = MaterialTheme.typography.headlineMedium)

        Input("Project title", form.title) { form = form.copy(title = it) }
        Input("Your role", form.role) { form = form.copy(role = it) }
        Input("Summary", form.summary, 3) { form = form.copy(summary = it) }
        Input("Tools / Tech used", form.techStack) { form = form.copy(techStack = it) }
        Input("Link", form.link) { form = form.copy(link = it) }
        Input("Highlights", form.highlights, 3) { form = form.copy(highlights = it) }

        Button(
            onClick = {
                val item = form
                form = ProjectEntity()
                scope.launch { viewModel.repository.addOrUpdateProject(item) }
            },
            enabled = form.title.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (form.id == ProjectEntity().id) "Add Project" else "Update Project") }

        items.forEach { item ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            listOf(item.role, item.techStack)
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
                            if (form.id == item.id) form = ProjectEntity()
                            scope.launch { viewModel.repository.deleteProject(item) }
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
