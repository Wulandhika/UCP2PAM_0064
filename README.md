
<div align="center">

<img src="app/src/main/res/drawable/ternak_logo.webp" width="230" alt="Logo TernakKU">

# 🌿 TernakKU

### Aplikasi Pencatatan dan Pengelolaan Hewan Ternak

**UCP 2 — Pengembangan Aplikasi Mobile 2026**

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4?logo=jetpackcompose)
![Node.js](https://img.shields.io/badge/Node.js-Backend-339933?logo=nodedotjs)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?logo=mysql)
![JWT](https://img.shields.io/badge/JWT-Authentication-orange)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-green)

</div>

---

## 👩‍💻 Identitas Mahasiswa

| Keterangan | Informasi |
|---|---|
| Nama | Wulandhika Kurnaliawati |
| NIM | 20240140064 |
| Program Studi | Teknologi Informasi |
| Universitas | Universitas Muhammadiyah Yogyakarta |
| Mata Kuliah | Pengembangan Aplikasi Mobile |
| Project | UCP 2 PAM 2026 |
| Nama Aplikasi | TernakKU |

---

## 📖 Deskripsi Aplikasi

TernakKU merupakan aplikasi Android yang membantu pemilik peternakan dalam melakukan pencatatan dan pengelolaan data hewan ternak secara digital.

Pengguna dapat menambahkan, melihat, mengubah, menghapus, mencari, dan menyaring data hewan berdasarkan jenis serta status ketersediaannya.

Aplikasi menyediakan informasi nama hewan, jenis, tanggal lahir, harga, dan status hewan. Dashboard menampilkan ringkasan jumlah hewan yang dimiliki, tersedia, dan terjual.

TernakKU menggunakan konsep multiakun sehingga setiap pengguna hanya dapat mengakses dan mengelola data hewan miliknya sendiri.

Aplikasi ini berfungsi sebagai sistem pencatatan ternak pribadi, bukan marketplace atau platform transaksi jual beli.

---

## ✨ Fitur Utama

### Autentikasi Pengguna

- Registrasi akun baru.
- Login menggunakan email dan password.
- Autentikasi menggunakan JSON Web Token (JWT).
- Penyimpanan sesi login.
- Logout dengan konfirmasi.

### Dashboard

- Ringkasan jumlah seluruh hewan.
- Statistik hewan tersedia.
- Statistik hewan terjual.
- Tampilan data hewan.
- Pencarian hewan.
- Navigasi menuju fitur aplikasi.

### Pengelolaan Data Hewan (CRUDS)

| Fitur | Keterangan |
|---|---|
| Create | Menambahkan data hewan baru |
| Read | Menampilkan daftar dan detail hewan |
| Update | Mengubah informasi hewan |
| Delete | Menghapus data dengan konfirmasi |
| Search | Mencari hewan berdasarkan nama dan jenis |

### Fitur Pendukung

- Filter berdasarkan jenis hewan.
- Filter berdasarkan status hewan.
- Pengurutan data hewan.
- Pemilihan tanggal lahir.
- Gambar hewan otomatis berdasarkan jenis.
- Dialog pemilihan jenis dengan pencarian.
- Notifikasi keberhasilan dan kegagalan.
- Scrolling halaman.

### Profil Pengguna

- Menampilkan username pengguna.
- Menampilkan statistik peternakan.
- Menampilkan informasi akun.
- Mengganti foto profil dari galeri.
- Mengembalikan foto profil default.
- Penyimpanan foto profil secara lokal.
- Sinkronisasi avatar Profil dan Beranda.
- Informasi tentang aplikasi.

---

## 🐄 Jenis Hewan

TernakKU mendukung pencatatan berbagai jenis hewan, yaitu:

| Jenis Hewan | Jenis Hewan |
|---|---|
| Sapi | Kerbau |
| Kambing | Kalkun |
| Domba | Kelinci |
| Ayam | Kuda |
| Bebek | Angsa |

Pengguna juga dapat memilih kategori Lainnya pada form penambahan hewan.

---

## 🛠️ Teknologi yang Digunakan

### Frontend Android

| Teknologi | Kegunaan |
|---|---|
| Kotlin | Bahasa pemrograman |
| Jetpack Compose | Pembuatan antarmuka |
| Material 3 | Komponen UI |
| MVVM | Arsitektur aplikasi |
| Navigation Compose | Navigasi antarhalaman |
| Retrofit | Komunikasi REST API |
| Kotlin Serialization | Pengolahan data JSON |
| StateFlow | Pengelolaan state |
| SharedPreferences | Penyimpanan sesi pengguna |
| Android Photo Picker | Pemilihan foto profil |
| WebP | Optimasi aset gambar |

### Backend

| Teknologi | Kegunaan |
|---|---|
| Node.js | Runtime JavaScript |
| Express.js | REST API |
| Sequelize | Object Relational Mapping |
| MySQL | Database |
| JWT | Autentikasi pengguna |
| Bcrypt | Hashing password |
| Dotenv | Konfigurasi environment |
| Express Validator | Validasi registrasi |
| Nodemon | Development server |
| Postman | Pengujian API |

---

## 🏗️ Arsitektur Sistem

Aplikasi menggunakan arsitektur Model-View-ViewModel (MVVM) untuk memisahkan antarmuka, logika aplikasi, dan pengelolaan data.

```mermaid
flowchart TD
    A[Pengguna] --> B[Jetpack Compose UI]
    B --> C[ViewModel]
    C --> D[Repository]
    D --> E[Retrofit REST API]
    E --> F[Express.js Backend]
    F --> G[Service]
    G --> H[Sequelize ORM]
    H --> I[(MySQL Database)]
```

### Struktur Package Android

```text
com.example.ternakku
├── apiservice
├── modeldata
├── repositori
├── session
├── ui.theme
├── uicontroller
├── utils
├── view
├── viewmodel
└── MainActivity.kt
```

### Struktur Backend

```text
backend/
├── scripts/
│   └── migrate-hewan-owner.js
├── src/
│   ├── config/
│   ├── controllers/
│   ├── middlewares/
│   ├── models/
│   ├── routes/
│   ├── services/
│   ├── validations/
│   └── index.js
├── .gitignore
├── package.json
├── package-lock.json
└── vercel.json
```

---

## 🗄️ Database

Database TernakKU menggunakan MySQL dengan dua tabel utama, yaitu Accounts dan Hewans.

### Entity Relationship Diagram

```mermaid
erDiagram
    ACCOUNTS ||--o{ HEWANS : memiliki

    ACCOUNTS {
        UUID id PK
        VARCHAR username
        VARCHAR email
        VARCHAR password
        DATETIME createdAt
        DATETIME updatedAt
    }

    HEWANS {
        INTEGER id PK
        UUID user_id FK
        VARCHAR nama
        VARCHAR jenis
        DATE tanggal_lahir
        INTEGER harga
        ENUM status
        DATETIME createdAt
        DATETIME updatedAt
    }
```

Relasi antara Accounts dan Hewans adalah One-to-Many.

Satu akun dapat memiliki banyak data hewan, sedangkan setiap hewan hanya memiliki satu akun pemilik.

Kolom user_id digunakan untuk membatasi akses data berdasarkan akun yang sedang login.

---

## 🔐 Keamanan Aplikasi

TernakKU menerapkan beberapa mekanisme keamanan:

- Password pengguna disimpan dalam bentuk hash menggunakan Bcrypt.
- Autentikasi REST API menggunakan JWT.
- Endpoint hewan membutuhkan Bearer Token.
- Kepemilikan hewan ditentukan berdasarkan ID pengguna dari JWT.
- Pengguna hanya dapat melihat, mengubah, dan menghapus hewan miliknya.
- Request tanpa token ditolak.
- Akses terhadap data hewan milik akun lain ditolak.
- Foreign key menjaga hubungan antara akun dan data hewan.

---

## 🌐 REST API

Base URL pengujian lokal:

```text
http://localhost:3000/api/v1
```

### Daftar Endpoint

| Method | Endpoint | Keterangan | JWT |
|---|---|---|---|
| GET | /health | Pemeriksaan server dan database | Tidak |
| POST | /api/v1/auth/register | Registrasi pengguna | Tidak |
| POST | /api/v1/auth/login | Login pengguna | Tidak |
| GET | /api/v1/hewan | Mengambil daftar hewan | Ya |
| GET | /api/v1/hewan/:id | Mengambil detail hewan | Ya |
| POST | /api/v1/hewan | Menambahkan hewan | Ya |
| PUT | /api/v1/hewan/:id | Mengubah data hewan | Ya |
| DELETE | /api/v1/hewan/:id | Menghapus data hewan | Ya |

### Contoh Request Tambah Hewan

```json
{
    "nama": "Kuda Sumbawa",
    "jenis": "Kuda",
    "tanggal_lahir": "2025-06-15",
    "harga": 15000000,
    "status": "tersedia"
}
```

### HTTP Status Code

| Status | Keterangan |
|---|---|
| 200 OK | Request berhasil |
| 201 Created | Data berhasil dibuat |
| 400 Bad Request | Request tidak valid |
| 401 Unauthorized | Token tidak tersedia atau login gagal |
| 403 Forbidden | Token tidak valid atau kedaluwarsa |
| 404 Not Found | Data tidak ditemukan atau bukan milik pengguna |
| 500 Internal Server Error | Kesalahan server |

---

## 📱 Tampilan Aplikasi

TernakKU menggunakan konsep desain Modern Farm Premium dengan perpaduan warna hijau, krem, cokelat, serta ilustrasi peternakan.

### 1. Autentikasi

<table>
<tr>
<td align="center"><b>Login</b></td>
<td align="center"><b>Register</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/login.png" width="270"></td>
<td><img src="screenshots/aplikasi/register.png" width="270"></td>
</tr>
</table>

### 2. Dashboard dan Daftar Hewan

<table>
<tr>
<td align="center"><b>Dashboard</b></td>
<td align="center"><b>Daftar Hewan</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/dashboard.png" width="270"></td>
<td><img src="screenshots/aplikasi/daftar%20hewan.png" width="270"></td>
</tr>
</table>

### 3. Pencarian, Filter, dan Sorting

<table>
<tr>
<td align="center"><b>Pencarian</b></td>
<td align="center"><b>Filter</b></td>
<td align="center"><b>Sorting</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/pencarian%20hewan.png" width="220"></td>
<td><img src="screenshots/aplikasi/filter%20hewan.png" width="220"></td>
<td><img src="screenshots/aplikasi/sorting%20hewan.png" width="220"></td>
</tr>
</table>

### 4. Tambah Hewan

<table>
<tr>
<td align="center"><b>Form Tambah Hewan</b></td>
<td align="center"><b>Pemilihan Jenis Hewan</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/tambah%20hewan.png" width="270"></td>
<td><img src="screenshots/aplikasi/pilih%20jenis%20hewan.png" width="270"></td>
</tr>
</table>

### 5. Detail dan Edit Hewan

<table>
<tr>
<td align="center"><b>Detail Hewan</b></td>
<td align="center"><b>Edit Hewan</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/detail%20hewan.png" width="270"></td>
<td><img src="screenshots/aplikasi/edit%20hewan.png" width="270"></td>
</tr>
</table>

### 6. Hapus Hewan

<div align="center">
<img src="screenshots/aplikasi/hapus%20data%20hewan.png" width="270">
</div>

### 7. Profil Pengguna

<table>
<tr>
<td align="center"><b>Halaman Profil</b></td>
<td align="center"><b>Statistik dan Informasi Akun</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/halaman%20profil.png" width="270"></td>
<td><img src="screenshots/aplikasi/statistik%20dan%20info%20akun.png" width="270"></td>
</tr>
</table>

### 8. Ganti Foto Profil dan Tentang Aplikasi

<table>
<tr>
<td align="center"><b>Ganti Foto Profil</b></td>
<td align="center"><b>Tentang TernakKU</b></td>
</tr>
<tr>
<td><img src="screenshots/aplikasi/ganti%20foto%20profil.png" width="270"></td>
<td><img src="screenshots/aplikasi/tentang%20ternakKU.png" width="270"></td>
</tr>
</table>

### 9. Logout

<div align="center">
<img src="screenshots/aplikasi/log%20out.png" width="270">
</div>

---

## 🧪 Pengujian API Menggunakan Postman

Pengujian dilakukan untuk memastikan REST API dapat menjalankan autentikasi, pengelolaan data hewan, serta pembatasan akses berdasarkan kepemilikan akun.

### 01. Health Check

**Method:** GET  
**Status:** 200 OK

![Health Check](screenshots/postman/01_health_check.png)

### 02. Register

**Method:** POST  
**Status:** 201 Created

![Register](screenshots/postman/02_register.png)

### 03. Login

**Method:** POST  
**Status:** 200 OK

![Login](screenshots/postman/03_login.png)

### 04. Get All Hewan

**Method:** GET  
**Status:** 200 OK

![Get All Hewan](screenshots/postman/04_get_all_hewan.png)

### 05. Tambah Hewan

**Method:** POST  
**Status:** 201 Created

![Tambah Hewan](screenshots/postman/05_tambah_hewan.png)

### 06. Detail Hewan

**Method:** GET  
**Status:** 200 OK

![Detail Hewan](screenshots/postman/06_get_detail_hewan.png)

### 07. Edit Hewan

**Method:** PUT  
**Status:** 200 OK

![Edit Hewan](screenshots/postman/07_edit_hewan.png)

### 08. Login Akun Kedua

**Method:** POST  
**Status:** 200 OK

![Login Akun Kedua](screenshots/postman/08_login_akun_kedua.png)

### 09. Pemisahan Data Antar Akun

**Method:** GET  
**Status:** 200 OK

Pengguna hanya menerima data hewan miliknya sendiri.

![Pemisahan Data](screenshots/postman/09_pemisahan_data_akun.png)

### 10. Penolakan GET Lintas Akun

**Method:** GET  
**Status:** 404 Not Found

Pengguna tidak dapat melihat detail hewan milik akun lain.

![Penolakan GET](screenshots/postman/10_penolakan_get_lintas_akun.png)

### 11. Penolakan PUT Lintas Akun

**Method:** PUT  
**Status:** 404 Not Found

Pengguna tidak dapat mengubah data hewan milik akun lain.

![Penolakan PUT](screenshots/postman/11_penolakan_put_lintas_akun.png)

### 12. Penolakan DELETE Lintas Akun

**Method:** DELETE  
**Status:** 404 Not Found

Pengguna tidak dapat menghapus hewan milik akun lain.

![Penolakan DELETE](screenshots/postman/12_penolakan_delete_lintas_akun.png)

### 13. Akses Tanpa Token

**Method:** GET  
**Status:** 401 Unauthorized

![Akses Tanpa Token](screenshots/postman/13_akses_tanpa_token.png)

### 14. Hapus Hewan oleh Pemilik

**Method:** DELETE  
**Status:** 200 OK

![Hapus Hewan](screenshots/postman/14_hapus_hewan.png)

### 15. Verifikasi Penghapusan Hewan

**Method:** GET  
**Status:** 404 Not Found

![Verifikasi Hapus](screenshots/postman/15_verifikasi_hapus_hewan.png)

---

## ✅ Rekapitulasi Hasil Pengujian

| No. | Pengujian | HTTP Status | Hasil |
|---|---|---|---|
| 1 | Health Check | 200 | Passed |
| 2 | Register | 201 | Passed |
| 3 | Login | 200 | Passed |
| 4 | Get All Hewan | 200 | Passed |
| 5 | Tambah Hewan | 201 | Passed |
| 6 | Detail Hewan | 200 | Passed |
| 7 | Edit Hewan | 200 | Passed |
| 8 | Login Akun Kedua | 200 | Passed |
| 9 | Pemisahan Data Akun | 200 | Passed |
| 10 | Penolakan GET Lintas Akun | 404 | Passed |
| 11 | Penolakan PUT Lintas Akun | 404 | Passed |
| 12 | Penolakan DELETE Lintas Akun | 404 | Passed |
| 13 | Akses Tanpa Token | 401 | Passed |
| 14 | Hapus Hewan | 200 | Passed |
| 15 | Verifikasi Penghapusan | 404 | Passed |

Seluruh 15 pengujian yang didokumentasikan berhasil memberikan respons sesuai dengan skenario pengujian.

Pengujian juga menunjukkan bahwa data hewan tidak dapat diakses, diubah, atau dihapus melalui endpoint yang diuji menggunakan akun lain.

---

## 🚀 Cara Menjalankan Project

### 1. Clone Repository Android

```bash
git clone -b main https://github.com/Wulandhika/UCP2PAM_0064.git TernakKU-Android
```

### 2. Clone Repository Backend

```bash
git clone -b backend https://github.com/Wulandhika/UCP2PAM_0064.git TernakKU-Backend
```

### 3. Menjalankan Backend

Masuk ke folder backend:

```bash
cd TernakKU-Backend
npm install
```

Siapkan database MySQL dan buat file .env berdasarkan konfigurasi yang diperlukan pada src/config/database.js.

Konfigurasikan koneksi database, JWT_SECRET, dan PORT.

Jalankan backend:

```bash
npm run dev
```

Server lokal menggunakan port 3000 apabila dikonfigurasi dengan port tersebut.

### 4. Menjalankan Android

1. Buka project Android menggunakan Android Studio.
2. Tunggu proses Gradle Sync selesai.
3. Pastikan backend dan database aktif.
4. Sesuaikan Base URL Retrofit dengan alamat backend.
5. Pilih emulator atau perangkat Android.
6. Klik Run.

Untuk mengakses backend lokal dari Android Emulator, gunakan alamat host 10.0.2.2 dengan port backend yang sesuai.

---

## 📂 Repository

| Branch | Keterangan |
|---|---|
| main | Source code Android |
| backend | Source code REST API dan database |

- [Repository Android](https://github.com/Wulandhika/UCP2PAM_0064/tree/main)
- [Repository Backend](https://github.com/Wulandhika/UCP2PAM_0064/tree/backend)

---

## 📝 Kesimpulan

TernakKU membantu pemilik peternakan melakukan pencatatan hewan ternak secara terstruktur dan digital.

Aplikasi menerapkan arsitektur MVVM, REST API, autentikasi JWT, database MySQL, serta pengelolaan data berdasarkan kepemilikan pengguna.

Berdasarkan pengujian aplikasi Android dan Postman lokal, fitur autentikasi, CRUDS, profil, serta pembatasan akses lintas akun telah berjalan sesuai dengan skenario yang diuji.

---

<div align="center">

<img src="app/src/main/res/drawable/ternak_logo.webp" width="100">

**TernakKU**

Kelola ternak dengan mudah.

**Wulandhika Kurnaliawati — 20240140064**

UCP 2 PAM — Teknologi Informasi UMY 2026

</div>
