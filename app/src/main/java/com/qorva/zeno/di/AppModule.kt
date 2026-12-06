package com.qorva.zeno.di

import android.content.Context
import androidx.room.Room
import com.qorva.zeno.ai.AiProvider
import com.qorva.zeno.ai.GeminiAiProvider
import com.qorva.zeno.data.local.AgentTaskDao
import com.qorva.zeno.data.local.AppDatabase
import com.qorva.zeno.data.local.ChatDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "zeno_db").build()
    }

    @Provides
    fun provideChatDao(db: AppDatabase): ChatDao = db.chatDao()

    @Provides
    fun provideAgentTaskDao(db: AppDatabase): AgentTaskDao = db.agentTaskDao()

    @Provides
    @Singleton
    fun provideAiProvider(geminiAiProvider: GeminiAiProvider): AiProvider = geminiAiProvider
}
