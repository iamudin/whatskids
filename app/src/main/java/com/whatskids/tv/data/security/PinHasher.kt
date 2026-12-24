package com.whatskids.tv.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private const val SALT_BYTES = 16
private const val HASH_BITS = 256

class PinHash(val salt: ByteArray, val iterations: Int, val value: ByteArray)

/**
 * PIN empat angka hanya punya 10.000 kemungkinan, jadi hash lambat saja tidak cukup bila datanya
 * tersalin keluar dari TV. Karena itu hasil PBKDF2 disegel lagi dengan [seal], yang memakai kunci di
 * Android Keystore dan tidak bisa disalin dari perangkat.
 */
class PinHasher(private val seal: (ByteArray) -> ByteArray, private val iterations: Int = 120_000) {

    fun hash(pin: String): PinHash {
        val salt = ByteArray(SALT_BYTES).also(SecureRandom()::nextBytes)
        return PinHash(salt, iterations, compute(pin, salt, iterations))
    }

    fun matches(pin: String, saved: PinHash): Boolean =
        MessageDigest.isEqual(compute(pin, saved.salt, saved.iterations), saved.value)

    private fun compute(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, HASH_BITS)
        try {
            return seal(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded)
        } finally {
            spec.clearPassword()
        }
    }
}
