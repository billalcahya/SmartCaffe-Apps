package com.smartcaffe.smartcaffe.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.smartcaffe.smartcaffe.feature.auth.data.remote.AuthApiService
import com.smartcaffe.smartcaffe.feature.auth.data.repository.AuthRepositoryImpl
import com.smartcaffe.smartcaffe.feature.auth.domain.repository.AuthRepository
import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        apiService: AuthApiService,
        tokenDataStore: TokenDataStore
    ): AuthRepository {
        return AuthRepositoryImpl(apiService, tokenDataStore)
    }
}

