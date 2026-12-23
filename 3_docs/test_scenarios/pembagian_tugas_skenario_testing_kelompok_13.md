# Pembagian Tugas & Skenario System Testing — Kelompok 13
**Objek Pengujian:** Spotify Web Player & Spotify Web API  
**Tanggal Pembuatan:** 10 Desember 2026  
**Tanggal Pembaruan:** 23 Desember 2026  
**Catatan Status:**
- **Ara:** White-box (Postman API) dan Black-box (Katalon UI) **selesai (`PASS`)**; folder `Reports` sudah diarsipkan di `3_docs/evidence/interface/Ara/Reports/20261217_023107`.
- **Riztu:** White-box (Postman API) dan Black-box (Katalon UI) **selesai (`PASS`)**; bukti tersedia di `3_docs/evidence/api/Riztu/` dan `3_docs/evidence/interface/Riztu/`.
- **Alya:** White-box (Postman API) **selesai (`PASS`)** (`3_docs/evidence/api/alya/`); Black-box (Katalon UI) masih dalam proses (`NOT RUN`).

## Ringkasan Pembagian Tugas

| Anggota (PIC) | Unit Test White-box (Postman - 5) | Unit Test Black-box (Katalon - 5) | Black-box Tim (5) | Total |
| :--- | :--- | :--- | :--- | :--- |
| **Ara** | Album, Album Tracks & Market (`ARA-API-01..05`) — **PASS** | Library, Follow, Logout, Keyboard (`ARA-UI-01..05`) — **PASS** | Kolaborasi Tim (`TIM-BB-01..05`) | 15 (10 + 5 tim) |
| **Riztu** | Search & Track (`RIZ-API-01..05`) — **PASS** | Search, Play & Playback Control (`RIZ-UI-01..05`) — **PASS** | Kolaborasi Tim (`TIM-BB-01..05`) | 15 (10 + 5 tim) |
| **Alya** | Artist & Artist's Albums (`ALY-API-01..05`) — **PASS** | Playlist CRUD & Persistensi (`ALY-UI-01..05`) | Kolaborasi Tim (`TIM-BB-01..05`) | 15 (10 + 5 tim) |

---

## 1. Skenario Black-Box Test (1 Tim — 5 Skenario)
*Pengujian alur end-to-end utama pada Spotify Web Player (`TIM-BB-03..05` merujuk pada alur inti yang juga divalidasi di skenario individu).*

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TIM-BB-01` | Tim (Riztu, Alya, Ara) | Autentikasi & akses halaman utama Web Player | Web Player / Manual | *TBD* | Pengguna berhasil login dan halaman beranda/katalog tampil normal | *TBD* | NOT RUN | *TBD* |
| `TIM-BB-02` | Tim (Riztu) | Alur pencarian lagu hingga pemutaran (Search → Buka → Play) | Web Player / Katalon | 2026-12-23 | Lagu ditemukan, halaman terbuka, dan kontrol pemutar aktif | Sesuai ekspektasi (selesai dijalankan) | PASS | `3_docs/evidence/interface/Riztu/RIZ_UI_01_Lucid_Dreams_Juice_WRLD.png` |
| `TIM-BB-03` | Tim (Alya) | Alur transaksi playlist (Create → Add Track → Verify Refresh → Delete) | Web Player / Katalon | *TBD* | Playlist tersimpan persisten setelah refresh dan terhapus bersih saat cleanup | *TBD* | NOT RUN | *TBD* |
| `TIM-BB-04` | Tim (Ara) | Alur manajemen Library (Save Album → Verify Refresh → Remove Album) | Web Player / Katalon | 2026-12-17 | Album muncul di Your Library setelah refresh dan hilang saat dihapus | Sesuai ekspektasi pada run Katalon `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/Reports/20261217_023107` |
| `TIM-BB-05` | Tim (Ara) | Alur keamanan sesi (Logout → Akses halaman privat Library) | Web Player / Katalon | 2026-12-17 | Sesi berakhir, konten privat tidak tampil, sistem meminta login ulang | Sesuai ekspektasi pada run Katalon `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/UI_04/` |

---

## 2. Skenario Individu — Ara (10 Skenario)

### 2A. Unit Test White-Box (Postman — 5 Skenario)

| ID | PIC | Skenario & Endpoint | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ARA-API-01` | Ara | **Get album valid** (`GET /albums/{albumId}?market={market}`) | Postman | 2026-12-10 | Status `200`, `id` & `uri` sesuai, `artists` & `images` tidak kosong, `total_tracks == tracks.total` | Sesuai ekspektasi | PASS | `3_docs/evidence/api/Ara/API_01/` |
| `ARA-API-02` | Ara | **Get album tracks paginasi** (`GET /albums/{albumId}/tracks?limit=5&offset=0` & `offset=5`) | Postman | 2026-12-10 | Status `200`, maks 5 item/halaman, tidak ada ID duplikat antar halaman, `total` konsisten | Sesuai ekspektasi | PASS | `3_docs/evidence/api/Ara/API_02/ARA-API-02.png` |
| `ARA-API-03` | Ara | **Get album beda market** (`?market=ID` vs `?market=ES`) | Postman | 2026-12-10 | `id` & `name` sama jika tersedia di kedua market; catat `restrictions.reason` jika berbeda | Sesuai ekspektasi | PASS | `3_docs/evidence/api/Ara/API_03/` |
| `ARA-API-04` | Ara | **Get album dengan ID tidak valid** (`GET /albums/invalidAlbumId123`) | Postman | 2026-12-10 | Ditolak dengan status `4xx` dan objek `error`, tidak mengembalikan data album | Sesuai ekspektasi | PASS | `3_docs/evidence/api/Ara/API_04/` |
| `ARA-API-05` | Ara | **Get album tanpa token** (Authorization: `No Auth`) | Postman | 2026-12-10 | Ditolak dengan status `401` dan objek `error`, tidak mengembalikan data album | Sesuai ekspektasi | PASS | `3_docs/evidence/api/Ara/API_05/` |

### 2B. Unit Test Black-Box (Katalon — 5 Skenario)

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ARA-UI-01` | Ara | **Save album ke Your Library** (Search → Buka → Save → Refresh) | Katalon | 2026-12-17 | Album muncul di Your Library dan tetap ada setelah halaman di-refresh | Sesuai ekspektasi pada run `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/UI_01/` |
| `ARA-UI-02` | Ara | **Remove album dari Your Library** (Remove → Refresh → Search ulang) | Katalon | 2026-12-17 | Album hilang dari Your Library setelah refresh, namun tetap ada di katalog search | Sesuai ekspektasi pada run `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/UI_02/` |
| `ARA-UI-03` | Ara | **Follow dan unfollow artist** | Katalon | 2026-12-17 | Status tombol berubah menjadi `Following` lalu kembali ke `Follow` setelah unfollow | Sesuai ekspektasi pada run `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/UI_03/ARA-UI-03_followed(katalon).png` |
| `ARA-UI-04` | Ara | **Logout lalu akses area Library** | Katalon | 2026-12-17 | Tombol `Log in` tampil, konten privat tidak tampil, halaman Library meminta login | Sesuai ekspektasi pada run `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/UI_04/ARA-UI-04_log.png` |
| `ARA-UI-05` | Ara | **Search dan navigasi dengan keyboard** (`Tab` & `Enter`) | Katalon | 2026-12-17 | Hasil search muncul dan minimal satu hasil dapat dibuka hanya dengan keyboard | Sesuai ekspektasi pada run `20261217_023107` | PASS | `3_docs/evidence/interface/Ara/UI_05/ARA-UI-05_log.png` |

---

## 3. Skenario Individu — Riztu (10 Skenario)

### 3A. Unit Test White-Box (Postman — 5 Skenario)

| ID | PIC | Skenario & Endpoint | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZ-API-01` | Riztu | **Search track valid** (`GET /search?q=...&type=track&limit=5`) | Postman | 2026-12-23 | Status `200`, `tracks.items` maks 5 item, punya `id`, `name`, `uri`, `artists` relevan | Sesuai ekspektasi (selesai dijalankan) | PASS | `3_docs/evidence/api/Riztu/` |
| `RIZ-API-02` | Riztu | **Search paginasi limit & offset** (`limit=1,10,5` & `offset=0,5`) | Postman | 2026-12-23 | Jumlah item tidak melebihi limit, tidak ada ID duplikat antara offset 0 dan offset 5 | Sesuai ekspektasi (selesai dijalankan) | PASS | `3_docs/evidence/api/Riztu/` |
| `RIZ-API-03` | Riztu | **Get track dari ID hasil search** (`GET /tracks/{trackId}`) | Postman | 2026-12-23 | Status `200`, `id` & `name` cocok dengan hasil search, `uri` valid `spotify:track:<id>` | Sesuai ekspektasi (selesai dijalankan) | PASS | `3_docs/evidence/api/Riztu/` |
| `RIZ-API-04` | Riztu | **Search dengan batas limit tidak valid** (`limit=11` atau nilai di luar batas API) | Postman | 2026-12-23 | Respons sesuai batas resmi API (catat status aktual; jika ditolak, `4xx` dengan objek `error`) | Sesuai ekspektasi (selesai dijalankan) | PASS | `3_docs/evidence/api/Riztu/` |
| `RIZ-API-05` | Riztu | **Get track dengan ID tidak valid** (`GET /tracks/invalidTrackId123`) | Postman | 2026-12-23 | Ditolak dengan status `4xx` dan objek `error`, tidak ada data track | Sesuai ekspektasi (selesai dijalankan) | PASS | `3_docs/evidence/api/Riztu/` |

### 3B. Unit Test Black-Box (Katalon — 5 Skenario)

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZ-UI-01` | Riztu | **Search lagu, buka, lalu play** | Katalon | 2026-12-23 | Judul & artis sesuai, kontrol berubah ke `Pause`, judul tampil di bar pemutar | Sesuai bukti `RIZ_UI_01_Lucid_Dreams_Juice_WRLD.png` | PASS | `3_docs/evidence/interface/Riztu/RIZ_UI_01_Lucid_Dreams_Juice_WRLD.png` |
| `RIZ-UI-02` | Riztu | **Search artist, buka, putar lagu populer** | Katalon | 2026-12-23 | Nama artist sesuai, daftar populer minimal 1 track, lagu tampil di bar pemutar | Sesuai bukti `RIZ_UI_02_Bon_Jovi_Popular.png` | PASS | `3_docs/evidence/interface/Riztu/RIZ_UI_02_Bon_Jovi_Popular.png` |
| `RIZ-UI-03` | Riztu | **Search album, buka, putar track pertama** | Katalon | 2026-12-23 | Judul album & artis sesuai, daftar track minimal 1 baris, track 1 diputar | Sesuai bukti `RIZ_UI_03_LANY_SOFT_Track_1.png` | PASS | `3_docs/evidence/interface/Riztu/RIZ_UI_03_LANY_SOFT_Track_1.png` |
| `RIZ-UI-04` | Riztu | **Kontrol playback play, pause, next** | Katalon | 2026-12-23 | Label berganti Play/Pause sesuai aksi, klik Next berpindah ke track berikutnya | Sesuai bukti `RIZ_UI_04_LANY_Playback_Control.png` | PASS | `3_docs/evidence/interface/Riztu/RIZ_UI_04_LANY_Playback_Control.png` |
| `RIZ-UI-05` | Riztu | **Search tanpa hasil** (string acak unik) | Katalon | 2026-12-23 | Tidak ada baris track, muncul pesan hasil tidak ditemukan, halaman tidak error | Sesuai bukti `RIZ_UI_05_Search_Tanpa_Hasil.png` | PASS | `3_docs/evidence/interface/Riztu/RIZ_UI_05_Search_Tanpa_Hasil.png` |

---

## 4. Skenario Individu — Alya (10 Skenario)

### 4A. Unit Test White-Box (Postman — 5 Skenario)

| ID | PIC | Skenario & Endpoint | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ALY-API-01` | Alya | **Search artist valid** (`GET /search?q=...&type=artist&limit=5`) | Postman | 2026-12-23 | Status `200`, `artists.items` maks 5 item, `type == artist`, artist yang dicari muncul | Sesuai ekspektasi (Radiohead terverifikasi) | PASS | `3_docs/evidence/api/alya/` |
| `ALY-API-02` | Alya | **Get artist dari ID hasil search** (`GET /artists/{artistId}`) | Postman | 2026-12-23 | Status `200`, `id` & `name` cocok dengan hasil search, `uri` valid `spotify:artist:<id>` | Sesuai ekspektasi | PASS | `3_docs/evidence/api/alya/` |
| `ALY-API-03` | Alya | **Artist's albums dengan filter** (`include_groups=album&limit=5`) | Postman | 2026-12-23 | Status `200`, maks 5 item, `limit=5`, `offset=0`, tiap item `album_type == album` | Sesuai ekspektasi | PASS | `3_docs/evidence/api/alya/` |
| `ALY-API-04` | Alya | **Artist's albums paginasi** (`limit=3&offset=0` & `offset=3`) | Postman | 2026-12-23 | `offset` sesuai request, tidak ada ID duplikat antar halaman, `previous` hal 2 tidak null | Sesuai ekspektasi (Page 1 & Page 2 lulus) | PASS | `3_docs/evidence/api/alya/` |
| `ALY-API-05` | Alya | **Search tanpa parameter wajib `q`** | Postman | 2026-12-23 | Ditolak dengan status `4xx` dan objek `error`, tidak mengembalikan daftar artist | Status `400 Bad Request` | PASS | `3_docs/evidence/api/alya/` |

### 4B. Unit Test Black-Box (Katalon — 5 Skenario)

| ID | PIC | Skenario | Tools | Timestamp | Expected Output | Actual Output | Status | Log / Evidence |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ALY-UI-01` | Alya | **Create playlist** (`[TSI-TEST]-ALYA-<tanggal>`) | Katalon | *TBD* | Playlist muncul di Your Library dengan nama tersebut dan daftar track kosong | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-02` | Alya | **Add satu track dan verify setelah refresh** | Katalon | *TBD* | Lagu tampil di playlist dan tetap ada setelah halaman di-refresh (persistensi) | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-03` | Alya | **Add track kedua dan hitung isi** | Katalon | *TBD* | Playlist berisi tepat 2 track dengan judul sesuai, tetap sama setelah refresh | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-04` | Alya | **Rename playlist** (`...-rev`) | Katalon | *TBD* | Nama baru tampil di playlist & Your Library setelah refresh, isi track tetap | *TBD* | NOT RUN | *TBD* |
| `ALY-UI-05` | Alya | **Remove track lalu hapus playlist (cleanup)** | Katalon | *TBD* | Track terhapus setelah refresh; setelah delete, playlist hilang dari Your Library | *TBD* | NOT RUN | *TBD* |
