package com.lutfi.nusantaraai

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DriveLinkTest {
    private val id = "1AbC_dEfGhIjKlMnOpQrStUv"
    @Test fun bentukFileD() {
        assertEquals(id, DriveLink.extractId("https://drive.google.com/file/d/$id/view?usp=sharing"))
    }
    @Test fun bentukOpenId() {
        assertEquals(id, DriveLink.extractId("https://drive.google.com/open?id=$id"))
    }
    @Test fun bentukUcId() {
        assertEquals(id, DriveLink.extractId("https://drive.google.com/uc?export=download&id=$id"))
    }
    @Test fun folderDitolak() {
        assertNull(DriveLink.extractId("https://drive.google.com/drive/folders/$id"))
    }
    @Test fun alamatUnduhLangsung() {
        assertEquals(
            "https://drive.usercontent.google.com/download?id=$id&export=download&confirm=t",
            DriveLink.downloadUrl("https://drive.google.com/file/d/$id/view"))
    }
    @Test fun pesanBotBerisiTautanDrive() {
        val u = JSONObject(
            "{\"message\":{\"text\":\"Lagu baruku https://drive.google.com/file/d/$id/view?usp=sharing\"}}")
        val h = TelegramParser.parseUpdate(u)!!
        assertEquals("Dari Telegram", h.album)
        assertEquals("drive", h.lagu.tipe)
        assertEquals("Lagu baruku", h.lagu.judul)
    }
}
