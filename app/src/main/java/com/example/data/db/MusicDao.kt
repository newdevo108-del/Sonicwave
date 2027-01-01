package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {
    // Favorites
    @Query("SELECT songId FROM favorite_songs")
    fun observeFavoriteIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteSongEntity)

    @Query("DELETE FROM favorite_songs WHERE songId = :songId")
    suspend fun removeFavorite(songId: Long)

    // Hidden
    @Query("SELECT songId FROM hidden_songs")
    fun observeHiddenIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hideSong(entity: HiddenSongEntity)

    @Query("DELETE FROM hidden_songs WHERE songId = :songId")
    suspend fun unhideSong(songId: Long)

    @Query("DELETE FROM hidden_songs")
    suspend fun unhideAll()

    // Tag & artwork overrides
    @Query("SELECT * FROM song_tag_overrides")
    fun observeTagOverrides(): Flow<List<SongTagOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTagOverride(entity: SongTagOverrideEntity)

    @Query("SELECT * FROM song_tag_overrides WHERE songId = :songId")
    suspend fun getTagOverride(songId: Long): SongTagOverrideEntity?

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_songs ORDER BY position ASC")
    fun observeAllPlaylistRefs(): Flow<List<PlaylistSongCrossRef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun clearPlaylistRefs(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addSongToPlaylist(ref: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    // Custom EQ presets
    @Query("SELECT * FROM custom_eq_presets ORDER BY updatedAt DESC")
    fun observeCustomPresets(): Flow<List<CustomEqPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomPreset(entity: CustomEqPresetEntity)

    @Query("DELETE FROM custom_eq_presets WHERE name = :name")
    suspend fun deleteCustomPreset(name: String)

    // Per-song Speed & Pitch
    @Query("SELECT * FROM song_speed_pitch")
    fun observeSongSpeedPitch(): Flow<List<SongSpeedPitchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongSpeedPitch(entity: SongSpeedPitchEntity)

    @Query("DELETE FROM song_speed_pitch WHERE songId = :songId")
    suspend fun deleteSongSpeedPitch(songId: Long)

    @Query("DELETE FROM song_speed_pitch")
    suspend fun clearAllSongSpeedPitch()
}
