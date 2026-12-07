package com.example.habittracker

import com.example.habittracker.data.PasswordHash
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверка хеширования паролей */
class PasswordHashTest {

    @Test
    fun `одинаковый пароль с одной солью даёт одинаковый хеш`() {
        assertEquals(PasswordHash.hash("1234", "salt"), PasswordHash.hash("1234", "salt"))
    }

    @Test
    fun `хеш зависит от соли`() {
        assertNotEquals(PasswordHash.hash("1234", "salt1"), PasswordHash.hash("1234", "salt2"))
    }

    @Test
    fun `хеш не совпадает с паролем`() {
        assertNotEquals("1234", PasswordHash.hash("1234", "salt"))
    }

    @Test
    fun `проверка проходит только для верного пароля`() {
        val salt = PasswordHash.newSalt()
        val stored = PasswordHash.hash("parol", salt)
        assertTrue(PasswordHash.verify("parol", salt, stored))
        assertFalse(PasswordHash.verify("Parol", salt, stored))
        assertFalse(PasswordHash.verify("", salt, stored))
    }

    @Test
    fun `каждый раз создаётся новая соль`() {
        assertNotEquals(PasswordHash.newSalt(), PasswordHash.newSalt())
    }
}
