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
    version = 2,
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
                "dard_bhare_gaane_studio.db"
            )
                .fallbackToDestructiveMigration(true)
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
                    title = "Khamosh Raatein (दर्द)",
                    prompt = "Heart broken late night Hindi sad ballad with piano and flute",
                    lyrics = """
                        [Intro]
                        (Slow piano & gentle rain ambience)
                        Khamosh raatein hain, tanha sa chaand hai
                        Tere bina dil yeh, ab bezubaan hai

                        [Verse 1]
                        Jo waade kiye the, woh sab bikhar gaye
                        Hum tere naam se, tanha guzar gaye
                        Aankhon mein nami hai, honthon pe baat hai
                        Bas teri yaadon ki, lambi si raat hai

                        [Chorus]
                        Dil toot gaya par aawaaz na aayi
                        Chahat ke badle bas mili tanhaai
                        Har dard chhupa ke muskuraate rahe
                        Hum khud ko hi har roz bhulaate rahe

                        [Outro]
                        Ab laut na aana... bas yaadon mein reh jaana...
                    """.trimIndent(),
                    genreName = MusicGenre.HEART_BROKEN.name,
                    language = "Hindi / Hinglish",
                    mood = SongMood.HEARTBREAK.label,
                    vocalStyle = VocalStyle.MALE.name,
                    singingStyle = SingingStyle.SAD.name,
                    bpm = 72,
                    musicalKey = "Dm",
                    durationSec = 40,
                    instrumentsCsv = "PIANO,FLUTE,STRINGS,DRUMS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    isTrending = true,
                    playCount = 1480,
                    reverb = 0.52f,
                    eqLowDb = 2.0f
                )
            )
            val s2 = dao.insertSong(
                SongEntity(
                    title = "Uth Ja Mere Bhai (Motivational Rap)",
                    prompt = "Hard hitting Hindi motivational rap anthem about hustle",
                    lyrics = """
                        [Intro]
                        Yeah... sapne bade hain to neend chhod de
                        Dar ke har taale ko aaj tod de!

                        [Verse 1]
                        Mushkilein aayengi, raste katenge
                        Jo log hansenge, wahi kal paltenge
                        Haar maanna apni fitrat mein nahi
                        Mehnat ka pahaad ab chhotna nahi

                        [Chorus]
                        Uth ja mere bhai, waqt tera aaya hai
                        Kaali raat ke baad naya savera chhaya hai
                        Khud pe bharosa rakh, duniya ko dikha de
                        Apne junoon se tu aasmaan jhuka de!

                        [Outro]
                        No excuses. Keep grinding.
                    """.trimIndent(),
                    genreName = MusicGenre.MOTIVATIONAL_RAP.name,
                    language = "Hindi / Hinglish",
                    mood = SongMood.ENERGETIC.label,
                    vocalStyle = VocalStyle.MALE.name,
                    singingStyle = SingingStyle.RAP.name,
                    bpm = 98,
                    musicalKey = "Cm",
                    durationSec = 34,
                    instrumentsCsv = "DRUMS,BASS,SYNTH,DJ_BEATS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    isTrending = true,
                    playCount = 1120,
                    eqLowDb = 5.0f,
                    eqHighDb = 3.0f,
                    compression = 0.65f
                )
            )
            val s3 = dao.insertSong(
                SongEntity(
                    title = "Bholenath Bass Drop",
                    prompt = "Cosmic Shiv Bhajan with sacred flute and deep bass",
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

                        [Outro]
                        Har Har Mahadev...
                    """.trimIndent(),
                    genreName = MusicGenre.SHIVA_BHAJAN.name,
                    language = "Hinglish",
                    mood = SongMood.DEVOTIONAL.label,
                    vocalStyle = VocalStyle.MALE.name,
                    singingStyle = SingingStyle.DEVOTIONAL.name,
                    bpm = 90,
                    musicalKey = "Dm",
                    durationSec = 36,
                    instrumentsCsv = "DRUMS,FLUTE,BASS,STRINGS,DJ_BEATS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    isTrending = true,
                    playCount = 2340,
                    reverb = 0.58f,
                    eqLowDb = 3.5f
                )
            )
            val s4 = dao.insertSong(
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
                    singingStyle = SingingStyle.SLOW.name,
                    bpm = 74,
                    musicalKey = "F",
                    durationSec = 40,
                    instrumentsCsv = "PIANO,GUITAR,DRUMS,BASS",
                    isPlaceholderAi = true,
                    isDemoTrack = true,
                    isTrending = true,
                    playCount = 890,
                    eqHighDb = -2.5f,
                    reverb = 0.42f
                )
            )
            val p1 = dao.insertPlaylist(
                PlaylistEntity(
                    name = "Dard & Raat Vibes",
                    description = "Emotional, Heart Broken & Lo-fi sample synth tracks"
                )
            )
            dao.addSongToPlaylist(PlaylistSongCrossRef(p1, s1))
            dao.addSongToPlaylist(PlaylistSongCrossRef(p1, s4))
            val p2 = dao.insertPlaylist(
                PlaylistEntity(
                    name = "Josh & Bhakti Mix",
                    description = "Motivational Rap & Shiv Bhajan power tracks"
                )
            )
            dao.addSongToPlaylist(PlaylistSongCrossRef(p2, s2))
            dao.addSongToPlaylist(PlaylistSongCrossRef(p2, s3))
            dao.insertJob(
                GenerationJobEntity(
                    prompt = "Heart broken late night Hindi sad ballad",
                    genreName = MusicGenre.HEART_BROKEN.name,
                    language = "Hindi / Hinglish",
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
                    projectName = "Khamosh Raatein Sad Master",
                    notes = "Added warm hall reverb & soft piano balance",
                    presetName = MasteringPreset.WARM_VOCAL.label
                )
            )
        }
    }
}
