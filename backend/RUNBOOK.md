# RUNBOOK – Operasional Harian FinApp

Dokumen ini menjadi panduan bagi tim operasi / on-call dalam mengelola sistem FinApp di lingkungan produksi.

## 1. Komponen Utama

- Backend: Spring Boot (API + autentikasi + logika bisnis).
- Frontend: React (Vite build, served via Nginx / static hosting).
- Database: MySQL / MariaDB.
- Monitoring: Prometheus + Grafana (disarankan).

## 2. Startup & Shutdown

### Startup

1. Pastikan database up.
2. Jalankan migrasi (Flyway) bila perlu.
3. Jalankan service backend.
4. Jalankan service frontend / Nginx.
5. Verifikasi:
   - `/actuator/health` = `UP`.
   - Dashboard utama dapat diakses.

### Shutdown

1. Hentikan trafik di load balancer (drain).
2. Hentikan service frontend.
3. Hentikan service backend.
4. Jika perlu, hentikan DB (non-HA setup).

## 3. Health Check

- Endpoint:
  - `GET /actuator/health`
- Jika status `DOWN`:
  - Cek:
    - Koneksi ke DB.
    - Ketergantungan eksternal lain.
    - Resource (CPU/RAM/disk).

## 4. Prosedur Umum Incident

- Lihat `INCIDENT_RESPONSE.md` untuk langkah detail.
- Kumpulkan:
  - Log backend.
  - Log reverse proxy / ingress.
  - Grafana dashboard (CPU, mem, latency).

## 5. Backup & Restore Singkat

- Backup:
  - DB dump harian.
  - Konfigurasi (file env, config K8s, dsb).
- Restore:
  - Buat instance DB baru dari backup.
  - Point aplikasi ke instance baru.
  - Validasi data dan integritas.

## 6. Rotasi Log

- Pastikan:
  - Log backend diputar harian (via logrotate / mekanisme platform).
  - Retensi minimal 30–90 hari sesuai kebijakan.

## 7. Checklist On-call

- Monitoring tidak ada alarm kritikal.
- Latency rata-rata dalam batas normal.
- Tidak ada error rate yang melonjak signifikan.
- Backup terakhir sukses.
