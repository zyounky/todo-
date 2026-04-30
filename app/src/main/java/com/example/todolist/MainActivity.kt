package com.example.todolist
// простенький ToDoList
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityMainBinding
import com.example.todolist.ui.TaskAdapter
import com.example.todolist.ui.TodoViewModel

class MainActivity : AppCompatActivity() {

    // Binding храню как поле, чтобы было удобнее обращаться ко всем view из activity.
    private lateinit var binding: ActivityMainBinding

    // ViewModel оставил отдельно, чтобы логика экрана не лежала прямо в activity.
    private val viewModel: TodoViewModel by viewModels()

    // Адаптер отвечает только за отображение списка задач.
    private val taskAdapter = TaskAdapter(
        onCheckedChanged = { task, isChecked ->
            viewModel.toggleTask(task.id, isChecked)
        },
        onDeleteClicked = { task ->
            viewModel.deleteTask(task.id)
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Edge-to-edge оставляю и для XML-версии экрана.
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupInsets()
        setupToolbar()
        setupList()
        setupInput()
        observeState()
    }

    private fun setupInsets() {
        // Добавляю отступы от системных панелей, чтобы контент не наезжал на них.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            binding.toolbar.updatePadding(top = systemBars.top)
            binding.contentScroll.updatePadding(bottom = systemBars.bottom)

            insets
        }
    }

    private fun setupToolbar() {
        // Toolbar ставлю как обычную верхнюю панель экрана.
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = null
    }

    private fun setupList() {
        // Список задач делаю через RecyclerView с линейным layout manager.
        binding.tasksRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.tasksRecyclerView.adapter = taskAdapter
    }

    private fun setupInput() {
        // По кнопке добавляю новую задачу.
        binding.addTaskButton.setOnClickListener {
            viewModel.addTask()
        }

        // По Enter на клавиатуре тоже добавляю задачу.
        binding.taskInputEditText.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                viewModel.addTask()
                true
            } else {
                false
            }
        }

        // Текст из поля ввода сразу отправляю в ViewModel.
        binding.taskInputEditText.doAfterTextChanged { text ->
            viewModel.updateDraft(text?.toString().orEmpty())
        }
    }

    private fun observeState() {
        // Здесь подписываюсь на состояние экрана и просто обновляю view.
        viewModel.uiState.observe(this) { state ->
            if (binding.taskInputEditText.text?.toString() != state.draft) {
                binding.taskInputEditText.setText(state.draft)
                binding.taskInputEditText.setSelection(state.draft.length)
            }

            binding.totalValueTextView.text = state.tasks.size.toString()
            binding.completedValueTextView.text = state.completedCount.toString()
            binding.addTaskButton.isEnabled = state.draft.isNotBlank()
            binding.emptyStateTextView.visibility =
                if (state.tasks.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE

            taskAdapter.submitList(state.tasks)
        }
    }
}
