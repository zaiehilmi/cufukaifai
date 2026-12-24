package com.zaie.cufukaifai.core.domain.util

interface Notifier {
    fun showNotification(id: String, tajuk: String, kandungan: String): Boolean
}
