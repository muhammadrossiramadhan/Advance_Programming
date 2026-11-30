# Dokumentasi Role 3: System Analyst & Data Engineer

Dokumen ini merangkum seluruh rancangan data ruas jalan, logika ambang batas kepadatan, perhitungan rasio, skenario pengujian, serta pengelolaan struktur data `LinkedList` pada class `RiwayatPesan`.

---

## 1. Dummy Data Jaringan Jalan (`DataRuasJalan.java`)

### A. Daftar Perempatan (Node / Simpul Graf)
| Kode | Nama Jalan / Lokasi | Peran pada Simulasi |
| :---: | :--- | :--- |
| **A** | Jl. Merdeka | Titik Asal (Start) |
| **B** | Jl. Basuki Rahmat | Simpul Percabangan Utama |
| **C** | Jl. Kawi | Simpul Jalur Tengah / Atas |
| **D** | Jl. Ijen | Titik Tujuan (Finish) |
| **E** | Jl. Semeru | Simpul Jalur Alternatif Bawah |

### B. Daftar Ruas Jalan (Edge / Sisi Terarah)
| Kode Jalur | Asal → Tujuan | Waktu Tempuh Normal (menit) | Kapasitas Maksimal (kendaraan) | Kondisi Awal Default |
| :---: | :---: | :---: | :---: | :---: |
| **A-B** | A → B | 3.0 | 100 | 20 kendaraan (`LANCAR`) |
| **B-C** | B → C | 4.0 | 100 | 20 kendaraan (`LANCAR`) |
| **C-D** | C → D | 2.0 | 100 | 20 kendaraan (`LANCAR`) |
| **B-E** | B → E | 5.0 | 100 | 20 kendaraan (`LANCAR`) |
| **E-D** | E → D | 4.0 | 100 | 20 kendaraan (`LANCAR`) |
| **A-C** | A → C | 11.0 | 100 | 20 kendaraan (`LANCAR`) |

### C. 3 Rute Kandidat Utama (`A → D`)
1. **Rute Utama (Tengah):** `A → B → C → D` (waktu normal = `3 + 4 + 2 = 9.0`)
2. **Rute Alternatif Bawah:** `A → B → E → D` (waktu normal = `3 + 5 + 4 = 12.0`)
3. **Rute Alternatif Atas:** `A → C → D` (waktu normal = `11 + 2 = 13.0`)

---

## 2. Logika Batas Kepadatan & Rumus Rasio (`AnalisisKepadatan.java`, `Jalur.java`, `KondisiJalan.java`)

### A. Rumus Rasio Kepadatan
$$\text{Rasio Kepadatan} = \frac{\text{Jumlah Kendaraan}}{\text{Kapasitas Maksimal}}$$

$$\text{Persentase Kepadatan} = \text{Rasio Kepadatan} \times 100\%$$

### B. Tabel Ambang Batas Kepadatan & Faktor Pengali
| Status (`KondisiJalan`) | Rentang Rasio | Rentang Kendaraan (Kapasitas 100) | Faktor `pengaliMacet` | Warna Rambu | Dampak ke Keputusan Rute |
| :---: | :---: | :---: | :---: | :---: | :--- |
| **LANCAR** | `< 0.50` | `0 – 49` | `1.0x` | Hijau | Rute utama tetap dipilih |
| **RAMAI** | `0.50 – 0.74` | `50 – 74` | `1.5x` | Kuning | Waspada; tetap di rute utama jika total bobot masih terkecil |
| **PADAT** | `0.75 – 0.99` | `75 – 99` | `2.0x` | Oranye | Bobot meningkat tajam; mulai dialihkan ke rute alternatif |
| **MACET** | `>= 1.00` | `>= 100` | `3.0x` | Merah | Penalti maksimal; wajib alihkan ke rute alternatif |

### C. Rumus Bobot Efektif (Mode Jalur Tercepat)
$$\text{Bobot Efektif} = \text{Waktu Normal} \times \text{pengaliMacet}$$

---

## 3. Simulasi Perhitungan Skenario Uji (Mode Tercepat `A → D`)

| Skenario Uji | Input Kendaraan | Rasio & Status | Bobot `A→B→C→D` | Bobot `A→B→E→D` | Bobot `A→C→D` | Rute Terpilih Dijkstra |
| :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **1. Semua Lancar** | Semua = `20` | `20%` (`LANCAR`, `1.0x`) | **9.0** | 12.0 | 13.0 | `A → B → C → D` |
| **2. B-C Ramai** | `B-C = 60` | `60%` (`RAMAI`, `1.5x`) | **11.0** (`3 + 6 + 2`) | 12.0 | 13.0 | `A → B → C → D` |
| **3. B-C Padat** | `B-C = 85` | `85%` (`PADAT`, `2.0x`) | 13.0 (`3 + 8 + 2`) | **12.0** | 13.0 | `A → B → E → D` (Dialihkan) |
| **4. B-C Macet** | `B-C = 120` | `120%` (`MACET`, `3.0x`) | 17.0 (`3 + 12 + 2`) | **12.0** | 13.0 | `A → B → E → D` (Dialihkan) |
| **5. A-B Macet** | `A-B = 120` | `120%` (`MACET`, `3.0x`) | 15.0 (`9 + 4 + 2`) | 18.0 (`9 + 5 + 4`) | **13.0** | `A → C → D` (Jalur Atas) |
| **6. Jam Sibuk** | `A-B=65, B-C=115, C-D=80` | Campuran | 20.5 (`4.5 + 12 + 4`) | **13.5** (`4.5 + 5 + 4`) | 15.0 (`11 + 4`) | `A → B → E → D` |
| **7. Validasi Negatif** | `B-C = -50` | Tidak Valid | — | — | — | Melempar `DataTidakValidException` |

---

## 4. Pengelolaan Class `RiwayatPesan` (`LinkedList`)

Class [RiwayatPesan.java](src/model/RiwayatPesan.java) menyimpan log perubahan pesan papan rambu secara kronologis menggunakan `java.util.LinkedList<PesanRambu>`:

- **Kenapa `LinkedList`?**
  - Penambahan catatan terbaru di posisi paling depan (`addFirst()`) berjalan dalam waktu konstan **`O(1)`**, tanpa menggeser elemen lain seperti pada `ArrayList`.
  - Penghapusan catatan paling lama saat melebihi batas maksimal (default `200` catatan) menggunakan `removeLast()` juga berjalan dalam **`O(1)`**.
- **Fitur Utama di `RiwayatPesan`:**
  - `catat(PesanRambu pesan)`: Menambahkan entri baru ke depan list dan menjaga batas maksimal.
  - `getDaftarRiwayat()`: Mengembalikan salinan `LinkedList` agar enkapsulasi internal aman.
  - `getRiwayatTerbaru()` / `getRiwayatTerlama()`: Mengakses ujung depan (`peekFirst()`) dan ujung belakang (`peekLast()`).
  - `hapusRiwayatTerlama()`: Menghapus entri paling lama (`pollLast()`).
  - `cariBerdasarkanJalur(String kodeJalur)` & `cariBerdasarkanUrgensi(String tingkatUrgensi)`: Memfilter riwayat berdasarkan ruas jalan atau tingkat urgensi.
  - `getStatistikUrgensi()`: Menghitung jumlah kejadian per tingkat urgensi untuk keperluan laporan dan evaluasi.
  - `formatSemuaCatatan()`: Menyusun teks log kronologis yang ditampilkan di antarmuka.
