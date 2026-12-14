// Enkripsi daftar dan berkas lagu Nusantara AI (AES-256-GCM).
//
// Maksudnya anti-penyalahgunaan, bukan menyembunyikan karya dari
// pendengar: lagu tetap mudah didengar lewat aplikasi, tetapi daftar
// lagu di repo publik tidak lagi berisi tautan/nama yang bisa dibaca
// dan berkas lagu terbitan tidak bisa diputar di luar aplikasi.
//
// Kunci dirakit dari potongan terobfuskasi di berkas ini dan di
// aplikasi, dan di Actions juga disediakan sebagai rahasia
// KUNCI_LAGU. Batas jujur: karena aplikasi harus bisa mendekripsi
// sendiri, orang sangat ahli yang membongkar aplikasi/repo tetap
// bisa merakit kuncinya. Ini menutup pengambilan tautan/berkas
// secara bebas dan kasual, bukan mustahil dibongkar.
import { createCipheriv, createDecipheriv, createHash, randomBytes } from "node:crypto";

const TOPENG = [139, 108, 120, 19, 222, 78, 48, 20, 217, 66, 157, 128, 201, 29, 255, 83, 57, 249, 41, 192, 55, 137, 71, 44, 181, 43, 1, 253, 178, 44, 24, 57, 118, 104, 185, 50, 221, 87, 253, 26, 8, 9, 196];
const POTONGAN = [
  [233, 172, 176, 248, 114, 78, 141, 212, 68, 144, 98],
  [53, 23, 50, 36, 159, 216, 124, 122, 49, 58, 99],
  [61, 104, 215, 174, 24, 34, 99, 94, 138, 164, 167],
  [84, 113, 238, 43, 171, 120, 167, 72, 84, 104],
];

export function rakitFrasa() {
  const gabung = [];
  const maks = Math.max(...POTONGAN.map((p) => p.length));
  for (let i = 0; i < maks; i++)
    for (const p of POTONGAN) if (i < p.length) gabung.push(p[i]);
  return Buffer.from(gabung.map((b, i) => b ^ TOPENG[i % TOPENG.length])).toString("utf8");
}

export function kunciEnkripsi() {
  const frasa = (process.env.KUNCI_LAGU || "").trim() || rakitFrasa();
  return createHash("sha256").update("nusantara-lagu-v1:" + frasa).digest();
}

export function enkripsiTeks(teks) {
  const iv = randomBytes(12);
  const cipher = createCipheriv("aes-256-gcm", kunciEnkripsi(), iv);
  const data = Buffer.concat([cipher.update(teks, "utf8"), cipher.final()]);
  const tag = cipher.getAuthTag();
  return JSON.stringify({
    format: "terenkripsi-v1",
    iv: iv.toString("base64"),
    data: Buffer.concat([data, tag]).toString("base64"),
  }) + "\n";
}

export function dekripsiTeks(json) {
  const obj = JSON.parse(json);
  if (obj.format !== "terenkripsi-v1") return null;
  const iv = Buffer.from(obj.iv, "base64");
  const gabung = Buffer.from(obj.data, "base64");
  const data = gabung.subarray(0, gabung.length - 16);
  const tag = gabung.subarray(gabung.length - 16);
  const decipher = createDecipheriv("aes-256-gcm", kunciEnkripsi(), iv);
  decipher.setAuthTag(tag);
  return Buffer.concat([decipher.update(data), decipher.final()]).toString("utf8");
}

export function adalahTerenkripsi(json) {
  try { return JSON.parse(json).format === "terenkripsi-v1"; } catch (_) { return false; }
}

const KEPALA = Buffer.from("NUS1", "ascii");

export function enkripsiBerkas(isi) {
  const iv = randomBytes(12);
  const cipher = createCipheriv("aes-256-gcm", kunciEnkripsi(), iv);
  const data = Buffer.concat([cipher.update(isi), cipher.final()]);
  return Buffer.concat([KEPALA, iv, data, cipher.getAuthTag()]);
}

export function dekripsiBerkas(isi) {
  if (!isi.subarray(0, 4).equals(KEPALA)) throw new Error("bukan berkas terenkripsi");
  const iv = isi.subarray(4, 16);
  const gabung = isi.subarray(16);
  const data = gabung.subarray(0, gabung.length - 16);
  const tag = gabung.subarray(gabung.length - 16);
  const decipher = createDecipheriv("aes-256-gcm", kunciEnkripsi(), iv);
  decipher.setAuthTag(tag);
  return Buffer.concat([decipher.update(data), decipher.final()]);
}
