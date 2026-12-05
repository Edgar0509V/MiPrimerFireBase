package com.example.miprimerfirebase.model

import com.google.firebase.firestore.DocumentId

data class Task(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val priority: String = "",
    val completed: Boolean = false,
    val dueDate: String = "",
    val userId: String = ""
)
