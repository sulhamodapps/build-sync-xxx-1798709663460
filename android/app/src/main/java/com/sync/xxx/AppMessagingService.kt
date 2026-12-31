package com.sync.xxx

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Terima push FCM. Pesan dikirim sebagai data message, jadi tetap diproses walau app ditutup.
 */
class AppMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        NotifHelper.saveToken(this, token)
        MainActivity.pushTokenToWeb(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val d = message.data
        when (d["type"]) {
            "call" -> NotifHelper.showCall(
                this,
                callId = d["callId"] ?: "",
                name = d["name"] ?: "Seseorang",
                video = d["video"] == "1"
            )
            "invite" -> NotifHelper.showInvite(
                this,
                title = d["title"] ?: "Undangan",
                body = d["body"] ?: ""
            )
            else -> NotifHelper.showChat(
                this,
                title = d["title"] ?: "Pesan baru",
                body = d["body"] ?: "",
                tag = d["tag"] ?: "chat"
            )
        }
    }
}
