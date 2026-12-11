// Ambil pesan bot berkala supaya lagu tidak kedaluwarsa di Telegram
// (pesan bot yang belum diambil hanya disimpan Telegram ±24 jam).
import { ambilPesanBot } from "../lib/server.mjs";
import { buatEnv } from "../lib/env.mjs";

export default async () => {
  await ambilPesanBot(buatEnv(), fetch);
};

export const config = { schedule: "*/30 * * * *" };
