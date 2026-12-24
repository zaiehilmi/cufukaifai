package com.zaie.cufukaifai.core.domain.util

import org.koin.core.annotation.Single

interface Notifier {
    fun showNotification(id: String, tajuk: String, kandungan: String)
}

@Single
class NoOpNotifier : Notifier {
    override fun showNotification(id: String, tajuk: String, kandungan: String) {
        // No-op for platforms that don't implement this yet
    }
}
