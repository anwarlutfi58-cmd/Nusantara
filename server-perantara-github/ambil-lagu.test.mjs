// Uji tiruan pengambil lagu GitHub Actions (tanpa token sungguhan).
// Jalankan: node --test server-perantara-github/ambil-lagu.test.mjs
import { test } from "node:test";
import assert from "node:assert/strict";
import {
  ambilPesanBot, bacaKeadaan, namaAsset, parseUpdate, tambahLagu, URL_DASAR_ASSET,
} from "./ambil-lagu.mjs";

function fetchTiruan(updates) {
  return async (url) => {
    assert.ok(url.includes("/getUpdates"), "hanya getUpdates yang boleh dipanggil uji ini");
    const offset = parseInt(new URL(url).searchParams.get("offset") || "0", 10);
    const hasil = updates.filter((u) => u.update_id >= offset);
    return { ok: true, json: async () => ({ ok: true, result: hasil }) };
  };
}

test("pesan audio, dokumen, dan tautan Drive terbaca", () => {
  const audio = parseUpdate({ update_id: 1, message: { audio: { file_id: "F1", title: "Lagu Satu" } } });
  assert.equal(audio.lagu.link, "telegram:F1");
  assert.equal(audio.album, "Koleksi Lagu");
  const dokumen = parseUpdate({ update_id: 2, message: { document: { file_id: "F2", file_name: "lagu-dua.mp3", mime_type: "application/octet-stream" } } });
  assert.equal(dokumen.lagu.judul, "lagu-dua");
  const drive = parseUpdate({ update_id: 3, message: { text: "Judulku https://drive.google.com/file/d/ABCDEFGHIJ123/view?usp=sharing" } });
  assert.equal(drive.lagu.tipe, "drive");
  assert.equal(parseUpdate({ update_id: 4, message: { text: "halo saja" } }), null);
});

test("ambil pesan: lagu lama tidak hilang, tidak dobel, offset maju", async () => {
  const keadaan = bacaKeadaan(JSON.stringify({
    offset: 10,
    daftar: [{ album: "Dari Telegram", lagu: [
      { judul: "Lama", link: "https://drive.google.com/file/d/ABCDEFGHIJ123/view", tipe: "drive" },
    ] }],
  }));
  const updates = [
    { update_id: 10, message: { text: "https://drive.google.com/open?id=ABCDEFGHIJ123" } },
    { update_id: 11, message: { audio: { file_id: "F9", title: "Baru" } } },
    { update_id: 12, message: { text: "Albumku | Lagu Drive | https://drive.google.com/file/d/ZZZZZZZZZZ99/view" } },
  ];
  const unggah = async (fileId) => URL_DASAR_ASSET + namaAsset(fileId, "x.mp3");
  const berubah = await ambilPesanBot(keadaan, "token-tiruan", fetchTiruan(updates), unggah);
  assert.equal(berubah, true);
  assert.equal(keadaan.offset, 13);
  const semua = keadaan.daftar.flatMap((a) => a.lagu);
  assert.equal(semua.length, 3);
  assert.ok(semua.some((l) => l.judul === "Lama"));
  const baru = semua.find((l) => l.judul === "Baru");
  assert.ok(baru.link.startsWith(URL_DASAR_ASSET), "audio Telegram jadi URL aset Release");
  // Jalan kedua tanpa pesan baru: tidak berubah, tidak dobel.
  const berubah2 = await ambilPesanBot(keadaan, "token-tiruan", fetchTiruan(updates), unggah);
  assert.equal(berubah2, false);
  assert.equal(keadaan.daftar.flatMap((a) => a.lagu).length, 3);
});

test("unggah gagal: lagu tetap dicatat dan dicoba lagi nanti", async () => {
  const keadaan = bacaKeadaan("{}");
  const updates = [{ update_id: 1, message: { audio: { file_id: "FX", title: "Gagal Dulu" } } }];
  await ambilPesanBot(keadaan, "t", fetchTiruan(updates), async () => null);
  assert.equal(keadaan.daftar[0].lagu[0].link, "telegram:FX");
  const berubah = await ambilPesanBot(keadaan, "t", fetchTiruan([]),
    async (fileId) => URL_DASAR_ASSET + namaAsset(fileId, "x.ogg"));
  assert.equal(berubah, true);
  assert.ok(keadaan.daftar[0].lagu[0].link.endsWith(".ogg"));
});

test("keadaan rusak dan format lama tetap terbaca", () => {
  assert.deepEqual(bacaKeadaan("bukan json"), { offset: 0, daftar: [] });
  const lama = bacaKeadaan('[{"album":"A","lagu":[{"judul":"X","link":"telegram:F1","tipe":"telegram"}]}]');
  assert.equal(lama.daftar[0].lagu.length, 1);
  const keadaan = bacaKeadaan("{}");
  assert.equal(tambahLagu(keadaan, "A", { judul: "X", link: "telegram:F1", tipe: "telegram" }), true);
  assert.equal(tambahLagu(keadaan, "A", { judul: "X", link: "telegram:F1", tipe: "telegram" }), false);
});

test("token salah: gagal keras tanpa membocorkan token", async () => {
  const keadaan = bacaKeadaan("{}");
  const fetchSalah = async () => ({ ok: true, json: async () => ({ ok: false }) });
  await assert.rejects(
    ambilPesanBot(keadaan, "token-rahasia-tiruan", fetchSalah, async () => null),
    (e) => !e.message.includes("token-rahasia-tiruan"));
});
