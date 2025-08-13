package com.example.myblind.di

import com.example.myblind.data.repository.ContentRepositoryImpl
import com.example.myblind.data.source.local.dao.ContentDao
import com.example.myblind.data.source.remote.api.ContentService
import com.example.myblind.domain.repository.ContentRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideContentRepository(
        contentService: ContentService,
        contentDao: ContentDao
    ): ContentRepository =
        ContentRepositoryImpl(contentService, contentDao)

}