package com.example.ecoruta.feature.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class GoogleAuthHelper(private val context: Context) {

    // Copia el client_id de tipo 3 (Web Client) desde app/google-services.json
    private val webClientId = "TU_WEB_CLIENT_ID_AQUI"

    suspend fun obtenerIdTokenGoogle(): Result<String> = runCatching {
        val credentialManager = CredentialManager.create(context)

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val result = credentialManager.getCredential(
            request = request,
            context = context
        )

        val googleToken = GoogleIdTokenCredential.createFrom(result.credential.data)
        googleToken.idToken
    }
}