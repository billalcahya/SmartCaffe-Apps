package com.smartcaffe.smartcaffe.di

import android.content.Context
import com.smartcaffe.smartcaffe.core.data.local.TokenDataStore
import com.smartcaffe.smartcaffe.feature.auth.data.remote.AuthApiService
import com.smartcaffe.smartcaffe.feature.auth.data.repository.AuthRepositoryImpl
import com.smartcaffe.smartcaffe.feature.auth.domain.repository.AuthRepository
import com.smartcaffe.smartcaffe.feature.category.data.remote.CategoryApiService
import com.smartcaffe.smartcaffe.feature.category.data.repository.CategoryRepositoryImpl
import com.smartcaffe.smartcaffe.feature.category.domain.repository.CategoryRepository
import com.smartcaffe.smartcaffe.feature.dashboard.data.remote.DashboardApiService
import com.smartcaffe.smartcaffe.feature.dashboard.data.repository.DashboardRepositoryImpl
import com.smartcaffe.smartcaffe.feature.dashboard.domain.repository.DashboardRepository
import com.smartcaffe.smartcaffe.feature.inventory.data.remote.InventoryApiService
import com.smartcaffe.smartcaffe.feature.inventory.data.repository.InventoryRepositoryImpl
import com.smartcaffe.smartcaffe.feature.inventory.domain.repository.InventoryRepository
import com.smartcaffe.smartcaffe.feature.product.data.remote.ProductApiService
import com.smartcaffe.smartcaffe.feature.product.data.repository.ProductRepositoryImpl
import com.smartcaffe.smartcaffe.feature.product.domain.repository.ProductRepository
import com.smartcaffe.smartcaffe.feature.profile.data.remote.ProfileApiService
import com.smartcaffe.smartcaffe.feature.profile.data.repository.ProfileRepositoryImpl
import com.smartcaffe.smartcaffe.feature.profile.domain.repository.ProfileRepository
import com.smartcaffe.smartcaffe.feature.report.data.remote.ReportApiService
import com.smartcaffe.smartcaffe.feature.report.data.repository.ReportRepositoryImpl
import com.smartcaffe.smartcaffe.feature.report.domain.repository.ReportRepository
import com.smartcaffe.smartcaffe.feature.transaction.data.remote.TransactionApiService
import com.smartcaffe.smartcaffe.feature.transaction.data.repository.TransactionRepositoryImpl
import com.smartcaffe.smartcaffe.feature.transaction.domain.repository.TransactionRepository
import com.smartcaffe.smartcaffe.feature.user.data.remote.UserApiService
import com.smartcaffe.smartcaffe.feature.user.data.repository.UserRepositoryImpl
import com.smartcaffe.smartcaffe.feature.user.domain.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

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

    @Provides
    @Singleton
    fun provideDashboardApiService(retrofit: Retrofit): DashboardApiService {
        return retrofit.create(DashboardApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDashboardRepository(
        apiService: DashboardApiService,
        transactionRepository: TransactionRepository,
        productRepository: ProductRepository
    ): DashboardRepository {
        return DashboardRepositoryImpl(apiService, transactionRepository, productRepository)
    }

    @Provides
    @Singleton
    fun provideCategoryApiService(retrofit: Retrofit): CategoryApiService {
        return retrofit.create(CategoryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCategoryRepository(
        apiService: CategoryApiService
    ): CategoryRepository {
        return CategoryRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideProductApiService(retrofit: Retrofit): ProductApiService {
        return retrofit.create(ProductApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideInventoryApiService(retrofit: Retrofit): InventoryApiService {
        return retrofit.create(InventoryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideTransactionApiService(retrofit: Retrofit): TransactionApiService {
        return retrofit.create(TransactionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService {
        return retrofit.create(UserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProfileApiService(retrofit: Retrofit): ProfileApiService {
        return retrofit.create(ProfileApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideReportApiService(retrofit: Retrofit): ReportApiService {
        return retrofit.create(ReportApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProductRepository(
        apiService: ProductApiService,
        @ApplicationContext context: Context
    ): ProductRepository {
        return ProductRepositoryImpl(apiService, context)
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        apiService: TransactionApiService
    ): TransactionRepository {
        return TransactionRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideInventoryRepository(
        apiService: InventoryApiService
    ): InventoryRepository {
        return InventoryRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideReportRepository(
        apiService: ReportApiService
    ): ReportRepository {
        return ReportRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        apiService: ProfileApiService
    ): ProfileRepository {
        return ProfileRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        apiService: UserApiService
    ): UserRepository {
        return UserRepositoryImpl(apiService)
    }
}
