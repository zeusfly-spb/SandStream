package ru.sandstream.app.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import ru.sandstream.app.data.api.RetrofitClient
import ru.sandstream.app.data.model.PushDeviceRequest

object PushTokenRegistrar {
    private const val TAG = "SandStreamPush"

    fun refresh(authToken: String) {
        try {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { fcmToken -> register(authToken, fcmToken) }
                .addOnFailureListener { error ->
                    Log.w(TAG, "Could not obtain FCM token", error)
                }
        } catch (error: Exception) {
            // Firebase setup is optional until google-services.json is configured.
            Log.w(TAG, "Firebase is not initialized yet", error)
        }
    }

    fun registerNewToken(context: Context, fcmToken: String) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            val authToken = TokenStorage(context).getToken()
            if (!authToken.isNullOrBlank()) {
                register(authToken, fcmToken)
            }
        }
    }

    suspend fun unregister(authToken: String) {
        withContext(Dispatchers.IO) {
            try {
                val task = FirebaseMessaging.getInstance().token
                val fcmToken = suspendCancellableCoroutine<String?> { continuation ->
                    task.addOnCompleteListener { result ->
                        if (!continuation.isActive) return@addOnCompleteListener
                        continuation.resume(if (result.isSuccessful) result.result else null)
                    }
                }
                if (!fcmToken.isNullOrBlank()) {
                    RetrofitClient.apiService.unregisterPushDevice(
                        authorization = "Token $authToken",
                        request = PushDeviceRequest(token = fcmToken)
                    )
                }
            } catch (error: Exception) {
                Log.w(TAG, "Could not unregister FCM token", error)
            }
        }
    }

    private fun register(authToken: String, fcmToken: String) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                RetrofitClient.apiService.registerPushDevice(
                    authorization = "Token $authToken",
                    request = PushDeviceRequest(token = fcmToken)
                )
            }.onFailure { error ->
                Log.w(TAG, "Could not register FCM token on SandStream API", error)
            }
        }
    }
}
