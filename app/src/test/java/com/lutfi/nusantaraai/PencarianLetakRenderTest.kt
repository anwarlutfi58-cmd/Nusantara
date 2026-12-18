package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Bukti render letak pencarian (keputusan Lutfi 18 Des 2026):
 * kolom pencarian paling atas, SEBELUM tombol qari, di tiap
 * mode — per ayat, per surat, dan per juz memakai layar
 * Al-Qur'an yang sama (petunjuk pencarian berganti mengikuti
 * mode), dan mode per surat juga ada di Audio Al-Qur'an.
 * Urutan anak tampilan adalah urutan baca TalkBack, jadi
 * pencarian dibaca lebih dulu daripada qari.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class PencarianLetakRenderTest {

    private fun inflate(layoutId: Int): ViewGroup {
        val konteks = ApplicationProvider.getApplicationContext<android.content.Context>()
        konteks.setTheme(R.style.Theme_NusantaraAI)
        return LayoutInflater.from(konteks).inflate(layoutId, null) as ViewGroup
    }

    private fun urutanAnak(induk: ViewGroup): List<Int> =
        (0 until induk.childCount).map { induk.getChildAt(it).id }

    @Test fun pencarianPalingAtasSebelumQariDiMenuQuran() {
        val tampilan = inflate(R.layout.activity_quran)
        val kolomAtas = tampilan.findViewById<ViewGroup>(R.id.layoutSpinner)
        // Pencarian anak pertama, lalu qari, lalu mode: berlaku
        // untuk mode per ayat, per surat, dan per juz sekaligus
        // karena ketiganya memakai kolom atas yang sama.
        assertEquals(
            listOf(R.id.etCariQuran, R.id.spinnerQoriQuran, R.id.spinnerModeQuran),
            urutanAnak(kolomAtas)
        )
        val cari = tampilan.findViewById<EditText>(R.id.etCariQuran)
        assertEquals(
            "Cari ayat, contoh ayat kursi atau 001",
            cari.contentDescription.toString()
        )
    }

    @Test fun pencarianPalingAtasSebelumQariDiAudioQuran() {
        val tampilan = inflate(R.layout.activity_audio_quran)
        val urutan = urutanAnak(tampilan)
        assertTrue(
            urutan.indexOf(R.id.etCariAudioQuran) <
                urutan.indexOf(R.id.spinnerQori)
        )
        // Letak visualnya juga di atas: pencarian menempel di
        // bawah toolbar, qari menempel di bawah pencarian,
        // daftar surat di bawah qari.
        val cari = tampilan.findViewById<EditText>(R.id.etCariAudioQuran)
        val paramsCari = cari.layoutParams as ConstraintLayout.LayoutParams
        assertEquals(R.id.toolbarAudio, paramsCari.topToBottom)
        val qari = tampilan.findViewById<android.widget.Spinner>(R.id.spinnerQori)
        val paramsQari = qari.layoutParams as ConstraintLayout.LayoutParams
        assertEquals(R.id.etCariAudioQuran, paramsQari.topToBottom)
        val daftar = tampilan.findViewById<androidx.recyclerview.widget.RecyclerView>(
            R.id.rvAudioSurah
        )
        val paramsDaftar = daftar.layoutParams as ConstraintLayout.LayoutParams
        assertEquals(R.id.spinnerQori, paramsDaftar.topToBottom)
        assertEquals(
            "Cari surat, contoh Yasin atau 01",
            cari.contentDescription.toString()
        )
    }
}
