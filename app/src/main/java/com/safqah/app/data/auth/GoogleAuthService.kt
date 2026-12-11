package com.safqah.app.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.safqah.app.domain.model.UserProfile
import kotlin.coroutines.cancellation.CancellationException

object GoogleAuthService {

    /** true لو تم وضع Web Client ID فيتم استخدام تسجيل الدخول الكامل. */
    val isConfigured: Boolean get() = AuthConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    class MissingClientIdException : Exception("GOOGLE_WEB_CLIENT_ID فاضي")

    /** لازم يتم استدعاؤها بـ Activity context عشان تظهر شاشة اختيار الحساب. */
    suspend fun signIn(context: Context): Result<UserProfile> {
        if (AuthConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
            return Result.failure(MissingClientIdException())
        }
        return try {
            val option = GetSignInWithGoogleOption.Builder(AuthConfig.GOOGLE_WEB_CLIENT_ID).build()
            val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
            val response = CredentialManager.create(context).getCredential(context, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(
                    UserProfile(
                        name = google.displayName ?: google.id.substringBefore("@"),
                        email = google.id,
                        photoUrl = google.profilePictureUri?.toString(),
                    )
                )
            } else {
                Result.failure(IllegalStateException("نوع بيانات الدخول غير مدعوم"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Result.failure(e)
        } catch (e: NoCredentialException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
