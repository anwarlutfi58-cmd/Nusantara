package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.widget.Button
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Bukti render: tombol Menu ulangi tampil di pemutar Audio
 *  Al-Qur'an DAN di menu Al-Qur'an per ayat (layar surat). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class MenuUlangiRenderTest {

    @Test fun tombolMenuUlangiTampilDenganLabelJelas() {
        val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
        konteks.setTheme(R.style.Theme_NusantaraAI)
        val tampilan = LayoutInflater.from(konteks)
            .inflate(R.layout.activity_quran_player, null)
        val tombol = tampilan.findViewById<Button>(R.id.btnMenuUlangi)
        assertEquals("Menu ulangi: Putar normal, tanpa mengulang", tombol.text.toString())
    }

    @Test fun tombolMenuUlangiTampilDiMenuQuranPerAyat() {
        val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
        konteks.setTheme(R.style.Theme_NusantaraAI)
        val tampilan = LayoutInflater.from(konteks)
            .inflate(R.layout.activity_surah, null)
        val tombol = tampilan.findViewById<Button>(R.id.btnMenuUlangiSurah)
        assertEquals("Menu ulangi: Putar normal, tanpa mengulang", tombol.text.toString())
        // Satu pengumuman: teks tombol saja, tanpa contentDescription
        // yang membuat TalkBack membaca label yang sama dua kali.
        assertEquals(null, tombol.contentDescription)
    }
}
