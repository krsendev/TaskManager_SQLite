package com.example.taskmanager_sqlite.ui

import com.example.taskmanager_sqlite.data.Task

data class UIState(
    val list: List<Task> = emptyList(),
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