package com.hydroguru.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hydroguru.app.data.db.appSettings.AppSettingsDao
import com.hydroguru.app.data.db.appSettings.AppSettingsEntity
import com.hydroguru.app.data.db.notifications.NotificationEntity
import com.hydroguru.app.data.db.notifications.NotificationsDao
import com.hydroguru.app.data.db.records.RecordDao
import com.hydroguru.app.data.db.records.RecordEntity
import com.hydroguru.app.data.db.tips.TipInfoDao
import com.hydroguru.app.data.db.tips.TipInfoEntity
import com.hydroguru.app.data.db.typeConverters.AppSettingsTypeConverters
import com.hydroguru.app.data.db.typeConverters.ListConverters
import com.hydroguru.app.data.db.user.UserDao
import com.hydroguru.app.data.db.user.UserEntity
import com.hydroguru.app.data.db.user.dailygoals.DailyGoalDao
import com.hydroguru.app.data.db.user.dailygoals.DailyGoalEntity

@Database(
    entities = [UserEntity::class, AppSettingsEntity::class, RecordEntity::class, TipInfoEntity::class, NotificationEntity::class, DailyGoalEntity::class ],
    version = 10,
)

@TypeConverters(AppSettingsTypeConverters::class, ListConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun recordDao(): RecordDao
    abstract fun tipInfoDao(): TipInfoDao
    abstract fun notificationsDao(): NotificationsDao
    abstract fun dailyGoalDao(): DailyGoalDao
}