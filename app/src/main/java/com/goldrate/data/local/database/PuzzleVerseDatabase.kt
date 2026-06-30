package com.goldrate.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.goldrate.data.local.database.dao.AchievementDao
import com.goldrate.data.local.database.dao.ChallengeDao
import com.goldrate.data.local.database.dao.EconomyDao
import com.goldrate.data.local.database.dao.GameDao
import com.goldrate.data.local.database.dao.ProfileDao
import com.goldrate.data.local.database.dao.StatsDao
import com.goldrate.data.local.database.entity.ProfileEntity
import com.goldrate.data.local.database.entity.AchievementEntity
import com.goldrate.data.local.database.entity.ChallengeEntity
import com.goldrate.data.local.database.entity.EconomyEntity
import com.goldrate.data.local.database.entity.GameEntity
import com.goldrate.data.local.database.entity.StatsEntity

import com.goldrate.data.local.database.entity.GoldRateLogEntity
import com.goldrate.data.local.database.dao.GoldRateLogDao

@Database(
    entities = [
        GameEntity::class,
        StatsEntity::class,
        AchievementEntity::class,
        ChallengeEntity::class,
        EconomyEntity::class,
        ProfileEntity::class,
        GoldRateLogEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class GoldRateDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun statsDao(): StatsDao
    abstract fun achievementDao(): AchievementDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun economyDao(): EconomyDao
    abstract fun profileDao(): ProfileDao
    abstract fun goldRateLogDao(): GoldRateLogDao
}
