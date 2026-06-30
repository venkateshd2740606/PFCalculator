package com.pfcalculator.di

import android.content.Context
import androidx.room.Room
import com.pfcalculator.data.local.database.PFCalculatorDatabase
import com.pfcalculator.data.local.database.dao.AchievementDao
import com.pfcalculator.data.local.database.dao.ChallengeDao
import com.pfcalculator.data.local.database.dao.EconomyDao
import com.pfcalculator.data.local.database.dao.GameDao
import com.pfcalculator.data.local.database.dao.ProfileDao
import com.pfcalculator.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): PFCalculatorDatabase =
        Room.databaseBuilder(context, PFCalculatorDatabase::class.java, "pfcalculator.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: PFCalculatorDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: PFCalculatorDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: PFCalculatorDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: PFCalculatorDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: PFCalculatorDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: PFCalculatorDatabase): ProfileDao = db.profileDao()
}
