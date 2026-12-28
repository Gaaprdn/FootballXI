# FM27 Mobile — Native Android Football Manager

Game Football Manager berbasis **Native Android (Kotlin + Jetpack Compose + Material 3)** yang siap di-build otomatis menjadi APK melalui **GitHub Actions**.

## Fitur Utama

1. **6 Liga Realistis (3 Negara × Divisi 1 & 2)**
   - **Inggris**: Premier League (20 klub) & EFL Championship (24 klub)
   - **Spanyol**: La Liga EA Sports (20 klub) & La Liga Hypermotion (22 klub)
   - **Italia**: Serie A Enilive (20 klub) & Serie BKT (20 klub)
   - Total **126 klub** dengan nama stadion, budget realistis, pemain bintang nyata, dan 25 Free Agents.

2. **Engine Pertandingan 2D Interaktif**
   - Visualisasi lapangan 2D dengan pergerakan titik pemain & bola secara live.
   - Komentator Bahasa Indonesia real-time (gol, assist, peluang, save, kartu kuning/merah).
   - Statistik live (Penguasaan bola, Tembakan, On Target, Sudut).
   - Kontrol kecepatan (`⏸`, `1×`, `2×`, `4×`, `Skip`), pergantian pemain live (maks 5 sub), ubah mentalitas, dan teriakan pinggir lapangan (*touchline shouts*).

3. **Klasemen, Promosi/Degradasi, Top Skor & Statistik**
   - Klasemen lengkap (M, M-S-K, SG, Poin) dengan penanda zona Juara, Promosi, & Degradasi.
   - Tab **Top Skor (Golden Boot)**, **Top Assist**, **Clean Sheet**, dan **Jadwal** per liga.
   - Sistem **Promosi & Degradasi otomatis** Divisi 1 ↔ Divisi 2 setiap akhir musim.

4. **Riwayat & Rekor Sepanjang Masa (Sejak Musim 1)**
   - Arsip **Daftar Juara** & Runner-up setiap liga per musim.
   - Arsip **Riwayat Top Skor (Golden Boot)**, **Top Assist**, **Golden Glove**, dan **Klub Promosi/Degradasi**.
   - **Rekor Sepanjang Masa**: Poin tertinggi semusim, Gol terbanyak semusim, Top Skor sepanjang masa (live), dan Transfer termahal.
   - **Profil & Lemari Trofi Manajer**.

5. **Transfer, Scouting & Kontrak**
   - Pencarian pemain di seluruh 6 liga + **Free Agent** + filter posisi + **Shortlist**.
   - Laporan scout, negosiasi tawaran transfer, jual pemain, perpanjang kontrak, dan riwayat transfer.

6. **Taktik, Latihan, Akademi Muda & Keuangan**
   - Editor formasi 2D interaktif (`4-3-3`, `4-2-3-1`, `4-4-2`, `3-5-2`, `5-3-2`), mentalitas, pressing, dan gaya operan.
   - Fokus latihan mingguan & **Youth Intake** (2 wonderkid baru usia 17 tahun setiap musim baru).
   - Kas klub, tiket pertandingan, sponsor bulanan, catatan keuangan, dan kepercayaan *board*.
   - **Auto Save / Load** otomatis ke penyimpanan internal perangkat.

## Cara Build APK di GitHub Actions

Repository ini sudah dilengkapi workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml):

1. Push seluruh project ini ke repository GitHub kamu (`main` atau `master`).
2. Buka tab **Actions** di GitHub → pilih workflow **Build Android APK**.
3. Setelah proses build selesai (ikon centang hijau), buka run tersebut dan unduh artifact **`FM27-Mobile-debug-apk`** (`app-debug.apk`).
4. Install `app-debug.apk` di HP Android kamu.
