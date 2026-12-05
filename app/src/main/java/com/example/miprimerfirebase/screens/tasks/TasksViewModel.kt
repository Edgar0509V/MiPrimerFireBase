package com.example.miprimerfirebase.screens.tasks

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miprimerfirebase.model.Task
import com.example.miprimerfirebase.model.service.ConfigurationService
import com.example.miprimerfirebase.model.service.StorageService
import com.example.miprimerfirebase.model.service.impl.ConfigurationServiceImpl
import com.example.miprimerfirebase.model.service.impl.StorageServiceImpl
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TasksViewModel(
    private val storageService: StorageService = StorageServiceImpl(),
    private val configurationService: ConfigurationService = ConfigurationServiceImpl()
) : ViewModel() {
    val tasks = storageService.tasks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    var showEditButton = mutableStateOf(false)

    init {
        viewModelScope.launch {
            configurationService.fetchConfiguration()
            showEditButton.value = configurationService.isShowTaskEditButtonConfig
        }
    }

    fun onTaskCheckChange(task: Task, newCompleted: Boolean) {
        viewModelScope.launch {
            try {
                storageService.updateTask(task.copy(completed = newCompleted))
            } catch (e: Exception) {
                // Ignore race conditions if already updated
            }
        }
    }

    fun onDeleteTaskClick(task: Task) {
        viewModelScope.launch {
            try {
                storageService.deleteTask(task.id)
            } catch (e: Exception) {
                // Ignore if already deleted
            }
        }
    }

    fun onAddClick(openScreen: (String) -> Unit) {
        openScreen("EDIT_TASK_SCREEN?taskId=")
    }

    fun onTaskClick(task: Task, openScreen: (String) -> Unit) {
        openScreen("EDIT_TASK_SCREEN?taskId=${task.id}")
    }

    fun onSignOutClick(openAndPopUp: (String, String) -> Unit) {
        viewModelScope.launch {
            try {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                openAndPopUp("AUTH_SCREEN", "TASKS_SCREEN")
            } catch (e: Exception) {
                // Ignore
            }
        }
    }
}
