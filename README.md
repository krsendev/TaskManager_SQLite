# TaskManager SQLite

Aplikasi Android sederhana untuk mencatat dan mengelola tugas sehari-hari menggunakan database lokal **SQLite** lewat library **Room**.

## Deskripsi Tugas

Aplikasi ini dibuat untuk memenuhi tugas:
> Membuat aplikasi sederhana dengan menggunakan database SQLite minimal 2 tabel (lebih dari 2 jauh lebih baik) dan dikumpulkan melalui link repository GitHub.

Repository ini menggunakan **3 tabel SQLite yang saling berelasi**: `category`, `task`, dan `subtask`, sehingga sudah melebihi ketentuan minimal 2 tabel.

## Fitur Aplikasi

- Menyimpan nama pengguna dan filter tampilan tugas (belum selesai / semua tugas) menggunakan Preferences DataStore.
- Menambah, memilih, dan menghapus **kategori** tugas.
- Menambah, menampilkan, mengubah (edit), menghapus, dan menandai selesai **tugas**, lengkap dengan pilihan kategori opsional.
- Menambah, mencentang selesai, dan menghapus **subtugas** (checklist) di dalam setiap tugas.
- Menampilkan jumlah tugas yang belum selesai secara langsung.

## Struktur Database SQLite

- **Nama file database:** `task_manager.db`
- **Versi skema:** `2` (menggunakan Room `2.8.5` dengan `fallbackToDestructiveMigration(dropAllTables = true)` untuk tahap pengembangan)

> **Catatan tentang Room & SQLite:** Room adalah library resmi Android di atas **SQLite** (bukan database yang berbeda). Kita menulis struktur tabel dengan anotasi Kotlin (`@Entity`, `@Dao`, `@Database`), lalu KSP otomatis men-generate perintah SQL dan kode pembacaan `Cursor` saat compile. File yang dihasilkan tetap file SQLite murni (`task_manager.db`) yang bisa dibuka di Database Inspector, *DB Browser for SQLite*, maupun `sqlite3`.

### Relasi Antar Tabel

```mermaid
erDiagram
    category ||--o{ task : "mengelompokkan"
    task ||--o{ subtask : "memiliki"

    category {
        INTEGER id PK "autoGenerate"
        TEXT name UK "unique"
    }

    task {
        INTEGER id PK "autoGenerate"
        INTEGER category_id FK "nullable, ON DELETE SET NULL"
        TEXT name
        TEXT description
        INTEGER completed "boolean (0/1)"
        INTEGER created_at "epoch millis"
    }

    subtask {
        INTEGER id PK "autoGenerate"
        INTEGER task_id FK "ON DELETE CASCADE"
        TEXT title
        INTEGER completed "boolean (0/1)"
    }
```

### Penjelasan Masing-Masing Tabel

#### 1. Tabel `category`
Menyimpan daftar kategori untuk mengelompokkan tugas (contoh: Kuliah, Kerja, Pribadi).

| Kolom | Tipe Data | Keterangan |
|---|---|---|
| `id` | `INTEGER` | Primary Key (`autoGenerate = true`) |
| `name` | `TEXT` | Nama kategori, dibuat `UNIQUE` agar tidak duplikat |

#### 2. Tabel `task`
Menyimpan data tugas utama yang dibuat pengguna.

| Kolom | Tipe Data | Keterangan |
|---|---|---|
| `id` | `INTEGER` | Primary Key (`autoGenerate = true`) |
| `category_id` | `INTEGER` | Foreign Key ke `category(id)`, boleh kosong (`NULL`), `ON DELETE SET NULL` |
| `name` | `TEXT` | Judul tugas |
| `description` | `TEXT` | Deskripsi tugas |
| `completed` | `INTEGER` | Status selesai (`0` = belum, `1` = selesai) |
| `created_at` | `INTEGER` | Waktu tugas dibuat (epoch milliseconds) |

- **Index:** `category_id`
- Jika kategori dihapus, tugas tidak ikut terhapus; nilai `category_id` otomatis diubah menjadi `NULL`.

#### 3. Tabel `subtask`
Menyimpan langkah-langkah kecil atau checklist di dalam sebuah tugas.

| Kolom | Tipe Data | Keterangan |
|---|---|---|
| `id` | `INTEGER` | Primary Key (`autoGenerate = true`) |
| `task_id` | `INTEGER` | Foreign Key ke `task(id)`, `ON DELETE CASCADE` |
| `title` | `TEXT` | Judul subtugas |
| `completed` | `INTEGER` | Status selesai (`0` = belum, `1` = selesai) |

- **Index:** `task_id`
- Jika tugas utama dihapus, semua subtugas yang terhubung ke tugas tersebut ikut terhapus otomatis.

### Cara Membaca Relasi di Kode

Class `TaskWithDetails` menggabungkan data dari ketiga tabel sekaligus memakai anotasi `@Embedded` dan `@Relation` dari Room. Query di `DAO` (`showAllWithDetails()` dan `showNotCompleteWithDetails()`) dijalankan dengan `@Transaction` agar hasilnya selalu konsisten.

### Penyimpanan Non-SQLite (DataStore)

Pengaturan sederhana disimpan di **Preferences DataStore** (`task_settings`), bukan sebagai tabel SQLite:
- `user_name` — nama pengguna yang tampil di sapaan header.
- `only_not_completed` — status filter switch (default `true`).

## Struktur Folder Utama

```text
app/src/main/java/com/example/taskmanager_sqlite/
├── MainActivity.kt
├── data/
│   ├── Category.kt           # Entity tabel category
│   ├── Task.kt               # Entity tabel task
│   ├── Subtask.kt            # Entity tabel subtask
│   ├── TaskWithDetails.kt    # Model relasi task + category + subtask
│   ├── TMDatabase.kt         # Konfigurasi database Room (task_manager.db)
│   ├── DAO.kt                # Query CRUD & relasi
│   ├── DataStoreSettings.kt  # Penyimpanan preferensi pengguna
│   └── Repository.kt         # Penghubung DAO & DataStore ke ViewModel
└── ui/
    ├── Event.kt              # Aksi dari UI
    ├── UIState.kt            # State layar
    ├── ViewModel.kt          # Logika & pengolahan state (TaskViewModel)
    ├── Screen.kt             # Tampilan Jetpack Compose
    └── theme/                # Tema Material 3
```

## Cara Menjalankan

1. Clone repository:
   ```bash
   git clone https://github.com/krsendev/TaskManager_SQLite.git
   ```
2. Buka folder project di **Android Studio**.
3. Tunggu proses Gradle Sync selesai.
4. Jalankan aplikasi di emulator atau HP Android (**minSdk 34** / Android 14+, **compileSdk 37**, **targetSdk 37**).
   > Jika sebelumnya pernah menginstall versi lama dari aplikasi ini, uninstall dulu aplikasi lama agar tidak terjadi konflik skema database.

## Cara Mengecek Tabel SQLite

1. Pastikan aplikasi sedang **berjalan** di emulator atau HP Android.
2. Buka panel **App Inspection** di Android Studio melalui salah satu cara berikut:
   - **Menu atas:** klik **`View` → `Tool Windows` → `App Inspection`**.
   - **Shortcut:** tekan **`Ctrl + Shift + A`** (Windows/Linux) atau **`Cmd + Shift + A`** (macOS), ketik `App Inspection`, lalu tekan **Enter**.
   - **Bar panel bawah/samping (New UI):** cari tab **App Inspection** sejajar dengan *Logcat*, *Build*, *Run*, dan *Terminal*; jika belum tampil, klik ikon **`...`** (*More Tool Windows*) lalu pilih **App Inspection**.
3. Pada dropdown di kiri atas panel **App Inspection**, pilih **device/emulator** yang sedang aktif, lalu pilih proses **`com.example.taskmanager_sqlite`**.
4. Klik tab **`Database Inspector`**.
5. Di panel sebelah kiri akan muncul database **`task_manager.db`**. Klik tanda panah di sebelahnya untuk menampilkan 3 tabel aplikasi:
   - `category`
   - `task`
   - `subtask`
6. Untuk menguji perubahan data secara langsung:
   - Tambahkan kategori baru, buat tugas yang memakai kategori tersebut, lalu tambahkan dan centang subtugas di dalam aplikasi.
   - Klik salah satu tabel (misalnya `task`) untuk melihat baris datanya, dan aktifkan opsi **Live updates** (atau klik tombol **Refresh**) agar perubahan langsung terlihat.
   - Untuk mencoba query SQL manual, klik ikon **Open New Query Tab** di toolbar Database Inspector, lalu jalankan misalnya `SELECT * FROM task;`.

## Teknologi yang Digunakan

- Kotlin `2.2.10`
- Jetpack Compose (BOM `2026.02.01`) & Material 3
- Room `2.8.5` (SQLite) + KSP `2.3.14`
- DataStore Preferences `1.3.0`
- AndroidX Lifecycle ViewModel Compose `2.11.0`
- Android Gradle Plugin `9.5.3`
