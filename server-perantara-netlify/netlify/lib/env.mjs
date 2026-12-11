// Menyusun env untuk inti server dari environment Netlify:
// token bot + kunci aplikasi dari environment variable (rahasia
// server), ingatan lagu + offset dari Netlify Blobs.
import { getStore } from "@netlify/blobs";

export function buatEnv() {
  const store = getStore("ingatan-nusantara", { consistency: "strong" });
  return {
    TG_BOT_TOKEN: process.env.TG_BOT_TOKEN || "",
    KUNCI_APLIKASI: process.env.KUNCI_APLIKASI || "",
    INGATAN: {
      async get(kunci) {
        return await store.get(kunci, { type: "text" });
      },
      async put(kunci, nilai) {
        await store.set(kunci, nilai);
      },
    },
  };
}
