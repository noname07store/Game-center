package com.example.util

import android.content.Context
import android.os.Build
import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object SecurityEncryption {

    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private val DEFAULT_IV = byteArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15)

    private fun generateKey(passphrase: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = passphrase.toByteArray(Charsets.UTF_8)
        digest.update(bytes, 0, bytes.size)
        val key = digest.digest()
        return SecretKeySpec(key, "AES")
    }

    fun encrypt(plainText: String, passphrase: String): String {
        return try {
            val keySpec = generateKey(passphrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(DEFAULT_IV))
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            plainText
        }
    }

    fun decrypt(encryptedText: String, passphrase: String): String {
        return try {
            val keySpec = generateKey(passphrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(DEFAULT_IV))
            val decodedBytes = Base64.decode(encryptedText, Base64.NO_WRAP)
            val plainBytes = cipher.doFinal(decodedBytes)
            String(plainBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            throw IllegalArgumentException("Decryption failed. Invalid passphrase or corrupted backup format.")
        }
    }

    fun isBiometricHardwareAvailable(context: Context): Pair<Boolean, String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val biometricManager = context.getSystemService(android.hardware.biometrics.BiometricManager::class.java)
            if (biometricManager != null) {
                val authenticators = android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK
                when (biometricManager.canAuthenticate(authenticators)) {
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS ->
                        true to "Biometric Hardware Ready"
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                        false to "No Biometric hardware on this device"
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                        false to "Biometric hardware currently unavailable"
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                        true to "Biometric supported (No fingerprints enrolled)"
                    else ->
                        true to "Biometric Hardware Supported"
                }
            } else {
                false to "Biometric Manager unavailable"
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val biometricManager = context.getSystemService(android.hardware.biometrics.BiometricManager::class.java)
            if (biometricManager != null) {
                @Suppress("DEPRECATION")
                when (biometricManager.canAuthenticate()) {
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_SUCCESS ->
                        true to "Biometric Hardware Ready"
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                        false to "No Biometric hardware on this device"
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                        false to "Biometric hardware currently unavailable"
                    android.hardware.biometrics.BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                        true to "Biometric supported (No fingerprints enrolled)"
                    else ->
                        true to "Biometric Hardware Supported"
                }
            } else {
                false to "Biometric Manager unavailable"
            }
        } else {
            val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
            if (keyguardManager != null && keyguardManager.isKeyguardSecure) {
                true to "Keyguard / Device Security Active"
            } else {
                true to "Biometric / Lock Screen Emulated"
            }
        }
    }
}
