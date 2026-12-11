// Server perantara Musik Karya Saya — Nusantara AI.
//
// Token bot Telegram dipegang server ini sebagai rahasia server
// (env TG_BOT_TOKEN), tidak pernah ada di APK dan tidak di repo.
// Aplikasi hanya menghubungi server ini:
//   GET /lagu                      -> daftar lagu yang diingat server
//                                     (sekalian mengambil pesan bot baru)
//   GET /berkas?file_id=..&kunci=.. -> unduh berkas audio lagu Telegram
//                                     yang sudah dikenal server
//
// Server mengingat daftar lagu + offset getUpdates di Workers KV,
// jadi lagu lama tidak hilang walaupun pesan bot sudah banyak dan
// pemakai aplikasi tidak perlu mengirim ulang. Server BUKAN proxy
// terbuka: /berkas hanya melayani file_id yang ada di daftar lagu.

const EKSTENSI_AUDIO = [".mp3", ".m4a", ".ogg", ".opus", ".wav", ".flac", ".aac", ".amr"];
const BATAS_BERKAS = 20 * 1024 * 1024; // batas unduh Bot API resmi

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
      mime === "application/octet-stream" && EKSTENSI_AUDIO.some((e) => nama.toLowerCase().endsWith(e)) ||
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
      if (parts[2]) return { album: parts[0], lagu: { judul: parts[1], link: parts[2], tipe: "drive" } };
      return null;
    }
  }
  if (!fileId) {
    const tautan = cariTautanDrive(isi);
    if (!tautan) return null;
    const judul = isi.replace(tautan, "").replace(/\|/g, " ").trim() || "Lagu dari Google Drive";
    return { album: "Dari Telegram", lagu: { judul, link: tautan, tipe: "drive" } };
  }
  const judul = judulBerkas.replace(/\.[^.]*$/, "").replace(/_/g, " ").trim() ||
    caption.trim() || "Lagu dari Telegram";
  return { album: "Dari Telegram", lagu: { judul, link: `telegram:${fileId}`, tipe: "telegram" } };
}

export function kunciIdentitas(link) {
  const id = idDrive(link || "");
  return id ? `drive:${id}` : (link || "").trim();
}

/** Menambah lagu ke ingatan server; true bila baru, false bila sudah ada. */
export function tambahLagu(ingatan, album, lagu) {
  const namaAlbum = album || "Dari Telegram";
  if (!ingatan[namaAlbum]) ingatan[namaAlbum] = [];
  const kunci = kunciIdentitas(lagu.link);
  if (ingatan[namaAlbum].some((l) => kunciIdentitas(l.link) === kunci)) return false;
  ingatan[namaAlbum].push(lagu);
  return true;
}

export function ingatanKeJson(ingatan) {
  return Object.entries(ingatan)
    .filter(([, daftar]) => daftar.length > 0)
    .map(([album, lagu]) => ({ album, lagu }));
}

export function jsonKeIngatan(json) {
  const ingatan = {};
  try {
    for (const albumObj of JSON.parse(json || "[]")) {
      for (const lagu of albumObj.lagu || []) {
        if (lagu && lagu.link) tambahLagu(ingatan, albumObj.album, lagu);
      }
    }
  } catch (_) { /* ingatan rusak tidak boleh menghapus yang lain */ }
  return ingatan;
}

async function ambilPesanBot(env, fetchFn) {
  const ingatan = jsonKeIngatan(await env.INGATAN.get("daftar_lagu"));
  let offset = parseInt((await env.INGATAN.get("offset")) || "0", 10) || 0;
  for (let tahap = 0; tahap < 20; tahap++) {
    const url = `https://api.telegram.org/bot${env.TG_BOT_TOKEN}/getUpdates?offset=${offset}&limit=100&timeout=0`;
    const res = await fetchFn(url);
    if (!res.ok) break;
    const data = await res.json();
    if (!data.ok || !Array.isArray(data.result) || data.result.length === 0) break;
    for (const update of data.result) {
      if (typeof update.update_id === "number" && update.update_id >= offset) {
        offset = update.update_id + 1;
      }
      const hasil = parseUpdate(update);
      if (hasil) tambahLagu(ingatan, hasil.album, hasil.lagu);
    }
    await env.INGATAN.put("daftar_lagu", JSON.stringify(ingatanKeJson(ingatan)));
    await env.INGATAN.put("offset", String(offset));
    if (data.result.length < 100) break;
  }
  return ingatan;
}

function kunciBenar(env, kunci) {
  return !env.KUNCI_APLIKASI || kunci === env.KUNCI_APLIKASI;
}

export async function tangani(request, env, fetchFn = fetch) {
  const url = new URL(request.url);
  if (request.method !== "GET") return new Response("Metode tidak didukung", { status: 405 });

  if (url.pathname === "/lagu") {
    if (!kunciBenar(env, request.headers.get("X-Kunci-Aplikasi"))) {
      return new Response("Kunci aplikasi salah", { status: 403 });
    }
    let ingatan;
    try {
      ingatan = await ambilPesanBot(env, fetchFn);
    } catch (_) {
      // Bot tidak terjangkau: tetap kembalikan ingatan lama.
      ingatan = jsonKeIngatan(await env.INGATAN.get("daftar_lagu"));
    }
    return Response.json(ingatanKeJson(ingatan));
  }

  if (url.pathname === "/berkas") {
    if (!kunciBenar(env, url.searchParams.get("kunci"))) {
      return new Response("Kunci aplikasi salah", { status: 403 });
    }
    const fileId = url.searchParams.get("file_id") || "";
    if (!fileId) return new Response("file_id kosong", { status: 400 });
    // Hanya file_id yang sudah dikenal server (bukan proxy terbuka).
    const ingatan = jsonKeIngatan(await env.INGATAN.get("daftar_lagu"));
    const dikenal = Object.values(ingatan).flat()
      .some((l) => l.link === `telegram:${fileId}`);
    if (!dikenal) return new Response("Lagu tidak dikenal server", { status: 404 });

    const infoRes = await fetchFn(
      `https://api.telegram.org/bot${env.TG_BOT_TOKEN}/getFile?file_id=${encodeURIComponent(fileId)}`);
    if (!infoRes.ok) return new Response("Berkas tidak dapat diambil dari Telegram", { status: 502 });
    const info = await infoRes.json();
    if (!info.ok || !info.result?.file_path) {
      return new Response("Berkas tidak dapat diambil dari Telegram", { status: 502 });
    }
    if ((info.result.file_size || 0) > BATAS_BERKAS) {
      return new Response("Berkas lebih dari 20 MB, melebihi batas unduh bot Telegram", { status: 413 });
    }
    const berkasRes = await fetchFn(
      `https://api.telegram.org/file/bot${env.TG_BOT_TOKEN}/${info.result.file_path}`);
    if (!berkasRes.ok || !berkasRes.body) {
      return new Response("Berkas tidak dapat diunduh dari Telegram", { status: 502 });
    }
    return new Response(berkasRes.body, {
      headers: {
        "Content-Type": berkasRes.headers.get("Content-Type") || "audio/mpeg",
        ...(berkasRes.headers.get("Content-Length")
          ? { "Content-Length": berkasRes.headers.get("Content-Length") } : {}),
      },
    });
  }

  return new Response("Tidak ditemukan", { status: 404 });
}

export default {
  fetch(request, env) {
    return tangani(request, env);
  },
  // Ambil pesan bot berkala supaya lagu tidak kedaluwarsa di Telegram
  // (pesan bot yang belum diambil hanya disimpan Telegram ±24 jam).
  async scheduled(_event, env) {
    await ambilPesanBot(env, fetch);
  },
};
