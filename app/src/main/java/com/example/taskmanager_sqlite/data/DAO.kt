package com.example.taskmanager_sqlite.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DAO {
    @Query("SELECT * FROM task ORDER BY created_at DESC")
    fun showAll(): Flow<List<Task>>

    @Query("SELECT * FROM task WHERE completed = 0 ORDER BY created_at DESC")
    fun showNotComplete(): Flow<List<Task>>

    @Query("SELECT COUNT(*) FROM task WHERE completed = 0")
    fun countNotComplete(): Flow<Int>

    // CRUD
    @Insert
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("DELETE FROM task WHERE id = :id")
    suspend fun deleteById(id: Long)
}