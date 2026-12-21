package com.lightapex.omni

import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class ApexMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val type = data["type"].orEmpty()
        val version = data["version"] ?: data["tag"] ?: ""
        val url = data["url"] ?: data["download_url"] ?: ""
        val changelog = data["changelog"] ?: data["release_notes"] ?: ""
        val title = message.notification?.title
            ?: data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: data["body"]
            ?: data["message"]
            ?: ""

        if (type == "update" || version.isNotBlank() || url.isNotBlank()) {
            val text = body.ifBlank {
                if (version.isNotBlank()) {
                    "LIGHT APEX $version is available. Tap to update."
                } else {
                    "A new LIGHT APEX update is available. Tap to open the app."
                }
            }
            UpdateNotifier.notifyUpdate(
                ctx = this,
                title = title,
                message = text,
                versionTag = version,
                url = url,
                changelog = changelog
            )
        } else {
            UpdateNotifier.notifyMessage(this, title, body.ifBlank { "LIGHT APEX notification" })
        }
    }

    override fun onNewToken(token: String) {
        try {
            FirebaseMessaging.getInstance().subscribeToTopic(TOPIC_UPDATES)
        } catch (_: Throwable) {
        }
    }

    companion object {
        const val TOPIC_UPDATES = "light_apex_updates"
    }
}
