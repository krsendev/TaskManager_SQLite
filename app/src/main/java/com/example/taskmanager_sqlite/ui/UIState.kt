package com.example.taskmanager_sqlite.ui

import com.example.taskmanager_sqlite.data.Task
import com.example.taskmanager_sqlite.data.Category
import com.example.taskmanager_sqlite.data.TaskWithDetails

data class UIState(
    val list: List<TaskWithDetails> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val inputCategoryName: String = "",
    val inputTaskName: String = "",
    val inputContent: String = "",
    val loading: Boolean = true,
    val message: String? = null,
    val editedTask: Task? = null,
    val inputUserName: String = "",
    val savedUserName: String = "",
    val onlyNotCompleted: Boolean = false,
    val totalNotCompleted: Int = 0
) {
    val Editing: Boolean get() = editedTask != null
}