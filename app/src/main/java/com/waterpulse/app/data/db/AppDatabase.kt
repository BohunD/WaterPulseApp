package com.waterpulse.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.waterpulse.app.data.db.appSettings.AppSettingsDao
import com.waterpulse.app.data.db.appSettings.AppSettingsEntity
import com.waterpulse.app.data.db.records.RecordDao
import com.waterpulse.app.data.db.records.RecordEntity
import com.waterpulse.app.data.db.typeConverters.AppSettingsTypeConverters
import com.waterpulse.app.data.db.user.UserDao
import com.waterpulse.app.data.db.user.UserEntity

@Database(entities = [UserEntity::class, AppSettingsEntity::class, RecordEntity::class], version = 3)
@TypeConverters(AppSettingsTypeConverters::class,)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun recordDao(): RecordDao
    companion object {
        val MIGRATION_1_2 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
            CREATE TABLE app_settings_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                notificationsEnabled INTEGER NOT NULL,
                notificationsIntervalMillis INTEGER NOT NULL,
                notificationsStart TEXT NOT NULL,
                notificationsEnd TEXT NOT NULL,
                customNotificationMessage TEXT NOT NULL DEFAULT 'Its time to drink water',
                customSoundJson TEXT NOT NULL DEFAULT ''
            )
        """.trimIndent())

                db.execSQL("""
            INSERT INTO app_settings_new (id, notificationsEnabled, notificationsIntervalMillis, notificationsStart, notificationsEnd, customNotificationMessage, customSoundJson)
            SELECT 
                id,
                notificationsEnabled,
                CASE 
                    WHEN LENGTH(notificationsIntervalMillis) > 0 THEN CAST(SUBSTR(notificationsIntervalMillis, 2, INSTR(notificationsIntervalsMillis, ',') - 2) AS INTEGER)
                    ELSE 0
                END AS notificationsIntervalMillis,
                notificationsStart,
                notificationsEnd,
                customNotificationMessage,
                customSoundUri
            FROM app_settings
        """.trimIndent())

                db.execSQL("DROP TABLE app_settings")

                db.execSQL("ALTER TABLE app_settings_new RENAME TO app_settings")
            }
        }
    }
}
