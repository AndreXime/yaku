package com.everyday.app.passwords

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PasswordGeneratorTest {
    @Test
    fun respectsLengthAndCharset() {
        val alphabet = PasswordAlphabet.allWith(uppercase = true, digits = true, symbols = true)
        val password = generatePassword(
            length = 16,
            uppercase = true,
            digits = true,
            symbols = true,
        )
        assertEquals(16, password.length)
        assertTrue(password.all { it in alphabet })
    }

    @Test
    fun lowercaseOnlyWhenFlagsOff() {
        val password = generatePassword(
            length = 12,
            uppercase = false,
            digits = false,
            symbols = false,
        )
        assertEquals(12, password.length)
        assertTrue(password.all { it in 'a'..'z' })
    }
}
