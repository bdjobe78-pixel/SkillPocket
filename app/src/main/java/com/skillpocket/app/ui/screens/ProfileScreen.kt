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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.skillpocket.app.data.local.ProfileEntity
import com.skillpocket.app.ui.viewmodel.SkillPocketViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(viewModel: SkillPocketViewModel, onBack: () -> Unit) {
    val saved by viewModel.profile.collectAsState(initial = null)
    var form by remember { mutableStateOf(ProfileEntity()) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(saved) { saved?.let { form = it } }

    fun change(value: ProfileEntity) {
        form = value
        message = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text(tr("← Back to Dashboard")) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Header3D("My Profile", Modifier.weight(1f).padding(end = 12.dp))
            PhotoBox()
        }

        Field("Full name", form.fullName) { change(form.copy(fullName = it)) }
        Field("Headline / Job title", form.headline) { change(form.copy(headline = it)) }
        Field("Email", form.email) { change(form.copy(email = it)) }
        Field("Phone", form.phone) { change(form.copy(phone = it)) }
        Field("Location", form.location) { change(form.copy(location = it)) }
        Field("Website", form.website) { change(form.copy(website = it)) }
        Field("Summary", form.summary, lines = 4) { change(form.copy(summary = it)) }

        Button3D(
            onClick = {
                scope.launch {
                    viewModel.repository.saveProfile(form)
                    message = "Saved ✓"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(tr("Save")) }

        Text(message, color = MaterialTheme.colorScheme.primary)

        BackupSection(viewModel)
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    lines: Int = 1,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(tr(label)) },
        singleLine = lines == 1,
        minLines = lines,
        modifier = Modifier.fillMaxWidth()
    )
}
