package com.gowth.myhub.ui.tasks

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gowth.myhub.data.database.AppDatabase
import com.gowth.myhub.data.model.Task
import com.gowth.myhub.data.repository.DefaultTaskRepository
import com.gowth.myhub.data.repository.TaskRepository
import com.gowth.myhub.reminder.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import java.util.Calendar

enum class TaskFilter {
    ALL,
    TODAY,
    PENDING,
    OVERDUE,
    COMPLETED
}

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val totalCount: Int = 0,
    val pendingCount: Int = 0,
    val completedCount: Int = 0,
    val overdueCount: Int = 0,
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val isLoading: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true
)

class TasksViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    private val _hasNotificationPermission = MutableStateFlow(true)
    private val _canScheduleExactAlarms = MutableStateFlow(true)

    val uiState: StateFlow<TasksUiState> = combine(
        repository.allTasks,
        _filter,
        _hasNotificationPermission,
        _canScheduleExactAlarms
    ) { allTasks, filter, notifPerm, exactAlarmPerm ->
        val now = System.currentTimeMillis()
        val total = allTasks.size
        val completed = allTasks.count { it.isDone }
        val pending = total - completed
        val overdue = allTasks.count { !it.isDone && it.dueTime != null && it.dueTime < now }

        val startOfDay = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val endOfDay = startOfDay + 86400000L - 1L

        val filteredTasks = when (filter) {
            TaskFilter.ALL -> allTasks
            TaskFilter.TODAY -> allTasks.filter { it.dueTime != null && it.dueTime in startOfDay..endOfDay }
            TaskFilter.PENDING -> allTasks.filter { !it.isDone }
            TaskFilter.OVERDUE -> allTasks.filter { !it.isDone && it.dueTime != null && it.dueTime < now }
            TaskFilter.COMPLETED -> allTasks.filter { it.isDone }
        }

        TasksUiState(
            tasks = filteredTasks,
            totalCount = total,
            pendingCount = pending,
            completedCount = completed,
            overdueCount = overdue,
            selectedFilter = filter,
            isLoading = false,
            hasNotificationPermission = notifPerm,
            canScheduleExactAlarms = exactAlarmPerm
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TasksUiState(isLoading = true)
    )

    fun setFilter(filter: TaskFilter) {
        _filter.value = filter
    }

    fun updatePermissions(hasNotificationPermission: Boolean, canScheduleExactAlarms: Boolean) {
        _hasNotificationPermission.value = hasNotificationPermission
        _canScheduleExactAlarms.value = canScheduleExactAlarms
    }

    fun addTask(
        title: String,
        notes: String = "",
        dueTime: Long? = null,
        priority: Int = 1,
        category: String = "General",
        recurringType: String = "NONE"
    ) {
        viewModelScope.launch {
            repository.addTask(
                title = title,
                notes = notes,
                dueTime = dueTime,
                priority = priority,
                category = category,
                subtasksJson = "[]",
                recurringType = recurringType,
                recurringDays = 0
            )
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun toggleTaskDone(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskDone(task)
        }
    }

    companion object {
        fun provideFactory(
            repository: TaskRepository,
            context: Context
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val vm = TasksViewModel(repository)
                    vm.updatePermissions(
                        AlarmScheduler.hasNotificationPermission(context),
                        AlarmScheduler.canScheduleExactAlarms(context)
                    )
                    return vm as T
                }
            }

        fun provideFactory(context: Context): ViewModelProvider.Factory {
            val db = AppDatabase.getInstance(context)
            val repository = DefaultTaskRepository(db.taskDao(), context.applicationContext)
            return provideFactory(repository, context)
        }
    }
}
