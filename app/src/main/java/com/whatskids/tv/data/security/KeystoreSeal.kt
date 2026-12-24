package com.whatskids.tv.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey

private const val PROVIDER = "AndroidKeyStore"
private const val ALIAS = "whatskids_parent_pin"

/** HMAC dengan kunci yang dibuat dan tersimpan di Android Keystore, tidak pernah terbaca oleh aplikasi. */
fun sealWithKeystore(data: ByteArray): ByteArray = Mac.getInstance("HmacSHA256").run {
    init(keystoreKey())
    doFinal(data)
}

private fun keystoreKey(): SecretKey {
    val store = KeyStore.getInstance(PROVIDER).apply { load(null) }
    (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
    return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, PROVIDER).run {
        init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN).build())
        generateKey()
    }
}
