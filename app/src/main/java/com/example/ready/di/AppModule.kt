package com.example.ready.di

import android.content.Context
import com.example.ready.data.local.TaskDatabase
import com.example.ready.data.repository.TaskRepository
import com.example.ready.data.repository.TaskRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTaskDatabase(
        @ApplicationContext context: Context
    ) = TaskDatabase.getDatabase(context)

    @Provides
    @Singleton
    fun provideTaskDao(database: TaskDatabase) = database.taskDao()

    @Provides
    @Singleton
    fun provideTaskRepository(
        taskDao: com.example.ready.data.local.TaskDao
    ): TaskRepository = TaskRepositoryImpl(taskDao)
}
