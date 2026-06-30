package com.goldrate.di

import com.goldrate.data.repository.ChallengeRepositoryImpl
import com.goldrate.data.repository.GameRepositoryImpl
import com.goldrate.data.repository.GoldRateRepositoryImpl
import com.goldrate.data.repository.PreferencesRepositoryImpl
import com.goldrate.data.repository.ProgressionRepositoryImpl
import com.goldrate.domain.repository.ChallengeRepository
import com.goldrate.domain.repository.GameRepository
import com.goldrate.domain.repository.GoldRateRepository
import com.goldrate.domain.repository.PreferencesRepository
import com.goldrate.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindGoldRateRepository(impl: GoldRateRepositoryImpl): GoldRateRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
