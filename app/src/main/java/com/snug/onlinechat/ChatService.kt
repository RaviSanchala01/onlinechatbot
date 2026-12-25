package com.snug.onlinechat

import android.content.Context
import io.getstream.chat.android.client.ChatClient
import io.getstream.chat.android.models.User
import io.getstream.result.Result

/**
 * Wraps the Stream Chat client for the POC.
 *
 * POC login: uses Stream "dev tokens" (works only while Stream's
 * "Authentication checks" are disabled for the app). Before the live app,
 * switch to tokens issued by a Cloud Function that holds the Stream secret.
 */
object ChatService {

    private var client: ChatClient? = null
    var isConnected: Boolean = false
        private set

    fun init(context: Context) {
        if (client == null) {
            client = ChatClient.Builder(Config.STREAM_API_KEY, context.applicationContext).build()
        }
    }

    private fun requireClient(): ChatClient =
        client ?: error("ChatService.init() must be called first")

    /** userId: digits of the phone number, e.g. 919029320916 (Stream allows letters, digits, _ and -). */
    fun connect(userId: String, name: String, onResult: (Boolean, String?) -> Unit) {
        val chat = requireClient()
        val user = User(id = userId, name = name)
        chat.connectUser(user, chat.devToken(userId)).enqueue { result ->
            when (result) {
                is Result.Success -> {
                    isConnected = true
                    onResult(true, null)
                }
                is Result.Failure -> onResult(false, result.value.message)
            }
        }
    }

    /** Creates (or reuses) a one-to-one chat with another user, identified by phone digits. */
    fun startChat(otherUserId: String, onResult: (cid: String?, error: String?) -> Unit) {
        val chat = requireClient()
        val me = chat.getCurrentUser()?.id ?: return onResult(null, "Not connected yet")
        val channelId = listOf(me, otherUserId).sorted().joinToString("-")
        chat.createChannel(
            channelType = "messaging",
            channelId = channelId,
            memberIds = listOf(me, otherUserId),
            extraData = emptyMap(),
        ).enqueue { result ->
            when (result) {
                is Result.Success -> onResult(result.value.cid, null)
                is Result.Failure -> onResult(null, result.value.message)
            }
        }
    }

    fun disconnect() {
        client?.disconnect(true)?.enqueue()
        isConnected = false
    }
}
