package com.example.model

enum class IntervalCategory(
    val titleUa: String,
    val titleEn: String
) {
    ALL("Усі (13)", "All (13)"),
    CONSONANT("Консонанси", "Consonant"),
    DISSONANT("Дисонанси", "Dissonant");

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleUa
}

enum class GuitarInterval(
    val semitones: Int,
    val degreeCode: String,
    val category: IntervalCategory,
    val shortBadgeUa: String,
    val shortBadgeEn: String,
    val nameUa: String,
    val nameEn: String,
    val characterUa: String,
    val characterEn: String,
    val descriptionUa: String,
    val descriptionEn: String
) {
    UNISON(
        semitones = 0,
        degreeCode = "1",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "ч.1",
        shortBadgeEn = "P1",
        nameUa = "Чиста прима",
        nameEn = "Perfect Unison",
        characterUa = "0 півтонів • Ідентична висота, злиття",
        characterEn = "0 semitones • Identical pitch, pure blend",
        descriptionUa = "Одна й та сама нота без зсуву по висоті (0 ладів). На гітарі прима на сусідніх струнах береться за принципом унісону — наприклад, 5-й лад 6-ї струни та відкрита 5-та струна.",
        descriptionEn = "The exact same pitch repeated (0 frets). Guitarists play unisons across adjacent strings—for example, 5th fret on string 6 and open string 5—to compare tone and sustain."
    ),
    MINOR_SECOND(
        semitones = 1,
        degreeCode = "b2",
        category = IntervalCategory.DISSONANT,
        shortBadgeUa = "м.2",
        shortBadgeEn = "m2",
        nameUa = "Мала секунда",
        nameEn = "Minor 2nd",
        characterUa = "1 півтон • Різке напруження, фрігійський колір",
        characterEn = "1 semitone • Sharp tension, Phrygian bite",
        descriptionUa = "Найвужчий інтервал у 1 півтон (сусідній лад на одній струні). Створює гостре драматичне тяжіння, характерне для фрігійської домінанти, металу та фламенко.",
        descriptionEn = "The tightest interval of 1 half step (adjacent frets on one string). Produces biting tension central to Phrygian Dominant riffs, flamenco, and dark metal."
    ),
    MAJOR_SECOND(
        semitones = 2,
        degreeCode = "2",
        category = IntervalCategory.DISSONANT,
        shortBadgeUa = "в.2",
        shortBadgeEn = "M2",
        nameUa = "Велика секунда",
        nameEn = "Major 2nd",
        characterUa = "2 півтони • Цілий тон, відкритий рух",
        characterEn = "2 semitones • Whole step, open stepwise motion",
        descriptionUa = "Відстань у цілий тон (+2 лади на одній струні). Лежить в основі більшості гам і акордів sus2, додаючи звучанню мʼякого повітря та незавершеності.",
        descriptionEn = "A whole-tone span (+2 frets on the same string). Forms the backbone of major/minor scales and lush sus2 guitar voicings."
    ),
    MINOR_THIRD(
        semitones = 3,
        degreeCode = "b3",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "м.3",
        shortBadgeEn = "m3",
        nameUa = "Мала терція",
        nameEn = "Minor 3rd",
        characterUa = "3 півтони • Мінорна основа, блюзова теплота",
        characterEn = "3 semitones • Minor foundation, soulful warmth",
        descriptionUa = "Головний будівельний блок мінорних акордів і пентатоніки (+3 лади на струні або на 2 лади лівіше на наступній тоншій струні). Надає фразі ліричності й глибини.",
        descriptionEn = "Defines the minor chord and minor pentatonic sound (+3 frets along one string, or 2 frets lower on the next thinner string). Deeply expressive for lead bends."
    ),
    MAJOR_THIRD(
        semitones = 4,
        degreeCode = "3",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "в.3",
        shortBadgeEn = "M3",
        nameUa = "Велика терція",
        nameEn = "Major 3rd",
        characterUa = "4 півтони • Яскравий мажорний характер",
        characterEn = "4 semitones • Bright, stable major color",
        descriptionUa = "Визначає мажорний лад і мажорні тризвуки (+4 лади по струні або на 1 лад лівіше на сусідній тоншій струні). Звучить світло, відкрито й упевнено.",
        descriptionEn = "Defines major chords and bright Mixolydian lines (+4 frets horizontally, or just 1 fret lower on the adjacent treble string). Note the +1 fret shift between G and B strings."
    ),
    PERFECT_FOURTH(
        semitones = 5,
        degreeCode = "4",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "ч.4",
        shortBadgeEn = "P4",
        nameUa = "Чиста кварта",
        nameEn = "Perfect 4th",
        characterUa = "5 півтонів • Стрій гітари, гімнове звучання",
        characterEn = "5 semitones • Standard guitar tuning interval",
        descriptionUa = "Базовий інтервал настроювання гітари (між струнами E-A, A-D, D-G, B-e — рівно на тому самому ладі сусідньої струни). Звучить чисто, широко та велично.",
        descriptionEn = "The exact interval standard guitar strings are tuned to (except G to B). Played directly across the same fret on adjacent strings for strong quartal harmonies."
    ),
    TRITONE(
        semitones = 6,
        degreeCode = "b5",
        category = IntervalCategory.DISSONANT,
        shortBadgeUa = "Тритон",
        shortBadgeEn = "TT",
        nameUa = "Тритон (зб.4 / зм.5)",
        nameEn = "Tritone (#4 / b5)",
        characterUa = "6 півтонів • Максимальна напруга, блюз і рок",
        characterEn = "6 semitones • Restless tension, blues & metal edge",
        descriptionUa = "Ділить октаву навпіл (3 тони = 6 ладів). На сусідній тоншій струні береться на +1 лад правіше. Створює неспокійний, «зловісний» або джазово-блюзовий «blue note» ефект.",
        descriptionEn = "Divides the octave squarely in half (+6 frets, or +1 fret higher on the adjacent string). Famous as the eerie tritone riff interval and the blues scale's 'blue note'."
    ),
    PERFECT_FIFTH(
        semitones = 7,
        degreeCode = "5",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "ч.5",
        shortBadgeEn = "P5",
        nameUa = "Чиста квінта",
        nameEn = "Perfect 5th",
        characterUa = "7 півтонів • Потужний пауер-акорд, опора",
        characterEn = "7 semitones • Power chord backbone, rock solid",
        descriptionUa = "Найстійкіший консонанс після октави й основа гітарного пауер-акорду (на +2 лади правіше на наступній струні). Ідеально тримає гармонічну опору навіть із сильним перегрузом.",
        descriptionEn = "The ultimate rock power-chord shape (+2 frets higher on the next thinner string, or +7 frets horizontally). Remains tight and punchy even under heavy distortion."
    ),
    MINOR_SIXTH(
        semitones = 8,
        degreeCode = "b6",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "м.6",
        shortBadgeEn = "m6",
        nameUa = "Мала секста",
        nameEn = "Minor 6th",
        characterUa = "8 півтонів • Щедра мелодійна драма",
        characterEn = "8 semitones • Sweeping cinematic melancholy",
        descriptionUa = "Широкий виразний інтервал у 8 півтонів (класично через одну струну на 2 лади лівіше). Надає соло й рифам трагічного або героїчного гармонічного розмаху.",
        descriptionEn = "A poignant 8-semitone leap (often fingered two strings over, 2 frets lower). Adds dramatic, cinematic emotion to minor and harmonic minor melodies."
    ),
    MAJOR_SIXTH(
        semitones = 9,
        degreeCode = "6",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "в.6",
        shortBadgeEn = "M6",
        nameUa = "Велика секста",
        nameEn = "Major 6th",
        characterUa = "9 півтонів • Дорійська теплота і кантрі-твінг",
        characterEn = "9 semitones • Dorian sweetness & warm bounce",
        descriptionUa = "Мʼякий, соковитий консонанс у 9 півтонів (через струну на 1 лад лівіше). Візитівка дорійського ладу, джазових секст-даблстопів та фанкових грувів.",
        descriptionEn = "Warm, uplifting 9-semitone interval (two strings over, 1 fret lower). The signature color of Dorian solos, jazzy double-stops, and classic country licks."
    ),
    MINOR_SEVENTH(
        semitones = 10,
        degreeCode = "b7",
        category = IntervalCategory.DISSONANT,
        shortBadgeUa = "м.7",
        shortBadgeEn = "m7",
        nameUa = "Мала септима",
        nameEn = "Minor 7th",
        characterUa = "10 півтонів • Фанк, блюз та домінантовий драйв",
        characterEn = "10 semitones • Bluesy groove & dominant pull",
        descriptionUa = "Необхідний інтервал для септакордів (7 / m7) та блюзового фразування (на тому ж ладі через одну струну). Створює мʼяку тягу вперед без гострої різкості.",
        descriptionEn = "Key tone of dominant 7th and minor 7th chords (same fret, skipping one string). Delivers smooth forward motion and quintessential blues-rock phrasing."
    ),
    MAJOR_SEVENTH(
        semitones = 11,
        degreeCode = "7",
        category = IntervalCategory.DISSONANT,
        shortBadgeUa = "в.7",
        shortBadgeEn = "M7",
        nameUa = "Велика септима",
        nameEn = "Major 7th",
        characterUa = "11 півтонів • Джазовий блиск та вводний тон",
        characterEn = "11 semitones • Dreamy jazz shimmer & strong lead",
        descriptionUa = "Передостанній крок до октави (11 півтонів, через струну на +1 лад правіше). У мелодії сильно тягнеться в тоніку, а в акорді maj7 звучить мрійливо й витончено.",
        descriptionEn = "One semitone shy of the octave (skip one string, +1 fret higher). Creates both shimmering maj7 chord colors and a strong melodic pull toward the octave."
    ),
    OCTAVE(
        semitones = 12,
        degreeCode = "8",
        category = IntervalCategory.CONSONANT,
        shortBadgeUa = "ч.8",
        shortBadgeEn = "P8",
        nameUa = "Чиста октава",
        nameEn = "Perfect Octave",
        characterUa = "12 півтонів • Та сама нота вдвічі вище",
        characterEn = "12 semitones • Same note doubled higher",
        descriptionUa = "Повний цикл звукоряду у 12 ладів: частота подвоюється. На гітарі октава береться через одну струну на +2 лади правіше (або +3 лади через струни G/B) — класична форма Веса Монтгомері.",
        descriptionEn = "Completes the 12-fret chromatic cycle (double frequency). Played two strings up and +2 frets higher (or +3 when crossing the B string)—the iconic Wes Montgomery octave shape."
    );

    fun shortBadge(lang: AppLanguage): String = if (lang == AppLanguage.EN) shortBadgeEn else shortBadgeUa
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) nameEn else nameUa
    fun character(lang: AppLanguage): String = if (lang == AppLanguage.EN) characterEn else characterUa
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.EN) descriptionEn else descriptionUa
}
