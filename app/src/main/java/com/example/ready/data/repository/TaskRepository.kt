package com.example.ready.data.repository

import com.example.ready.data.model.Priority
import com.example.ready.data.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    fun getActiveTasks(): Flow<List<Task>>
    fun getCompletedTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Long): Task?
    suspend fun addTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(task: Task)
    suspend fun deleteCompletedTasks()
    suspend fun updateTaskCompletion(taskId: Long, isCompleted: Boolean)
    fun searchTasks(query: String): Flow<List<Task>>
}

class TaskRepositoryImpl(
    private val taskDao: com.example.ready.data.local.TaskDao
) : TaskRepository {
    override fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()
    override fun getActiveTasks(): Flow<List<Task>> = taskDao.getActiveTasks()
    override fun getCompletedTasks(): Flow<List<Task>> = taskDao.getCompletedTasks()
    override suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)
    override suspend fun addTask(task: Task): Long = taskDao.insertTask(task)
    override suspend fun updateTask(task: Task) = taskDao.updateTask(task)
    override suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)
    override suspend fun deleteCompletedTasks() = taskDao.deleteCompletedTasks()
    override suspend fun updateTaskCompletion(taskId: Long, isCompleted: Boolean) {
        taskDao.updateTaskCompletion(taskId, isCompleted)
    }
    override fun searchTasks(query: String): Flow<List<Task>> = taskDao.searchTasks(query)
}
