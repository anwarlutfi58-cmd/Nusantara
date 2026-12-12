// Pengambil lagu bot Telegram lewat GitHub Actions — Nusantara AI.
//
// Jalan ini tidak butuh pendaftaran situs baru: GitHub Actions terjadwal
// mengambil pesan bot memakai token bot sebagai rahasia Actions
// (secret TG_BOT_TOKEN, tidak pernah ada di repo/APK/log), lalu menulis
// daftar lagu ke data/daftar-lagu.json di repo. Aplikasi membaca daftar
// itu dari repo, jadi pemakai tidak memasukkan token apa pun.
//
// Lagu tautan Google Drive diteruskan apa adanya (berkas diunduh
// aplikasi langsung dari Drive). Lagu berkas audio Telegram langsung
// diunduh di sini (batas Bot API 20 MB) dan diterbitkan sebagai aset
// Release "lagu-telegram", karena aplikasi tidak bisa mengunduhnya
// dari Telegram tanpa token.
//
// PERINGATAN PRIVASI: repo ini publik, jadi daftar lagu, tautan Drive,
// dan berkas lagu yang diterbitkan bisa dilihat/diunduh siapa pun yang
// tahu alamatnya. Jangan kirim ke bot lagu yang tidak boleh publik.

import { createHash } from "node:crypto";
import { execFileSync } from "node:child_process";
import { mkdtempSync, readFileSync, writeFileSync, existsSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";

export const BATAS_BERKAS = 20_000_000;
export const ALBUM_BAWAAN = "Koleksi Lagu";
export function namaAlbumBersih(album) {
  const bersih = (album || "").trim();
  return !bersih || bersih === "Dari Telegram" ? ALBUM_BAWAAN : bersih;
}
export function judulBersih(judul) {
  const bersih = (judul || "").trim();
  return !bersih || bersih === "Lagu dari Telegram" || bersih === "Lagu dari Google Drive" ? "Lagu" : bersih;
}
const EKSTENSI_AUDIO = [".mp3", ".m4a", ".ogg", ".opus", ".wav", ".flac", ".aac", ".amr"];
export const TAG_RELEASE_LAGU = "lagu-telegram";
export const URL_DASAR_ASSET =
  "https://github.com/anwarlutfi58-cmd/Nusantara/releases/download/" + TAG_RELEASE_LAGU + "/";

export function cariTautanDrive(teks) {
  const cocok = (teks || "").match(/https?:\/\/\S+/g) || [];
  for (const mentah of cocok) {
    const url = mentah.replace(/[.,)]+$/, "");
    if ((url.includes("drive.google.com") || url.includes("drive.usercontent.google.com")) &&
        !url.includes("/folders/") &&
        (/\/file\/d\/[A-Za-z0-9_-]{10,}/.test(url) || /[?&]id=[A-Za-z0-9_-]{10,}/.test(url))) {
      return url;
    }
  }
  return null;
}

export function idDrive(url) {
  if (!url || url.includes("/folders/")) return null;
  const m = url.match(/\/file\/d\/([A-Za-z0-9_-]{10,})/) || url.match(/[?&]id=([A-Za-z0-9_-]{10,})/);
  return m ? m[1] : null;
}

/** Membaca satu pesan bot menjadi {album, lagu} atau null. Sama seperti parser di aplikasi. */
export function parseUpdate(update) {
  const message = update.message || update.channel_post || update.edited_message;
  if (!message) return null;
  const caption = message.caption || "";
  const text = message.text || "";
  let fileId = "";
  let judulBerkas = "";
  if (message.audio) {
    fileId = message.audio.file_id || "";
    judulBerkas = message.audio.title || message.audio.file_name || "";
  } else if (message.voice) {
    fileId = message.voice.file_id || "";
    judulBerkas = "Pesan suara";
  } else if (message.document) {
    const mime = message.document.mime_type || "";
    const nama = message.document.file_name || "";
    const audio = mime.startsWith("audio/") || mime === "application/ogg" ||
      (mime === "application/octet-stream" &&
        EKSTENSI_AUDIO.some((e) => nama.toLowerCase().endsWith(e))) ||
      EKSTENSI_AUDIO.some((e) => nama.toLowerCase().endsWith(e));
    if (!audio) return null;
    fileId = message.document.file_id || "";
    judulBerkas = nama;
  }
  const isi = caption || text;
  if (isi.includes("|")) {
    const parts = isi.split("|").map((p) => p.trim());
    if (parts.length >= 2 && parts[0] && parts[1]) {
      if (fileId) return { album: parts[0], lagu: { judul: parts[1], link: `telegram:${fileId}`, tipe: "telegram" } };
      const tautan = parts[2] ? cariTautanDrive(parts[2]) || parts[2] : null;
      if (tautan) return { album: parts[0], lagu: { judul: parts[1], link: tautan, tipe: "drive" } };
      return null;
    }
  }
  if (!fileId) {
    const tautan = cariTautanDrive(isi);
    if (!tautan) return null;
    const judul = judulBersih(isi.replace(tautan, "").replace(/\|/g, " ").trim());
    return { album: ALBUM_BAWAAN, lagu: { judul, link: tautan, tipe: "drive" } };
  }
  const judul = judulBerkas.replace(/\.[^.]*$/, "").replace(/_/g, " ").trim() ||
    judulBersih(caption.trim());
  return { album: ALBUM_BAWAAN, lagu: { judul, link: `telegram:${fileId}`, tipe: "telegram" } };
}

export function kunciIdentitas(link) {
  const id = idDrive(link || "");
  if (id) return `drive:${id}`;
  return (link || "").trim();
}

/** Keadaan persisten: { offset, daftar: [{album, lagu:[{judul,link,tipe}]}] } */
export function bacaKeadaan(json) {
  const keadaan = { offset: 0, daftar: [] };
  try {
    const data = JSON.parse(json || "{}");
    if (Array.isArray(data)) {
      keadaan.daftar = data;
    } else {
      keadaan.offset = parseInt(data.offset || "0", 10) || 0;
      keadaan.daftar = Array.isArray(data.daftar) ? data.daftar : [];
    }
  } catch (_) { /* rusak: mulai kosong, jangan crash */ }
  // Rapikan + dedupe.
  const bersih = [];
  for (const albumObj of keadaan.daftar) {
    if (!albumObj || !Array.isArray(albumObj.lagu)) continue;
    const album = namaAlbumBersih(albumObj.album);
    let tujuan = bersih.find((a) => a.album === album);
    if (!tujuan) { tujuan = { album, lagu: [] }; bersih.push(tujuan); }
    for (const lagu of albumObj.lagu) {
      if (!lagu || !lagu.link) continue;
      if (tujuan.lagu.some((l) => kunciIdentitas(l.link) === kunciIdentitas(lagu.link))) continue;
      tujuan.lagu.push({ judul: judulBersih(lagu.judul), link: lagu.link, tipe: lagu.tipe || "telegram" });
    }
  }
  keadaan.daftar = bersih.filter((a) => a.lagu.length > 0);
  return keadaan;
}

export function tambahLagu(keadaan, album, lagu) {
  const namaAlbum = namaAlbumBersih(album);
  let tujuan = keadaan.daftar.find((a) => a.album === namaAlbum);
  if (!tujuan) { tujuan = { album: namaAlbum, lagu: [] }; keadaan.daftar.push(tujuan); }
  const kunci = kunciIdentitas(lagu.link);
  // Lagu Telegram yang sudah diterbitkan sebagai aset Release memakai
  // nama aset dari sidik file_id; kenali juga bentuk itu supaya tidak dobel.
  const sidik = lagu.link.startsWith("telegram:") ? namaAsset(lagu.link.slice(9), "") : null;
  const sudahAda = tujuan.lagu.some((l) =>
    kunciIdentitas(l.link) === kunci ||
    (sidik && l.link.startsWith(URL_DASAR_ASSET) && l.link.slice(URL_DASAR_ASSET.length).startsWith(sidik.split(".")[0])));
  if (sudahAda) return false;
  tujuan.lagu.push({ ...lagu, judul: judulBersih(lagu.judul) });
  return true;
}

export function namaAsset(fileId, filePath) {
  const sidik = createHash("sha256").update(fileId).digest("hex").slice(0, 24);
  const cocok = (filePath || "").toLowerCase().match(/\.[a-z0-9]{2,5}$/);
  const ext = cocok && EKSTENSI_AUDIO.includes(cocok[0]) ? cocok[0] : ".mp3";
  return `lagu-${sidik}${ext}`;
}

/**
 * Mengambil pesan bot baru dan menggabungkannya ke keadaan.
 * unggahAudio(fileId) -> URL publik berkas, atau null bila gagal
 * (lagu tetap dicatat sebagai telegram:<file_id> dan dicoba lagi
 * pada jalan berikutnya).
 */
export async function ambilPesanBot(keadaan, token, fetchFn, unggahAudio) {
  let berubah = false;
  for (let tahap = 0; tahap < 20; tahap++) {
    const res = await fetchFn(
      `https://api.telegram.org/bot${token}/getUpdates?offset=${keadaan.offset}&limit=100&timeout=0`);
    if (!res.ok) throw new Error(`getUpdates gagal: HTTP ${res.status}`);
    const data = await res.json();
    if (!data.ok) throw new Error("getUpdates ditolak Telegram (token salah/kedaluwarsa?)");
    if (!Array.isArray(data.result) || data.result.length === 0) break;
    for (const update of data.result) {
      if (typeof update.update_id === "number" && update.update_id >= keadaan.offset) {
        keadaan.offset = update.update_id + 1;
        berubah = true;
      }
      const hasil = parseUpdate(update);
      if (hasil && tambahLagu(keadaan, hasil.album, hasil.lagu)) berubah = true;
    }
    if (data.result.length < 100) break;
  }
  // Terbitkan berkas audio Telegram yang belum punya URL publik.
  for (const albumObj of keadaan.daftar) {
    for (const lagu of albumObj.lagu) {
      if (!lagu.link.startsWith("telegram:")) continue;
      const url = await unggahAudio(lagu.link.slice("telegram:".length));
      if (url) { lagu.link = url; lagu.tipe = "telegram"; berubah = true; }
    }
  }
  return berubah;
}

/** Pengunggah sungguhan: unduh dari Telegram, terbitkan aset Release lewat gh. */
export function buatPengunggah(token, fetchFn) {
  let releaseSiap = false;
  const assetAda = new Set();
  return async (fileId) => {
    try {
      const infoRes = await fetchFn(
        `https://api.telegram.org/bot${token}/getFile?file_id=${encodeURIComponent(fileId)}`);
      if (!infoRes.ok) return null;
      const info = await infoRes.json();
      if (!info.ok || !info.result?.file_path) return null;
      if ((info.result.file_size || 0) > BATAS_BERKAS) return null;
      const nama = namaAsset(fileId, info.result.file_path);
      if (!releaseSiap) {
        try {
          const out = execFileSync("gh", ["release", "view", TAG_RELEASE_LAGU,
            "--json", "assets", "--jq", ".assets[].name"], { encoding: "utf8" });
          out.split("\n").map((s) => s.trim()).filter(Boolean).forEach((n) => assetAda.add(n));
        } catch (_) {
          execFileSync("gh", ["release", "create", TAG_RELEASE_LAGU,
            "--title", "Lagu Telegram Musik Karya Saya",
            "--notes", "Berkas audio lagu dari bot Telegram untuk Musik Karya Saya. " +
              "Repo ini publik: berkas di sini bisa diunduh siapa pun yang tahu alamatnya."],
            { stdio: "inherit" });
        }
        releaseSiap = true;
      }
      if (assetAda.has(nama)) return URL_DASAR_ASSET + nama;
      const berkasRes = await fetchFn(
        `https://api.telegram.org/file/bot${token}/${info.result.file_path}`);
      if (!berkasRes.ok) return null;
      const isi = Buffer.from(await berkasRes.arrayBuffer());
      if (isi.length === 0 || isi.length > BATAS_BERKAS) return null;
      const dir = mkdtempSync(join(tmpdir(), "lagu-"));
      const path = join(dir, nama);
      writeFileSync(path, isi);
      execFileSync("gh", ["release", "upload", TAG_RELEASE_LAGU, path, "--clobber"],
        { stdio: "inherit" });
      assetAda.add(nama);
      return URL_DASAR_ASSET + nama;
    } catch (_) {
      return null; // dicoba lagi jalan berikutnya; jangan cetak URL bertoken
    }
  };
}

async function utama() {
  const token = (process.env.TG_BOT_TOKEN || "").trim();
  if (!token) {
    console.error("::error::Secret TG_BOT_TOKEN kosong. Pengambilan lagu dihentikan.");
    process.exit(1);
  }
  const berkasData = process.env.DATA_FILE || "data/daftar-lagu.json";
  const keadaan = bacaKeadaan(existsSync(berkasData) ? readFileSync(berkasData, "utf8") : "{}");
  const sebelum = JSON.stringify(keadaan);
  await ambilPesanBot(keadaan, token, fetch, buatPengunggah(token, fetch));
  const sesudah = JSON.stringify(keadaan, null, 1) + "\n";
  if (JSON.stringify(keadaan) !== sebelum) {
    writeFileSync(berkasData, sesudah);
    const jumlah = keadaan.daftar.reduce((n, a) => n + a.lagu.length, 0);
    console.log(`Daftar lagu diperbarui: ${jumlah} lagu, offset ${keadaan.offset}.`);
  } else {
    console.log("Tidak ada lagu baru.");
  }
}

if (import.meta.url === `file://${process.argv[1]}`) {
  utama().catch((e) => { console.error("Gagal:", e.message); process.exit(1); });
}
