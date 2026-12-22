package com.example.taskmanager_sqlite.ui

import com.example.taskmanager_sqlite.data.Task
import com.example.taskmanager_sqlite.data.Subtask
import com.example.taskmanager_sqlite.data.Category

sealed interface Event {
    data class TitleChanged(val value: String) : Event
    data class ContentChanged(val value: String) : Event
    data class CategoryNameChanged(val value: String) : Event
    data class CategorySelected(val categoryId: Long?) : Event
    data object AddCategory : Event
    data class DeleteCategory(val category: Category) : Event
    data class AddSubtask(val taskId: Long, val title: String) : Event
    data class ToggleSubtask(val subtask: Subtask) : Event
    data class DeleteSubtask(val subtask: Subtask) : Event
    data object Save : Event
    data class Delete(val id: Long) : Event
    data class Completed(val task: Task) : Event
    data class StartEdit(val task: Task) : Event
    data object CancelEdit : Event
    data class UserNameChanged(val value: String) : Event
    data object SaveUserName : Event
    data class ShowContentChange(val value: Boolean) : Event
}