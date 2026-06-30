package com.goldrate.di

import android.content.Context
import androidx.room.Room
import com.goldrate.data.local.database.GoldRateDatabase
import com.goldrate.data.local.database.dao.AchievementDao
import com.goldrate.data.local.database.dao.ChallengeDao
import com.goldrate.data.local.database.dao.EconomyDao
import com.goldrate.data.local.database.dao.GameDao
import com.goldrate.data.local.database.dao.ProfileDao
import com.goldrate.data.local.database.dao.GoldRateLogDao
import com.goldrate.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GoldRateDatabase =
        Room.databaseBuilder(context, GoldRateDatabase::class.java, "goldrate.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: GoldRateDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: GoldRateDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: GoldRateDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: GoldRateDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: GoldRateDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: GoldRateDatabase): ProfileDao = db.profileDao()
    @Provides fun provideGoldRateLogDao(db: GoldRateDatabase): GoldRateLogDao = db.goldRateLogDao()
}
