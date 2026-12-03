package com.nocta.vault.data

import java.security.SecureRandom

object PasswordTools {
    private val random = SecureRandom()
    private const val LOWER = "abcdefghijkmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#%^&*-_=+?"

    fun generate(length: Int = 18): String {
        val sets = listOf(LOWER, UPPER, DIGITS, SYMBOLS)
        val all = sets.joinToString("")
        val chars = ArrayList<Char>()
        sets.forEach { chars.add(it[random.nextInt(it.length)]) }
        while (chars.size < length) chars.add(all[random.nextInt(all.length)])
        return chars.shuffled(random).joinToString("")
    }

    fun score(p: String): Int {
        if (p.length < 8) return 0
        var s = 1
        if (p.length >= 12) s++
        if (p.any { it.isUpperCase() } && p.any { it.isLowerCase() }) s++
        if (p.any { it.isDigit() } && p.any { !it.isLetterOrDigit() }) s++
        return s.coerceAtMost(4)
    }

    fun label(score: Int): String = when (score) {
        0 -> "Muy débil"
        1 -> "Débil"
        2 -> "Aceptable"
        3 -> "Buena"
        else -> "Excelente"
    }
}
