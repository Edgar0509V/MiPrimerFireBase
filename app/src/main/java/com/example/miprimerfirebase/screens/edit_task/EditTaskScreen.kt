package com.example.miprimerfirebase.screens.edit_task

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    taskId: String,
    popBackStack: () -> Unit,
    viewModel: EditTaskViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val task by viewModel.task
    val showEditButton by viewModel.showEditButton
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        viewModel.initialize(taskId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (taskId.isBlank()) "New task" else "Edit your task") })
        },
        floatingActionButton = {
            if (showEditButton) {
                FloatingActionButton(onClick = { viewModel.onDoneClick(popBackStack) }) {
                    Icon(Icons.Filled.Check, contentDescription = "Guardar tarea")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = task.title,
                onValueChange = { viewModel.onTitleChange(it) },
                label = { Text("Title") },
                enabled = showEditButton,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = task.description,
                onValueChange = { viewModel.onDescriptionChange(it) },
                label = { Text("Description") },
                enabled = showEditButton,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = task.dueDate,
                onValueChange = { viewModel.onDueDateChange(it) },
                label = { Text("Date") },
                enabled = showEditButton,
                readOnly = true,
                trailingIcon = {
                    if (showEditButton) {
                        IconButton(onClick = { showDatePicker = true }) {
                            Icon(Icons.Filled.DateRange, contentDescription = "Seleccionar fecha")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showDatePicker) {
            TaskDatePickerDialog(
                onDateSelected = { dateStr ->
                    viewModel.onDueDateChange(dateStr)
                },
                onDismiss = { showDatePicker = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDatePickerDialog(
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()
    val confirmEnabled = remember { derivedStateOf { datePickerState.selectedDateMillis != null } }

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
                        val dateString = formatter.format(Date(millis))
                        onDateSelected(dateString)
                    }
                    onDismiss()
                },
                enabled = confirmEnabled.value
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
