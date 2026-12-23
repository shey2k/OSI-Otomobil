
package com.osi.otomobil.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class AuthManager(
    private val userDao: UserDao
) {

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): AuthResult {

        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()

        if (cleanName.isBlank()) {
            return AuthResult.Error("Ad soyad boş bırakılamaz.")
        }

        if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(cleanEmail).matches()
        ) {
            return AuthResult.Error("Geçerli bir e-posta adresi gir.")
        }

        if (password.length < 8) {
            return AuthResult.Error("Şifre en az 8 karakter olmalı.")
        }

        if (userDao.getUserByEmail(cleanEmail) != null) {
            return AuthResult.Error("Bu e-posta zaten kayıtlı.")
        }

        return try {
            val salt = ByteArray(16)
            SecureRandom().nextBytes(salt)

            val hash = hashPassword(password, salt)

            val user = UserEntity(
                name = cleanName,
                email = cleanEmail,
                passwordHash = hash,
                passwordSalt = salt.joinToString("") {
                    "%02x".format(it)
                }
            )

            val userId = userDao.insertUser(user)

            AuthResult.Success(
                user.copy(id = userId.toInt())
            )

        } catch (e: Exception) {
            AuthResult.Error("Kayıt oluşturulamadı.")
        }
    }

    suspend fun login(
        email: String,
        password: String
    ): AuthResult {

        val cleanEmail = email.trim().lowercase()

        val user = userDao.getUserByEmail(cleanEmail)
            ?: return AuthResult.Error("E-posta veya şifre hatalı.")

        val salt = hexToBytes(user.passwordSalt)
        val enteredHash = hashPassword(password, salt)

        val valid = MessageDigest.isEqual(
            enteredHash.toByteArray(),
            user.passwordHash.toByteArray()
        )

        return if (valid) {
            AuthResult.Success(user)
        } else {
            AuthResult.Error("E-posta veya şifre hatalı.")
        }
    }

    private fun hashPassword(
        password: String,
        salt: ByteArray
    ): String {

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            120000,
            256
        )

        val key = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded

        spec.clearPassword()

        return key.joinToString("") {
            "%02x".format(it)
        }
    }

    private fun hexToBytes(value: String): ByteArray {
        return value.chunked(2).map {
            it.toInt(16).toByte()
        }.toByteArray()
    }
}

sealed class AuthResult {

    data class Success(
        val user: UserEntity
    ) : AuthResult()

    data class Error(
        val message: String
    ) : AuthResult()
}
