# Backend – Initial Run Guide

Dokumen ini menjelaskan dari **base versi mana** Anda bisa mulai untuk backend, dan **langkah-langkah menjalankan initial project** dalam dua mode:

1. Quickstart menggunakan **Docker Compose** (backend + DB + frontend).
2. Dev lokal hanya **backend** memakai **H2 in-memory DB**.

---

## 1. Base Versi untuk Backend

Dari arsip `finapp_v1.2.zip` yang Anda kirim:

* Monorepo: `finapp/`

    * `backend/` → Spring Boot API (versi backend di `pom.xml`: **0.5.0**).
    * `frontend/` → React + Vite.

Untuk pengembangan backend ke depan, Anda bisa menganggap:

* **Base backend = versi 0.5.0 (di dalam `finapp_v1.2`)**.
* Frontend sudah bergerak ke v1.3–v1.4, tapi **kontrak API tetap kompatibel**, jadi backend dapat dikembangkan lanjut dari basis ini tanpa masalah.

---

## 2. Prasyarat

Sebelum menjalankan backend, pastikan:

* **Java 17+** terinstall

    * Cek versi:

      ```bash
      java -version
      ```
* **Maven 3.9+** terinstall

    * Cek versi:

      ```bash
      mvn -version
      ```
* (Opsional, jika mau mode Docker) **Docker** + **docker-compose** terinstall.

Struktur direktori setelah ekstrak `finapp_v1.2.zip`:

```text
finapp/
  backend/
    pom.xml
    Dockerfile
    src/
    .env.example
    ...
  frontend/
    package.json
    vite.config.ts
    src/
  docker-compose.yml
  docker-compose.prod.yml
  README.md
```

---

## 3. Mode A – Quickstart (Docker Compose)

Mode ini menjalankan **DB MySQL + backend + frontend** sekaligus.

### 3.1. Salin file `.env` untuk backend & frontend

Di root `finapp/`:

```bash
cd finapp
cp backend/.env.example backend/.env
cp frontend/.env.example frontend/.env
```

Jika perlu, Anda bisa mengubah nilai di `backend/.env` (misalnya `JWT_SECRET`, `RBAC_ENABLED`, atau `CORS_ALLOWED_ORIGINS`), tetapi untuk initial run bisa dibiarkan default.

### 3.2. Jalankan docker-compose

Masih di root `finapp/`:

```bash
docker-compose up --build
```

Ini akan:

* Membuat container **MySQL** (service `db`).
* Build dan menjalankan **backend** dari folder `backend/`.
* Build dan menjalankan **frontend** dari folder `frontend/`.

Setelah semua service up:

* Backend API: `http://localhost:8080`
* Frontend: `http://localhost:5173`
* Health check backend (Actuator): `http://localhost:8080/actuator/health`

Untuk menghentikan:

```bash
docker-compose down
```

> Catatan: Pada konfigurasi saat ini, backend secara default masih menggunakan **H2 in-memory** seperti yang ada di `application.yml`. DB MySQL sudah disediakan dan bisa diaktifkan nanti dengan override konfigurasi (mis. dengan `SPRING_DATASOURCE_*` atau profile terpisah).

---

## 4. Mode B – Dev Lokal Backend Saja (H2)

Mode ini fokus ke **backend saja**, dengan DB **H2 in-memory** sehingga setup lebih ringan dan cepat.

### 4.1. Masuk ke folder backend

```bash
cd finapp/backend
```

### 4.2. Set environment variables minimal (JWT & RBAC)

Backend menggunakan `@ConfigurationProperties` dengan prefix `app.jwt` dan `app.rbac`. Untuk initial run, set environment variables berikut:

```bash
export APP_JWT_SECRET="dev-secret-change-me"            # minimal string > 32 char lebih aman
export APP_JWT_ACCESS_TTL_MINUTES=15                     # akses token 15 menit
export APP_JWT_REFRESH_TTL_DAYS=7                        # refresh token 7 hari
export APP_RBAC_ENABLED=true                             # enforce RBAC (role USER/ADMIN/AUDITOR)
```

Di Windows PowerShell, sintaksnya:

```powershell
$env:APP_JWT_SECRET="dev-secret-change-me"
$env:APP_JWT_ACCESS_TTL_MINUTES="15"
$env:APP_JWT_REFRESH_TTL_DAYS="7"
$env:APP_RBAC_ENABLED="true"
```

> Tanpa `APP_JWT_SECRET`, pembuatan JWT akan gagal karena secret `null`.

### 4.3. Jalankan backend dengan profil `dev`

Masih di `finapp/backend`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Dengan konfigurasi default `application.yml`:

* DB: `H2 in-memory` (`jdbc:h2:mem:finapp;MODE=MYSQL;...`).
* Flyway: aktif (`spring.flyway.enabled=true`), otomatis menjalankan migration di `classpath:db/migration`.
* Port: `8080`.

Jika berhasil, log akan menampilkan sesuatu seperti:

* `Started FinappBackendApplication in ... seconds`.
* Tanpa error berkaitan dengan DB / JWT.

### 4.4. Verifikasi backend up

Uji cepat:

```bash
curl http://localhost:8080/actuator/health
```

Respons seharusnya:

```json
{"status":"UP"}
```

Anda juga bisa menguji endpoint auth dasar (mis. register/login) menggunakan tool seperti **Postman**, **curl**, atau **HTTP client VSCode**.

---

## 5. (Opsional) Mode Dev Lokal Backend + MySQL

Jika Anda ingin langsung pakai MySQL lokal (bukan H2), ada dua opsi:

1. **Gunakan service MySQL dari `docker-compose` saja** (tanpa menjalankan backend dari Docker):

    * Jalankan hanya DB:

      ```bash
      cd finapp
      docker-compose up -d db
      ```
    * DB akan accessible di `localhost:3307` (lihat mapping `3307:3306`).

2. Override konfigurasi datasource saat menjalankan backend lokal, misalnya dengan environment variables:

   ```bash
   export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3307/finapp"
   export SPRING_DATASOURCE_USERNAME="finapp"
   export SPRING_DATASOURCE_PASSWORD="finapp123"
   # plus env JWT/RBAC sama seperti sebelumnya
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

> Untuk initial run, **disarankan mulai dari H2 in-memory dulu** (Mode B), baru setelah flow fungsional stabil, pindah ke MySQL jika butuh observasi query/performansi.

---

## 6. Ringkasan

* **Base backend**: gunakan project di `finapp_v1.2/backend` (versi `0.5.0` di `pom.xml`) sebagai starting point pengembangan backend.
* Untuk mencoba end-to-end cepat: jalankan **Docker Compose** dari root `finapp/`.
* Untuk fokus pengembangan backend:

    * Jalankan lokal dengan `mvn spring-boot:run -Dspring-boot.run.profiles=dev`.
    * Pastikan environment `APP_JWT_*` dan `APP_RBAC_ENABLED` diset terlebih dahulu.

Jika Anda mau, langkah berikutnya kita bisa:

* Menambahkan **`application-dev.yml`** khusus MySQL dev.
* Menyiapkan **script seed** yang lebih eksplisit untuk admin/user demo tambahan.
* Menyusun **koleksi Postman / HTTP client** untuk semua endpoint inti (auth, wallet, transaksi, admin, audit).
