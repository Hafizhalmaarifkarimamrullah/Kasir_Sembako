# Plan Proyek Aplikasi Kasir Toko Sembako Android

## 1. Nama Proyek

**Aplikasi Kasir Toko Sembako**

Aplikasi ini dibuat untuk membantu pemilik atau pegawai toko sembako dalam mengelola barang, melakukan transaksi penjualan, mencetak struk, melihat riwayat transaksi, serta memantau keuangan dan keuntungan toko berdasarkan periode tertentu.

---

## 2. Tujuan Aplikasi

Tujuan utama aplikasi ini adalah membuat proses kasir toko sembako menjadi lebih cepat, rapi, dan mudah dipantau.

Aplikasi ini membantu pengguna untuk:

1. Login dan logout dengan akun pengguna.
2. Mengelola data barang toko.
3. Menambahkan barang lengkap dengan harga modal dan harga jual.
4. Menghitung potensi keuntungan dari setiap barang.
5. Melakukan transaksi penjualan melalui menu kasir.
6. Mencari barang berdasarkan ID atau nama barang.
7. Menghitung total belanja dan uang kembalian.
8. Menyimpan setiap transaksi.
9. Melihat riwayat transaksi.
10. Melihat laporan keuangan harian, mingguan, bulanan, dan tahunan.
11. Membuat struk transaksi.
12. Mengekspor struk transaksi ke PDF.
13. Mengelola data supplier atau pemasok barang.
14. Mencatat pembelian stok dari supplier.
15. Menambah stok otomatis dari transaksi pembelian stok.
16. Mencatat hutang pelanggan.
17. Memberikan diskon transaksi.
18. Melihat grafik laporan penjualan dan keuntungan.
19. Melakukan backup dan restore database lokal.
20. Membatalkan (Void) transaksi jika terjadi kesalahan input (stok kembali otomatis).
21. Menambahkan foto/gambar pada setiap produk.

---

## 3. Target Pengguna

Aplikasi ini ditujukan untuk:

1. Pemilik toko sembako.
2. Pegawai kasir.
3. Pengelola stok barang.
4. Usaha kecil yang membutuhkan aplikasi kasir sederhana.

---

## 4. Platform Aplikasi

Aplikasi dibuat menggunakan Android Studio dan berjalan pada perangkat Android.

Rekomendasi teknologi:

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | XML Layout atau Jetpack Compose |
| Database Lokal | Room Database |
| Arsitektur | MVVM |
| Penyimpanan Sesi Login | SharedPreferences atau DataStore |
| Export PDF | Android PdfDocument |
| Grafik Laporan | MPAndroidChart atau custom Canvas |
| Backup Lokal | Export dan restore file database Room |
| Mode Aplikasi | Offline tanpa server |
| Jumlah User | Satu user lokal |
| Minimum SDK | Android 8.0 atau API 26 |

---

## 5. Fitur Utama

### 5.1 Login

Fitur login digunakan agar hanya pengguna yang memiliki akun yang dapat masuk ke aplikasi.

Fitur yang dibutuhkan:

1. Input username atau email.
2. Input password.
3. Validasi data login.
4. Simpan status login.
5. Arahkan pengguna ke dashboard setelah login berhasil.
6. Tampilkan pesan error jika login gagal.

Alur login:

1. Pengguna membuka aplikasi.
2. Sistem menampilkan halaman login.
3. Pengguna mengisi username dan password.
4. Sistem mengecek data pengguna.
5. Jika benar, pengguna masuk ke dashboard.
6. Jika salah, sistem menampilkan pesan gagal login.

---

### 5.2 Logout

Fitur logout digunakan untuk keluar dari akun yang sedang aktif.

Fitur yang dibutuhkan:

1. Tombol logout.
2. Konfirmasi sebelum keluar.
3. Hapus sesi login.
4. Arahkan kembali ke halaman login.

---

### 5.3 Dashboard

Dashboard muncul setelah pengguna berhasil login.

Isi dashboard:

1. Ucapan selamat datang.
2. Jumlah transaksi hari ini.
3. Total uang dari transaksi hari ini.
4. Total keuntungan hari ini.
5. Shortcut ke menu kasir.
6. Shortcut ke manajemen barang.
7. Shortcut ke riwayat transaksi.
8. Shortcut ke laporan keuangan.

Contoh informasi dashboard:

```text
Selamat datang, Admin

Transaksi Hari Ini: 15
Total Penjualan Hari Ini: Rp 2.500.000
Keuntungan Hari Ini: Rp 450.000
```

Rumus data dashboard:

```text
Jumlah Transaksi Hari Ini = jumlah transaksi dengan tanggal hari ini

Total Penjualan Hari Ini = total semua transaksi hari ini

Keuntungan Hari Ini = total harga jual barang terjual - total harga modal barang terjual
```

---

## 6. Manajemen Barang

Fitur ini digunakan untuk mengelola data barang yang dijual di toko.

### 6.1 Data Barang

Setiap barang memiliki data:

| Field | Keterangan |
|---|---|
| ID Barang | Kode unik barang |
| Gambar Barang | Foto produk (Path file gambar) |
| Nama Barang | Nama produk |
| Stok | Jumlah barang tersedia |
| Satuan | Contoh: pcs, kg, liter, bungkus, dus |
| Harga Modal Satuan | Harga beli per satuan |
| Harga Jual Satuan | Harga jual per satuan |
| Keuntungan Satuan | Harga jual dikurangi harga modal |
| Tanggal Dibuat | Waktu barang ditambahkan |
| Tanggal Diubah | Waktu barang terakhir diedit |

### 6.2 Tambah Barang

Pengguna dapat menambahkan barang baru.

Input yang dibutuhkan:

1. ID barang.
2. Nama barang.
3. Foto barang (Ambil dari galeri atau kamera).
4. Stok awal.
5. Satuan.
6. Harga modal satuan.
7. Harga jual satuan.

Setelah data dimasukkan, sistem otomatis menghitung keuntungan satuan.

Rumus:

```text
Keuntungan Satuan = Harga Jual Satuan - Harga Modal Satuan
```

---

### 6.3 Edit Barang

Pengguna dapat mengubah data barang termasuk memperbarui foto produk.

---

### 6.4 Hapus Barang

Pengguna dapat menghapus barang dari daftar. Menggunakan soft delete (`isDeleted = true`) agar riwayat transaksi tetap konsisten.

---

## 7. Menu Kasir

### 7.1 Cari Barang & Visual
Menampilkan gambar barang di hasil pencarian untuk memudahkan identifikasi produk secara visual.

### 7.2 Kelola Keranjang
Sebelum disimpan, kasir dapat menambah, mengurangi qty, atau menghapus item dari keranjang jika terjadi salah input.

---

## 8. Struk Transaksi
Struk transaksi digunakan sebagai bukti pembayaran yang bisa ditampilkan, disimpan, atau dicetak ulang.

Fitur yang dibutuhkan:

1. Menampilkan nomor transaksi, tanggal, nama kasir, dan nama pelanggan jika ada.
2. Menampilkan daftar barang, jumlah beli, harga satuan, dan subtotal.
3. Menampilkan total belanja, diskon, pembayaran, dan kembalian.
4. Menyediakan preview struk sebelum disimpan atau dicetak.
5. Mengekspor struk ke PDF.
6. Menyediakan fitur cetak ulang struk dari riwayat transaksi.

---

## 9. Laporan Keuangan

Fitur laporan keuangan digunakan untuk memantau performa toko berdasarkan periode tertentu.

Fitur yang dibutuhkan:

1. Filter laporan harian, mingguan, bulanan, dan tahunan.
2. Menampilkan total penjualan, total modal, dan total keuntungan.
3. Menampilkan jumlah transaksi dalam periode tertentu.
4. Menyajikan grafik penjualan dan keuntungan.

---

## 10. Riwayat Transaksi

Fitur tambahan:

1. Cari transaksi berdasarkan nomor transaksi.
2. Filter transaksi berdasarkan tanggal.
3. Lihat detail transaksi.
4. Cetak ulang atau export ulang struk ke PDF.
5. **Fitur Batal (Void) Transaksi**: Jika transaksi salah input, kasir dapat membatalkannya. Sistem akan menandai transaksi sebagai "Dibatalkan" dan mengembalikan stok barang ke jumlah semula secara otomatis.

---

## 11. Backup dan Restore Database

Fitur ini digunakan untuk menjaga keamanan data aplikasi di penyimpanan lokal.

Fitur yang dibutuhkan:

1. Membuat backup file database Room.
2. Mengembalikan data dari file backup.
3. Menyimpan file backup ke penyimpanan perangkat.
4. Menampilkan pesan berhasil atau gagal saat proses backup dan restore.

---

## 12. Void Transaksi

Fitur void digunakan ketika transaksi yang sudah disimpan ternyata salah input.

Fitur yang dibutuhkan:

1. Menandai transaksi sebagai `isVoided = true`.
2. Mencatat waktu pembatalan pada `voidedAt`.
3. Mengembalikan stok barang ke jumlah semula secara otomatis.
4. Mencegah transaksi yang sudah dibatalkan untuk divoiding ulang.

---

## 13. Struktur Menu Aplikasi

```text
Login
└── Dashboard
    ├── Kasir
    │   ├── Cari Barang (dengan Foto)
    │   ├── Keranjang (Edit/Hapus Item)
    │   ├── Diskon
    │   ├── Pembayaran Tunai
    │   ├── Pembayaran Hutang
    │   └── Struk Transaksi
    │
    ├── Manajemen Barang
    │   ├── Daftar Barang (Thumbnail Foto)
    │   ├── Tambah Barang (Upload Foto)
    │   ├── Edit Barang
    │   └── Detail Barang
    │
    ├── ... (Menu Lainnya)
    │
    ├── Riwayat Transaksi
    │   ├── Daftar Transaksi
    │   ├── Detail Transaksi
    │   └── Batal/Void Transaksi
    │
    └── ...
```

---

## 14. Rancangan Database

### 14.1 Tabel Barang (Updated)

```text
products
- id: Int
- productCode: String
- imagePath: String? (Lokasi file foto)
- name: String
- stock: Int
- unit: String
- costPrice: Double
- sellingPrice: Double
- profitPerUnit: Double
- isDeleted: Boolean
- createdAt: Long
- updatedAt: Long
```

### 14.2 Tabel Detail Transaksi

```text
transaction_items
- id: Int
- transactionId: Int
- productId: Int
- productCode: String
- productName: String
- quantity: Int
- unitPrice: Double
- subtotal: Double
```

### 14.3 Tabel Supplier

```text
suppliers
- id: Int
- supplierCode: String
- name: String
- phone: String?
- address: String?
- createdAt: Long
- updatedAt: Long
```

### 14.4 Tabel Pembelian Stok

```text
purchase_transactions
- id: Int
- purchaseCode: String
- supplierId: Int?
- purchaseDate: Long
- totalCost: Double
- notes: String?
- createdAt: Long
- updatedAt: Long
```

### 14.5 Tabel Hutang Pelanggan

```text
customer_debts
- id: Int
- debtCode: String
- customerName: String
- transactionId: Int?
- totalDebt: Double
- paidAmount: Double
- remainingDebt: Double
- dueDate: Long?
- status: String
- createdAt: Long
- updatedAt: Long
```

### 14.6 Tabel Transaksi (Updated)

```text
transactions
- id: Int
- transactionCode: String
- transactionDate: Long
- totalAmount: Double
- discountAmount: Double
- paidAmount: Double
- changeAmount: Double
- paymentMethod: String
- isVoided: Boolean (Default: false)
- voidedAt: Long?
```
