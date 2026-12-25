package com.stradale.game.data

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.stradale.game.R
import com.stradale.game.model.GameState
import com.stradale.game.util.StradaleKeyCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

data class GoogleSignInAccountInfo(
    val uid: String,
    val displayName: String,
    val email: String,
    val localPhotoPath: String?
)

/**
 * Handles real native Android Google Sign-In via Credential Manager + FirebaseAuth,
 * downloads the user's Google profile photo locally, and syncs GameState to
 * Cloud Firestore Enterprise (`stradale-db`).
 */
object FirebaseSyncManager {

    private const val FIRESTORE_DATABASE_ID = "stradale-db"

    private fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    private fun firestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), FIRESTORE_DATABASE_ID)

    suspend fun signInWithGoogle(activity: Activity): Result<GoogleSignInAccountInfo> {
        return runCatching {
            val webClientId = activity.getString(R.string.default_web_client_id)
            val credentialManager = CredentialManager.create(activity)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(activity, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = auth().signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Usuário Firebase não retornado.")

            val photoUrl = user.photoUrl?.toString() ?: googleIdTokenCredential.profilePictureUri?.toString()
            val localPhoto = if (!photoUrl.isNullOrBlank()) {
                downloadAndSaveProfilePhoto(activity.applicationContext, photoUrl)
            } else null

            GoogleSignInAccountInfo(
                uid = user.uid,
                displayName = user.displayName ?: googleIdTokenCredential.displayName ?: "Jogador",
                email = user.email ?: googleIdTokenCredential.id,
                localPhotoPath = localPhoto
            )
        }
    }

    suspend fun syncStateToCloud(state: GameState) {
        val uid = auth().currentUser?.uid ?: return
        runCatching {
            val encoded = StradaleKeyCodec.encode(state)
            val payload = mapOf(
                "uid" to uid,
                "storeName" to state.playerStoreName.take(40),
                "cash" to state.cash,
                "totalSales" to state.totalSales,
                "stateBlob" to encoded,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore()
                .collection("users")
                .document(uid)
                .set(payload, SetOptions.merge())
                .await()
        }
    }

    suspend fun loadStateFromCloud(): GameState? {
        val uid = auth().currentUser?.uid ?: return null
        return runCatching {
            val snap = firestore()
                .collection("users")
                .document(uid)
                .get()
                .await()
            val blob = snap.getString("stateBlob") ?: return@runCatching null
            StradaleKeyCodec.decode(blob)
        }.getOrNull()
    }

    private suspend fun downloadAndSaveProfilePhoto(context: Context, photoUrl: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = URL(photoUrl).openStream()
                val bmp = stream.use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
                val scaled = Bitmap.createScaledBitmap(bmp, 256, 256, true)
                val outFile = File(context.filesDir, "google_avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                }
                outFile.absolutePath
            }.getOrNull()
        }
}
