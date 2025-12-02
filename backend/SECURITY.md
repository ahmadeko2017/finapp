# SECURITY.md – Kebijakan & Praktik Keamanan FinApp

## 1. Ruang Lingkup

Dokumen ini menjelaskan kebijakan dan praktik keamanan aplikasi FinApp pada level aplikasi dan infrastruktur.

## 2. Autentikasi & Otorisasi

- Autentikasi:
  - JWT-based (access token + refresh token).
  - MFA (TOTP) opsional per user.
- Otorisasi:
  - RBAC dengan role: USER, ADMIN, AUDITOR.
  - Flag `RBAC_ENABLED` untuk mengaktifkan enforcement ketat.

## 3. Proteksi Serangan Umum

- Brute force:
  - Rate limiting login.
  - Account lockout setelah beberapa kali gagal.
- CSRF:
  - Disarankan penggunaan same-site cookie / header custom pada deployment berbasis cookie.
- XSS:
  - CSP ketat, escaping output di frontend.
- Clickjacking:
  - `X-Frame-Options: DENY` atau `SAMEORIGIN`.

## 4. Penanganan Secret

- Gunakan environment variable atau secret manager (bukan hard-code).
- Secret yang dikelola:
  - JWT signing key.
  - Koneksi DB (username/password).
  - MFA encryption key (jika digunakan).
- Rotasi secret secara berkala dan saat terjadi insiden.

## 5. Logging & Audit

- Audit log untuk:
  - Login/logout.
  - Perubahan role & status user.
  - Aksi finansial (top-up, transfer).
- Log tidak boleh memuat:
  - Password.
  - Secret token.
  - Data sensitif yang tidak dienkripsi.

## 6. Patch Management

- Perbarui dependency secara rutin:
  - Spring Boot / Spring Security.
  - Library JWT.
  - React + dependency frontend.
- Gunakan alat SCA (Software Composition Analysis) bila tersedia.

## 7. Proses Pelaporan Kerentanan

- Disarankan menyediakan email atau form khusus untuk pelaporan bug/kerentanan.
- Setiap laporan harus ditindaklanjuti dengan:
  - Triage.
  - Reproduksi.
  - Perbaikan dan patch.
