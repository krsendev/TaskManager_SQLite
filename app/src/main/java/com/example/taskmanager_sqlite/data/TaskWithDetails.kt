package com.example.taskmanager_sqlite.data

import androidx.room.Embedded
import androidx.room.Relation

data class TaskWithDetails(
    @Embedded
    val task: Task,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "id"
    )
    val category: Category? = null,

    @Relation(
        parentColumn = "id",
        entityColumn = "task_id"
    )
    val subtask: List<Subtask> = emptyList()
)