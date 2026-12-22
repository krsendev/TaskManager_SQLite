package com.example.taskmanager_sqlite.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

class Repository(
    private val dao: DAO,
    private val settings: DataStoreSettings
) {
    val userName: Flow<String> = settings.userName
    val onlyNotCompleted: Flow<Boolean> = settings.onlyNotCompleted
    val totalNotComplete: Flow<Int> = dao.countNotComplete()
    val categories: Flow<List<Category>> = dao.getAllCategories()

    @OptIn(ExperimentalCoroutinesApi::class)
    val task: Flow<List<TaskWithDetails>> = settings.onlyNotCompleted.flatMapLatest { onlyNotCompleted ->
        if (onlyNotCompleted) {
            dao.showNotCompleteWithDetails()
        } else {
            dao.showAllWithDetails()
        }
    }

    suspend fun add(name: String, description: String, categoryId: Long? = null) {
        dao.insert(Task(name = name, description = description, categoryId = categoryId))
    }

    suspend fun change(task: Task) {
        dao.update(task)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun changeToCompleted(task: Task) {
        dao.update(task.copy(completed = !task.completed))
    }

    suspend fun addCategory(name: String) {
        dao.insertCategory(Category(name = name.trim()))
    }

    suspend fun deleteCategory(category: Category) {
        dao.deleteCategory(category)
    }

    suspend fun addSubtask(taskId: Long, title: String) {
        dao.insertSubtask(Subtask(taskId = taskId, title = title.trim()))
    }

    suspend fun toggleSubtask(subtask: Subtask) {
        dao.updateSubtask(subtask.copy(completed = !subtask.completed))
    }

    suspend fun deleteSubtask(subtask: Subtask) {
        dao.deleteSubtask(subtask)
    }

    suspend fun saveUserName(name: String) {
        settings.saveUserName(name)
    }

    suspend fun saveOnlyNotCompleted(value: Boolean) {
        settings.saveOnlyNotCompleted(value)
    }
}