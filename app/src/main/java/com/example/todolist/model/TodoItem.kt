package com.example.todolist.model

// Простая модель одной задачи в моем списке дел.
// данныее
data class TodoItem(
    val id: Long,
    val title: String,
    val isDone: Boolean
)
