package com.jimenezgarciaca.recipes4android

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorCredentials
import kotlinx.coroutines.flow.Flow

const val CREDENTIALS_STORE_NAME = "recipes4android_credentials"

/**
 * Almacén cifrado de credenciales. En Android: AES-256-GCM con la clave
 * generada y custodiada por el Android Keystore.
 */
expect class SecureCredentialStore() {
    fun getCredentials(): Flow<TandoorCredentials?>
    fun saveCredentials(credentials: TandoorCredentials?)
}
