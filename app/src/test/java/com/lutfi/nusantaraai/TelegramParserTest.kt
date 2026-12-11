package com.lutfi.nusantaraai

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TelegramParserTest {
    @Test fun audioTanpaCaptionDiterima() {
        val u = JSONObject("""{"message":{"audio":{"file_id":"F1","title":"Lagu Saya","file_name":"lagu.mp3"}}}""")
        val h = TelegramParser.parseUpdate(u)!!
        assertEquals("Dari Telegram", h.album)
        assertEquals("Lagu Saya", h.lagu.judul)
        assertEquals("telegram:F1", h.lagu.link)
    }
    @Test fun dokumenOctetStreamMp3Diterima() {
        val u = JSONObject("""{"message":{"document":{"file_id":"F2","file_name":"hasil_bot.mp3","mime_type":"application/octet-stream"}}}""")
        val h = TelegramParser.parseUpdate(u)!!
        assertEquals("hasil bot", h.lagu.judul)
        assertEquals("telegram:F2", h.lagu.link)
    }
    @Test fun dokumenBukanAudioDitolak() {
        val u = JSONObject("""{"message":{"document":{"file_id":"F3","file_name":"catatan.pdf","mime_type":"application/pdf"}}}""")
        assertNull(TelegramParser.parseUpdate(u))
    }
    @Test fun formatAlbumCaption() {
        val u = JSONObject("""{"message":{"caption":"Album 1 | Judulku","audio":{"file_id":"F4"}}}""")
        val h = TelegramParser.parseUpdate(u)!!
        assertEquals("Album 1", h.album)
        assertEquals("Judulku", h.lagu.judul)
    }
    @Test fun formatAlbumLinkTeks() {
        val u = JSONObject("""{"message":{"text":"Album 2 | Lagu Link | https://drive.google.com/file/d/ABC/view"}}""")
        val h = TelegramParser.parseUpdate(u)!!
        assertEquals("Album 2", h.album)
        assertEquals("drive", h.lagu.tipe)
    }
    @Test fun channelPostDiterima() {
        val u = JSONObject("""{"channel_post":{"voice":{"file_id":"F5"}}}""")
        assertEquals("telegram:F5", TelegramParser.parseUpdate(u)!!.lagu.link)
    }
    @Test fun tunaijiPerAyatFolderBenar() {
        val q = DataQori.QORI_AYAT_ONLY.first { it.nama.contains("Tunaiji") }
        assertEquals("https://everyayah.com/data/khalefa_al_tunaiji_64kbps/", q.linkPerAyat)
    }
}
