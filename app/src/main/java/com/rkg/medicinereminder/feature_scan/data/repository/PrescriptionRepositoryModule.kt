package com.rkg.medicinereminder.feature_scan.data.repository

import com.rkg.medicinereminder.feature_scan.domain.repository.PrescriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PrescriptionRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPrescriptionRepository(impl: PrescriptionRepositoryImpl): PrescriptionRepository
}