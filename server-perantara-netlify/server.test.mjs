// Uji server perantara dengan Bot API tiruan (mock), tanpa token asli.
// Jalankan: node --test server-perantara-netlify/server.test.mjs
import { test } from "node:test";
import assert from "node:assert/strict";
import { tangani, parseUpdate, tambahLagu, ambilPesanBot } from "./netlify/lib/server.mjs";

function kvTiruan() {
  const isi = new Map();
  return {
    isi,
    async get(k) { return isi.has(k) ? isi.get(k) : null; },
    async put(k, v) { isi.set(k, v); },
  };
}

function envTiruan(kv) {
  return { TG_BOT_TOKEN: "TOKEN-TIRUAN", KUNCI_APLIKASI: "kunci-uji", INGATAN: kv };
}

// Bot API tiruan: getUpdates mengembalikan antrean pesan sesuai offset.
function botTiruan(pesan) {
  const panggilan = [];
  const fetchFn = async (url) => {
    panggilan.push(url);
    if (url.includes("/getUpdates")) {
      const offset = parseInt(new URL(url).searchParams.get("offset") || "0", 10);
      const hasil = pesan.filter((p) => p.update_id >= offset).slice(0, 100);
      return Response.json({ ok: true, result: hasil });
    }
    if (url.includes("/getFile")) {
      const fileId = new URL(url).searchParams.get("file_id");
      return Response.json({ ok: true, result: { file_path: `music/${fileId}.mp3`, file_size: 1234 } });
    }
    if (url.includes("/file/bot")) {
      return new Response("ISI-AUDIO", { headers: { "Content-Type": "audio/mpeg" } });
    }
    return new Response("tidak dikenal", { status: 404 });
  };
  return { fetchFn, panggilan };
}

const pesanAwal = [
  { update_id: 10, message: { audio: { file_id: "F1", title: "Lagu Lama", file_name: "lama.mp3" } } },
  { update_id: 11, message: { text: "Albumku | Lagu Drive | https://drive.google.com/file/d/ABCDEFGHIJ123/view" } },
  { update_id: 12, message: { document: { file_id: "F2", file_name: "hasil_bot.mp3", mime_type: "application/octet-stream" } } },
  { update_id: 13, message: { text: "halo bot" } },
];

test("ambil pesan bot: audio, dokumen, tautan Drive diterima; teks biasa diabaikan", async () => {
  const kv = kvTiruan();
  const { fetchFn } = botTiruan(pesanAwal);
  const res = await tangani(new Request("https://server/lagu", {
    headers: { "X-Kunci-Aplikasi": "kunci-uji" },
  }), envTiruan(kv), fetchFn);
  assert.equal(res.status, 200);
  const daftar = await res.json();
  const semua = daftar.flatMap((a) => a.lagu.map((l) => l.judul));
  assert.deepEqual(semua.sort(), ["Lagu Drive", "Lagu Lama", "hasil bot"]);
  assert.equal(kv.isi.get("offset"), "14");
});

test("ingatan lagu lama tetap ada dan tidak dobel saat pesan baru diambil", async () => {
  const kv = kvTiruan();
  const bot1 = botTiruan(pesanAwal);
  const req = () => new Request("https://server/lagu", { headers: { "X-Kunci-Aplikasi": "kunci-uji" } });
  await tangani(req(), envTiruan(kv), bot1.fetchFn);
  // Pesan lama dikirim ulang (update_id baru, file_id sama) + satu lagu baru.
  const bot2 = botTiruan([
    { update_id: 14, message: { audio: { file_id: "F1", title: "Lagu Lama" } } },
    { update_id: 15, message: { audio: { file_id: "F9", title: "Lagu Baru" } } },
  ]);
  const res = await tangani(req(), envTiruan(kv), bot2.fetchFn);
  const daftar = await res.json();
  const semua = daftar.flatMap((a) => a.lagu.map((l) => l.judul));
  assert.equal(semua.filter((j) => j === "Lagu Lama").length, 1);
  assert.ok(semua.includes("Lagu Baru"));
  assert.ok(semua.includes("Lagu Drive"));
  assert.equal(kv.isi.get("offset"), "16");
});

test("kunci aplikasi salah ditolak", async () => {
  const kv = kvTiruan();
  const { fetchFn } = botTiruan(pesanAwal);
  const res = await tangani(new Request("https://server/lagu", {
    headers: { "X-Kunci-Aplikasi": "salah" },
  }), envTiruan(kv), fetchFn);
  assert.equal(res.status, 403);
});

test("berkas hanya untuk file_id yang dikenal server, bukan proxy terbuka", async () => {
  const kv = kvTiruan();
  const { fetchFn } = botTiruan(pesanAwal);
  await tangani(new Request("https://server/lagu", {
    headers: { "X-Kunci-Aplikasi": "kunci-uji" },
  }), envTiruan(kv), fetchFn);

  const dikenal = await tangani(
    new Request("https://server/berkas?file_id=F1&kunci=kunci-uji"), envTiruan(kv), fetchFn);
  assert.equal(dikenal.status, 200);
  assert.equal(await dikenal.text(), "ISI-AUDIO");

  const asing = await tangani(
    new Request("https://server/berkas?file_id=ASING&kunci=kunci-uji"), envTiruan(kv), fetchFn);
  assert.equal(asing.status, 404);
});

test("parser: caption album dan dedupe tautan Drive bentuk lain", () => {
  const hasil = parseUpdate({ message: { caption: "Album 1 | Judulku", audio: { file_id: "FX" } } });
  assert.equal(hasil.album, "Album 1");
  const ingatan = {};
  assert.equal(tambahLagu(ingatan, "Dari Telegram",
    { judul: "A", link: "https://drive.google.com/file/d/ABCDEFGHIJ123/view", tipe: "drive" }), true);
  assert.equal(tambahLagu(ingatan, "Dari Telegram",
    { judul: "A lagi", link: "https://drive.google.com/open?id=ABCDEFGHIJ123", tipe: "drive" }), false);
});

test("cron ambil-bot: ambilPesanBot menyimpan ingatan dan offset", async () => {
  const kv = kvTiruan();
  const { fetchFn } = botTiruan(pesanAwal);
  const ingatan = await ambilPesanBot(envTiruan(kv), fetchFn);
  const semua = Object.values(ingatan).flat().map((l) => l.judul);
  assert.deepEqual(semua.sort(), ["Lagu Drive", "Lagu Lama", "hasil bot"]);
  assert.equal(kv.isi.get("offset"), "14");
});

test("berkas di atas batas streaming Netlify ditolak jujur", async () => {
  const kv = kvTiruan();
  const besar = async (url) => {
    if (url.includes("/getUpdates")) return Response.json({ ok: true, result: pesanAwal });
    if (url.includes("/getFile")) return Response.json({ ok: true, result: { file_path: "music/F1.mp3", file_size: 21_000_000 } });
    return new Response("x", { status: 404 });
  };
  await tangani(new Request("https://server/lagu", {
    headers: { "X-Kunci-Aplikasi": "kunci-uji" },
  }), envTiruan(kv), besar);
  const res = await tangani(
    new Request("https://server/berkas?file_id=F1&kunci=kunci-uji"), envTiruan(kv), besar);
  assert.equal(res.status, 413);
});
