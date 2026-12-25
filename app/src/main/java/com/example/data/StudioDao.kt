package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
    // Songs
    @Query("SELECT * FROM songs ORDER BY createdAt DESC")
    fun observeSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :id LIMIT 1")
    suspend fun getSongById(id: Long): SongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity): Long

    @Update
    suspend fun updateSong(song: SongEntity)

    @Query("DELETE FROM songs WHERE id = :id")
    suspend fun deleteSongById(id: Long)

    @Query("UPDATE songs SET moderationFlag = :flag WHERE id = :id")
    suspend fun updateModerationFlag(id: Long, flag: String)

    // Lyrics
    @Query("SELECT * FROM lyrics ORDER BY createdAt DESC")
    fun observeLyrics(): Flow<List<LyricsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLyrics(lyrics: LyricsEntity): Long

    @Delete
    suspend fun deleteLyrics(lyrics: LyricsEntity)

    // Projects
    @Query("SELECT * FROM music_projects ORDER BY savedAt DESC")
    fun observeProjects(): Flow<List<MusicProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: MusicProjectEntity): Long

    @Query("DELETE FROM music_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylistById(id: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(ref: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    @Query("SELECT * FROM playlist_songs")
    fun observePlaylistRefs(): Flow<List<PlaylistSongCrossRef>>

    // Generation Jobs
    @Query("SELECT * FROM generation_jobs ORDER BY createdAt DESC")
    fun observeJobs(): Flow<List<GenerationJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: GenerationJobEntity): Long

    @Update
    suspend fun updateJob(job: GenerationJobEntity)

    // Downloads
    @Query("SELECT * FROM download_history ORDER BY exportedAt DESC")
    fun observeDownloads(): Flow<List<DownloadHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadHistoryEntity): Long

    @Query("DELETE FROM download_history WHERE id = :id")
    suspend fun deleteDownloadById(id: Long)

    // Payments
    @Query("SELECT * FROM payment_logs ORDER BY createdAt DESC")
    fun observePayments(): Flow<List<PaymentLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(log: PaymentLogEntity): Long
}
