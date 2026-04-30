package com.example.todolist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.todolist.data.TaskStorage
import com.example.todolist.model.TodoItem

data class TodoUiState(
    val draft: String = "",
    val tasks: List<TodoItem> = emptyList()
) {
    // Это вычисляемое свойство использую для блока статистики на главном экране.
    val completedCount: Int
        get() = tasks.count { it.isDone }
}

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    // Отдельно вынес хранение задач, чтобы экран не зависел от деталей сохранения.
    private val storage = TaskStorage(application)

    // При старте сразу подгружаю ранее сохранённые задачи.
    private val _uiState = MutableLiveData(TodoUiState(tasks = storage.loadTasks()))
    val uiState: LiveData<TodoUiState> = _uiState

    fun updateDraft(value: String) {
        // Здесь просто обновляю текущее содержимое поля ввода.
        val currentState = _uiState.value ?: TodoUiState()
        _uiState.value = currentState.copy(draft = value)
    }

    fun addTask() {
        // Лишние пробелы убираю заранее, чтобы не добавлять пустые задачи.
        val currentState = _uiState.value ?: TodoUiState()
        val title = currentState.draft.trim()
        if (title.isEmpty()) return

        // В качестве id использую текущее время, этого достаточно для такого приложения.
        val newTask = TodoItem(
            id = System.currentTimeMillis(),
            title = title,
            isDone = false
        )

        // Новую задачу добавляю в начало списка, чтобы она сразу была сверху.
        saveState(
            currentState.copy(
                draft = "",
                tasks = listOf(newTask) + currentState.tasks
            )
        )
    }

    fun toggleTask(taskId: Long, isDone: Boolean) {
        // Здесь меняю состояние только у той задачи, по которой нажали.
        val currentState = _uiState.value ?: TodoUiState()
        saveState(
            currentState.copy(
                tasks = currentState.tasks.map { task ->
                    if (task.id == taskId) {
                        task.copy(isDone = isDone)
                    } else {
                        task
                    }
                }
            )
        )
    }

    fun deleteTask(taskId: Long) {
        // Удаление делаю через фильтрацию списка по id.
        val currentState = _uiState.value ?: TodoUiState()
        saveState(
            currentState.copy(
                tasks = currentState.tasks.filterNot { it.id == taskId }
            )
        )
    }

    private fun saveState(newState: TodoUiState) {
        // Сначала обновляю состояние экрана, затем сохраняю его локально.
        _uiState.value = newState
        storage.saveTasks(newState.tasks)
    }
}
