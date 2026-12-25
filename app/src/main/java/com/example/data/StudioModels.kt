package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

enum class MusicGenre(
    val displayName: String,
    val category: String,
    val defaultBpm: Int,
    val defaultKey: String,
    val coverKey: String,
    val accentHex: Long,
    val isFeaturedCategory: Boolean = false
) {
    SAD("Sad Songs", "Heartache", 76, "Am", "lofi", 0xFF9333EA, true),
    HEART_BROKEN("Heart Broken Songs", "Heartache", 72, "Dm", "lofi", 0xFFC084FC, true),
    EMOTIONAL("Emotional Songs", "Heartache", 78, "Em", "lofi", 0xFFA855F7, true),
    MOTIVATIONAL_RAP("Motivational Rap", "Rap", 98, "Cm", "rap", 0xFF00D4FF, true),
    HINDI_RAP("Hindi Rap", "Rap", 96, "Gm", "rap", 0xFFA855F7, true),
    LO_FI("Lo-fi Songs", "Chill", 74, "F", "lofi", 0xFF38BDF8, true),
    LOVE("Love Songs", "Romance", 92, "C", "lofi", 0xFFF43F8C, true),
    BREAKUP("Breakup Songs", "Heartache", 82, "Dm", "lofi", 0xFF8B5CF6, true),
    BHAKTI("Devotional Songs", "Devotional", 86, "D", "bhakti", 0xFFA855F7, true),
    SHIVA_BHAJAN("Shiv Bhajan", "Devotional", 90, "Dm", "bhakti", 0xFF38BDF8, true),
    ROMANTIC("Romantic Songs", "Romance", 88, "F", "lofi", 0xFFEC4899, true),
    FRIENDSHIP("Friendship Songs", "Vibe", 104, "G", "studio", 0xFF10B981, true),
    ATTITUDE("Attitude Songs", "Rap", 136, "Fm", "rap", 0xFFF43F8C, true),
    DESH_BHAKTI("Desh Bhakti Songs", "Patriotic", 102, "D", "bhakti", 0xFFF59E0B, true),
    KRISHNA_BHAJAN("Krishna Bhajans", "Devotional", 84, "G", "bhakti", 0xFF00D4FF, false),
    HANUMAN_BHAJAN("Hanuman Bhajans", "Devotional", 104, "E", "bhakti", 0xFFF59E0B, false),
    RAP("Rap", "Rap", 96, "Cm", "rap", 0xFFA855F7, false),
    HIP_HOP("Hip-Hop", "Rap", 92, "Gm", "rap", 0xFF8B5CF6, false),
    TRAP("Trap", "Rap", 140, "Fm", "rap", 0xFF00D4FF, false),
    DRILL("Drill", "Rap", 144, "C#m", "rap", 0xFF6366F1, false),
    DJ_REMIX("DJ Remix", "Electronic", 128, "Am", "dj", 0xFF00D4FF, false),
    EDM("EDM", "Electronic", 130, "Em", "dj", 0xFFA855F7, false),
    POP("Pop", "Mainstream", 118, "C", "rap", 0xFFF43F8C, false),
    ROCK("Rock", "Mainstream", 124, "E", "rap", 0xFFEF4444, false),
    CLASSICAL("Classical", "Acoustic", 72, "D", "bhakti", 0xFFC084FC, false),
    FOLK("Folk", "Regional", 102, "G", "bhakti", 0xFF10B981, false),
    PUNJABI("Punjabi", "Regional", 108, "Bm", "rap", 0xFFF59E0B, false),
    HARYANVI("Haryanvi", "Regional", 112, "Am", "rap", 0xFF00D4FF, false),
    BHOJPURI("Bhojpuri", "Regional", 116, "C", "dj", 0xFFF43F8C, false),
    PAHADI("Pahadi", "Regional", 98, "G", "bhakti", 0xFF10B981, false),
    CINEMATIC("Cinematic", "Score", 80, "Dm", "studio", 0xFF8B5CF6, false),
    INSTRUMENTAL("Instrumental", "Score", 94, "Am", "studio", 0xFF38BDF8, false),
    CUSTOM("Custom Genre", "Custom", 100, "Am", "studio", 0xFFA855F7, false);

    fun coverRes(): Int = when (coverKey) {
        "bhakti" -> R.drawable.img_cover_bhakti
        "rap" -> R.drawable.img_cover_rap
        "dj" -> R.drawable.img_dj_deck
        "studio" -> R.drawable.img_studio_hero
        else -> R.drawable.img_cover_lofi
    }

    companion object {
        val featuredCategories: List<MusicGenre> = entries.filter { it.isFeaturedCategory }

        fun fromName(name: String): MusicGenre =
            entries.firstOrNull { it.name.equals(name, true) || it.displayName.equals(name, true) } ?: SAD
    }
}

enum class SingingStyle(val label: String, val bpmDelta: Int) {
    SLOW("Slow", -12),
    FAST("Fast", 16),
    SAD("Sad", -10),
    EMOTIONAL("Emotional", -6),
    RAP("Rap", 8),
    DEVOTIONAL("Devotional", -4)
}

enum class SongMood(val label: String) {
    SOULFUL("Soulful"),
    ENERGETIC("Energetic"),
    DEVOTIONAL("Devotional"),
    HEARTBREAK("Heartbreak"),
    ROMANTIC("Romantic"),
    CHILL("Chill"),
    DARK("Dark"),
    EPIC("Epic"),
    PARTY("Party"),
    NOSTALGIC("Nostalgic")
}

enum class VocalStyle(val label: String, val subtitle: String) {
    MALE("Male AI Vocal", "Warm baritone / tenor synth lead"),
    FEMALE("Female AI Vocal", "Silky soprano / alto lead"),
    DUET("Duet Harmony", "Layered male + female octave lead"),
    INSTRUMENTAL("Instrumental Only", "No vocal lead track")
}

enum class InstrumentType(val label: String) {
    DRUMS("Drums"),
    GUITAR("Guitar"),
    PIANO("Piano"),
    FLUTE("Flute"),
    SYNTH("Synths"),
    BASS("Bass / 808"),
    DJ_BEATS("DJ Beats"),
    STRINGS("Cinematic")
}

enum class MasteringPreset(
    val label: String,
    val eqLowDb: Float,
    val eqMidDb: Float,
    val eqHighDb: Float,
    val compression: Float,
    val reverb: Float,
    val stereoWidth: Float,
    val limiterEnabled: Boolean,
    val loudnessNorm: Boolean,
    val noiseReduction: Boolean
) {
    FLAT("Flat", 0f, 0f, 0f, 0.2f, 0.15f, 1.0f, true, false, false),
    WARM_VOCAL("Warm Vocal", 2.0f, 3.0f, 2.5f, 0.45f, 0.28f, 1.15f, true, true, true),
    CLUB_BASS("Club Bass", 6.5f, -1.0f, 4.0f, 0.72f, 0.20f, 1.35f, true, true, false),
    BHAKTI_HALL("Bhakti Hall", 1.5f, 2.0f, 1.5f, 0.30f, 0.68f, 1.28f, true, true, true),
    LOFI_TAPE("Lo-Fi Tape", 3.5f, 1.0f, -4.5f, 0.55f, 0.42f, 0.90f, false, true, true),
    CINEMA_WIDE("Cinema Wide", 4.0f, 0.5f, 3.0f, 0.50f, 0.58f, 1.55f, true, true, true)
}

enum class DjFxPad(val label: String, val accentHex: Long) {
    BASS_DROP("Bass Drop", 0xFFF43F8C),
    AIR_HORN("Air Horn", 0xFFF59E0B),
    RISER("Riser Sweep", 0xFF00D4FF),
    SCRATCH("Scratch", 0xFFA855F7),
    SUB_BOOM("Sub Boom", 0xFFEF4444),
    CHOP("Vocal Chop", 0xFF38BDF8),
    LASER("Laser Synth", 0xFF10B981),
    REVERB_CLAP("Reverb Clap", 0xFFC084FC)
}

enum class SubscriptionPlan(
    val id: String,
    val title: String,
    val priceLabel: String,
    val creditsIncluded: Int,
    val perks: String
) {
    FREE("free", "Starter Free", "₹0 / mo", 25, "On-device synth & mastering, 25 local credits"),
    CREATOR("creator", "Creator Studio", "₹299 / mo", 150, "150 credits, WAV export, DJ FX packs"),
    PRO("pro", "Pro Mastering", "₹799 / mo", 500, "500 credits, full mastering rack & priority queue")
}

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val prompt: String,
    val lyrics: String,
    val genreName: String,
    val customGenre: String = "",
    val language: String,
    val mood: String,
    val vocalStyle: String,
    val vocalTone: Float = 0.5f,
    val vocalPitch: Float = 0.5f,
    val vocalVibrato: Float = 0.35f,
    val bpm: Int = 100,
    val musicalKey: String = "Am",
    val durationSec: Int = 36,
    val instrumentsCsv: String = "DRUMS,BASS,SYNTH,PIANO",
    val isInstrumental: Boolean = false,
    val isPlaceholderAi: Boolean = true,
    val isDemoTrack: Boolean = false,
    val singingStyle: String = "EMOTIONAL",
    val isTrending: Boolean = false,
    val playCount: Int = 12,
    val createdAt: Long = System.currentTimeMillis(),
    // Audio editor & mastering defaults
    val trimStartSec: Float = 0f,
    val trimEndSec: Float = 36f,
    val masterVolume: Float = 0.85f,
    val vocalBalance: Float = 0.6f,
    val fadeInSec: Float = 1.0f,
    val fadeOutSec: Float = 2.0f,
    val eqLowDb: Float = 0f,
    val eqMidDb: Float = 0f,
    val eqHighDb: Float = 0f,
    val compression: Float = 0.35f,
    val reverb: Float = 0.25f,
    val stereoWidth: Float = 1.1f,
    val limiterEnabled: Boolean = true,
    val loudnessNorm: Boolean = true,
    val noiseReduction: Boolean = false,
    val moderationFlag: String = "APPROVED"
) {
    fun genre(): MusicGenre = MusicGenre.fromName(genreName)
    fun coverRes(): Int = genre().coverRes()
    fun instruments(): Set<InstrumentType> =
        instrumentsCsv.split(",")
            .mapNotNull { token -> InstrumentType.entries.firstOrNull { it.name == token.trim() } }
            .toSet()
    fun vocal(): VocalStyle = VocalStyle.entries.firstOrNull { it.name == vocalStyle } ?: VocalStyle.MALE
}

@Entity(tableName = "lyrics")
data class LyricsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val topic: String,
    val language: String,
    val genreName: String,
    val mood: String,
    val content: String,
    val isPlaceholder: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "music_projects")
data class MusicProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val projectName: String,
    val notes: String,
    val presetName: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long
)

@Entity(tableName = "generation_jobs")
data class GenerationJobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prompt: String,
    val genreName: String,
    val language: String,
    val status: String, // QUEUED, PROCESSING, COMPLETED, FAILED
    val progress: Int = 0,
    val stageLabel: String = "Queued",
    val creditsCost: Int = 5,
    val errorMessage: String = "",
    val songId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "download_history")
data class DownloadHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: Long,
    val songTitle: String,
    val format: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val sampleRate: Int = 44100,
    val exportedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payment_logs")
data class PaymentLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: String,
    val amountLabel: String,
    val creditsAdded: Int,
    val status: String, // DEMO_CONFIRMED
    val createdAt: Long = System.currentTimeMillis()
)

data class MasteringParams(
    val trimStartSec: Float = 0f,
    val trimEndSec: Float = 36f,
    val masterVolume: Float = 0.85f,
    val vocalBalance: Float = 0.6f,
    val fadeInSec: Float = 1.0f,
    val fadeOutSec: Float = 2.0f,
    val eqLowDb: Float = 0f,
    val eqMidDb: Float = 0f,
    val eqHighDb: Float = 0f,
    val compression: Float = 0.35f,
    val reverb: Float = 0.25f,
    val stereoWidth: Float = 1.1f,
    val limiterEnabled: Boolean = true,
    val loudnessNorm: Boolean = true,
    val noiseReduction: Boolean = false
) {
    companion object {
        fun fromSong(song: SongEntity) = MasteringParams(
            trimStartSec = song.trimStartSec,
            trimEndSec = song.trimEndSec.coerceAtLeast(4f),
            masterVolume = song.masterVolume,
            vocalBalance = song.vocalBalance,
            fadeInSec = song.fadeInSec,
            fadeOutSec = song.fadeOutSec,
            eqLowDb = song.eqLowDb,
            eqMidDb = song.eqMidDb,
            eqHighDb = song.eqHighDb,
            compression = song.compression,
            reverb = song.reverb,
            stereoWidth = song.stereoWidth,
            limiterEnabled = song.limiterEnabled,
            loudnessNorm = song.loudnessNorm,
            noiseReduction = song.noiseReduction
        )
    }
}
