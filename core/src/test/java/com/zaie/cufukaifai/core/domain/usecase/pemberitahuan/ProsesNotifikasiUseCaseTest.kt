package com.zaie.cufukaifai.core.domain.usecase.pemberitahuan

import com.zaie.cufukaifai.core.data.remote.pemberitahuan.PemberitahuanDto
import com.zaie.cufukaifai.core.domain.model.JenisPemberitahuan
import com.zaie.cufukaifai.core.domain.model.Pemberitahuan
import com.zaie.cufukaifai.core.domain.model.utils.FlowResource
import com.zaie.cufukaifai.core.domain.model.utils.Resource
import com.zaie.cufukaifai.core.domain.repository.PemberitahuanRepository
import com.zaie.cufukaifai.core.domain.util.Notifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Instant

class ProsesNotifikasiUseCaseTest {

    private fun acara(id: String, hantarSistem: Boolean = true) = Pemberitahuan(
        id = id,
        tajuk = "Tarikh Akhir Cukai",
        subTajuk = "Hantar sebelum 30 April",
        kandungan = "Butiran lanjut",
        tarikhMula = LocalDate(2026, 4, 1),
        tarikhAkhir = LocalDate(2026, 4, 30),
        jenis = JenisPemberitahuan.DEADLINE,
        hantarNotifikasiSistem = hantarSistem,
        createdAt = Instant.fromEpochMilliseconds(0)
    )

    private class FakeRepo(
        private val items: List<Pemberitahuan>,
        initialRead: Set<String> = emptySet(),
        initialNotified: Set<String> = emptySet(),
    ) : PemberitahuanRepository {
        val readIds = MutableStateFlow(initialRead)
        val notifiedIds = MutableStateFlow(initialNotified)

        override fun getPemberitahuanAktif(): FlowResource<List<Pemberitahuan>> =
            flowOf(Resource.Success(items))

        override fun getReadPemberitahuanIds(): FlowResource<Set<String>> =
            readIds.map { Resource.Success(it) }

        override fun getNotifiedPemberitahuanIds(): FlowResource<Set<String>> =
            notifiedIds.map { Resource.Success(it) }

        override suspend fun markAsRead(id: String) {
            readIds.value += id
        }

        override suspend fun markAsNotified(id: String) {
            notifiedIds.value += id
        }

        override suspend fun resetStatusNotifikasi(id: String) {
            readIds.value -= id
            notifiedIds.value -= id
        }

        override suspend fun bersihkanIdLama(activeIds: List<String>) {}
        override suspend fun tambahPemberitahuan(pemberitahuan: PemberitahuanDto) =
            throw UnsupportedOperationException()

        override suspend fun kemaskiniPemberitahuan(id: String, pemberitahuan: PemberitahuanDto) =
            throw UnsupportedOperationException()

        override suspend fun padamPemberitahuan(id: String) =
            throw UnsupportedOperationException()
    }

    @Test
    fun `tandakan sebagai notified hanya apabila notifikasi sistem berjaya dipaparkan`() = runBlocking {
        val repo = FakeRepo(listOf(acara("a-1")))
        val shownIds = mutableListOf<String>()
        val notifier = object : Notifier {
            override fun showNotification(id: String, tajuk: String, kandungan: String): Boolean {
                shownIds += id
                return true
            }
        }

        ProsesNotifikasiUseCase(repo, notifier)().first { it is Resource.Success }

        assertEquals(listOf("a-1"), shownIds)
        assertTrue("a-1" in repo.notifiedIds.value)
    }

    @Test
    fun `jangan tandakan sebagai notified apabila kebenaran notifikasi tiada`() = runBlocking {
        val repo = FakeRepo(listOf(acara("a-1")))
        val notifier = object : Notifier {
            override fun showNotification(id: String, tajuk: String, kandungan: String): Boolean = false
        }

        ProsesNotifikasiUseCase(repo, notifier)().first { it is Resource.Success }

        assertTrue(repo.notifiedIds.value.isEmpty())
    }

    @Test
    fun `abaikan acara yang sudah dinotifikasi atau sudah dibaca`() = runBlocking {
        val repo = FakeRepo(
            items = listOf(acara("a-notified"), acara("a-read"), acara("a-off", hantarSistem = false)),
            initialNotified = setOf("a-notified"),
            initialRead = setOf("a-read"),
        )
        val shownIds = mutableListOf<String>()
        val notifier = object : Notifier {
            override fun showNotification(id: String, tajuk: String, kandungan: String): Boolean {
                shownIds += id
                return true
            }
        }

        ProsesNotifikasiUseCase(repo, notifier)().first { it is Resource.Success }

        assertTrue(shownIds.isEmpty())
    }
}
