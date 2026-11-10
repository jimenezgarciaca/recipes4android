package com.jimenezgarciaca.recipes4android

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import co.touchlab.kermit.Logger
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.koin.mp.KoinPlatform.getKoin
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val PREFS_FILE = CREDENTIALS_STORE_NAME
private const val KEY_CREDENTIALS = "credentials"

private const val ANDROID_KEYSTORE = "AndroidKeyStore"
private const val KEY_ALIAS = "recipes4android_credentials_key"
private const val TRANSFORMATION = "AES/GCM/NoPadding"
private const val GCM_IV_LENGTH = 12
private const val GCM_TAG_LENGTH_BITS = 128

/** Datos asociados que vinculan el texto cifrado a este uso concreto. */
private val AAD = "recipes4android:tandoor_credentials:v1".encodeToByteArray()

/**
 * Almacén de credenciales cifrado con una clave AES-256-GCM generada dentro del
 * Android Keystore. La clave no sale nunca del hardware seguro del dispositivo
 * (StrongBox si está disponible, TEE en caso contrario) y no es exportable, por
 * lo que el fichero de preferencias solo contiene texto cifrado.
 *
 * Sustituye a androidx.security:security-crypto (EncryptedSharedPreferences),
 * que Google ha marcado como obsoleta.
 */
actual class SecureCredentialStore actual constructor() {
    private val credentialsFlow = MutableStateFlow<TandoorCredentials?>(null)

    private val prefs: SharedPreferences by lazy {
        val context = getKoin().get<Context>()
        context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
    }

    init {
        try {
            credentialsFlow.value = readCredentials()
        } catch(e: Exception) {
            // clave invalidada o datos corruptos: se descartan y se pide iniciar sesión
            Logger.e("SecureCredentialStore", e)
            clear()
        }
    }

    actual fun getCredentials(): Flow<TandoorCredentials?> = credentialsFlow

    actual fun saveCredentials(credentials: TandoorCredentials?) {
        if(credentials == null) {
            clear()
        } else {
            val plain = json.encodeToString(credentials).encodeToByteArray()
            prefs.edit().putString(KEY_CREDENTIALS, encrypt(plain)).apply()
        }
        credentialsFlow.value = credentials
    }

    private fun readCredentials(): TandoorCredentials? {
        val stored = prefs.getString(KEY_CREDENTIALS, null) ?: return null
        val plain = decrypt(stored).decodeToString()
        return json.maybeDecodeFromString<TandoorCredentials>(plain)
    }

    private fun clear() {
        prefs.edit().remove(KEY_CREDENTIALS).apply()
        try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if(keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
        } catch(e: Exception) {
            Logger.e("SecureCredentialStore", e)
        }
    }

    private fun encrypt(plain: ByteArray): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(AAD)
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plain)
        return Base64.encodeToString(iv + encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(stored: String): ByteArray {
        val data = Base64.decode(stored, Base64.NO_WRAP)
        require(data.size > GCM_IV_LENGTH) { "datos cifrados no válidos" }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateKey(),
            GCMParameterSpec(GCM_TAG_LENGTH_BITS, data, 0, GCM_IV_LENGTH)
        )
        cipher.updateAAD(AAD)
        return cipher.doFinal(data, GCM_IV_LENGTH, data.size - GCM_IV_LENGTH)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                return generateKey(strongBox = true)
            } catch(_: Exception) {
                // sin StrongBox (StrongBoxUnavailableException) u otro fallo: se usa el TEE
            }
        }

        return generateKey(strongBox = false)
    }

    private fun generateKey(strongBox: Boolean): SecretKey {
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .apply {
                if(strongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
                    setIsStrongBoxBacked(true)
            }
            .build()

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(spec)
        return generator.generateKey()
    }
}
