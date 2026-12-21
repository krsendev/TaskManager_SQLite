package com.example.taskmanager_sqlite.ui

import com.example.taskmanager_sqlite.data.Task

sealed interface Event {
    data class TitleChanged(val value: String) : Event
    data class ContentChanged(val value: String) : Event
    data object Save : Event
    data class Delete(val id: Long) : Event
    data class Completed(val task: Task) : Event
    data class StartEdit(val task: Task) : Event
    data object CancelEdit : Event
    data class UserNameChanged(val value: String) : Event
    data object SaveUserName : Event
    data class ShowContentChange(val value: Boolean) : Event
}