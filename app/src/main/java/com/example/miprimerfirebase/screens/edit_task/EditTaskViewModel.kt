package com.example.miprimerfirebase.screens.edit_task

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimerfirebase.model.Task
import com.example.miprimerfirebase.model.service.ConfigurationService
import com.example.miprimerfirebase.model.service.StorageService
import com.example.miprimerfirebase.model.service.impl.ConfigurationServiceImpl
import com.example.miprimerfirebase.model.service.impl.StorageServiceImpl
import kotlinx.coroutines.launch

class EditTaskViewModel(
    private val storageService: StorageService = StorageServiceImpl(),
    private val configurationService: ConfigurationService = ConfigurationServiceImpl()
) : ViewModel() {
    var task = mutableStateOf(Task())
    var showEditButton = mutableStateOf(true)

    init {
        viewModelScope.launch {
            configurationService.fetchConfiguration()
            showEditButton.value = configurationService.isShowTaskEditButtonConfig
        }
    }

    fun initialize(taskId: String) {
        if (taskId.isNotBlank()) {
            viewModelScope.launch {
                storageService.getTask(taskId)?.let {
                    task.value = it
                }
            }
        }
    }

    fun onTitleChange(newValue: String) {
        task.value = task.value.copy(title = newValue)
    }

    fun onDescriptionChange(newValue: String) {
        task.value = task.value.copy(description = newValue)
    }

    fun onDueDateChange(newValue: String) {
        task.value = task.value.copy(dueDate = newValue)
    }

    fun onDoneClick(popBackStack: () -> Unit) {
        viewModelScope.launch {
            val editedTask = task.value
            if (editedTask.id.isBlank()) {
                storageService.saveTask(editedTask)
            } else {
                storageService.updateTask(editedTask)
            }
            popBackStack()
        }
    }
}
