package com.streamalert.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [WatchedMovieEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(WatchlistConverters::class)
abstract class StreamAlertDatabase : RoomDatabase() {
    abstract fun watchlistDao(): WatchlistDao

    companion object {
        fun build(context: Context): StreamAlertDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                StreamAlertDatabase::class.java,
                "stream_alert.db"
            ).build()
    }
}
