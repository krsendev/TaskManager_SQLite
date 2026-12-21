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
    @OptIn(ExperimentalCoroutinesApi::class)
    val task: Flow<List<Task>> = settings.onlyNotCompleted.flatMapLatest { onlyNotCompleted ->
        if (onlyNotCompleted) {
            dao.showNotComplete()
        } else {
            dao.showAll()
        }
    }

    suspend fun add(name: String, description: String) {
        dao.insert(Task(name = name, description = description))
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

    suspend fun saveUserName(name: String) {
        settings.saveUserName(name)
    }

    suspend fun saveOnlyNotCompleted(value: Boolean) {
        settings.saveOnlyNotCompleted(value)
    }
}