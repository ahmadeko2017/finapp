// src/utils/logger.js

const isProd = import.meta.env.PROD;
const enableDebug = import.meta.env.VITE_ENABLE_DEBUG_LOG === "true";

/**
 * Kirim log ke backend (opsional)
 * Endpoint bisa disesuaikan: /api/logs/frontend
 */
async function sendToRemote(payload) {
  try {
    await fetch("/api/logs/frontend", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
  } catch {
    // Silent fail agar tidak mengganggu UX
  }
}

function createPayload(level, message, meta) {
  return {
    level,
    message,
    meta: meta || null,
    timestamp: new Date().toISOString(),
    requestId: meta?.requestId || null
  };
}

function log(level, message, meta) {
  const payload = createPayload(level, message, meta);

  /**
   * RULE LOGGING:
   * - debug : hanya tampil jika VITE_ENABLE_DEBUG_LOG=true
   * - info/warn/error : tampil di console saat DEV
   * - error : dikirim ke backend saat PROD
   */

  const canConsoleLog =
    !isProd ||
    (level === "debug" && enableDebug) ||
    level === "warn" ||
    level === "error";

  if (canConsoleLog) {
    switch (level) {
      case "debug":
        console.log(`🔍 ${message}`, meta || "");
        break;
      case "info":
        console.info(`ℹ️ ${message}`, meta || "");
        break;
      case "warn":
        console.warn(`⚠️ ${message}`, meta || "");
        break;
      case "error":
        console.error(`❌ ${message}`, meta || "");
        break;
    }
  }

  if (isProd && level === "error") {
    sendToRemote(payload);
  }
}

export const logger = {
  debug: (message, meta) => log("debug", message, meta),
  info: (message, meta) => log("info", message, meta),
  warn: (message, meta) => log("warn", message, meta),
  error: (message, meta) => log("error", message, meta)
};
