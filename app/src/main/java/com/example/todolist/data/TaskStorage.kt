package com.example.todolist.data

import android.content.Context
import com.example.todolist.model.TodoItem
import org.json.JSONException
import org.json.JSONArray
import org.json.JSONObject

class TaskStorage(context: Context) {

    // Для простоты храню задачи локально в SharedPreferences.
    private val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadTasks(): List<TodoItem> {
        // Если задач ещё нет, просто возвращаю пустой список.
        val rawTasks = preferences.getString(TASKS_KEY, null) ?: return emptyList()
        return try {
            // Сохраняю задачи в JSON-строке, поэтому здесь разбираю её обратно в список.
            val jsonArray = JSONArray(rawTasks)

            buildList {
                for (index in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(index)
                    add(
                        TodoItem(
                            id = item.getLong(KEY_ID),
                            title = item.getString(KEY_TITLE),
                            isDone = item.getBoolean(KEY_DONE)
                        )
                    )
                }
            }
        } catch (_: JSONException) {
            // Если данные вдруг повредились, приложение не падает, а стартует с пустого списка.
            emptyList()
        }
    }

    fun saveTasks(tasks: List<TodoItem>) {
        // Перед сохранением перевожу список задач в JSON-массив.
        val jsonArray = JSONArray()

        tasks.forEach { task ->
            jsonArray.put(
                JSONObject().apply {
                    put(KEY_ID, task.id)
                    put(KEY_TITLE, task.title)
                    put(KEY_DONE, task.isDone)
                }
            )
        }

        preferences.edit().putString(TASKS_KEY, jsonArray.toString()).apply()
    }

    private companion object {
        // Все ключи хранения вынес отдельно, чтобы не дублировать строки в коде.
        const val PREFS_NAME = "todo_list_storage"
        const val TASKS_KEY = "tasks"
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_DONE = "done"
    }
}
