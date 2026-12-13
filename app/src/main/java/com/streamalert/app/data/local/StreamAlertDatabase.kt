package com.streamalert.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [WatchedMovieEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(WatchlistConverters::class)
abstract class StreamAlertDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE watchlist_movies ADD COLUMN releaseDate TEXT NOT NULL DEFAULT ''")
            }
        }

        fun build(context: Context): StreamAlertDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                StreamAlertDatabase::class.java,
                "stream_alert.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
