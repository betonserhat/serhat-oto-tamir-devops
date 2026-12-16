// BASE_URL now reads from Vite env; falls back to localhost for dev
export const BASE_URL =
  import.meta.env?.VITE_BASE_URL ?? "http://localhost:8084";
