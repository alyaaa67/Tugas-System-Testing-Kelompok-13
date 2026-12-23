# Weekly Progress Report — System Testing (Kelompok 13)
**Aplikasi Target:** Spotify Web Player & Spotify Web API  
**Modul Pengujian:** Album & Tracks (Ara), Artist & Albums (Alya), Search & Track (Riztu)

---

## 1. Progres Ara (Fahira Nazwa Subandi)

### A. White-box API Testing (Postman) — Status: SELESAI (100%)
- **Collection:** `TSI-K13-ARA-API` (`2_src/Postman_API/TSI-K13-ARA-API.postman_collection.json`)
- **Bukti Eksekusi:** `2_src/Postman_API/ARA-API-Runner-Report.pdf` & `3_docs/evidence/api/Ara/`
- **Timestamp Eksekusi (Collection Runner):** 10 Desember 2026, 17:34:13 WIB (05:34:13 PM)
- **Ringkasan Runner:** 5 Requests | 11/11 Assertions PASSED | 0 Failed | Total Duration: 4s 707ms

| ID Skenario | Nama Skenario | Endpoint & Method | Expected Output | Actual Output | Timestamp | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `ARA-API-01` | Get album valid | `GET {{baseUrl}}/albums/{{albumId}}?market={{market}}` | Status `200 OK`; `id` & `uri` album sesuai; field `name`, `artists`, `images`, dan `tracks` tidak kosong | Status `200 OK` (2137 ms); 3/3 assertions `PASS` | 10 Des 2026, 17:34:13 WIB | **PASS** |
| `ARA-API-02` | Get album tracks pagination | `GET {{baseUrl}}/albums/{{albumId}}/tracks?market={{market}}&limit=5&offset=5` | Status `200 OK`; `limit=5`, `offset=5`, jumlah `items=5`, `total=12`, `previous` & `next` tidak null | Status `200 OK` (398 ms); 2/2 assertions `PASS` | 10 Des 2026, 17:34:13 WIB | **PASS** |
| `ARA-API-03` | Get album different market | `GET {{baseUrl}}/albums/{{albumId}}?market=ES` | Status `200 OK`; `id` sesuai; `href` memuat `market=ES`; `is_playable` bertipe boolean | Status `200 OK` (362 ms); 2/2 assertions `PASS` | 10 Des 2026, 17:34:13 WIB | **PASS** |
| `ARA-API-04` | Get album invalid ID | `GET {{baseUrl}}/albums/invalidAlbumId123?market={{market}}` | Status `400 Bad Request` / `404 Not Found`; response memiliki objek `error.message` | Status `400 Bad Request` (646 ms); 2/2 assertions `PASS` | 10 Des 2026, 17:34:13 WIB | **PASS** |
| `ARA-API-05` | Get album without token | `GET {{baseUrl}}/albums/{{albumId}}?market={{market}}` (No Auth) | Status `401 Unauthorized`; response memiliki `error.status = 401` dan `error.message` | Status `401 Unauthorized` (423 ms); 2/2 assertions `PASS` | 10 Des 2026, 17:34:13 WIB | **PASS** |

### B. Black-box UI Automation Testing (Katalon Studio) — Status: BERIKUTNYA
- **Target:** Pengujian antarmuka halaman Album & Daftar Lagu pada Spotify Web Player (`ARA-UI-01` s.d. `ARA-UI-05`).
- **Rencana Langkah:** Pembuatan *Test Cases*, *Object Repository*, dan eksekusi *Test Suite* di `2_src/Katalon_Project/`.

---

## 2. Progres Alya
### A. White-box API Testing (Postman) — Status: SELESAI (100%)
* **Collection:** `TSI-K13-ALYA-API` (`2_src/Postman_API/TSI-K13-ALYA-API.postman_collection.json`)
* **Bukti Eksekusi:** `3_docs/evidence/api/alya/`
* **Timestamp Eksekusi (Saved Response):** 23 Desember 2026, 01:05:13 – 01:07:22 WIB (22 Dec 2026, 18:05:13 – 18:07:22 GMT)
* **Ringkasan:** 6 Requests (termasuk pagination 04a & 04b) | Semua Assertions PASSED | 0 Failed

| ID Skenario | Nama Skenario | Endpoint & Method | Expected Output | Actual Output | Timestamp | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **ALY-API-01** | Search artist | `GET {{baseUrl}}/search?q={{artistQuery}}&type=artist&market={{market}}&limit=5` | Status `200 OK`; `artists.items` array maksimal 5 item; tiap item punya `id`, `name`, `uri`, `type='artist'`; artist Radiohead ditemukan | Status `200 OK`; `items` = 5 item (total 123); Radiohead ditemukan dengan ID `4Z8W4fKeB5YxbusRsdQVPb` | 23 Des 2026, 01:05:13 WIB | **PASS** |
| **ALY-API-02** | Get artist dari ID hasil search | `GET {{baseUrl}}/artists/{{artistId}}` | Status `200 OK`; `id` & `name` sesuai hasil search; `type='artist'`; `uri` sesuai format | Status `200 OK`; `name` = `Radiohead`, `id` = `4Z8W4fKeB5YxbusRsdQVPb`, `uri` = `spotify:artist:4Z8W4fKeB5YxbusRsdQVPb` | 23 Des 2026, 01:05:29 WIB | **PASS** |
| **ALY-API-03** | Artist's albums dengan filter | `GET {{baseUrl}}/artists/{{artistId}}/albums?include_groups=album&market={{market}}&limit=5` | Status `200 OK`; `limit=5`, `offset=0`, maksimal 5 item dengan `album_type='album'` | Status `200 OK`; `total` = 15, `returned` = 5 album (semua `album_type='album'`), album pertama *Hail to the Thief (Live Recordings 2003-2009)* | 23 Des 2026, 01:06:43 WIB | **PASS** |
| **ALY-API-04a** | Artist's albums paginasi (Page 1 - offset 0) | `GET {{baseUrl}}/artists/{{artistId}}/albums?include_groups=album&market={{market}}&limit=3&offset=0` | Status `200 OK`; `offset=0`, `limit=3`, maksimal 3 item | Status `200 OK`; `offset=0`, `limit=3`, `total=15`, `next` tidak null; IDs: `5BLr...`, `6ofE...`, `0tzf...` | 23 Des 2026, 01:06:56 WIB | **PASS** |
| **ALY-API-04b** | Artist's albums paginasi (Page 2 - offset 3) | `GET {{baseUrl}}/artists/{{artistId}}/albums?include_groups=album&market={{market}}&limit=3&offset=3` | Status `200 OK`; `offset=3`, `previous` tidak null, tidak ada ID duplikat dengan Page 1 | Status `200 OK`; `offset=3`, `previous` tidak null, 0 duplikat; IDs: `2ix8...`, `566o...`, `3P17...` | 23 Des 2026, 01:07:09 WIB | **PASS** |
| **ALY-API-05** | Search tanpa parameter wajib `q` | `GET {{baseUrl}}/search?type=artist&market={{market}}` | Ditolak status `4xx` (`400 Bad Request`); body berisi objek `error` (`status`, `message`) tanpa daftar artist | Status `400 Bad Request`; `error.status` = 400, `error.message` = `"No search query"` | 23 Des 2026, 01:07:22 WIB | **PASS** |

### B. Black-box UI Automation Testing (Katalon Studio) — Status: BERIKUTNYA
* **Target:** Pengujian antarmuka fitur Playlist pada Spotify Web Player (`ALY-UI-01` s.d. `ALY-UI-05`).
* **Rencana Langkah:** Penyelesaian script dan eksekusi Test Suite di `2_src/Katalon_Project/TSI-K13-ALYA-UI/`.

---

## 3. Progres Riztu
#### A. White-box API Testing (Postman) — Status: SELESAI (100%)

- **Collection:** `TSI-K13-RIZTU-API` (`2_src/Postman_API/TSI-K13-RIZTU-API.postman_collection.json`)
- **Bukti Eksekusi:** `2_src/Postman_API/RIZTU-API-RUNNER-REPORT-01.png`, `2_src/Postman_API/RIZTU-API-RUNNER-REPORT-02.png`
- **Timestamp Eksekusi (Collection Runner):** 23 Desember 2026, 01:14:00 WIB
- **Ringkasan Runner:** 19/19 Assertions PASSED | 0 Failed | 0 Errors | Total Duration: 8s 347ms

| ID Skenario | Nama Skenario | Endpoint & Method | Expected Output | Actual Output | Timestamp | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZTU-API-01` | Search track valid | `GET {{baseUrl}}/search?q={{query}}&type=track&market={{market}}` | Status `200 OK`; objek `tracks.items` tidak kosong | Sesuai hasil runner (`19/19` lulus) | 23 Des 2026, 01:14 WIB | PASS |
| `RIZTU-API-02` | Pagination / search | `GET {{baseUrl}}/search?...` | Status `200 OK`; `limit` & `offset` sesuai | Sesuai hasil runner (`19/19` lulus) | 23 Des 2026, 01:14 WIB | PASS |
| `RIZTU-API-03` | Get track valid | `GET {{baseUrl}}/tracks/{id}?market=ID` | Status `200 OK`; detail track sesuai | `200 OK` (328 ms) | 23 Des 2026, 01:14 WIB | PASS |
| `RIZTU-API-04` | Search / limit check | `GET {{baseUrl}}/search?...` | Status `200` atau `400`; struktur sesuai | `200 OK` (729 ms) | 23 Des 2026, 01:14 WIB | PASS |
| `RIZTU-API-05` | Get track invalid ID | `GET {{baseUrl}}/tracks/invalidTrackId123?market=ID` | Status `400` atau `404`; objek error | `400 Bad Request` (389 ms) | 23 Des 2026, 01:14 WIB | PASS |

### B. Black-box UI Testing (Katalon Studio) — Status: SELESAI (5/5 Skenario)

- **Project:** `TSI-K13-RIZTU-UI` (`2_src/Katalon_Project/TSI-K13-RIZTU-UI` / sumber lokal `C:\katalonn neww\TSI-K13-RIZTU-UI`)
- **Bukti Eksekusi:** `3_docs/evidence/interface/Riztu/` (`RIZ_UI_01_Lucid_Dreams_Juice_WRLD.png`, `RIZ_UI_02_Bon_Jovi_Popular.png`, `RIZ_UI_03_LANY_SOFT_Track_1.png`, `RIZ_UI_04_LANY_Playback_Control.png`, `RIZ_UI_05_Search_Tanpa_Hasil.png`)
- **Tanggal Eksekusi:** 23 Desember 2026 WIB
- **Ringkasan Eksekusi:** 5/5 Skenario dijalankan & diverifikasi via Katalon Studio (`RIZ-UI-01` s.d. `RIZ-UI-05`)

| ID Skenario | Nama Skenario | Aksi / Target Uji | Expected Output | Actual Output | Timestamp | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZ-UI-01` | Search lagu | Cari & buka *Lucid Dreams — Juice WRLD* di Spotify | Hasil lagu tampil & dapat diakses | Sesuai bukti `RIZ_UI_01_Lucid_Dreams_Juice_WRLD.png` | 23 Des 2026 WIB | PASS |
| `RIZ-UI-02` | Play artist populer | Cari & buka profil/lagu populer *Bon Jovi* | Halaman artis & daftar lagu tampil | Sesuai bukti `RIZ_UI_02_Bon_Jovi_Popular.png` | 23 Des 2026 WIB | PASS |
| `RIZ-UI-03` | Play album track pertama | Buka *LANY — SOFT* & putar track pertama | Album terbuka & track 1 mulai diputar | Sesuai bukti `RIZ_UI_03_LANY_SOFT_Track_1.png` | 23 Des 2026 WIB | PASS |
| `RIZ-UI-04` | Playback control | *LANY*: play random → pause → play → next | Kontrol *player* merespons & pindah track | Sesuai bukti `RIZ_UI_04_LANY_Playback_Control.png` | 23 Des 2026 WIB | PASS |
| `RIZ-UI-05` | Search tanpa hasil | Ketik string acak di kolom search + `Enter` | Tampil hasil kosong / tidak ditemukan | Sesuai bukti `RIZ_UI_05_Search_Tanpa_Hasil.png` | 23 Des 2026 WIB | PASS |
