package com.lutfi.nusantaraai

import android.app.Notification
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Bukti render notifikasi pemutaran: notifikasi benar-benar dibangun,
 * lalu tombol yang terpasang diperiksa — harus tepat tiga tombol
 * seperti YouTube: Putar/Jeda, Berikutnya, Tutup. Tidak ada lainnya.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class NotifikasiPemutaranTest {

    private fun labelTombolTerpasang(sedangMemutar: Boolean): List<String> {
        val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
        val notifikasi: Notification =
            NotifikasiPemutaran.buat(konteks, "Al-Fatihah Ayat 1", sedangMemutar, null)
        return notifikasi.actions.map { it.title.toString() }
    }

    @Test fun saatMemutarTombolnyaJedaBerikutnyaTutup() {
        assertEquals(
            listOf("Jeda", "Berikutnya", "Tutup"),
            labelTombolTerpasang(sedangMemutar = true)
        )
    }

    @Test fun saatJedaTombolnyaPutarBerikutnyaTutup() {
        assertEquals(
            listOf("Putar", "Berikutnya", "Tutup"),
            labelTombolTerpasang(sedangMemutar = false)
        )
    }

    @Test fun tanpaMediaStyleSupayaTutupTampilDiHpNyata() {
        // Panel media Android 13+ mengabaikan aksi notifikasi
        // MediaStyle, jadi tombol Tutup hilang di sebelah
        // Berikutnya. Notifikasi harus gaya biasa dengan tiga
        // aksi berurutan dan intent hapus = Tutup.
        val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
        val notifikasi =
            NotifikasiPemutaran.buat(konteks, "Al-Fatihah Ayat 1", true, null)
        assertEquals(
            listOf("Jeda", "Berikutnya", "Tutup"),
            notifikasi.actions.map { it.title.toString() }
        )
        val templat = notifikasi.extras.getString(Notification.EXTRA_TEMPLATE)
        assertEquals(false, templat?.contains("MediaStyle") ?: false)
        assertEquals(true, notifikasi.deleteIntent != null)
        assertEquals(true, notifikasi.contentIntent == null ||
            notifikasi.actions.size == 3)
    }

    @Test fun judulTampilDiNotifikasi() {
        val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
        val notifikasi =
            NotifikasiPemutaran.buat(konteks, "Al-Baqarah (Full Surat)", true, null)
        assertEquals(
            "Al-Baqarah (Full Surat)",
            notifikasi.extras.getCharSequence(Notification.EXTRA_TITLE).toString()
        )
    }
}
