package com.example.miprimerfirebase.model.service.impl

import com.example.miprimerfirebase.model.Task
import com.example.miprimerfirebase.model.service.AccountService
import com.example.miprimerfirebase.model.service.StorageService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.dataObjects
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

class StorageServiceImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: AccountService = AccountServiceImpl()
) : StorageService {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val tasks: Flow<List<Task>>
        get() = auth.currentUser.flatMapLatest { user ->
            if (user.id.isNotEmpty()) {
                firestore.collection(TASK_COLLECTION)
                    .whereEqualTo(USER_ID_FIELD, user.id)
                    .dataObjects<Task>()
            } else {
                flowOf(emptyList())
            }
        }

    override suspend fun getTask(taskId: String): Task? {
        return firestore.collection(TASK_COLLECTION)
            .document(taskId)
            .get()
            .await()
            .toObject<Task>()
    }

    override suspend fun saveTask(task: Task): String {
        val userId = auth.currentUserId
        val newTask = task.copy(userId = userId)
        return firestore.collection(TASK_COLLECTION)
            .add(newTask)
            .await()
            .id
    }

    override suspend fun updateTask(task: Task) {
        val userId = auth.currentUserId
        val updatedTask = task.copy(userId = if (task.userId.isBlank()) userId else task.userId)
        firestore.collection(TASK_COLLECTION)
            .document(task.id)
            .set(updatedTask)
            .await()
    }

    override suspend fun deleteTask(taskId: String) {
        firestore.collection(TASK_COLLECTION)
            .document(taskId)
            .delete()
            .await()
    }

    companion object {
        private const val TASK_COLLECTION = "tasks"
        private const val USER_ID_FIELD = "userId"
    }
}
