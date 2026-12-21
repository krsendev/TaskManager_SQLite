package com.example.taskmanager_sqlite.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager_sqlite.data.TMDatabase
import com.example.taskmanager_sqlite.data.Repository
import com.example.taskmanager_sqlite.data.DataStoreSettings
import com.example.taskmanager_sqlite.data.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = Repository(
        dao = TMDatabase.getInstance(application).dao(),
        settings = DataStoreSettings(application)
    )
    private val _uiState = MutableStateFlow(UIState())
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()

    private var isInputNamePrepared = false

    init {
        viewModelScope.launch {
            combine(
                repository.task,
                repository.userName,
                repository.onlyNotCompleted,
                repository.totalNotComplete
            ) { list, name, onlyNotCompleted, total ->
                Data(list, name, onlyNotCompleted, total)
            }.collect { data ->
                _uiState.update { state ->
                    val inputUserName = if (isInputNamePrepared) state.inputUserName else data.name
                    isInputNamePrepared = false
                    state.copy(
                        list = data.list,
                        savedUserName = data.name,
                        inputUserName = inputUserName,
                        onlyNotCompleted = data.onlyNotCompleted,
                        totalNotCompleted = data.total,
                        loading = false
                    )
                }
            }
        }
    }

    fun onEvent(event: Event) {
        when (event) {
            is Event.TitleChanged -> {
                _uiState.update { it.copy(inputTaskName = event.value) }
            }
            is Event.ContentChanged -> {
                _uiState.update { it.copy(inputContent = event.value) }
            }
            is Event.Save -> {
                val currentState = _uiState.value
                if (currentState.inputTaskName.isBlank()) {
                    _uiState.update { it.copy(message = "Judul tugas tidak boleh kosong") }
                    return
                }
                viewModelScope.launch {
                    val edited = currentState.editedTask
                    if (edited != null) {
                        repository.change(
                            edited.copy(
                                name = currentState.inputTaskName,
                                description = currentState.inputContent
                            )
                        )
                        _uiState.update {
                            it.copy(
                                editedTask = null,
                                inputTaskName = "",
                                inputContent = "",
                                message = "Tugas diperbarui"
                            )
                        }
                    } else {
                        repository.add(currentState.inputTaskName, currentState.inputContent)
                        _uiState.update {
                            it.copy(
                                inputTaskName = "",
                                inputContent = "",
                                message = "Tugas ditambahkan"
                            )
                        }
                    }
                }
            }
            is Event.Delete -> {
                viewModelScope.launch {
                    repository.delete(event.id)
                    _uiState.update { it.copy(message = "Tugas dihapus") }
                }
            }
            is Event.Completed -> {
                viewModelScope.launch {
                    repository.changeToCompleted(event.task)
                }
            }
            is Event.StartEdit -> {
                _uiState.update {
                    it.copy(
                        editedTask = event.task,
                        inputTaskName = event.task.name,
                        inputContent = event.task.description
                    )
                }
            }
            is Event.CancelEdit -> {
                _uiState.update {
                    it.copy(
                        editedTask = null,
                        inputTaskName = "",
                        inputContent = ""
                    )
                }
            }
            is Event.UserNameChanged -> {
                _uiState.update { it.copy(inputUserName = event.value) }
            }
            is Event.SaveUserName -> {
                viewModelScope.launch {
                    val name = _uiState.value.inputUserName
                    repository.saveUserName(name)
                    _uiState.update { it.copy(message = "Nama berhasil disimpan") }
                }
            }
            is Event.ShowContentChange -> {
                viewModelScope.launch {
                    repository.saveOnlyNotCompleted(event.value)
                }
            }
        }
    }

    private data class Data(
        val list: List<Task>,
        val name: String,
        val onlyNotCompleted: Boolean,
        val total: Int
    )
}
