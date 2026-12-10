package com.example.ui

import com.example.model.AppLanguage

object AppStrings {
    fun navTab(l: AppLanguage) = if (l == AppLanguage.EN) "Tablature" else "Табулатура"
    fun navLibrary(l: AppLanguage) = if (l == AppLanguage.EN) "All Modes" else "Усі лади"
    fun navIntervals(l: AppLanguage) = if (l == AppLanguage.EN) "Intervals" else "Інтервали"
    fun navDurations(l: AppLanguage) = if (l == AppLanguage.EN) "Durations" else "Тривалості"
    fun navDictation(l: AppLanguage) = if (l == AppLanguage.EN) "Dictation" else "Диктант"

    fun modeBadge(l: AppLanguage, idx: Int) = if (l == AppLanguage.EN) "MODE $idx/30" else "ЛАД $idx/30"
    fun masteredBadge(l: AppLanguage, m: Int, t: Int) = if (l == AppLanguage.EN) "MASTERED $m/$t" else "ВИВЧЕНО $m/$t"

    fun tap(l: AppLanguage) = if (l == AppLanguage.EN) "Tap" else "Тап"
    fun play(l: AppLanguage) = if (l == AppLanguage.EN) "Play" else "Грати"
    fun stop(l: AppLanguage) = if (l == AppLanguage.EN) "Stop" else "Стоп"

    fun modeLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Mode:" else "Лад:"
    fun rootLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Root:" else "Тоніка:"
    fun familyModesPrefix(l: AppLanguage, fam: String) =
        if (l == AppLanguage.EN) "Modes in «$fam»:" else "Лади родини «$fam»:"

    fun tablatureTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Tablature" else "Табулатура"
    fun labelDegrees(l: AppLanguage) = if (l == AppLanguage.EN) "Show: Degrees" else "Підпис: Ступені"
    fun labelNotes(l: AppLanguage) = if (l == AppLanguage.EN) "Show: Notes" else "Підпис: Ноти"
    fun degShort(l: AppLanguage) = if (l == AppLanguage.EN) "Dg" else "Ст"
    fun noteShort(l: AppLanguage) = if (l == AppLanguage.EN) "Nt" else "Нт"
    fun legendRoot(l: AppLanguage) = if (l == AppLanguage.EN) "Root" else "Тоніка"
    fun legendChar(l: AppLanguage) = if (l == AppLanguage.EN) "Characteristic" else "Характерний"
    fun tabCopied(l: AppLanguage) = if (l == AppLanguage.EN) "Tablature copied to clipboard" else "Табулатуру скопійовано"

    fun constructionTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Construction Summary" else "Короткий опис побудови"
    fun intervalsLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Intervals:" else "Інтервали:"
    fun chordsLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Chords:" else "Акорди:"
    fun tipPrefix(l: AppLanguage) = if (l == AppLanguage.EN) "Tip: " else "Порада: "

    fun fretboardTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Fretboard Map (0–15)" else "Схема грифа (0–15 лад)"
    fun tapNoteHint(l: AppLanguage) = if (l == AppLanguage.EN) "Tap any note" else "Натисніть ноту"

    fun pickModeTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Choose a mode for tablature" else "Оберіть лад для табулатури"
    fun pickRootTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Choose root note" else "Оберіть тоніку"
    fun searchPlaceholder(l: AppLanguage) = if (l == AppLanguage.EN) "Search mode, degree or chord..." else "Пошук ладу, ступеня чи акорду..."
    fun allCount(l: AppLanguage, count: Int) = if (l == AppLanguage.EN) "All ($count)" else "Усі ($count)"
    fun favoritesCount(l: AppLanguage, count: Int) = if (l == AppLanguage.EN) "Favorites ($count)" else "Обране ($count)"
    fun librarySubtitle(l: AppLanguage) = if (l == AppLanguage.EN) "Tap any mode to display it on the tablature" else "Натисніть на лад, щоб відкрити його на табулатурі"
    fun keyLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Key:" else "Тональність:"
    fun emptyFavorites(l: AppLanguage) = if (l == AppLanguage.EN) "No favorite modes yet" else "В обраному поки немає ладів"
    fun emptySearch(l: AppLanguage) = if (l == AppLanguage.EN) "No matching modes found" else "Нічого не знайдено"
    fun showAll30(l: AppLanguage) = if (l == AppLanguage.EN) "Show all 30 modes" else "Показати всі 30 ладів"

    // Note Durations screen
    fun durationsTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Note Durations" else "Тривалості нот"
    fun durationsSubtitle(l: AppLanguage) = if (l == AppLanguage.EN) "Tap any form below to view it on the 4/4 bar" else "Оберіть форму нижче, щоб побачити її в такті 4/4"
    fun barPreviewLabel(l: AppLanguage) = if (l == AppLanguage.EN) "4/4 Bar Visual:" else "Вигляд у такті 4/4:"
    fun listenBar(l: AppLanguage) = if (l == AppLanguage.EN) "Listen" else "Послухати"
    fun countPrefix(l: AppLanguage) = if (l == AppLanguage.EN) "Count:" else "Рахунок:"
    fun selectFormHint(l: AppLanguage) = if (l == AppLanguage.EN) "Choose a duration or tuplet form:" else "Оберіть тривалість або форму ритму:"

    // Rhythm Dictation screen
    fun dictationTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Rhythm Dictation" else "Ритмічний диктант"
    fun dictationSubtitle(l: AppLanguage) = if (l == AppLanguage.EN) "Listen to the exercise and draw the rhythm you hear" else "Слухайте вправу та малюйте почутий ритмічний рисунок"
    fun scoreLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Score" else "Рахунок"
    fun streakLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Streak" else "Серія"
    fun bestLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Best" else "Рекорд"
    fun hearExercise(l: AppLanguage) = if (l == AppLanguage.EN) "Hear Exercise" else "Прослухати завдання"
    fun dictationMetronomeLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Metronome" else "Метроном"
    fun timeSignatureLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Time signature:" else "Розмір такту:"
    fun difficultyMetaLabel(l: AppLanguage, level: Int, total: Int, pts: Int, subtitle: String) =
        if (l == AppLanguage.EN) "Level $level/$total • +$pts pts — $subtitle"
        else "Рівень $level/$total • +$pts б. — $subtitle"
    fun yourDrawingTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Your Rhythm Drawing" else "Ваш ритмічний рисунок"
    fun beatsCounter(l: AppLanguage, used: String, total: String) =
        if (l == AppLanguage.EN) "$used / $total beats" else "$used / $total доль"
    fun eighthBeatsCounter(l: AppLanguage, used: String) =
        if (l == AppLanguage.EN) "$used / 6 eighth beats" else "$used / 6 восьмих"
    fun drawingPlaceholder(l: AppLanguage) =
        if (l == AppLanguage.EN) "Tap note durations below to draw the rhythm" else "Натискайте тривалості нижче, щоб намалювати ритм"
    fun tapNoteToDeleteHint(l: AppLanguage) =
        if (l == AppLanguage.EN) "Tip: tap any drawn note on the staff to remove it" else "Порада: торкніться ноти на рисунку, щоб прибрати її"
    fun listenMine(l: AppLanguage) = if (l == AppLanguage.EN) "Play Mine" else "Послухати свій"
    fun undo(l: AppLanguage) = if (l == AppLanguage.EN) "Undo" else "Назад"
    fun clear(l: AppLanguage) = if (l == AppLanguage.EN) "Clear" else "Очистити"
    fun chooseDurationsLabel(l: AppLanguage) = if (l == AppLanguage.EN) "Draw notes & rests:" else "Оберіть тривалості для рисунка:"
    fun checkAnswer(l: AppLanguage) = if (l == AppLanguage.EN) "Check Rhythm" else "Перевірити рисунок"
    fun nextExercise(l: AppLanguage) = if (l == AppLanguage.EN) "Next Exercise" else "Наступне завдання"
    fun changeExercise(l: AppLanguage) = if (l == AppLanguage.EN) "Change Task" else "Змінити завдання"
    fun revealPattern(l: AppLanguage) = if (l == AppLanguage.EN) "Show Answer" else "Дізнатися рисунок"
    fun revealedFeedback(l: AppLanguage) =
        if (l == AppLanguage.EN) "Here is the rhythm that played:" else "Ось який рисунок прозвучав:"
    fun correctFeedback(l: AppLanguage) = if (l == AppLanguage.EN) "Exact match! Great rhythmic ear." else "Точно в ціль! Чудове відчуття ритму."
    fun incorrectFeedback(l: AppLanguage) = if (l == AppLanguage.EN) "Compare your drawing with the correct rhythm below:" else "Порівняйте ваш рисунок із правильним нижче:"
    fun correctRhythmTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Correct Rhythm:" else "Правильний рисунок:"
    fun reset(l: AppLanguage) = if (l == AppLanguage.EN) "Reset" else "Скинути"

    // Intervals screen
    fun intervalsTitle(l: AppLanguage) = if (l == AppLanguage.EN) "Intervals on Tab" else "Інтервали на табах"
    fun intervalsSubtitle(l: AppLanguage) =
        if (l == AppLanguage.EN) "Select any interval to view its fretboard shape & hear it"
        else "Оберіть інтервал, щоб побачити форму на табі та почути звучання"
    fun intervalPositionsHint(l: AppLanguage, semitones: Int): String =
        if (l == AppLanguage.EN) "1: Root note • 2: Interval (+$semitones st)"
        else "1: Тоніка • 2: Інтервал (+$semitones пт)"
}
