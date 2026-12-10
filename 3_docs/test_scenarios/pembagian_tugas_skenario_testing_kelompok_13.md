# Pembagian Tugas & Skenario System Testing — Kelompok 13
**Objek Pengujian:** Spotify Web Player & Spotify Web API  
**Tanggal Pembuatan:** 10 Desember 2026  

## Ringkasan Pembagian Tugas

| Anggota (PIC) | Unit Test White-box (Postman - 5) | Unit Test Black-box (Katalon - 5) | Black-box Tim (5) | Total |
| :--- | :--- | :--- | :--- | :--- |
| **Ara** | Album, Album Tracks & Market (`ARA-API-01..05`) | Library, Follow, Logout, Keyboard (`ARA-UI-01..05`) | Kolaborasi Tim (`TIM-BB-01..05`) | 10 + Tim |
| **Riztu** | Search & Track (`RIZ-API-01..05`) | Search, Play & Playback Control (`RIZ-UI-01..05`) | Kolaborasi Tim (`TIM-BB-01..05`) | 10 + Tim |
| **Alya** | Artist & Artist's Albums (`ALY-API-01..05`) | Playlist CRUD & Persistensi (`ALY-UI-01..05`) | Kolaborasi Tim (`TIM-BB-01..05`) | 10 + Tim |

---

## 1. Skenario Black-Box Test (1 Tim — 5 Skenario)
*Pengujian alur end-to-end utama pada Spotify Web Player.*

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TIM-BB-01` | Tim (Riztu, Alya, Ara) | Autentikasi & akses halaman utama Web Player | Web Player / Manual | *TBD* | Pengguna berhasil login dan halaman beranda/katalog tampil normal | *TBD* | NOT RUN | *TBD* |
| `TIM-BB-02` | Tim (Riztu) | Alur pencarian lagu hingga pemutaran (Search → Buka → Play) | Web Player / Katalon | *TBD* | Lagu ditemukan, halaman terbuka, dan kontrol pemutar aktif | *TBD* | NOT RUN | *TBD* |
| `TIM-BB-03` | Tim (Alya) | Alur transaksi playlist (Create → Add Track → Verify Refresh → Delete) | Web Player / Katalon | *TBD* | Playlist tersimpan persisten setelah refresh dan terhapus bersih saat cleanup | *TBD* | NOT RUN | *TBD* |
| `TIM-BB-04` | Tim (Ara) | Alur manajemen Library (Save Album → Verify Refresh → Remove Album) | Web Player / Katalon | *TBD* | Album muncul di Your Library setelah refresh dan hilang saat dihapus | *TBD* | NOT RUN | *TBD* |
| `TIM-BB-05` | Tim (Ara) | Alur keamanan sesi (Logout → Akses halaman privat Library) | Web Player / Katalon | *TBD* | Sesi berakhir, konten privat tidak tampil, sistem meminta login ulang | *TBD* | NOT RUN | *TBD* |

---

## 2. Skenario Individu — Ara (10 Skenario)

### 2A. Unit Test White-Box (Postman — 5 Skenario)

| ID | PIC | Skenario & Endpoint | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ARA-API-01` | Ara | **Get album valid** (`GET /albums/{albumId}?market={market}`) | Postman | *TBD* | Status `200`, `id` & `uri` sesuai, `artists` & `images` tidak kosong, `total_tracks == tracks.total` | *TBD* | NOT RUN | *TBD* |
| `ARA-API-02` | Ara | **Get album tracks paginasi** (`GET /albums/{albumId}/tracks?limit=5&offset=0` & `offset=5`) | Postman | *TBD* | Status `200`, maks 5 item/halaman, tidak ada ID duplikat antar halaman, `total` konsisten | *TBD* | NOT RUN | *TBD* |
| `ARA-API-03` | Ara | **Get album beda market** (`?market=ID` vs `?market=ES`) | Postman | *TBD* | `id` & `name` sama jika tersedia di kedua market; catat `restrictions.reason` jika berbeda | *TBD* | NOT RUN | *TBD* |
| `ARA-API-04` | Ara | **Get album dengan ID tidak valid** (`GET /albums/invalidAlbumId123`) | Postman | *TBD* | Ditolak dengan status `4xx` dan objek `error`, tidak mengembalikan data album | *TBD* | NOT RUN | *TBD* |
| `ARA-API-05` | Ara | **Get album tanpa token** (Authorization: `No Auth`) | Postman | *TBD* | Ditolak dengan status `401` dan objek `error`, tidak mengembalikan data album | *TBD* | NOT RUN | *TBD* |

### 2B. Unit Test Black-Box (Katalon — 5 Skenario)

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ARA-UI-01` | Ara | **Save album ke Your Library** (Search → Buka → Save → Refresh) | Katalon | *TBD* | Album muncul di Your Library dan tetap ada setelah halaman di-refresh | *TBD* | NOT RUN | *TBD* |
| `ARA-UI-02` | Ara | **Remove album dari Your Library** (Remove → Refresh → Search ulang) | Katalon | *TBD* | Album hilang dari Your Library setelah refresh, namun tetap ada di katalog search | *TBD* | NOT RUN | *TBD* |
| `ARA-UI-03` | Ara | **Follow dan unfollow artist** | Katalon | *TBD* | Status tombol berubah menjadi `Following` lalu kembali ke `Follow` setelah unfollow | *TBD* | NOT RUN | *TBD* |
| `ARA-UI-04` | Ara | **Logout lalu akses area Library** | Katalon | *TBD* | Tombol `Log in` tampil, konten privat tidak tampil, halaman Library meminta login | *TBD* | NOT RUN | *TBD* |
| `ARA-UI-05` | Ara | **Search dan navigasi dengan keyboard** (`Tab` & `Enter`) | Katalon | *TBD* | Hasil search muncul dan minimal satu hasil dapat dibuka hanya dengan keyboard | *TBD* | NOT RUN | *TBD* |

---

## 3. Skenario Individu — Riztu (10 Skenario)

### 3A. Unit Test White-Box (Postman — 5 Skenario)

| ID | PIC | Skenario & Endpoint | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZ-API-01` | Riztu | **Search track valid** (`GET /search?q=...&type=track&limit=5`) | Postman | *TBD* | Status `200`, `tracks.items` maks 5 item, punya `id`, `name`, `uri`, `artists` relevan | *TBD* | NOT RUN | *TBD* |
| `RIZ-API-02` | Riztu | **Search paginasi limit & offset** (`limit=1,10,5` & `offset=0,5`) | Postman | *TBD* | Jumlah item tidak melebihi limit, tidak ada ID duplikat antara offset 0 dan offset 5 | *TBD* | NOT RUN | *TBD* |
| `RIZ-API-03` | Riztu | **Get track dari ID hasil search** (`GET /tracks/{trackId}`) | Postman | *TBD* | Status `200`, `id` & `name` cocok dengan hasil search, `uri` valid `spotify:track:<id>` | *TBD* | NOT RUN | *TBD* |
| `RIZ-API-04` | Riztu | **Search dengan limit di luar batas** (`limit=11`) | Postman | *TBD* | Tidak mengembalikan >10 item; bila ditolak, status `4xx` dengan objek `error` | *TBD* | NOT RUN | *TBD* |
| `RIZ-API-05` | Riztu | **Get track dengan ID tidak valid** (`GET /tracks/invalidTrackId123`) | Postman | *TBD* | Ditolak dengan status `4xx` dan objek `error`, tidak ada data track | *TBD* | NOT RUN | *TBD* |

### 3B. Unit Test Black-Box (Katalon — 5 Skenario)

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZ-UI-01` | Riztu | **Search lagu, buka, lalu play** | Katalon | *TBD* | Judul & artis sesuai, kontrol berubah ke `Pause`, judul tampil di bar pemutar | *TBD* | NOT RUN | *TBD* |
| `RIZ-UI-02` | Riztu | **Search artist, buka, putar lagu populer** | Katalon | *TBD* | Nama artist sesuai, daftar populer minimal 1 track, lagu tampil di bar pemutar | *TBD* | NOT RUN | *TBD* |
| `RIZ-UI-03` | Riztu | **Search album, buka, putar track pertama** | Katalon | *TBD* | Judul album & artis sesuai, daftar track minimal 1 baris, track 1 diputar | *TBD* | NOT RUN | *TBD* |
| `RIZ-UI-04` | Riztu | **Kontrol playback play, pause, next** | Katalon | *TBD* | Label berganti Play/Pause sesuai aksi, klik Next berpindah ke track berikutnya | *TBD* | NOT RUN | *TBD* |
| `RIZ-UI-05` | Riztu | **Search tanpa hasil** (string acak unik) | Katalon | *TBD* | Tidak ada baris track, muncul pesan hasil tidak ditemukan, halaman tidak error | *TBD* | NOT RUN | *TBD* |

---

## 4. Skenario Individu — Alya (10 Skenario)

### 4A. Unit Test White-Box (Postman — 5 Skenario)

| ID | PIC | Skenario & Endpoint | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ALY-API-01` | Alya | **Search artist valid** (`GET /search?q=...&type=artist&limit=5`) | Postman | *TBD* | Status `200`, `artists.items` maks 5 item, `type == artist`, artist yang dicari muncul | *TBD* | NOT RUN | *TBD* |
| `ALY-API-02` | Alya | **Get artist dari ID hasil search** (`GET /artists/{artistId}`) | Postman | *TBD* | Status `200`, `id` & `name` cocok dengan hasil search, `uri` valid `spotify:artist:<id>` | *TBD* | NOT RUN | *TBD* |
| `ALY-API-03` | Alya | **Artist's albums dengan filter** (`include_groups=album&limit=5`) | Postman | *TBD* | Status `200`, maks 5 item, `limit=5`, `offset=0`, tiap item `album_type == album` | *TBD* | NOT RUN | *TBD* |
| `ALY-API-04` | Alya | **Artist's albums paginasi** (`limit=3&offset=0` & `offset=3`) | Postman | *TBD* | `offset` sesuai request, tidak ada ID duplikat antar halaman, `previous` hal 2 tidak null | *TBD* | NOT RUN | *TBD* |
| `ALY-API-05` | Alya | **Search tanpa parameter wajib `q`** | Postman | *TBD* | Ditolak dengan status `4xx` dan objek `error`, tidak mengembalikan daftar artist | *TBD* | NOT RUN | *TBD* |

### 4B. Unit Test Black-Box (Katalon — 5 Skenario)

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ALY-UI-01` | Alya | **Create playlist** (`[TSI-TEST]-ALYA-<tanggal>`) | Katalon | *TBD* | Playlist muncul di Your Library dengan nama tersebut dan daftar track kosong | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-02` | Alya | **Add satu track dan verify setelah refresh** | Katalon | *TBD* | Lagu tampil di playlist dan tetap ada setelah halaman di-refresh (persistensi) | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-03` | Alya | **Add track kedua dan hitung isi** | Katalon | *TBD* | Playlist berisi tepat 2 track dengan judul sesuai, tetap sama setelah refresh | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-04` | Alya | **Rename playlist** (`...-rev`) | Katalon | *TBD* | Nama baru tampil di playlist & Your Library setelah refresh, isi track tetap | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-05` | Alya | **Remove track lalu hapus playlist (cleanup)** | Katalon | *TBD* | Track terhapus setelah refresh; setelah delete, playlist hilang dari Your Library | *TBD* | NOT RUN | *TBD* |