package ru.sandstream.app.data.api

import android.os.Handler
import android.os.Looper
import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import ru.sandstream.app.data.model.ChatMessage
import java.util.concurrent.TimeUnit

/**
 * Authenticated real-time channel for a single conversation.
 * REST remains the source of truth; WebSocket only delivers new messages.
 */
class ChatWebSocketClient {
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(25, TimeUnit.SECONDS)
        .build()
    private val handler = Handler(Looper.getMainLooper())

    private var socket: WebSocket? = null
    private var conversationId: Int? = null
    private var authToken: String? = null
    private var messageCallback: ((ChatMessage) -> Unit)? = null
    private var stateCallback: ((Boolean) -> Unit)? = null
    private var reconnectEnabled = false
    private var reconnectScheduled = false
    private var reconnectDelayMs = INITIAL_RECONNECT_DELAY_MS

    fun connect(
        conversationId: Int,
        token: String,
        onMessage: (ChatMessage) -> Unit,
        onStateChanged: (Boolean) -> Unit = {}
    ) {
        close()
        this.conversationId = conversationId
        authToken = token
        messageCallback = onMessage
        stateCallback = onStateChanged
        reconnectEnabled = true
        reconnectDelayMs = INITIAL_RECONNECT_DELAY_MS
        openSocket()
    }

    private fun openSocket() {
        val id = conversationId ?: return
        val token = authToken ?: return
        if (!reconnectEnabled) return

        val base = RetrofitClient.BASE_URL.toHttpUrl()
        // HttpUrl supports only HTTP(S) schemes. Build the path first, then
        // convert the URL string for OkHttp's WebSocket request parser.
        val url = base.newBuilder()
            .addPathSegments("ws/api/messaging/conversations/$id/")
            .build()
            .toString()
            .replaceFirst(Regex("^https?"), if (base.isHttps) "wss" else "ws")

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Token $token")
            .build()

        socket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                reconnectDelayMs = INITIAL_RECONNECT_DELAY_MS
                stateCallback?.invoke(true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val envelope = gson.fromJson(text, JsonObject::class.java)
                    if (envelope.get("type")?.asString == "message") {
                        val message = gson.fromJson(
                            envelope.getAsJsonObject("message"),
                            ChatMessage::class.java
                        )
                        messageCallback?.invoke(message)
                    }
                } catch (_: Exception) {
                    // Ignore malformed events; history can always be reloaded over REST.
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (socket === webSocket) socket = null
                stateCallback?.invoke(false)
                if (code != NORMAL_CLOSE_CODE && code != 4400 && code != 4401 && code != 4403) {
                    scheduleReconnect()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (socket === webSocket) socket = null
                stateCallback?.invoke(false)
                if (response?.code != 401 && response?.code != 403) scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        if (!reconnectEnabled || reconnectScheduled) return
        reconnectScheduled = true
        handler.postDelayed(reconnectRunnable, reconnectDelayMs)
        reconnectDelayMs = (reconnectDelayMs * 2).coerceAtMost(MAX_RECONNECT_DELAY_MS)
    }

    private val reconnectRunnable = Runnable {
        reconnectScheduled = false
        if (reconnectEnabled && socket == null) openSocket()
    }

    fun close() {
        reconnectEnabled = false
        reconnectScheduled = false
        handler.removeCallbacks(reconnectRunnable)
        socket?.close(NORMAL_CLOSE_CODE, "Conversation closed")
        socket = null
        conversationId = null
        authToken = null
        messageCallback = null
        stateCallback = null
    }

    private companion object {
        const val NORMAL_CLOSE_CODE = 1000
        const val INITIAL_RECONNECT_DELAY_MS = 2_000L
        const val MAX_RECONNECT_DELAY_MS = 30_000L
    }
}
