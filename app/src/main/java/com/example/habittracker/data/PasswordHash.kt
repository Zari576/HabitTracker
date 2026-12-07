package com.example.habittracker.data

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Хеширование пароля. В базе хранится не сам пароль, а SHA-256 от связки «соль + пароль».
 * Соль — случайная строка, своя для каждого пользователя.
 */
object PasswordHash {

    private const val ALGORITHM = "SHA-256"
    private const val SALT_LENGTH = 16

    /** Создаёт новую случайную соль */
    fun newSalt(): String {
        val bytes = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    /** Вычисляет хеш пароля с заданной солью */
    fun hash(password: String, salt: String): String =
        MessageDigest.getInstance(ALGORITHM).digest((salt + password).toByteArray()).toHex()

    /** Проверяет пароль: хеш от введённого пароля должен совпасть с хранящимся */
    fun verify(password: String, salt: String, storedHash: String): Boolean =
        MessageDigest.isEqual(hash(password, salt).toByteArray(), storedHash.toByteArray())

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
