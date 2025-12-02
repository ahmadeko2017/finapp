import { useEffect, useRef } from "react";
import { EventSourcePolyfill } from "event-source-polyfill";
import { useAuthStore } from "../store/authStore";
import toast from "react-hot-toast";
import { useQueryClient } from "@tanstack/react-query";

const baseUrl = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

export default function NotificationListener() {
  const accessToken = useAuthStore((s) => s.accessToken);
  const qc = useQueryClient();
  const esRef = useRef(null);
  const skipFirstEffect = useRef(import.meta.env.DEV);
  const reconnectTimerRef = useRef(null);
  const watchdogRef = useRef(null);
  const lastEventRef = useRef(0);

  useEffect(() => {
    // Avoid duplicate SSE connection caused by React StrictMode double-invoke in dev
    if (skipFirstEffect.current) {
      skipFirstEffect.current = false;
      return;
    }

    let cancelled = false;

    const clearTimers = () => {
      if (reconnectTimerRef.current) {
        clearTimeout(reconnectTimerRef.current);
        reconnectTimerRef.current = null;
      }
      if (watchdogRef.current) {
        clearInterval(watchdogRef.current);
        watchdogRef.current = null;
      }
    };

    const closeCurrent = () => {
      if (esRef.current) {
        esRef.current.close();
        esRef.current = null;
      }
    };

    const scheduleReconnect = () => {
      if (cancelled || reconnectTimerRef.current) return;
      reconnectTimerRef.current = setTimeout(() => {
        reconnectTimerRef.current = null;
        connect();
      }, 3000);
    };

    const connect = () => {
      closeCurrent();
      if (!accessToken || cancelled) {
        return;
      }

      const es = new EventSourcePolyfill(`${baseUrl}/api/notifications/stream`, {
        headers: {
          Authorization: `Bearer ${accessToken}`
        },
        heartbeatTimeout: 60_000
      });

      lastEventRef.current = Date.now();

      es.onopen = () => {
        lastEventRef.current = Date.now();
      };

      es.addEventListener("INIT", () => {
        lastEventRef.current = Date.now();
      });

      es.addEventListener("NOTIFICATION", (event) => {
        lastEventRef.current = Date.now();
        try {
          const data = JSON.parse(event.data);
          // data: { type, message, createdAt }
          toast.success(data.message ?? "Notifikasi baru");
          // refresh wallet & transactions after notification
          qc.invalidateQueries({ queryKey: ["wallet"], exact: true });
          qc.invalidateQueries({ queryKey: ["trx"] });
        } catch (e) {
          console.error("Failed to parse notification", e);
        }
      });

      es.onerror = (err) => {
        console.warn("SSE error", err);
        closeCurrent();
        scheduleReconnect("error");
      };

      esRef.current = es;
    };

    // cleanup existing
    closeCurrent();
    clearTimers();

    if (!accessToken) {
      return undefined;
    }

    connect();

    // watchdog: cepat reconnect jika idle terlalu lama / closed
    watchdogRef.current = setInterval(() => {
      const now = Date.now();
      const idleMs = now - lastEventRef.current;
      const es = esRef.current;
      if (!es || es.readyState === EventSource.CLOSED || idleMs > 75_000) {
        closeCurrent();
        scheduleReconnect("watchdog");
      }
    }, 15_000);

    return () => {
      cancelled = true;
      clearTimers();
      closeCurrent();
    };
  }, [accessToken]);

  return null;
}
