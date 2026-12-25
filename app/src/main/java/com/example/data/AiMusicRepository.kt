package com.example.data

import kotlinx.coroutines.delay

data class GeneratedLyricsDraft(
    val title: String,
    val lyrics: String,
    val suggestedBpm: Int,
    val suggestedKey: String,
    val isPlaceholder: Boolean,
    val notice: String
)

data class GeneratedSongBlueprint(
    val title: String,
    val lyrics: String,
    val bpm: Int,
    val musicalKey: String,
    val durationSec: Int,
    val instruments: Set<InstrumentType>,
    val isPlaceholder: Boolean,
    val notice: String
)

interface AiMusicRepository {
    val isLiveCloudAiConnected: Boolean

    suspend fun suggestTitles(
        topic: String,
        genre: MusicGenre,
        language: String
    ): List<String>

    suspend fun generateLyrics(
        topic: String,
        genre: MusicGenre,
        language: String,
        mood: SongMood
    ): GeneratedLyricsDraft

    suspend fun rewriteLyrics(
        existingLyrics: String,
        styleInstruction: String,
        language: String
    ): GeneratedLyricsDraft

    suspend fun createSongBlueprint(
        prompt: String,
        existingLyrics: String,
        genre: MusicGenre,
        customGenre: String,
        language: String,
        mood: SongMood,
        vocalStyle: VocalStyle,
        instruments: Set<InstrumentType>,
        bpm: Int,
        isInstrumental: Boolean
    ): GeneratedSongBlueprint
}

/**
 * Placeholder implementation used while Firebase AI Logic is disabled.
 * Returns clearly labeled sample drafts without calling any external API or using hardcoded keys.
 */
class PlaceholderAiMusicRepository : AiMusicRepository {
    override val isLiveCloudAiConnected: Boolean = false

    private val placeholderNotice =
        "Sample Draft (Firebase AI Logic is not enabled — enable Firebase in AI Studio to connect live Gemini AI lyrics & composition)."

    override suspend fun suggestTitles(
        topic: String,
        genre: MusicGenre,
        language: String
    ): List<String> {
        delay(220)
        val clean = topic.trim().split(" ").filter { it.length > 2 }.take(2).joinToString(" ")
            .replaceFirstChar { it.uppercase() }
        return when (genre) {
            MusicGenre.HEART_BROKEN, MusicGenre.SAD, MusicGenre.BREAKUP, MusicGenre.EMOTIONAL -> listOf(
                if (clean.isNotBlank()) "$clean Ki Tanhaai" else "Aansu Aur Raat",
                "Adhoori Mulakaat (Dard)",
                "Tere Bina Khamoshi"
            )
            MusicGenre.MOTIVATIONAL_RAP, MusicGenre.HINDI_RAP, MusicGenre.ATTITUDE -> listOf(
                if (clean.isNotBlank()) "$clean — Hustle Mode" else "Zidd Meri Pehchaan",
                "Rukna Mana Hai",
                "Zero Se Hero"
            )
            MusicGenre.SHIVA_BHAJAN, MusicGenre.BHAKTI -> listOf(
                "Har Har Mahadev Echo",
                "Kailash Ki Pukaar",
                "Bhakti Ka Noor"
            )
            MusicGenre.DESH_BHAKTI -> listOf(
                "Mitti Ki Shaan",
                "Tiranga Mera Garv",
                "Jai Hind Anthem"
            )
            else -> listOf(
                if (clean.isNotBlank()) "$clean Vibe" else "Raat Ki Dhun",
                "Dil Se ${genre.displayName.replace(" Songs", "")}",
                "Neon Yaadein"
            )
        }
    }

    override suspend fun generateLyrics(
        topic: String,
        genre: MusicGenre,
        language: String,
        mood: SongMood
    ): GeneratedLyricsDraft {
        delay(650)
        val cleanTopic = topic.trim().ifBlank { "Neon Night Dreams" }
        val shortTitle = cleanTopic.split(" ").take(3).joinToString(" ")
            .replaceFirstChar { it.uppercase() }
        val title = "[Sample] $shortTitle (${genre.displayName.replace(" Songs", "")})"

        val body = when {
            language.contains("English", true) && !language.contains("Hinglish", true) -> """
                [Intro]
                (Sample Draft — ${genre.displayName}, ${mood.label})
                Shadows dancing under neon blue,
                Every beat reminds me of $cleanTopic.

                [Verse 1]
                City lights flicker through the midnight haze,
                Chasing echoes through these electric waves.
                Hands on the fader, turning up the sound,
                Nothing feels lost when the rhythm comes around.

                [Chorus]
                Feel the rush of $cleanTopic tonight,
                Purple skies fading into cyber light.
                Write a line, let the music take control,
                ${mood.label} melodies running through my soul.

                [Bridge]
                Slow it down, let the echo breathe,
                Every memory is woven in the beat.

                [Outro]
                (Fade out with ${genre.displayName} synth tail...)
            """.trimIndent()

            genre in listOf(
                MusicGenre.BHAKTI,
                MusicGenre.SHIVA_BHAJAN,
                MusicGenre.KRISHNA_BHAJAN,
                MusicGenre.HANUMAN_BHAJAN
            ) -> """
                [Intro]
                (Sample Draft — ${genre.displayName}, ${mood.label})
                Man ke mandir mein, tera hi naam base
                $cleanTopic ki shakti, har disha mein goonje

                [Verse 1]
                Subah ki kiran se, shaam ke deep tak
                Tere bina koi, sukh na mila aaj tak
                Bansuri aur damru, milke gaayein aarti
                Bhakti ke sagar mein, naiya tu hi taarti

                [Chorus]
                Jai jai kaar ho, tera hi pyaar ho
                Har ek saans mein, $cleanTopic ka saar ho
                Mann shaant ho jaaye, teri dhun sun ke
                Roshan rahein raaste, tere naam chun ke

                [Bridge]
                Andhera chahe kitna bhi gehra ho
                Teri kirpa ka har dam pehra ho

                [Outro]
                Om Shanti... (Soft temple reverb tail)
            """.trimIndent()

            genre in listOf(MusicGenre.RAP, MusicGenre.HIP_HOP, MusicGenre.TRAP, MusicGenre.DRILL) -> """
                [Intro]
                (Sample Draft — ${genre.displayName} @ ${genre.defaultBpm} BPM)
                Yeah, studio lights on... topic: $cleanTopic
                808 booming, check the mic one-two!

                [Verse 1]
                Raaton ki mehnat, pen mera aag hai
                $cleanTopic mere dil ka sabse bada raag hai
                Flow itna tight jaise mastering compressor
                Kalam se nikle har beat ka pressure

                [Chorus]
                Likho kuch bhi, ban jaaye anthem
                Heavy bass drop aur neon spectrum
                $cleanTopic pe poora shehar jhoome
                Sapne mere aasmaan ko choomein

                [Bridge]
                Half-time switch, hi-hat roll tez
                Chup nahi rehna, todna har cage

                [Outro]
                Drop out... Faltu Mein Gaana Banao!
            """.trimIndent()

            else -> """
                [Intro]
                (Sample Draft — ${genre.displayName}, ${mood.label}, $language)
                Halki si dhun aur gehri si baat
                $cleanTopic se judi hai yeh raat

                [Verse 1]
                Lafzon mein chhupi hai dil ki kahaani
                $cleanTopic ki yaadein lagti suhaani
                Geet mera goonje, is neele shehar mein
                Khoyi hui khushiyan, lautin is pehar mein

                [Chorus]
                Chal gaayein hum milke yeh taraana
                $cleanTopic pe ban gaya naya gaana
                Purple si roshni, blue sa samaan
                Har ek beat mein dhadke yeh jahaan

                [Bridge]
                Thoda sa ruko, saans lo gehri
                Yaadein nahi hain kisi ki thehri

                [Outro]
                (Fade out with warm stereo echo...)
            """.trimIndent()
        }

        return GeneratedLyricsDraft(
            title = title,
            lyrics = body,
            suggestedBpm = genre.defaultBpm,
            suggestedKey = genre.defaultKey,
            isPlaceholder = true,
            notice = placeholderNotice
        )
    }

    override suspend fun rewriteLyrics(
        existingLyrics: String,
        styleInstruction: String,
        language: String
    ): GeneratedLyricsDraft {
        delay(500)
        val refined = buildString {
            appendLine("[Polished Sample Draft — $styleInstruction ($language)]")
            appendLine()
            appendLine(existingLyrics.trim().ifBlank { "[Verse 1]\nApni soch ko lafzon mein utaaro..." })
            appendLine()
            appendLine("[Added Outro Hook]")
            appendLine("Neon raaton mein goonje yeh dhun")
            appendLine("Likho kuch bhi, ban jaaye apna sukoon...")
        }
        return GeneratedLyricsDraft(
            title = "[Sample] Rewritten Track",
            lyrics = refined,
            suggestedBpm = 102,
            suggestedKey = "Am",
            isPlaceholder = true,
            notice = placeholderNotice
        )
    }

    override suspend fun createSongBlueprint(
        prompt: String,
        existingLyrics: String,
        genre: MusicGenre,
        customGenre: String,
        language: String,
        mood: SongMood,
        vocalStyle: VocalStyle,
        instruments: Set<InstrumentType>,
        bpm: Int,
        isInstrumental: Boolean
    ): GeneratedSongBlueprint {
        val label = if (genre == MusicGenre.CUSTOM && customGenre.isNotBlank()) customGenre else genre.displayName
        val draftLyrics = if (isInstrumental) {
            "[Instrumental Arrangement — $label]\nIntro (0:00) -> Main Theme (0:08) -> Peak Drop (0:18) -> Outro (0:28)"
        } else if (existingLyrics.isNotBlank()) {
            existingLyrics.trim()
        } else {
            generateLyrics(prompt.ifBlank { label }, genre, language, mood).lyrics
        }

        val cleanPromptTitle = prompt.trim().split(" ").filter { it.length > 2 }.take(3).joinToString(" ")
            .replaceFirstChar { it.uppercase() }
        val title = if (cleanPromptTitle.isNotBlank()) "$cleanPromptTitle Mix" else "$label Session"

        return GeneratedSongBlueprint(
            title = title,
            lyrics = draftLyrics,
            bpm = bpm.coerceIn(60, 180),
            musicalKey = genre.defaultKey,
            durationSec = 36,
            instruments = if (instruments.isEmpty()) setOf(InstrumentType.DRUMS, InstrumentType.BASS, InstrumentType.SYNTH) else instruments,
            isPlaceholder = true,
            notice = placeholderNotice
        )
    }
}
