package com.rkg.medicinereminder.feature_family.domain.repository

import com.rkg.medicinereminder.feature_reminder.domain.sync.DoseSyncGateway
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FamilyRepositoryModule {
    @Binds @Singleton
    abstract fun bindFamilyRepository(impl: FamilyRepositoryImpl): FamilyRepository

    @Binds @Singleton
    abstract fun bindDoseSyncGateway(impl: FamilyDoseSyncGateway): DoseSyncGateway
}