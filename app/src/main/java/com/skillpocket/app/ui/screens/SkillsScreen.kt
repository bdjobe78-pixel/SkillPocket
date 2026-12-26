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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.skillpocket.app.data.local.SkillEntity
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import kotlinx.coroutines.launch

@Composable
fun SkillsScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val skills by viewModel.skills.collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var level by remember { mutableFloatStateOf(50f) }
    val scope = rememberCoroutineScope()
    val scroll = rememberScrollState()
    var editId by remember { mutableStateOf(SkillEntity().id) }
    val newId = SkillEntity().id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(scroll)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text(tr("← Back to Dashboard")) }
        Header3D("My Skills")

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(tr("Skill name")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text(tr("Category")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("${if (Lang.bengali) "মাত্রা" else "Level"}: ${level.toInt()}%")
        Slider(value = level, onValueChange = { level = it }, valueRange = 0f..100f)

        Button3D(
            onClick = {
                val item = SkillEntity(
                    id = editId,
                    name = name.trim(),
                    category = category.trim(),
                    levelPercent = level.toInt()
                )
                editId = newId
                name = ""
                category = ""
                level = 50f
                scope.launch { viewModel.repository.addOrUpdateSkill(item) }
            },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text(tr(if (editId == newId) "Add Skill" else "Update Skill")) }

        skills.forEach { skill ->
            Card3D(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(skill.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            listOf(skill.category, "${skill.levelPercent}%")
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                        )
                    }
                    Column {
                    TextButton(
                        onClick = {
                            name = skill.name
                            category = skill.category
                            level = skill.levelPercent.toFloat()
                            editId = skill.id
                            scope.launch { scroll.animateScrollTo(0) }
                        }
                    ) { Text(tr("Edit")) }
                    TextButton(
                        onClick = {
                            if (editId == skill.id) {
                                editId = newId
                                name = ""
                                category = ""
                                level = 50f
                            }
                            scope.launch { viewModel.repository.deleteSkill(skill) }
                        }
                    ) { Text(tr("Delete")) }
                    }
                }
            }
        }
    }
}
