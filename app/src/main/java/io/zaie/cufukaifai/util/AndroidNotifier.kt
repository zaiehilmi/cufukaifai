package io.zaie.cufukaifai.util

import android.content.Context
import io.zaie.cufukaifai.core.domain.util.Notifier
import org.koin.core.annotation.Single

@Single
class AndroidNotifier(private val context: Context) : Notifier {
    override fun showNotification(id: String, tajuk: String, kandungan: String) {
        SystemNotificationHelper.showNotification(context, id, tajuk, kandungan)
    }
}
