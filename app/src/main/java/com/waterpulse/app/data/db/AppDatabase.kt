package com.waterpulse.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.waterpulse.app.data.db.appSettings.AppSettingsDao
import com.waterpulse.app.data.db.appSettings.AppSettingsEntity
import com.waterpulse.app.data.db.notifications.NotificationEntity
import com.waterpulse.app.data.db.notifications.NotificationsDao
import com.waterpulse.app.data.db.records.RecordDao
import com.waterpulse.app.data.db.records.RecordEntity
import com.waterpulse.app.data.db.tips.TipInfoDao
import com.waterpulse.app.data.db.tips.TipInfoEntity
import com.waterpulse.app.data.db.typeConverters.AppSettingsTypeConverters
import com.waterpulse.app.data.db.typeConverters.ListConverters
import com.waterpulse.app.data.db.user.UserDao
import com.waterpulse.app.data.db.user.UserEntity

@Database(
    entities = [UserEntity::class, AppSettingsEntity::class, RecordEntity::class, TipInfoEntity::class, NotificationEntity::class],
    version = 9,
)
@TypeConverters(AppSettingsTypeConverters::class, ListConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun recordDao(): RecordDao
    abstract fun tipInfoDao(): TipInfoDao
    abstract fun notificationsDao(): NotificationsDao

}
