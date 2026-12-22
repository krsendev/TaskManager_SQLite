package com.example.taskmanager_sqlite.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DAO {
    @Transaction
    @Query("SELECT * FROM task ORDER BY created_at DESC")
    fun showAllWithDetails(): Flow<List<TaskWithDetails>>

    @Transaction
    @Query("SELECT * FROM task WHERE completed = 0 ORDER BY created_at DESC")
    fun showNotCompleteWithDetails(): Flow<List<TaskWithDetails>>

    @Query("SELECT COUNT(*) FROM task WHERE completed = 0")
    fun countNotComplete(): Flow<Int>

    @Insert
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("DELETE FROM task WHERE id = :id")
    suspend fun deleteById(id: Long)

    // CRUD Category
    @Query("SELECT * FROM category ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Insert
    suspend fun insertSubtask(subtask: Subtask)

    @Update
    suspend fun updateSubstak(subtask: Subtask)

    @Delete
    suspend fun deleteSubtask(subtask: Subtask)
}