package com.velocitytimer.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.velocitytimer.app.data.model.Penalty
import com.velocitytimer.app.data.model.Profile
import com.velocitytimer.app.data.model.Solve

/** Room TypeConverter for the Penalty enum. */
class Converters {
    @TypeConverter fun penaltyToString(p: Penalty): String = p.name
    @TypeConverter fun stringToPenalty(s: String): Penalty = Penalty.valueOf(s)
}

@Database(
    entities  = [Solve::class, Profile::class],
    version   = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun solveDao(): SolveDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "velocity_timer.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
