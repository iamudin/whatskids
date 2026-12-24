// AGP 9 sudah membawa dukungan Kotlin bawaan, jadi plugin org.jetbrains.kotlin.android tidak dipakai.
// Versi Kotlin mengikuti plugin Compose/Serialization yang dideklarasikan di sini.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
}
