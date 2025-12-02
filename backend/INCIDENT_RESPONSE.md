# INCIDENT_RESPONSE – Penanganan Insiden FinApp

Dokumen ini mendeskripsikan langkah standar ketika terjadi insiden di sistem FinApp.

## 1. Klasifikasi Insiden

Kategori umum:
- Availability:
  - API down / tidak bisa diakses.
- Security:
  - Dugaan kebocoran data.
  - Aktivitas login mencurigakan.
- Integrity:
  - Anomali saldo / transaksi.
- Performance:
  - Latency tinggi / timeout.

## 2. Langkah Umum

1. **Deteksi & Triage**
   - Sumber: monitoring, laporan user, alerting.
   - Tentukan severity (SEV1/SEV2/SEV3).

2. **Stabilisasi**
   - Amankan sistem terlebih dahulu:
     - Scale up/roll back/disable fitur tertentu.
   - Pastikan sistem kembali melayani request secara minimum.

3. **Investigasi**
   - Kumpulkan:
     - Log aplikasi.
     - Audit log.
     - Trace APM (jika ada).
   - Identifikasi akar masalah (root cause).

4. **Remediasi**
   - Terapkan fix sementara (workaround) bila perlu.
   - Lanjutkan dengan fix permanen (patch, konfigurasi, dsb).

5. **Recovery**
   - Jika melibatkan data:
     - Restore dari backup (bila diperlukan).
     - Jalankan verifikasi data.

6. **Postmortem**
   - Susun laporan:
     - Kronologi.
     - Dampak.
     - Root cause.
     - Action items pencegahan.
   - Bagikan ke stakeholder terkait.

## 3. Peran & Tanggung Jawab

- Incident Commander:
  - Mengkoordinasikan respon.
- On-call Engineer:
  - Analisa teknis & implementasi fix.
- Security Officer (jika ada):
  - Menilai dampak keamanan & kepatuhan.

## 4. Komunikasi

- Channel komunikasi internal (chat, email).
- Komunikasi eksternal (jika berdampak ke user akhir):
  - Pengumuman resmi.
  - Estimasi waktu pemulihan (ETA).
  - Ringkasan high-level insiden (pasca recovery).

## 5. Checklist Minimal Insiden Keamanan

- Rotasi credential terkait.
- Review akses & log autentikasi.
- Jalankan scanning kerentanan.
- Update dokumentasi dan konfigurasi jika diperlukan.
