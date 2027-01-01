package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteSongEntity::class,
        HiddenSongEntity::class,
        SongTagOverrideEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        CustomEqPresetEntity::class,
        SongSpeedPitchEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SonicWaveDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao

    companion object {
        @Volatile
        private var INSTANCE: SonicWaveDatabase? = null

        fun getInstance(context: Context): SonicWaveDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SonicWaveDatabase::class.java,
                    "sonicwave.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
