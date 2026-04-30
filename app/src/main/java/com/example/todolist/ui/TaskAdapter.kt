package com.example.todolist.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.R
import com.example.todolist.databinding.ItemTaskBinding
import com.example.todolist.model.TodoItem

class TaskAdapter(
    private val onCheckedChanged: (TodoItem, Boolean) -> Unit,
    private val onDeleteClicked: (TodoItem) -> Unit
) : ListAdapter<TodoItem, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    // Адаптер нужен только для отображения и обработки кликов по элементам списка.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: TodoItem) {
            // Во время bind сначала снимаю слушатель, чтобы не ловить лишние срабатывания.
            binding.taskCheckBox.setOnCheckedChangeListener(null)

            binding.taskCheckBox.isChecked = task.isDone
            binding.taskTitleTextView.text = task.title
            binding.taskStatusTextView.text = if (task.isDone) {
                binding.root.context.getString(R.string.task_status_done)
            } else {
                binding.root.context.getString(R.string.task_status_in_progress)
            }

            if (task.isDone) {
                binding.taskTitleTextView.paintFlags =
                    binding.taskTitleTextView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.taskStatusTextView.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.task_done_text)
                )
            } else {
                binding.taskTitleTextView.paintFlags =
                    binding.taskTitleTextView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.taskStatusTextView.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.task_secondary_text)
                )
            }

            binding.taskCheckBox.setOnCheckedChangeListener { _, isChecked ->
                onCheckedChanged(task, isChecked)
            }

            binding.deleteTaskButton.setOnClickListener {
                onDeleteClicked(task)
            }
        }
    }

    private class TaskDiffCallback : DiffUtil.ItemCallback<TodoItem>() {
        override fun areItemsTheSame(oldItem: TodoItem, newItem: TodoItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TodoItem, newItem: TodoItem): Boolean {
            return oldItem == newItem
        }
    }
}
