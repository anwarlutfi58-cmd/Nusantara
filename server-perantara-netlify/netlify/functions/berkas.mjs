import { tangani } from "../lib/server.mjs";
import { buatEnv } from "../lib/env.mjs";

export default async (request) => tangani(request, buatEnv());

export const config = { path: "/berkas", method: "GET" };
