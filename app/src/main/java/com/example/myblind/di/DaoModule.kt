package com.example.myblind.di

import com.example.myblind.data.source.local.dao.ContentDao
import com.example.myblind.data.source.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DaoModule {


    @Provides
    @Singleton
    fun provideContentDao(appDatabase: AppDatabase): ContentDao {
        return appDatabase.contentDao()
    }

}