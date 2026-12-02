package com.example.preventihome.utils

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Clase encargada de gestionar el almacenamiento local de credenciales
 * utilizando SharedPreferences.
 *
 * Se utiliza principalmente para:
 * - Guardar email y contraseña
 * - Recuperar credenciales para login automático (biometría)
 * - Verificar si existen credenciales almacenadas
 * - Limpiar datos guardados
 *
 * La contraseña nunca se guarda en texto plano: se cifra con AES-GCM usando una llave
 * del Android Keystore, que no se puede extraer del dispositivo.
 */
@Singleton
class Prefs @Inject constructor(@ApplicationContext context: Context) {

    /**
     * Instancia de SharedPreferences privada de la app.
     */
    private val prefs: SharedPreferences =
        context.getSharedPreferences("physio_prefs", Context.MODE_PRIVATE)

    init {
        // Versiones anteriores guardaban la contraseña en texto plano: se borra.
        if (prefs.contains(KEY_PASSWORD_PLANA)) {
            prefs.edit().remove(KEY_PASSWORD_PLANA).apply()
        }
    }

    /**
     * Guarda las credenciales del usuario. La contraseña se guarda cifrada.
     *
     * @param email Correo del usuario
     * @param password Contraseña del usuario
     */
    fun saveCredentials(email: String, password: String) {
        prefs.edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_PASSWORD_CIFRADA, cifrar(password))
            .apply()
    }

    /**
     * Obtiene el email almacenado.
     *
     * @return Email o cadena vacía si no existe
     */
    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    /**
     * Obtiene la contraseña almacenada, ya descifrada.
     *
     * @return Contraseña o cadena vacía si no existe o no se pudo descifrar
     */
    fun getPassword(): String {
        val guardada = prefs.getString(KEY_PASSWORD_CIFRADA, null) ?: return ""
        return descifrar(guardada) ?: ""
    }

    /**
     * Verifica si existen credenciales guardadas.
     *
     * @return true si hay email almacenado, false en caso contrario
     */
    fun hasCredentials(): Boolean = getEmail().isNotEmpty()

    /**
     * Elimina todas las credenciales almacenadas.
     */
    fun clearCredentials() = prefs.edit().clear().apply()

    // ---------------------------------------------------------------------
    // Cifrado con Android Keystore
    // ---------------------------------------------------------------------

    /** Llave AES guardada en el Keystore; se crea la primera vez. */
    private fun obtenerLlave(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generador.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generador.generateKey()
    }

    /** Devuelve "iv:texto_cifrado" en Base64. */
    private fun cifrar(texto: String): String {
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(Cipher.ENCRYPT_MODE, obtenerLlave())
        val cifrado = cipher.doFinal(texto.toByteArray(Charsets.UTF_8))
        return base64(cipher.iv) + ":" + base64(cifrado)
    }

    /** null si el dato está dañado o la llave ya no existe (por ejemplo, tras restaurar el teléfono). */
    private fun descifrar(guardado: String): String? = runCatching {
        val (iv, cifrado) = guardado.split(":", limit = 2)
        val cipher = Cipher.getInstance(TRANSFORMACION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            obtenerLlave(),
            GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP))
        )
        String(cipher.doFinal(Base64.decode(cifrado, Base64.NO_WRAP)), Charsets.UTF_8)
    }.getOrNull()

    private fun base64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "preventihome_credenciales"
        const val TRANSFORMACION = "AES/GCM/NoPadding"

        const val KEY_EMAIL = "email"
        const val KEY_PASSWORD_CIFRADA = "password_cifrada"
        const val KEY_PASSWORD_PLANA = "password"
    }
}
