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
import com.waterpulse.app.data.db.tips.TipInfoDao
import com.waterpulse.app.data.db.tips.TipInfoEntity
import com.waterpulse.app.data.db.typeConverters.AppSettingsTypeConverters
import com.waterpulse.app.data.db.typeConverters.ListConverters
import com.waterpulse.app.data.db.user.UserDao
import com.waterpulse.app.data.db.user.UserEntity

@Database(
    entities = [UserEntity::class, AppSettingsEntity::class, RecordEntity::class, TipInfoEntity::class],
    version = 7
)
@TypeConverters(AppSettingsTypeConverters::class, ListConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun recordDao(): RecordDao
    abstract fun tipInfoDao(): TipInfoDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                //db.execSQL("ALTER TABLE app_settings ADD COLUMN customSoundsJsonList TEXT NOT NULL DEFAULT '[]'")

                //db.execSQL("ALTER TABLE app_settings RENAME COLUMN customSoundJson TO selectedSoundJson")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS tip_info (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, imageUrl TEXT NOT NULL, date TEXT NOT NULL, collectionName TEXT NOT NULL)"
                )
                db.execSQL(
                    "UPDATE user SET subscriptionType = 'PAID' WHERE subscriptionType = 'TRIAL'"
                )
            }
        }
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE tip_info ADD COLUMN collectionImageUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE tip_info ADD COLUMN isViewed INTEGER NOT NULL DEFAULT 0")
            }
        }
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS tip_info_new (
                id INTEGER PRIMARY KEY NOT NULL, 
                title TEXT NOT NULL DEFAULT '', 
                mainImage TEXT NOT NULL DEFAULT '', 
                images TEXT NOT NULL DEFAULT '[]', 
                sortOrder INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            INSERT INTO tip_info_new (id, title, mainImage, images, sortOrder)
            SELECT id, '' AS title, imageUrl AS mainImage, '[]' AS images, 0 AS sortOrder FROM tip_info
            """.trimIndent()
                )

                db.execSQL("DROP TABLE tip_info")

                db.execSQL("ALTER TABLE tip_info_new RENAME TO tip_info")
            }
        }

    }
}
