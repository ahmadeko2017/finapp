# FinApp – Aplikasi Web Pengelolaan Keuangan

Monorepo ini berisi:
- `backend/` Spring Boot (JWT auth, RBAC toggle, MySQL/H2, Flyway, audit log).
- `frontend/` React + Vite + Tailwind (routing, auth guard, pages saldo/topup/transfer/mutasi/admin/audit).

## Prasyarat
- Docker + docker-compose
- Atau lokal: Java 17+, Maven 3.9+, Node 18+

## Quickstart (Docker)
1. Salin env contoh:

```bash
cp backend/.env.example backend/.env
cp frontend/.env.example frontend/.env
```

2. Jalankan:

```bash
docker-compose up --build
```

- Frontend: http://localhost:5173
- Backend: http://localhost:8081 (container → app 8080)
- Swagger (opsional jika diaktifkan): http://localhost:8081/swagger-ui.html

## Dev Lokal

### Backend
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend
```bash
cd frontend
npm install
npm run dev
```

## RBAC Toggle
- Aktifkan enforce RBAC:
  - `RBAC_ENABLED=true`
- Longgarkan izin (tetap wajib login):
  - `RBAC_ENABLED=false`

## Seed
Saat start backend, seed default:
- Admin:
  - email: `admin@finapp.local`
  - password: `Admin123!`

## Struktur Endpoint Inti (ringkas)
- Auth: `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`
- Wallet: `/api/wallet/me`
- Topup: `/api/transactions/topup`
- Transfer: `/api/transactions/transfer`
- Mutasi: `/api/transactions/me`
- Admin Users: `/api/admin/users`
- Audit Logs: `/api/audit`

Detail kontrak request/response lihat controller dan DTO.

## Testing
- Backend: `mvn test`
- Frontend: `npm test`



## Two-Step Verification (MFA / TOTP)

FinApp mendukung MFA berbasis TOTP (kompatibel dengan Google/Microsoft Authenticator).

Alur:
1. Login normal.
2. Buka menu **MFA** (`/mfa`) lalu klik **Enable MFA**.
3. Scan secret/URI pada aplikasi Authenticator.
4. Masukkan OTP 6 digit untuk verifikasi setup.
5. Setelah aktif, login akan menjadi 2 langkah:
   - Step-1: email+password → server merespon `mfaRequired=true` dan `mfaToken`.
   - Step-2: input OTP di `/mfa-login` → access+refresh token diterbitkan.

Catatan:
- MFA pre-auth token (`mfaToken`) berlaku ~5 menit.
- Secret disimpan di kolom `users.mfa_secret` dan tidak aktif sampai setup diverifikasi.

### Disable / Reset MFA (v0.4)

- User dapat menonaktifkan MFA via endpoint `/api/auth/mfa/disable`:
  - Input: password + OTP 6 digit yang masih aktif.
  - Backend akan memvalidasi keduanya sebelum mematikan MFA dan menghapus secret.

- Admin dapat mereset MFA user via endpoint `/api/admin/users/{id}/mfa-reset`:
  - Menghapus secret dan mematikan MFA untuk user tersebut.
  - Dicatat di `AuditLog` sebagai aksi `MFA_RESET_ADMIN`.

## v0.5 – Login Rate Limiting & MFA Recovery Codes

Fitur baru:

- **Rate limiting login & MFA** (in-memory):
  - Layanan `LoginRateLimiterService` membatasi jumlah percobaan login per key (email / token).
  - Default: 5 percobaan per menit, selebihnya akan mengembalikan HTTP 429 dengan kode `RATE_LIMIT_LOGIN`.

- **MFA Recovery Codes**:
  - Backend menyimpan hash recovery code di tabel `mfa_recovery_codes`.
  - Endpoint:
    - `POST /api/auth/mfa/recovery/generate` (protected)
      - Menghasilkan 8 kode baru dan menghapus kode lama.
      - Mengembalikan daftar kode **plaintext** sekali saja (tidak bisa dibaca ulang dari server).
    - `POST /api/auth/mfa/login-recovery`
      - Digunakan pada step-2 login, sebagai alternatif OTP.
      - Recovery code yang valid akan langsung ditandai `used=true` (one-time use).
  - UI:
    - Halaman `/mfa` memiliki tombol **Generate Recovery Codes** dan menampilkan kode sekali.
    - Halaman `/mfa-login` menyediakan link ke `/mfa-login-recovery` untuk login menggunakan recovery code.

Testing:
- Unit test dasar: `LoginRateLimiterServiceTest` memverifikasi bahwa percobaan ke-6 dalam window yang sama akan diblokir dengan `ApiException`.

## v0.6 – Account Lockout & Integration Tests

Fitur baru:

- **Account lockout**:
  - Field baru di tabel `users`:
    - `failed_login_attempts INT NOT NULL DEFAULT 0`
    - `locked_until TIMESTAMP NULL`
  - Logika di `AuthService.login`:
    - Jika `locked_until` di masa depan maka login ditolak dengan kode `ACCOUNT_LOCKED`.
    - Setiap password salah akan menambah `failed_login_attempts`.
    - Jika mencapai batas (default 5), akun dikunci selama 15 menit dan `AuditLog` mencatat aksi `ACCOUNT_LOCKED`.
    - Jika login berhasil, counter gagal di-reset dan `locked_until` di-null.

- **Konfigurasi H2 untuk dev dan test**:
  - `application.yml` untuk dev lokal (H2 in-memory + Flyway).
  - `application-test.yml` untuk profil `test` saat menjalankan unit/integration test.

- **Integration test dasar** dengan MockMvc:
  - `AuthControllerIT`:
    - `registerAndLoginWithoutMfaShouldSucceed`:
      - Register user baru kemudian login dan memastikan respons 200.
    - `loginWithWrongPasswordShouldReturn401`:
      - Login dengan password salah dan memastikan respons 401.
  - Menggunakan anotasi:
    - `@SpringBootTest`
    - `@AutoConfigureMockMvc`
    - `@ActiveProfiles("test")`

## v0.7 – Revamp UI dengan Material UI

Perubahan utama pada frontend:

- Menambahkan dependency **Material UI (MUI)**:
  - `@mui/material`, `@mui/icons-material`, `@emotion/react`, `@emotion/styled`.
- Menambahkan `ThemeProvider` + `CssBaseline` di `main.jsx` dengan tema gelap:
  - Primary hijau (`#16a34a`), secondary biru (`#0ea5e9`), background gelap.
- **Navbar**:
  - Diubah menjadi `AppBar` + `Toolbar` + `Button` MUI.
- **Halaman Auth**:
  - `Login` dan `Register` menggunakan `Card`, `TextField`, `Button`, `Typography` MUI dengan layout center screen.
- **Dashboard & Form Transaksi**:
  - `Dashboard`, `Topup`, `Transfer` direvamp menggunakan `Card`, `TextField`, dan `Button` MUI.
- **Tabel & Admin**:
  - `TransactionTable` diganti ke `Table` MUI dengan state loading/empty/error.
  - `Transactions` memiliki filter (select + date picker) dengan `Card` MUI dan tombol `Prev/Next`.
  - `AdminUsers` menggunakan `Table` MUI + `Select` untuk perubahan role/status.
  - `AuditLogs` menggunakan kartu MUI (`Card` + `Chip`) untuk setiap log.
- **MFA UX**:
  - `MfaLogin`, `MfaLoginRecovery`, dan `MfaSetup` menggunakan layout MUI (Card, TextField, Chip, Button)
    untuk experience yang lebih konsisten dan modern.

Catatan:
- Tailwind masih tersedia untuk utilitas ringan, namun komponen utama telah berpindah ke Material UI.

## v0.8 – AppShell Layout & Frontend Testing (Vitest + RTL)

Perubahan utama:

- **Layout AppShell**:
  - Menambahkan `AppShell` (`src/layout/AppShell.jsx`) sebagai wrapper standar:
    - Menggunakan `Navbar` + `Container maxWidth="lg"` + background gelap.
  - Halaman berikut kini menggunakan `AppShell`:
    - `Dashboard`, `Topup`, `Transfer`, `Transactions`, `AdminUsers`, `AuditLogs`, `MfaSetup`.
  - Mengurangi duplikasi kode wrapper `Box + Navbar` di setiap halaman.

- **Peningkatan UX Admin**:
  - `AdminUsers` kini menampilkan toast sukses/gagal ketika update role/status.

- **Setup testing frontend** dengan **Vitest + React Testing Library**:
  - Menambahkan devDependencies:
    - `vitest`, `@testing-library/react`, `@testing-library/jest-dom`, `jsdom`.
  - Konfigurasi `vite.config.mts`:
    - `test.environment = "jsdom"`.
    - `setupFiles = "./src/test/setupTests.ts"`.
  - File setup: `src/test/setupTests.ts` yang meng-import `@testing-library/jest-dom/vitest`.
  - Contoh test:
    - `src/pages/__tests__/Login.test.tsx`:
      - Merender halaman `Login` dalam `BrowserRouter`.
      - Memastikan title, field `Email`, `Password`, dan tombol `Login` tampil.

Cara menjalankan test frontend:

```bash
cd frontend
npm test
# atau
npx vitest
```

## v1.0 – Production Readiness & Enterprise Hardening (Dokumentasi Tingkat Tinggi)

Versi 1.0 memformalkan FinApp sebagai sistem **production-ready** dengan fokus pada:

- **Keamanan**:
  - JWT hardening (expiry ketat, audience/issuer validation).
  - Refresh token rotation + penyimpanan terkontrol.
  - MFA + recovery code + account lockout + login rate limiting.
  - Security headers (HSTS, CSP, X-Frame-Options, X-Content-Type-Options).

- **Observability**:
  - Integrasi Micrometer + endpoint `/actuator/metrics` untuk Prometheus.
  - Health check `/actuator/health` (liveness/readiness).
  - Structured logging (JSON) dengan `requestId`, `userId`, dan context aksi.

- **CI/CD & Deployment**:
  - Pipeline CI (backend test, frontend test, build, image, push).
  - Image Docker siap produksi untuk backend & frontend.
  - Opsi deploy:
    - Single VM (docker-compose).
    - Orchestrator (Kubernetes/ECS) dengan probe liveness/readiness.

- **Dokumentasi & Operasional**:
  - Penambahan dokumen:
    - `backend/SECURITY.md` – kebijakan keamanan & praktik terbaik.
    - `backend/RUNBOOK.md` – panduan operasional harian.
    - `backend/INCIDENT_RESPONSE.md` – langkah respons insiden.
  - Changelog versi (v0.1 – v1.0) terdokumentasi.

Catatan: repo ini menyertakan **kerangka & contoh konfigurasi** untuk semua area di atas. Integrasi penuh ke infrastruktur produksi (mis. cluster Kubernetes, Prometheus, Grafana, sentry, dsb.) dapat disesuaikan dengan lingkungan masing-masing.

## v1.1 – Real-time Notification & Event-driven UX (SSE)

Fokus versi 1.1 adalah menambahkan **notifikasi real-time** untuk aktivitas finansial (top-up dan transfer) dan mengintegrasikannya ke frontend sebagai pengalaman pengguna berbasis event.

Komponen utama:

- **Backend**
  - `NotificationDto` (`domain/dto/notification/NotificationDto.java`):
    - Payload notifikasi sederhana: `type`, `message`, `createdAt`.
  - `NotificationService` (`service/NotificationService.java`):
    - Registry SSE per `userId` menggunakan `SseEmitter`.
    - Metode:
      - `createEmitter(userId)` – mendaftarkan koneksi SSE baru.
      - `notifyUser(userId, type, message)` – mengirim event `NOTIFICATION` ke semua koneksi aktif user.
  - `NotificationController` (`controller/NotificationController.java`):
    - Endpoint: `GET /api/notifications/stream`
    - Menggunakan `@AuthenticationPrincipal UserPrincipal` untuk mendapatkan `userId`.
    - Mengembalikan `SseEmitter` yang dikelola `NotificationService`.
  - Integrasi di `TransactionService`:
    - Setelah `TOPUP` berhasil:
      - Mengirim notifikasi `TOPUP_SUCCESS` ke owner wallet.
    - Setelah `TRANSFER` berhasil:
      - Mengirim notifikasi:
        - `TRANSFER_OUT_SUCCESS` ke pengirim.
        - `TRANSFER_IN_SUCCESS` ke penerima.
    - Notifikasi berisi informasi nominal dan saldo terbaru.

- **Frontend**
  - Dependency baru: `event-source-polyfill` untuk dukungan SSE dengan header Authorization.
  - Komponen `NotificationListener` (`src/components/NotificationListener.jsx`):
    - Membaca `accessToken` dari `authStore`.
    - Membuka koneksi `EventSource` ke `/api/notifications/stream` dengan header `Authorization: Bearer <token>`.
    - Mendengarkan event:
      - `INIT` – handshake awal.
      - `NOTIFICATION` – payload JSON, ditampilkan sebagai `toast.success(message)`.
    - Menutup koneksi saat user logout / token berubah.
  - Integrasi dengan layout:
    - `AppShell` kini merender `<NotificationListener />` sekali di setiap halaman yang sudah terproteksi (`ProtectedRoute`).
    - Semua halaman yang memakai `AppShell` otomatis memperoleh notifikasi real-time (Dashboard, Topup, Transfer, Transactions, Admin, Audit, MfaSetup, dll).

Dengan v1.1, FinApp tidak hanya memproses transaksi secara konsisten, tetapi juga memberikan feedback langsung ke user begitu terjadi perubahan penting pada saldo atau transaksi, meningkatkan visibilitas dan pengalaman pengguna.

## v1.2 – Layout Sidebar & Top Search Bar + UI Preferences

Fokus versi 1.2 adalah meningkatkan **UI/UX layout** agar lebih mendekati console aplikasi keuangan modern:

- **Layout baru**
  - Navigasi utama dipindahkan ke **sidebar kiri**:
    - Komponen: `Sidebar` (`src/components/Sidebar.jsx`).
    - Menggunakan `MUI Drawer` permanen selebar `drawerWidth = 220`.
    - Menu:
      - Dashboard
      - Top-up
      - Transfer
      - Mutasi
      - MFA
      - Admin (jika role ADMIN / RBAC longgar)
      - Audit Log (jika `ENABLE_AUDIT_LOG_PANEL` aktif dan role sesuai).
  - Area konten di kanan sidebar, dengan margin kiri mengikuti `drawerWidth`.

- **Navbar baru (bagian atas konten)**
  - Komponen `Navbar` sekarang berfungsi sebagai **top bar dengan:**
    - **Search bar** di tengah / kiri:
      - Input `TextField` full-width, placeholder menyesuaikan bahasa (`ID` / `EN`).
      - Saat submit, sementara hanya menampilkan `toast("Search: ...")` (hook siap untuk global search).
    - **Language switcher**:
      - Tombol `ID` / `EN` menggunakan `ButtonGroup`.
      - State disimpan di `useUiStore` (`themeMode`, `language`) dan dipersist ke `localStorage`.
    - **Theme toggle**:
      - Tombol icon `LightMode` / `DarkMode`.
      - Menggunakan `useUiStore.toggleTheme()` untuk mengubah `themeMode`.
    - **Avatar + nama user**:
      - Menampilkan inisial user dan nama + email (dari `/api/auth/me` dengan React Query).
      - Klik avatar membuka menu:
        - Menampilkan nama user (disabled).
        - Aksi `Logout` (memanggil `/api/auth/logout` dan `authStore.clear()`).

- **Dynamic theming**
  - `theme.js` kini mengekspor fungsi `getTheme(mode)`:
    - `mode = "dark" | "light"`.
    - Mengatur palet `background.default` dan `background.paper` sesuai mode.
  - `main.jsx`:
    - Menambahkan `RootThemeProvider` yang membaca `themeMode` dari `useUiStore` dan membuat MUI theme dinamis.
    - Theme kini bisa ditoggle runtime tanpa reload.

- **Store UI Preferensi**
  - File baru: `src/store/uiStore.js`:
    - Menyimpan:
      - `themeMode` (default: `dark`).
      - `language` (default: `id`).
    - Persist otomatis ke `localStorage` key `finapp_ui`.
    - Menyediakan helper:
      - `toggleTheme()`
      - `setThemeMode(mode)`
      - `setLanguage(lang)`.

Dengan v1.2, FinApp beralih ke layout **sidebar-kiri + top search bar** dengan preferensi UI (bahasa & dark mode) yang persisten, menjadikan pengalaman pengguna lebih modern dan konsisten untuk penggunaan harian.
