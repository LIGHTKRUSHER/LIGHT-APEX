package com.lightapex.omni

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging

object ApexPush {

    fun init(ctx: Context) {
        try {
            if (FirebaseApp.getApps(ctx).isEmpty()) return
            FirebaseMessaging.getInstance().subscribeToTopic(ApexMessagingService.TOPIC_UPDATES)
        } catch (_: Throwable) {
        }
    }
}
