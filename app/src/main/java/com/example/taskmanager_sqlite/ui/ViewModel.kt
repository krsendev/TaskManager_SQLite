package com.example.taskmanager_sqlite.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager_sqlite.data.Category
import com.example.taskmanager_sqlite.data.TMDatabase
import com.example.taskmanager_sqlite.data.TaskWithDetails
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
                repository.categories,
                repository.userName,
                repository.onlyNotCompleted,
                repository.totalNotComplete
            ) { list, categories, name, onlyNotCompleted, total ->
                Data(list, categories, name, onlyNotCompleted, total)
            }.collect { data ->
                _uiState.update { state ->
                    val inputUserName = if (isInputNamePrepared) state.inputUserName else data.name
                    isInputNamePrepared = true
                    state.copy(
                        list = data.list,
                        categories = data.categories,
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
            is Event.CategoryNameChanged -> {
                _uiState.update { it.copy(inputCategoryName = event.value) }
            }
            is Event.CategorySelected -> {
                _uiState.update { it.copy(selectedCategoryId = event.categoryId) }
            }
            is Event.AddCategory -> {
                val categoryName = _uiState.value.inputCategoryName.trim()
                if (categoryName.isBlank()) {
                    _uiState.update { it.copy(message = "Nama kategori tidak boleh kosong") }
                    return
                }
                viewModelScope.launch {
                    repository.addCategory(categoryName)
                    _uiState.update {
                        it.copy(
                            inputCategoryName = "",
                            message = "Kategori ditambahkan"
                        )
                    }
                }
            }
            is Event.DeleteCategory -> {
                viewModelScope.launch {
                    repository.deleteCategory(event.category)
                    _uiState.update { state ->
                        state.copy(
                            selectedCategoryId = if (state.selectedCategoryId == event.category.id) null else state.selectedCategoryId,
                            message = "Kategori dihapus"
                        )
                    }
                }
            }
            is Event.AddSubtask -> {
                if (event.title.isBlank()) {
                    _uiState.update { it.copy(message = "Subtugas tidak boleh kosong") }
                    return
                }
                viewModelScope.launch {
                    repository.addSubtask(event.taskId, event.title)
                }
            }
            is Event.ToggleSubtask -> {
                viewModelScope.launch {
                    repository.toggleSubtask(event.subtask)
                }
            }
            is Event.DeleteSubtask -> {
                viewModelScope.launch {
                    repository.deleteSubtask(event.subtask)
                }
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
                                description = currentState.inputContent,
                                categoryId = currentState.selectedCategoryId
                            )
                        )
                        _uiState.update {
                            it.copy(
                                editedTask = null,
                                inputTaskName = "",
                                inputContent = "",
                                selectedCategoryId = null,
                                message = "Tugas diperbarui"
                            )
                        }
                    } else {
                        repository.add(
                            name = currentState.inputTaskName,
                            description = currentState.inputContent,
                            categoryId = currentState.selectedCategoryId
                        )
                        _uiState.update {
                            it.copy(
                                inputTaskName = "",
                                inputContent = "",
                                selectedCategoryId = null,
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
                        inputContent = event.task.description,
                        selectedCategoryId = event.task.categoryId
                    )
                }
            }
            is Event.CancelEdit -> {
                _uiState.update {
                    it.copy(
                        editedTask = null,
                        inputTaskName = "",
                        inputContent = "",
                        selectedCategoryId = null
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
        val list: List<TaskWithDetails>,
        val categories: List<Category>,
        val name: String,
        val onlyNotCompleted: Boolean,
        val total: Int
    )
}
