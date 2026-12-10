package com.example.model

enum class RhythmCategory(
    val titleUa: String,
    val titleEn: String
) {
    ALL("Усі форми", "All Forms"),
    NOTES("Ноти і з крапкою", "Notes & Dotted"),
    TUPLETS("Тріолі, секстолі…", "Tuplets (3,5,6,7)"),
    RESTS("Паузи і синкопа", "Rests & Sync.") ;

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleUa
}

enum class RhythmSymbol(
    val beats: Double,
    val isRest: Boolean,
    val category: RhythmCategory,
    val nameUa: String,
    val nameEn: String,
    val beatLabelUa: String,
    val beatLabelEn: String,
    val countUa: String,
    val countEn: String,
    val descriptionUa: String,
    val descriptionEn: String,
    val inDictation: Boolean = false
) {
    WHOLE(
        beats = 4.0,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Ціла нота",
        nameEn = "Whole note",
        beatLabelUa = "4 долі",
        beatLabelEn = "4 beats",
        countUa = "1 – 2 – 3 – 4",
        countEn = "1 – 2 – 3 – 4",
        descriptionUa = "Порожній овал без штиля. Звучить безперервно протягом усього такту на 4 рахунки.",
        descriptionEn = "Hollow oval without a stem. Sustains for 4 full beats across the entire 4/4 bar.",
        inDictation = true
    ),
    DOTTED_HALF(
        beats = 3.0,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Половинна з крапкою",
        nameEn = "Dotted half",
        beatLabelUa = "3 долі",
        beatLabelEn = "3 beats",
        countUa = "1 – 2 – 3 | (4)",
        countEn = "1 – 2 – 3 | (4)",
        descriptionUa = "Крапка праворуч додає половину тривалості (2 + 1 = 3 долі).",
        descriptionEn = "The dot adds half of the note's value (2 + 1 = 3 beats).",
        inDictation = true
    ),
    HALF(
        beats = 2.0,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Половинна нота",
        nameEn = "Half note",
        beatLabelUa = "2 долі",
        beatLabelEn = "2 beats",
        countUa = "1 – 2 | 3 – 4",
        countEn = "1 – 2 | 3 – 4",
        descriptionUa = "Порожній овал зі штилем. Дорівнює двом четвертним і триває 2 долі.",
        descriptionEn = "Hollow oval with a stem. Equals two quarter notes and lasts 2 full beats.",
        inDictation = true
    ),
    DOTTED_QUARTER(
        beats = 1.5,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Четвертна з крапкою",
        nameEn = "Dotted quarter",
        beatLabelUa = "1.5 долі (3 восьмі)",
        beatLabelEn = "1.5 beats (3 eighths)",
        countUa = "1 – і – 2 – (і)",
        countEn = "1 – & – 2 – (&)",
        descriptionUa = "Зафарбований овал зі штилем і крапкою. У такті зазвичай поєднується з восьмою нотою (1.5 + 0.5).",
        descriptionEn = "Filled oval with stem and dot. Commonly paired with an eighth note (1.5 + 0.5).",
        inDictation = true
    ),
    QUARTER(
        beats = 1.0,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Четвертна нота",
        nameEn = "Quarter note",
        beatLabelUa = "1 доля",
        beatLabelEn = "1 beat",
        countUa = "1 – 2 – 3 – 4",
        countEn = "1 – 2 – 3 – 4",
        descriptionUa = "Основна одиниця пульсу в 4/4. Зафарбований овал зі штилем — один удар на долю.",
        descriptionEn = "The core pulse unit in 4/4 time. Filled oval with stem — one note per beat.",
        inDictation = true
    ),
    DOTTED_EIGHTH(
        beats = 0.75,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Восьма з крапкою",
        nameEn = "Dotted eighth",
        beatLabelUa = "3/4 долі (3 шістн.)",
        beatLabelEn = "3/4 beat (3 sixteenths)",
        countUa = "1 – (е – і) – а",
        countEn = "1 – (e – &) – a",
        descriptionUa = "Триває як три шістнадцяті. У парі з 16-ю нотою (0.75 + 0.25) утворює пружний пунктирний ритм.",
        descriptionEn = "Lasts three sixteenths. Paired with a 16th note (0.75 + 0.25), it creates a sharp dotted bounce."
    ),
    EIGHTH(
        beats = 0.5,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Восьма нота",
        nameEn = "Eighth note",
        beatLabelUa = "1/2 долі (2 на удар)",
        beatLabelEn = "1/2 beat (2 per beat)",
        countUa = "1 – і – 2 – і – 3 – і – 4 – і",
        countEn = "1 – & – 2 – & – 3 – & – 4 – &",
        descriptionUa = "Має один прапорець або ребро при групуванні. Дві восьмі дорівнюють одній четвертній.",
        descriptionEn = "Has one flag or a shared beam in groups. Two eighths equal one quarter note.",
        inDictation = true
    ),
    SIXTEENTH(
        beats = 0.25,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Шістнадцята нота",
        nameEn = "Sixteenth note",
        beatLabelUa = "1/4 долі (4 на удар)",
        beatLabelEn = "1/4 beat (4 per beat)",
        countUa = "1 – е – і – а",
        countEn = "1 – e – & – a",
        descriptionUa = "Має два прапорці або подвійне ребро. Чотири шістнадцяті заповнюють одну долю.",
        descriptionEn = "Has two flags or a double beam. Four sixteenths fit evenly inside one beat.",
        inDictation = true
    ),
    THIRTY_SECOND(
        beats = 0.125,
        isRest = false,
        category = RhythmCategory.NOTES,
        nameUa = "Тридцять друга нота",
        nameEn = "Thirty-second note",
        beatLabelUa = "1/8 долі (8 на удар)",
        beatLabelEn = "1/8 beat (8 per beat)",
        countUa = "8 швидких нот на долю",
        countEn = "8 fast notes per beat",
        descriptionUa = "Має три прапорці або потрійне ребро. Вісім нот на долю — для швидких шред-пасажів і форшлагів.",
        descriptionEn = "Three flags or a triple beam. Eight notes per beat — used for fast shred runs and flourishes."
    ),
    TRIPLET_GROUP(
        beats = 1.0,
        isRest = false,
        category = RhythmCategory.TUPLETS,
        nameUa = "Тріоль з восьмих (3)",
        nameEn = "Eighth triplet (3)",
        beatLabelUa = "3 ноти за 1 долю",
        beatLabelEn = "3 notes in 1 beat",
        countUa = "1 – трі – оль",
        countEn = "1 – trip – let",
        descriptionUa = "Три восьмі під спільним ребром із цифрою «3» граються рівномірно за 1 долю.",
        descriptionEn = "Three beamed eighth notes marked '3' played evenly inside one beat.",
        inDictation = true
    ),
    QUARTER_TRIPLET(
        beats = 2.0,
        isRest = false,
        category = RhythmCategory.TUPLETS,
        nameUa = "Тріоль із четвертних (3)",
        nameEn = "Quarter triplet (3)",
        beatLabelUa = "3 ноти за 2 долі",
        beatLabelEn = "3 notes in 2 beats",
        countUa = "3 рівні удари на 2 долі",
        countEn = "3 even notes over 2 beats",
        descriptionUa = "Широка тріоль із квадратною дужкою «3»: три рівні ноти розтягуються на час двох четвертних долей.",
        descriptionEn = "Broad triplet bracket '3': three equal notes stretched evenly across two beats."
    ),
    QUINTUPLET_GROUP(
        beats = 1.0,
        isRest = false,
        category = RhythmCategory.TUPLETS,
        nameUa = "Квінтоль (5)",
        nameEn = "Quintuplet (5)",
        beatLabelUa = "5 нот за 1 долю",
        beatLabelEn = "5 notes in 1 beat",
        countUa = "1 – 2 – 3 – 4 – 5 (на удар)",
        countEn = "1 – 2 – 3 – 4 – 5 (per beat)",
        descriptionUa = "Пʼять нот під подвійним ребром із цифрою «5» замість чотирьох шістнадцятих за одну долю.",
        descriptionEn = "Five double-beamed notes labeled '5' squeezed evenly into one beat instead of four."
    ),
    SEXTOLET_GROUP(
        beats = 1.0,
        isRest = false,
        category = RhythmCategory.TUPLETS,
        nameUa = "Секстоль (6)",
        nameEn = "Sextolet (6)",
        beatLabelUa = "6 нот за 1 долю",
        beatLabelEn = "6 notes in 1 beat",
        countUa = "1 – 2 – 3 – 4 – 5 – 6 (на удар)",
        countEn = "1 – 2 – 3 – 4 – 5 – 6 (per beat)",
        descriptionUa = "Шість шістнадцятих під подвійним ребром із цифрою «6» за 1 долю (подвійна тріоль). Класика гітарного легато!",
        descriptionEn = "Six double-beamed notes marked '6' in one beat (double triplet). Essential for guitar legato!"
    ),
    SEPTUPLET_GROUP(
        beats = 1.0,
        isRest = false,
        category = RhythmCategory.TUPLETS,
        nameUa = "Септоль (7)",
        nameEn = "Septuplet (7)",
        beatLabelUa = "7 нот за 1 долю",
        beatLabelEn = "7 notes in 1 beat",
        countUa = "7 рівних нот на удар",
        countEn = "7 equal notes per beat",
        descriptionUa = "Сім нот під подвійним ребром із цифрою «7» за одну долю — щільний віртуозний пасаж.",
        descriptionEn = "Seven double-beamed notes labeled '7' fitting evenly inside one single beat."
    ),
    SYNCOPATION_EIGHTH(
        beats = 2.0,
        isRest = false,
        category = RhythmCategory.RESTS,
        nameUa = "Синкопа (8-ма + 4-та + 8-ма)",
        nameEn = "Syncopation (8th-Qtr-8th)",
        beatLabelUa = "2 долі (зсув акценту)",
        beatLabelEn = "2 beats (off-beat shift)",
        countUa = "1 – [і – 2] – і",
        countEn = "1 – [& – 2] – &",
        descriptionUa = "Типова гітарна синкопа: коротка восьма, довга четвертна на слабку долю та знову восьма.",
        descriptionEn = "Classic syncopated figure: short eighth, quarter held across the second beat, and trailing eighth."
    ),
    WHOLE_REST(
        beats = 4.0,
        isRest = true,
        category = RhythmCategory.RESTS,
        nameUa = "Ціла пауза",
        nameEn = "Whole rest",
        beatLabelUa = "4 долі тиші",
        beatLabelEn = "4 beats silence",
        countUa = "(весь такт тиші)",
        countEn = "(full bar rest)",
        descriptionUa = "Чорний прямокутник, що «висить» під верхньою лінійкою. Означає тишу на весь такт.",
        descriptionEn = "Solid black rectangle hanging beneath the line. Indicates silence for an entire bar."
    ),
    HALF_REST(
        beats = 2.0,
        isRest = true,
        category = RhythmCategory.RESTS,
        nameUa = "Половинна пауза",
        nameEn = "Half rest",
        beatLabelUa = "2 долі тиші",
        beatLabelEn = "2 beats silence",
        countUa = "(тиша 1 – 2)",
        countEn = "(rest 1 – 2)",
        descriptionUa = "Чорний прямокутник, що «лежить» на лінійці зверху. Означає 2 долі тиші.",
        descriptionEn = "Solid black rectangle sitting on top of the line. Indicates 2 full beats of silence."
    ),
    QUARTER_REST(
        beats = 1.0,
        isRest = true,
        category = RhythmCategory.RESTS,
        nameUa = "Четвертна пауза",
        nameEn = "Quarter rest",
        beatLabelUa = "1 доля тиші",
        beatLabelEn = "1 beat silence",
        countUa = "(тиша 1 долю)",
        countEn = "(1 beat silence)",
        descriptionUa = "Знак тиші тривалістю в 1 долю — глушіть струну точно в удар.",
        descriptionEn = "One full beat of silence — mute the string cleanly right on the beat.",
        inDictation = true
    ),
    EIGHTH_REST(
        beats = 0.5,
        isRest = true,
        category = RhythmCategory.RESTS,
        nameUa = "Восьма пауза",
        nameEn = "Eighth rest",
        beatLabelUa = "1/2 долі тиші",
        beatLabelEn = "1/2 beat silence",
        countUa = "(тиша 1/2)",
        countEn = "(1/2 beat rest)",
        descriptionUa = "Коротка пауза в половину долі, що створює гострий зсув ритму.",
        descriptionEn = "Half-beat silence creating off-beat rhythmic phrasing.",
        inDictation = true
    ),
    SIXTEENTH_REST(
        beats = 0.25,
        isRest = true,
        category = RhythmCategory.RESTS,
        nameUa = "Шістнадцята пауза",
        nameEn = "Sixteenth rest",
        beatLabelUa = "1/4 долі тиші",
        beatLabelEn = "1/4 beat silence",
        countUa = "(тиша 1/4)",
        countEn = "(1/4 beat rest)",
        descriptionUa = "Знак із двома прапорцями — найкоротша типова пауза на одну чверть долі (як у фанку).",
        descriptionEn = "Double-hooked rest for a quarter of a beat — very common in tight funk grooves."
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) nameEn else nameUa
    fun beatLabel(lang: AppLanguage): String = if (lang == AppLanguage.EN) beatLabelEn else beatLabelUa
    fun countLabel(lang: AppLanguage): String = if (lang == AppLanguage.EN) countEn else countUa
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.EN) descriptionEn else descriptionUa

    /** Complete 4/4 measure demonstrating this rhythmic form in musical context (always sums to 4.0 beats). */
    fun demoBarPattern(): List<RhythmSymbol> = when (this) {
        WHOLE -> listOf(WHOLE)
        DOTTED_HALF -> listOf(DOTTED_HALF, QUARTER)
        HALF -> listOf(HALF, HALF)
        DOTTED_QUARTER -> listOf(DOTTED_QUARTER, EIGHTH, DOTTED_QUARTER, EIGHTH)
        QUARTER -> listOf(QUARTER, QUARTER, QUARTER, QUARTER)
        DOTTED_EIGHTH -> listOf(DOTTED_EIGHTH, SIXTEENTH, QUARTER, DOTTED_EIGHTH, SIXTEENTH, QUARTER)
        EIGHTH -> List(8) { EIGHTH }
        SIXTEENTH -> listOf(
            SIXTEENTH, SIXTEENTH, SIXTEENTH, SIXTEENTH,
            QUARTER,
            SIXTEENTH, SIXTEENTH, SIXTEENTH, SIXTEENTH,
            QUARTER
        )
        THIRTY_SECOND -> List(8) { THIRTY_SECOND } + listOf(QUARTER, HALF)
        TRIPLET_GROUP -> listOf(TRIPLET_GROUP, QUARTER, TRIPLET_GROUP, QUARTER)
        QUARTER_TRIPLET -> listOf(QUARTER_TRIPLET, HALF)
        QUINTUPLET_GROUP -> listOf(QUINTUPLET_GROUP, QUARTER, QUINTUPLET_GROUP, QUARTER)
        SEXTOLET_GROUP -> listOf(SEXTOLET_GROUP, QUARTER, SEXTOLET_GROUP, QUARTER)
        SEPTUPLET_GROUP -> listOf(SEPTUPLET_GROUP, QUARTER, HALF)
        SYNCOPATION_EIGHTH -> listOf(SYNCOPATION_EIGHTH, QUARTER, QUARTER)
        WHOLE_REST -> listOf(WHOLE_REST)
        HALF_REST -> listOf(HALF, HALF_REST)
        QUARTER_REST -> listOf(QUARTER, QUARTER_REST, QUARTER, QUARTER_REST)
        EIGHTH_REST -> listOf(EIGHTH, EIGHTH_REST, QUARTER, EIGHTH, EIGHTH_REST, QUARTER)
        SIXTEENTH_REST -> listOf(SIXTEENTH_REST, SIXTEENTH, SIXTEENTH, SIXTEENTH, QUARTER, HALF)
    }
}

enum class RhythmTimeSignature(
    val topNumber: Int,
    val bottomNumber: Int,
    val measureBeats: Double,
    val gridDivisions: Int,
    val gridStepBeats: Double,
    val label: String,
    val subtitleUa: String,
    val subtitleEn: String
) {
    FOUR_FOUR(
        topNumber = 4,
        bottomNumber = 4,
        measureBeats = 4.0,
        gridDivisions = 4,
        gridStepBeats = 1.0,
        label = "4/4",
        subtitleUa = "Класичний парний (4 четвертні)",
        subtitleEn = "Common time (4 quarter beats)"
    ),
    THREE_FOUR(
        topNumber = 3,
        bottomNumber = 4,
        measureBeats = 3.0,
        gridDivisions = 3,
        gridStepBeats = 1.0,
        label = "3/4",
        subtitleUa = "Вальсовий тридольний (3 четвертні)",
        subtitleEn = "Waltz meter (3 quarter beats)"
    ),
    TWO_FOUR(
        topNumber = 2,
        bottomNumber = 4,
        measureBeats = 2.0,
        gridDivisions = 2,
        gridStepBeats = 1.0,
        label = "2/4",
        subtitleUa = "Короткий маршовий (2 четвертні)",
        subtitleEn = "Two-beat march (2 quarter beats)"
    ),
    SIX_EIGHT(
        topNumber = 6,
        bottomNumber = 8,
        measureBeats = 3.0,
        gridDivisions = 6,
        gridStepBeats = 0.5,
        label = "6/8",
        subtitleUa = "Складений (6 восьмих: 3+3)",
        subtitleEn = "Compound duple (6 eighth beats)"
    ),
    FIVE_FOUR(
        topNumber = 5,
        bottomNumber = 4,
        measureBeats = 5.0,
        gridDivisions = 5,
        gridStepBeats = 1.0,
        label = "5/4",
        subtitleUa = "Непарний змінний (5 четвертних)",
        subtitleEn = "Odd meter (5 quarter beats)"
    );

    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.EN) subtitleEn else subtitleUa
}

enum class DictationDifficulty(
    val level: Int,
    val titleUa: String,
    val titleEn: String,
    val subtitleUa: String,
    val subtitleEn: String,
    val bpm: Int,
    val basePoints: Int
) {
    BASIC(
        level = 1,
        titleUa = "Легкий",
        titleEn = "Easy",
        subtitleUa = "Цілі, половинні, четвертні та паузи",
        subtitleEn = "Wholes, halves, quarters & quarter rests",
        bpm = 74,
        basePoints = 10
    ),
    INTERMEDIATE(
        level = 2,
        titleUa = "Середній",
        titleEn = "Medium",
        subtitleUa = "Восьмі ноти та четвертні з крапкою",
        subtitleEn = "Eighth notes & dotted quarter notes",
        bpm = 76,
        basePoints = 20
    ),
    ADVANCED(
        level = 3,
        titleUa = "Складний",
        titleEn = "Hard",
        subtitleUa = "Тріолі, шістнадцяті та восьмі паузи",
        subtitleEn = "Triplets, sixteenths & eighth rests",
        bpm = 80,
        basePoints = 30
    ),
    EXPERT(
        level = 4,
        titleUa = "Профі",
        titleEn = "Pro",
        subtitleUa = "Секстолі, квінтолі, синкопи та пунктир",
        subtitleEn = "Sextolets, quintuplets, syncopation & dotted 8ths",
        bpm = 82,
        basePoints = 40
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleUa
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.EN) subtitleEn else subtitleUa
}

data class DictationExercise(
    val id: String,
    val difficulty: DictationDifficulty,
    val timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
    val pattern: List<RhythmSymbol>,
    val userPattern: List<RhythmSymbol> = emptyList(),
    val isChecked: Boolean = false,
    val isCorrect: Boolean = false,
    val isRevealed: Boolean = false
) {
    val targetBeats: Double get() = timeSignature.measureBeats
    val usedBeats: Double get() = userPattern.sumOf { it.beats }
    val remainingBeats: Double get() = (targetBeats - usedBeats).coerceAtLeast(0.0)
    val isMeasureComplete: Boolean get() = kotlin.math.abs(usedBeats - targetBeats) < 0.01
}

object RhythmPatternCatalog {

    private data class RhythmCell(
        val units: Int, // Quarter-beat units in /4 meters, or eighth-beat units in 6/8
        val symbols: List<RhythmSymbol>,
        val isSignature: Boolean = false,
        val restCount: Int = 0,
        val weight: Int = 3
    )

    private val basicCells = listOf(
        RhythmCell(units = 4, symbols = listOf(RhythmSymbol.WHOLE), weight = 1),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_HALF), weight = 2),
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.HALF), weight = 4),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER), weight = 5),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER_REST), restCount = 1, weight = 2)
    )

    private val intermediateCells = listOf(
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.HALF), weight = 3),
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.EIGHTH), isSignature = true, weight = 4),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 5),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER), weight = 4),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER_REST), restCount = 1, weight = 2)
    )

    private val advancedCells = listOf(
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.HALF), weight = 2),
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.EIGHTH), weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.TRIPLET_GROUP), isSignature = true, weight = 4),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH), isSignature = true, weight = 3),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH), isSignature = true, weight = 3),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 3),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH_REST, RhythmSymbol.EIGHTH), isSignature = true, restCount = 1, weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH_REST), isSignature = true, restCount = 1, weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER), weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER_REST), restCount = 1, weight = 1)
    )

    private val expertCells = listOf(
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.QUARTER_TRIPLET), isSignature = true, weight = 4),
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.SYNCOPATION_EIGHTH), isSignature = true, weight = 4),
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.EIGHTH), weight = 2),
        RhythmCell(units = 2, symbols = listOf(RhythmSymbol.HALF), weight = 1),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.SEXTOLET_GROUP), isSignature = true, weight = 4),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUINTUPLET_GROUP), isSignature = true, weight = 3),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.DOTTED_EIGHTH, RhythmSymbol.SIXTEENTH), isSignature = true, weight = 4),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.TRIPLET_GROUP), weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH), weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), weight = 2),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.EIGHTH_REST, RhythmSymbol.EIGHTH), restCount = 1, weight = 1),
        RhythmCell(units = 1, symbols = listOf(RhythmSymbol.QUARTER), weight = 2)
    )

    // Compound 6/8 cells (measured in eighth-note units: 3 eighths = 1 dotted quarter, 6 eighths = full 6/8 bar)
    private val basicSixEightCells = listOf(
        RhythmCell(units = 6, symbols = listOf(RhythmSymbol.DOTTED_HALF), weight = 1),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_QUARTER), weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH), weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.QUARTER), weight = 3),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.QUARTER_REST, RhythmSymbol.EIGHTH), restCount = 1, weight = 2)
    )

    private val intermediateSixEightCells = listOf(
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_QUARTER), weight = 3),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH), isSignature = true, weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.QUARTER), isSignature = true, weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH_REST, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), isSignature = true, restCount = 1, weight = 2),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.QUARTER_REST, RhythmSymbol.EIGHTH), restCount = 1, weight = 2)
    )

    private val advancedSixEightCells = listOf(
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_QUARTER), weight = 2),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH), weight = 2),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), weight = 2),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH), isSignature = true, weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 3),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_EIGHTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 3),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH_REST, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH), restCount = 1, weight = 2)
    )

    private val expertSixEightCells = listOf(
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_EIGHTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.DOTTED_EIGHTH, RhythmSymbol.SIXTEENTH), isSignature = true, weight = 4),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH), isSignature = true, weight = 3),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH), isSignature = true, weight = 3),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH, RhythmSymbol.QUARTER), weight = 2),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.DOTTED_QUARTER), weight = 2),
        RhythmCell(units = 3, symbols = listOf(RhythmSymbol.EIGHTH_REST, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.EIGHTH), isSignature = true, restCount = 1, weight = 2)
    )

    private fun cellsFor(difficulty: DictationDifficulty, timeSignature: RhythmTimeSignature): List<RhythmCell> =
        if (timeSignature == RhythmTimeSignature.SIX_EIGHT) {
            when (difficulty) {
                DictationDifficulty.BASIC -> basicSixEightCells
                DictationDifficulty.INTERMEDIATE -> intermediateSixEightCells
                DictationDifficulty.ADVANCED -> advancedSixEightCells
                DictationDifficulty.EXPERT -> expertSixEightCells
            }
        } else {
            when (difficulty) {
                DictationDifficulty.BASIC -> basicCells
                DictationDifficulty.INTERMEDIATE -> intermediateCells
                DictationDifficulty.ADVANCED -> advancedCells
                DictationDifficulty.EXPERT -> expertCells
            }
        }

    fun paletteForDifficulty(
        difficulty: DictationDifficulty,
        timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR
    ): List<RhythmSymbol> {
        val raw = if (timeSignature == RhythmTimeSignature.SIX_EIGHT) {
            when (difficulty) {
                DictationDifficulty.BASIC, DictationDifficulty.INTERMEDIATE -> listOf(
                    RhythmSymbol.DOTTED_HALF,
                    RhythmSymbol.DOTTED_QUARTER,
                    RhythmSymbol.QUARTER,
                    RhythmSymbol.EIGHTH,
                    RhythmSymbol.QUARTER_REST,
                    RhythmSymbol.EIGHTH_REST
                )
                DictationDifficulty.ADVANCED, DictationDifficulty.EXPERT -> listOf(
                    RhythmSymbol.DOTTED_QUARTER,
                    RhythmSymbol.QUARTER,
                    RhythmSymbol.DOTTED_EIGHTH,
                    RhythmSymbol.EIGHTH,
                    RhythmSymbol.SIXTEENTH,
                    RhythmSymbol.QUARTER_REST,
                    RhythmSymbol.EIGHTH_REST
                )
            }
        } else {
            when (difficulty) {
                DictationDifficulty.BASIC -> listOf(
                    RhythmSymbol.WHOLE,
                    RhythmSymbol.DOTTED_HALF,
                    RhythmSymbol.HALF,
                    RhythmSymbol.QUARTER,
                    RhythmSymbol.QUARTER_REST
                )
                DictationDifficulty.INTERMEDIATE -> listOf(
                    RhythmSymbol.HALF,
                    RhythmSymbol.DOTTED_QUARTER,
                    RhythmSymbol.QUARTER,
                    RhythmSymbol.EIGHTH,
                    RhythmSymbol.QUARTER_REST
                )
                DictationDifficulty.ADVANCED -> listOf(
                    RhythmSymbol.HALF,
                    RhythmSymbol.DOTTED_QUARTER,
                    RhythmSymbol.QUARTER,
                    RhythmSymbol.EIGHTH,
                    RhythmSymbol.SIXTEENTH,
                    RhythmSymbol.TRIPLET_GROUP,
                    RhythmSymbol.QUARTER_REST,
                    RhythmSymbol.EIGHTH_REST
                )
                DictationDifficulty.EXPERT -> listOf(
                    RhythmSymbol.HALF,
                    RhythmSymbol.DOTTED_QUARTER,
                    RhythmSymbol.QUARTER,
                    RhythmSymbol.DOTTED_EIGHTH,
                    RhythmSymbol.EIGHTH,
                    RhythmSymbol.SIXTEENTH,
                    RhythmSymbol.TRIPLET_GROUP,
                    RhythmSymbol.QUARTER_TRIPLET,
                    RhythmSymbol.QUINTUPLET_GROUP,
                    RhythmSymbol.SEXTOLET_GROUP,
                    RhythmSymbol.SYNCOPATION_EIGHTH,
                    RhythmSymbol.QUARTER_REST,
                    RhythmSymbol.EIGHTH_REST
                )
            }
        }
        return raw.filter { it.beats <= timeSignature.measureBeats + 0.01 }
    }

    fun tryGenerateUnseenPattern(
        difficulty: DictationDifficulty,
        timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
        excludeNormalized: Set<List<RhythmSymbol>> = emptySet(),
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): List<RhythmSymbol>? {
        val cells = cellsFor(difficulty, timeSignature)
        val totalUnits = timeSignature.gridDivisions
        val requireSignature = difficulty != DictationDifficulty.BASIC

        repeat(100) { attempt ->
            var remaining = totalUnits
            var rests = 0
            var hasSignature = false
            val built = mutableListOf<RhythmSymbol>()

            while (remaining > 0) {
                val eligible = cells.filter { cell ->
                    cell.units <= remaining && (rests + cell.restCount <= 1)
                }
                if (eligible.isEmpty()) break

                val totalWeight = eligible.sumOf { it.weight }.coerceAtLeast(1)
                var pick = random.nextInt(totalWeight)
                var chosen = eligible.last()
                for (cell in eligible) {
                    if (pick < cell.weight) {
                        chosen = cell
                        break
                    }
                    pick -= cell.weight
                }

                built.addAll(chosen.symbols)
                remaining -= chosen.units
                rests += chosen.restCount
                if (chosen.isSignature) hasSignature = true
            }

            val sumOk = kotlin.math.abs(built.sumOf { it.beats } - timeSignature.measureBeats) < 0.001
            val sigOk = !requireSignature || hasSignature || attempt >= 80
            val unseenOk = normalizeEquivalent(built) !in excludeNormalized

            if (remaining == 0 && sumOk && sigOk && unseenOk) {
                return built
            }
        }

        val dfsPassTargets = if (requireSignature) listOf(true, false) else listOf(false)
        for (reqSig in dfsPassTargets) {
            val foundUnseen = mutableListOf<List<RhythmSymbol>>()
            val stack = mutableListOf<RhythmSymbol>()
            var visitedNodes = 0

            fun dfs(remaining: Int, rests: Int, hasSig: Boolean) {
                if (foundUnseen.size >= 24 || visitedNodes >= 6000) return
                visitedNodes++
                if (remaining == 0) {
                    val sumOk = kotlin.math.abs(stack.sumOf { it.beats } - timeSignature.measureBeats) < 0.001
                    if (sumOk && (!reqSig || hasSig)) {
                        val candidate = stack.toList()
                        if (normalizeEquivalent(candidate) !in excludeNormalized) {
                            foundUnseen.add(candidate)
                        }
                    }
                    return
                }
                val candidates = cells
                    .filter { it.units <= remaining && (rests + it.restCount <= 1) }
                    .shuffled(random)
                for (cell in candidates) {
                    stack.addAll(cell.symbols)
                    dfs(remaining - cell.units, rests + cell.restCount, hasSig || cell.isSignature)
                    repeat(cell.symbols.size) { stack.removeAt(stack.lastIndex) }
                    if (foundUnseen.size >= 24 || visitedNodes >= 6000) return
                }
            }

            dfs(remaining = totalUnits, rests = 0, hasSig = false)
            if (foundUnseen.isNotEmpty()) {
                return foundUnseen.random(random)
            }
        }

        return null
    }

    fun generateRandomPattern(
        difficulty: DictationDifficulty,
        timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
        excludePattern: List<RhythmSymbol>? = null,
        excludeNormalized: Set<List<RhythmSymbol>> = emptySet(),
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): List<RhythmSymbol> {
        val combinedExclude = if (excludePattern != null) {
            excludeNormalized + setOf(normalizeEquivalent(excludePattern))
        } else {
            excludeNormalized
        }

        tryGenerateUnseenPattern(
            difficulty = difficulty,
            timeSignature = timeSignature,
            excludeNormalized = combinedExclude,
            random = random
        )?.let { return it }

        if (excludePattern != null && combinedExclude.size > 1) {
            tryGenerateUnseenPattern(
                difficulty = difficulty,
                timeSignature = timeSignature,
                excludeNormalized = setOf(normalizeEquivalent(excludePattern)),
                random = random
            )?.let { return it }
        }

        return when (timeSignature) {
            RhythmTimeSignature.TWO_FOUR -> if (difficulty == DictationDifficulty.BASIC) {
                listOf(RhythmSymbol.QUARTER, RhythmSymbol.QUARTER)
            } else {
                listOf(RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH)
            }
            RhythmTimeSignature.THREE_FOUR -> listOf(RhythmSymbol.HALF, RhythmSymbol.QUARTER)
            RhythmTimeSignature.SIX_EIGHT -> listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH, RhythmSymbol.EIGHTH)
            RhythmTimeSignature.FIVE_FOUR -> listOf(RhythmSymbol.HALF, RhythmSymbol.QUARTER, RhythmSymbol.QUARTER, RhythmSymbol.QUARTER)
            RhythmTimeSignature.FOUR_FOUR -> when (difficulty) {
                DictationDifficulty.BASIC -> listOf(RhythmSymbol.HALF, RhythmSymbol.QUARTER, RhythmSymbol.QUARTER)
                DictationDifficulty.INTERMEDIATE -> listOf(RhythmSymbol.DOTTED_QUARTER, RhythmSymbol.EIGHTH, RhythmSymbol.HALF)
                DictationDifficulty.ADVANCED -> listOf(RhythmSymbol.TRIPLET_GROUP, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.SIXTEENTH, RhythmSymbol.HALF)
                DictationDifficulty.EXPERT -> listOf(RhythmSymbol.SEXTOLET_GROUP, RhythmSymbol.QUARTER, RhythmSymbol.SYNCOPATION_EIGHTH)
            }
        }
    }

    /** Normalizes equivalent rhythmic spellings (e.g. SYNCOPATION_EIGHTH == 8th + quarter + 8th). */
    fun normalizeEquivalent(pattern: List<RhythmSymbol>): List<RhythmSymbol> =
        pattern.flatMap { sym ->
            if (sym == RhythmSymbol.SYNCOPATION_EIGHTH) {
                listOf(RhythmSymbol.EIGHTH, RhythmSymbol.QUARTER, RhythmSymbol.EIGHTH)
            } else {
                listOf(sym)
            }
        }

    fun areEquivalent(a: List<RhythmSymbol>, b: List<RhythmSymbol>): Boolean =
        normalizeEquivalent(a) == normalizeEquivalent(b)

    fun nextExercise(
        difficulty: DictationDifficulty,
        timeSignature: RhythmTimeSignature = RhythmTimeSignature.FOUR_FOUR,
        excludePattern: List<RhythmSymbol>? = null,
        excludeNormalized: Set<List<RhythmSymbol>> = emptySet(),
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): DictationExercise {
        val chosen = generateRandomPattern(
            difficulty = difficulty,
            timeSignature = timeSignature,
            excludePattern = excludePattern,
            excludeNormalized = excludeNormalized,
            random = random
        )
        return DictationExercise(
            id = "dict_${timeSignature.name}_${difficulty.name}_${System.nanoTime()}",
            difficulty = difficulty,
            timeSignature = timeSignature,
            pattern = chosen
        )
    }
}
