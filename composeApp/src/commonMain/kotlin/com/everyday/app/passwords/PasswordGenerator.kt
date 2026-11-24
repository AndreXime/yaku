package com.everyday.app.passwords

import kotlin.random.Random

object PasswordAlphabet {
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{}"

    fun allWith(uppercase: Boolean, digits: Boolean, symbols: Boolean): String = buildString {
        append(LOWER)
        if (uppercase) append(UPPER)
        if (digits) append(DIGITS)
        if (symbols) append(SYMBOLS)
    }
}

fun generatePassword(
    length: Int,
    uppercase: Boolean,
    digits: Boolean,
    symbols: Boolean,
    random: Random = Random.Default,
): String {
    require(length in 4..64) { "length must be 4..64" }
    val alphabet = PasswordAlphabet.allWith(uppercase, digits, symbols)
    return buildString(length) {
        repeat(length) {
            append(alphabet[random.nextInt(alphabet.length)])
        }
    }
}
