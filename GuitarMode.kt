package com.example.model

enum class AppLanguage(val code: String) {
    UA("UA"),
    EN("EN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: UA
    }
}

enum class ModeFamily(
    val titleUa: String,
    val shortTitleUa: String,
    val subtitleUa: String,
    val titleEn: String,
    val shortTitleEn: String,
    val subtitleEn: String,
    val baseFormula: String
) {
    MELODIC_MINOR(
        titleUa = "Мелодійний мінор",
        shortTitleUa = "Мелод. мінор",
        subtitleUa = "7 ладів висхідного мелодійного мінору (джаз-мінор)",
        titleEn = "Melodic Minor",
        shortTitleEn = "Melodic Min",
        subtitleEn = "7 modes of ascending melodic minor (jazz minor)",
        baseFormula = "1 – 2 – ♭3 – 4 – 5 – 6 – 7"
    ),
    HARMONIC_MINOR(
        titleUa = "Гармонійний мінор",
        shortTitleUa = "Гарм. мінор",
        subtitleUa = "7 ладів гармонійного мінору зі збільшеною секундою",
        titleEn = "Harmonic Minor",
        shortTitleEn = "Harmonic Min",
        subtitleEn = "7 modes of harmonic minor with augmented second",
        baseFormula = "1 – 2 – ♭3 – 4 – 5 – ♭6 – 7"
    ),
    HARMONIC_MAJOR(
        titleUa = "Гармонійний мажор",
        shortTitleUa = "Гарм. мажор",
        subtitleUa = "7 ладів гармонійного мажору зі зниженим VI ступенем",
        titleEn = "Harmonic Major",
        shortTitleEn = "Harmonic Maj",
        subtitleEn = "7 modes of harmonic major with lowered 6th degree",
        baseFormula = "1 – 2 – 3 – 4 – 5 – ♭6 – 7"
    ),
    DOUBLE_HARMONIC(
        titleUa = "Подвійний гармонійний і екзотика",
        shortTitleUa = "Подвійний гарм.",
        subtitleUa = "7 ладів подвійного гарм. мажору та неаполітанські лади",
        titleEn = "Double Harmonic & Exotic",
        shortTitleEn = "Double Harm.",
        subtitleEn = "7 modes of double harmonic major and Neapolitan scales",
        baseFormula = "1 – ♭2 – 3 – 4 – 5 – ♭6 – 7"
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleUa
    fun shortTitle(lang: AppLanguage): String = if (lang == AppLanguage.EN) shortTitleEn else shortTitleUa
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.EN) subtitleEn else subtitleUa
}

enum class NoteName(
    val pitchClass: Int,
    val shortLabel: String,
    val ukrainianName: String,
    val englishName: String
) {
    C(0, "C", "До", "C"),
    C_SHARP(1, "C♯", "До♯", "C♯"),
    D(2, "D", "Ре", "D"),
    E_FLAT(3, "E♭", "Мі♭", "E♭"),
    E(4, "E", "Мі", "E"),
    F(5, "F", "Фа", "F"),
    F_SHARP(6, "F♯", "Фа♯", "F♯"),
    G(7, "G", "Соль", "G"),
    A_FLAT(8, "A♭", "Ля♭", "A♭"),
    A(9, "A", "Ля", "A"),
    B_FLAT(10, "B♭", "Сі♭", "B♭"),
    B(11, "B", "Сі", "B");

    fun displayName(lang: AppLanguage): String = if (lang == AppLanguage.EN) englishName else "$shortLabel ($ukrainianName)"

    companion object {
        fun fromPitchClass(pitchClass: Int): NoteName {
            val normalized = ((pitchClass % 12) + 12) % 12
            return entries.first { it.pitchClass == normalized }
        }
    }
}

enum class TabPositionType(
    val titleUa: String,
    val shortUa: String,
    val descriptionUa: String,
    val titleEn: String,
    val shortEn: String,
    val descriptionEn: String
) {
    THREE_NPS(
        titleUa = "3 ноти на струну",
        shortUa = "3NPS",
        descriptionUa = "Аплікатура по 3 ноти на кожній струні від 6-ї струни для легато та змінного штриха",
        titleEn = "3 Notes Per String",
        shortEn = "3NPS",
        descriptionEn = "3-notes-per-string fingering from the 6th string for legato and alternate picking"
    ),
    BOX_6TH(
        titleUa = "Бокс від 6-ї струни",
        shortUa = "Бокс 6-та",
        descriptionUa = "Компактна позиція в межах 4–5 ладів із тонікою на 6-й струні",
        titleEn = "6th String Box",
        shortEn = "6th Box",
        descriptionEn = "Compact 4–5 fret box position anchored with the root on the 6th string"
    ),
    BOX_5TH(
        titleUa = "Бокс від 5-ї струни",
        shortUa = "Бокс 5-та",
        descriptionUa = "Компактна позиція в межах 4–5 ладів із тонікою на 5-й струні",
        titleEn = "5th String Box",
        shortEn = "5th Box",
        descriptionEn = "Compact 4–5 fret box position anchored with the root on the 5th string"
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleUa
    fun short(lang: AppLanguage): String = if (lang == AppLanguage.EN) shortEn else shortUa
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.EN) descriptionEn else descriptionUa
}

data class GuitarMode(
    val id: String,
    val nameUa: String,
    val nameEn: String,
    val altNameEn: String,
    val family: ModeFamily,
    val degreeIndex: Int,
    val semitones: List<Int>,
    val degreeLabels: List<String>,
    val stepFormula: String,
    val stepFormulaEn: String,
    val chordMatch: String,
    val moodTags: List<String>,
    val constructionSummary: String,
    val constructionSummaryEn: String,
    val practiceTip: String,
    val practiceTipEn: String,
    val characteristicSemitones: Set<Int>
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.EN) nameEn else nameUa
    fun formula(lang: AppLanguage): String = if (lang == AppLanguage.EN) stepFormulaEn else stepFormula
    fun summary(lang: AppLanguage): String = if (lang == AppLanguage.EN) constructionSummaryEn else constructionSummary
    fun tip(lang: AppLanguage): String = if (lang == AppLanguage.EN) practiceTipEn else practiceTip
}

data class TabNote(
    val stepIndex: Int,
    val stringIndex: Int,
    val fret: Int,
    val midiPitch: Int,
    val degreeLabel: String,
    val noteName: NoteName,
    val isRoot: Boolean,
    val isCharacteristic: Boolean
)
