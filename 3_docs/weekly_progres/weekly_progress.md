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
### A. White-box API Testing (Postman) — Status: SELESAI (100%)
- **Collection:** `TSI-K13-RIZTU-API` (`2_src/Postman_API/TSI-K13-RIZTU-API.postman_collection.json`)
- **Bukti Eksekusi:** `2_src/Postman_API/RIZTU-API-Runner-Report.pdf` & `3_docs/evidence/api/Riztu/`
- **Timestamp Eksekusi (Collection Runner):** [Tanggal] Desember 2026, [Jam:Menit:Detik] WIB
- **Ringkasan Runner:** 5 Requests | [X/X] Assertions PASSED | 0 Failed | Total Duration: [Xs Xms]

| ID Skenario | Nama Skenario | Endpoint & Method | Expected Output | Actual Output | Timestamp | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `RIZTU-API-01` | Search track valid | `GET {{baseUrl}}/search?q={{query}}&type=track&market={{market}}` | Status `200 OK`; objek `tracks.items` tidak kosong dan memuat data lagu | Status `200 OK` ([xxx] ms); [x/x] assertions `PASS` | [Tanggal] Des 2026, [Jam] WIB | **PASS** |
| `RIZTU-API-02` | Search track with pagination | `GET {{baseUrl}}/search?q={{query}}&type=track&limit=5&offset=0` | Status `200 OK`; `limit=5`, `offset=0`, jumlah `items=5` | Status `200 OK` ([xxx] ms); [x/x] assertions `PASS` | [Tanggal] Des 2026, [Jam] WIB | **PASS** |
| `RIZTU-API-03` | Get track by valid ID | `GET {{baseUrl}}/tracks/{{trackId}}?market={{market}}` | Status `200 OK`; `id` & `uri` track sesuai; field `name`, `album`, `artists` tidak kosong | Status `200 OK` ([xxx] ms); [x/x] assertions `PASS` | [Tanggal] Des 2026, [Jam] WIB | **PASS** |
| `RIZTU-API-04` | Get track with invalid ID | `GET {{baseUrl}}/tracks/invalidTrackId123?market={{market}}` | Status `400 Bad Request` / `404 Not Found`; response memuat objek `error.message` | Status `400 Bad Request` ([xxx] ms); [x/x] assertions `PASS` | [Tanggal] Des 2026, [Jam] WIB | **PASS** |
| `RIZTU-API-05` | Get track without token | `GET {{baseUrl}}/tracks/{{trackId}}?market={{market}}` (No Auth) | Status `401 Unauthorized`; response memiliki `error.status = 401` dan `error.message` | Status `401 Unauthorized` ([xxx] ms); [x/x] assertions `PASS` | [Tanggal] Des 2026, [Jam] WIB | **PASS** |

### B. Black-box UI Automation Testing (Katalon Studio) — Status: BERIKUTNYA
- **Target:** Pengujian antarmuka fitur Search & Detail Track pada Spotify Web Player (`RIZTU-UI-01` s.d. `RIZTU-UI-05`).
- **Rencana Langkah:** Pembuatan *Test Cases*, *Object Repository*, dan eksekusi *Test Suite* di `2_src/Katalon_Project/`.
