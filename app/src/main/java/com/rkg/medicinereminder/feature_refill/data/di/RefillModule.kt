package com.rkg.medicinereminder.feature_refill.data.di

import com.rkg.medicinereminder.core.database.AppDatabase
import com.rkg.medicinereminder.feature_refill.data.gateway.RefillStockGateway
import com.rkg.medicinereminder.feature_refill.data.local.StockDao
import com.rkg.medicinereminder.feature_refill.data.notification.RefillNotificationHelper
import com.rkg.medicinereminder.feature_refill.data.repository.StockRepositoryImpl
import com.rkg.medicinereminder.feature_refill.domain.notification.RefillNotifier
import com.rkg.medicinereminder.feature_refill.domain.repository.StockRepository
import com.rkg.medicinereminder.feature_reminder.domain.stock.StockGateway
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RefillDatabaseModule {
    @Provides
    fun provideStockDao(db: AppDatabase): StockDao = db.stockDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RefillBindingsModule {
    @Binds @Singleton
    abstract fun bindStockRepository(impl: StockRepositoryImpl): StockRepository

    @Binds @Singleton
    abstract fun bindRefillNotifier(impl: RefillNotificationHelper): RefillNotifier

    @Binds @Singleton
    abstract fun bindStockGateway(impl: RefillStockGateway): StockGateway
}