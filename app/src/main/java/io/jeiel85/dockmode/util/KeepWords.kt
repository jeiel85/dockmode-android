package io.jeiel85.dockmode.util

private const val WORD_JOINER = '\u2060'

/**
 * Android breaks Korean lines between any two syllables. Joining the syllables of a word makes the line break
 * at the spaces instead, as Korean readers expect.
 */
fun String.keepWords(): String = buildString {
    var last = ' '
    for (char in this@keepWords) {
        val inWord = !last.isWhitespace() && !char.isWhitespace()
        if (inWord && (last.isHangul() || char.isHangul())) append(WORD_JOINER)
        append(char)
        last = char
    }
}

private fun Char.isHangul(): Boolean = this in '가'..'힣'
