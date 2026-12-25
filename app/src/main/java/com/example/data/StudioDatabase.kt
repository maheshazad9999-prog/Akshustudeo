package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SongEntity::class,
        LyricsEntity::class,
        MusicProjectEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        GenerationJobEntity::class,
        DownloadHistoryEntity::class,
        PaymentLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun studioDao(): StudioDao

    companion object {
        @Volatile
        private var INSTANCE: StudioDatabase? = null

        fun getInstance(context: Context): StudioDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }

        private fun buildDatabase(context: Context): StudioDatabase {
            lateinit var db: StudioDatabase
            db = Room.databaseBuilder(
                context,
                StudioDatabase::class.java,
                "faltu_gaana_studio.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(sqliteDb: SupportSQLiteDatabase) {
                        super.onCreate(sqliteDb)
                        CoroutineScope(Dispatchers.IO).launch {
                            seedStarterStudio(db.studioDao())
                        }
                    }
                })
                .build()
            return db
        }

        private suspend fun seedStarterStudio(dao: StudioDao) {
            val s1 = dao.insertSong(
                SongEntity(
                    title = "Bholenath Bass Drop",
                    prompt = "Cosmic Shiva Bhajan with deep flute and modern bass drop",
                    lyrics = """
                        [Intro]
                        Om Namah Shivaya, goonje aasmaan mein
                        Damru ki taal baje, is toofan mein

                        [Verse 1]
                        Kailash ke choti par, chandrma ka noor hai
                        Har har Mahadev ka, jag mein guroor hai
                        Bansuri ki lehar chale, raat ke sukoon mein
                        Shakti aur bhakti mile, ek hi junoon mein

                        [Chorus]
                        Bam Bam Bole, dharti dole
                        Dil ke har parde, Shiv naam khole
                        Neela kanth, neela aakash
                        Mera Bhola sabke paas

                        [Bridge]
                        Sub-bass goonje, mandir ke dwaar pe
                        Tera hi sahara hai, har ek mod par

                        [Outro]
                        Har Har Mahadev... Har Har Mahadev...
                    """.trimIndent(),
                    genreName = MusicGenre.SHIVA_BHAJAN.name,
                    language = "Hinglish",
                    mood = SongMood.DEVOTIONAL.label,
                    vocalStyle = VocalStyle.MALE.name,
                    bpm = 92,
                    musicalKey = "Dm",
                    durationSec = 36,
                    instrumentsCsv = "DRUMS,FLUTE,BASS,STRINGS,DJ_BEATS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    reverb = 0.55f,
                    eqLowDb = 3.0f
                )
            )
            val s2 = dao.insertSong(
                SongEntity(
                    title = "Gali Se Global (Trap)",
                    prompt = "High energy Desi Hip-Hop Trap anthem about chasing dreams",
                    lyrics = """
                        [Intro]
                        Yeah... late night studio, headphones on
                        Likho kuch bhi, ban jaaye hit song

                        [Verse 1]
                        Chhote se kamre se bada sapna dekha
                        Raat bhar jag ke apna kal likha
                        Beat pe flow mera bilkul sharp
                        Har ek line kare sidha heart attack

                        [Chorus]
                        Gali se global, naam mera goonje
                        808 baja to sab log jhoomein
                        Faltu nahi yeh, hustle asli hai
                        Meri kahaani ab poori duniya sunli hai

                        [Outro]
                        Drop that bass... fade to neon...
                    """.trimIndent(),
                    genreName = MusicGenre.TRAP.name,
                    language = "Hinglish",
                    mood = SongMood.ENERGETIC.label,
                    vocalStyle = VocalStyle.MALE.name,
                    bpm = 140,
                    musicalKey = "Fm",
                    durationSec = 32,
                    instrumentsCsv = "DRUMS,BASS,SYNTH,DJ_BEATS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    eqLowDb = 5.5f,
                    eqHighDb = 3.0f,
                    compression = 0.65f
                )
            )
            val s3 = dao.insertSong(
                SongEntity(
                    title = "Baarish Aur Chai (Lo-Fi)",
                    prompt = "Late night rainy window romantic lo-fi track",
                    lyrics = """
                        [Intro]
                        (Soft rain cracks & warm vinyl hiss)

                        [Verse 1]
                        Khidki pe boondein, tera hi khayal hai
                        Thandi si hawa mein, meetha sa sawaal hai
                        Chai ke cup mein, bhaap ki lakeer hai
                        Dil ke har kone mein, teri tasveer hai

                        [Chorus]
                        Dheeme dheeme baarish barse
                        Man mera phir tujhko tarse
                        Raat lambi hai, dhun suhaani
                        Likhte jaayein apni kahaani

                        [Outro]
                        Hmm... neon shehar so raha hai...
                    """.trimIndent(),
                    genreName = MusicGenre.LO_FI.name,
                    language = "Hindi / Hinglish",
                    mood = SongMood.ROMANTIC.label,
                    vocalStyle = VocalStyle.FEMALE.name,
                    bpm = 76,
                    musicalKey = "F",
                    durationSec = 40,
                    instrumentsCsv = "PIANO,GUITAR,DRUMS,BASS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    eqHighDb = -2.5f,
                    reverb = 0.42f
                )
            )
            val p1 = dao.insertPlaylist(
                PlaylistEntity(
                    name = "Studio Starter Vibes",
                    description = "Sample synth tracks ready to remix, master & export"
                )
            )
            dao.addSongToPlaylist(PlaylistSongCrossRef(p1, s1))
            dao.addSongToPlaylist(PlaylistSongCrossRef(p1, s2))
            dao.addSongToPlaylist(PlaylistSongCrossRef(p1, s3))
            dao.insertJob(
                GenerationJobEntity(
                    prompt = "Cosmic Shiva Bhajan with flute and bass",
                    genreName = MusicGenre.SHIVA_BHAJAN.name,
                    language = "Hinglish",
                    status = "COMPLETED",
                    progress = 100,
                    stageLabel = "Sample draft ready",
                    creditsCost = 0,
                    songId = s1
                )
            )
            dao.insertProject(
                MusicProjectEntity(
                    songId = s1,
                    projectName = "Bholenath Hall Master v1",
                    notes = "Added Bhakti Hall reverb & +3dB sub warmth",
                    presetName = MasteringPreset.BHAKTI_HALL.label
                )
            )
        }
    }
}
