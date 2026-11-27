# Struktur OOP Kaboy Garage

Dokumen ini menjelaskan rancangan berorientasi objek aplikasi **Kaboy Garage**
versi desktop (Java Swing + Spring Boot + Spring Data JPA).

Arsitektur yang dipakai adalah layered architecture:

```text
GUI Swing / Web  ->  Service (@Transactional)  ->  Repository (JPA)  ->  MySQL
        ^                    ^
        |                    |
     model, dto         aturan bisnis & transaksi
```

## 1. Class diagram (domain)

```mermaid
classDiagram
    direction LR

    class Orang {
        <<abstract>>
        -Long id
        -String nama
        -String noHp
        +getPeran() String
        +tampilInfo() String
    }

    class Admin {
        -String username
        -String passwordHash
        -boolean aktif
        +getPeran() String
    }

    class Pelanggan {
        -String email
        -String alamat
        +getPeran() String
    }

    class Kendaraan {
        -Long id
        -Pelanggan pelanggan
        -String merk
        -String model
        -String platNomor
        -int tahun
        +getDeskripsi() String
    }

    class SparePart {
        -Long id
        -String kode
        -String nama
        -KategoriSparePart kategori
        -BigDecimal harga
        -int stok
        -int stokMinimal
        +kurangiStok(int) void
        +tambahStok(int) void
        +getStatusStok() String
    }

    class Pesanan {
        -Long id
        -String kode
        -Pelanggan pelanggan
        -LocalDateTime tanggalDibuat
        -StatusPesanan status
        -List~DetailPesanan~ detail
        +tambahDetail(SparePart, int) void
        +hitungTotal() BigDecimal
        +ubahStatus(StatusPesanan) void
    }

    class DetailPesanan {
        -Long id
        -Pesanan pesanan
        -SparePart sparePart
        -int jumlah
        -BigDecimal hargaSatuan
        +getSubtotal() BigDecimal
    }

    class PendaftaranServis {
        -Long id
        -String kodeAntrean
        -int nomorAntrean
        -Pelanggan pelanggan
        -Kendaraan kendaraan
        -JenisServis jenisServis
        -LocalDateTime tanggalDiajukan
        -LocalDateTime jadwalServis
        -StatusServis status
        +jadwalkan(LocalDateTime) void
        +getEstimasiSelesai() LocalDateTime
    }

    Orang <|-- Admin
    Orang <|-- Pelanggan
    Pelanggan "1" --> "*" Kendaraan : memiliki
    Pelanggan "1" --> "*" Pesanan : membuat
    Pesanan "1" *-- "*" DetailPesanan : berisi
    SparePart "1" --> "*" DetailPesanan : dipesan
    Pelanggan "1" --> "*" PendaftaranServis : mendaftar
    Kendaraan "1" --> "*" PendaftaranServis : diservis
```

Enum: `KategoriSparePart`, `StatusPesanan`, `StatusServis`, `JenisServis`.

## 2. Penerapan konsep OOP

| Konsep | Penerapan |
|---|---|
| Class & Object | Entity domain, enum, service, repository, panel Swing |
| Encapsulation | Atribut private; `getDetail()` mengembalikan `unmodifiableList`; stok hanya lewat method domain |
| Inheritance | `Admin` dan `Pelanggan` mewarisi `Orang` |
| Polymorphism | `getPeran()` berbeda pada `Admin` dan `Pelanggan` |
| Abstraction | GUI memanggil service; service menyembunyikan JPA/transaksi |
| Association | `Pelanggan -> Kendaraan/Pesanan`, `Kendaraan -> PendaftaranServis` |
| Composition | `Pesanan` terdiri dari `DetailPesanan` (`cascade ALL` di sisi ini) |
| Enumeration | Status & kategori membatasi nilai yang valid |
| Exception | `AplikasiException`, `StokTidakCukupException` untuk aturan bisnis |
| Layered architecture | `gui`/`web` -> `service` -> `repository` -> MySQL |
| DTO | `ItemPesanan` (keranjang), `Statistik` (ringkasan dashboard) |

## 3. Tanggung jawab layer

### 3.1 Model (`kaboygarage.model`)

Entity JPA sekaligus membawa aturan domain:

- `SparePart.kurangiStok()` / `tambahStok()` memvalidasi stok.
- `Pesanan.tambahDetail()` menggabungkan spare part yang sama (berdasarkan id,
  referensi objek, atau kode jika id belum ada).
- `Pesanan.hitungTotal()` menjumlahkan `hargaSatuan * jumlah` dari detail.
- `Pesanan.ubahStatus()` dan `PendaftaranServis.ubahStatus()` memvalidasi transisi.
- `PendaftaranServis.jadwalkan()` menolak jadwal sebelum tanggal pendaftaran.

Semua setter entity sengaja **tidak final**, karena Hibernate 6 perlu
membuat proxy lazy.

### 3.2 Repository (`kaboygarage.repository`)

Spring Data JPA menggantikan DAO/JDBC manual:

| Repository | Peran penting |
|---|---|
| `AdminRepository` | `findByUsername()` untuk login |
| `PelangganRepository` | CRUD + `existsById()` |
| `KendaraanRepository` | `findByPelangganId()`, `existsByPelangganId()` |
| `SparePartRepository` | pencarian, stok menipis, `findByIdForUpdate()` (`PESSIMISTIC_WRITE`) |
| `PesananRepository` | `countByStatusNotIn()` (enum, bukan string), query terurut, `existsByPelangganId()` |
| `PendaftaranServisRepository` | query terurut, `existsBy*`, `maxNomorAntreanByTanggal()` |

### 3.3 Service (`kaboygarage.service`)

Service adalah batas transaksi (`@Transactional`):

- `AuthService.login()` memvalidasi hash password; mengembalikan `null` jika
  kredensial salah.
- `PesananService.buatPesanan()` mengunci spare part, membuat detail,
  memotong stok, dan menyimpan pesanan dalam satu transaksi.
- `PesananService.ubahStatus()` mengembalikan stok saat pembatalan.
- `WaitingListService.daftar()` memastikan kendaraan milik pelanggan dan
  menghitung nomor antrean harian dari nilai maksimum hari itu.
- `PelangganService.hapus()` / `hapusKendaraan()` menolak penghapusan bila
  masih ada ketergantungan.
- `DashboardService` menyiapkan statistik dan daftar terbaru yang sudah
  diurutkan dari database.

### 3.4 GUI & Web

- `LoginFrame`: form login; pengecekan koneksi database via `SwingWorker`
  menggunakan `DataSource` Spring.
- `MainFrame`: sidebar + `CardLayout`; service diterima dari bean Spring,
  bukan dibuat dengan `new`.
- `DashboardPanel`, `SparePartPanel`, `PelangganPanel`, `PesananPanel`,
  `WaitingListPanel`, `ReportsPanel`: panel fungsional.
- `LaporanWebController`: endpoint PDF tanpa login.

## 4. Alur status

Pesanan: `BARU -> DIPROSES -> SIAP DIAMBIL -> SELESAI`,
dengan cabang `DIBATALKAN` dari `BARU`/`DIPROSES` (stok dikembalikan).

Servis: `MENUNGGU -> DIJADWALKAN -> DIKERJAKAN -> SELESAI`,
dengan cabang `DIBATALKAN` dari `MENUNGGU`/`DIJADWALKAN`.

## 5. Transaksi pembuatan pesanan

```text
PesananPanel
   -> PesananService.buatPesanan(pelanggan, items, catatan)   [@Transactional]
        -> validasi item
        -> findByIdForUpdate()  (lock baris spare part)
        -> cek stok; jika kurang -> StokTidakCukupException -> rollback
        -> Pesanan.tambahDetail() (harga snapshot)
        -> SparePart.kurangiStok()
        -> pesananRepository.save()
   <- Pesanan tersimpan, stok sudah berkurang
```

## 6. Keputusan desain

1. **Spring Boot + JPA, bukan JDBC manual** -- transaksi, relasi, dan listing
   terurut dikelola framework; menghilangkan duplication SQL.
2. **Service sebagai batas transaksi** -- GUI tidak perlu tahu commit/rollback.
3. **Model kaya aturan domain** -- validasi stok dan status dekat dengan data.
4. **Harga snapshot** -- total pesanan lama stabil.
5. **Enum untuk status** -- mencegah status liar.
6. **Tanpa cascade delete dari pelanggan/kendaraan** -- riwayat transaksi
   tidak ikut terhapus; service memberi pesan yang jelas.
7. **Nomor antrean harian dari MAX(nomor)** -- tidak bentrok setelah pembatalan.
8. **Pessimistic lock pada spare part** -- mencegah overselling saat ada
   dua pesanan bersamaan.
9. **Laporan dari classpath** -- `.jrxml` ikut ke JAR, fallback ke folder
   `Reports/` untuk pengembangan.
10. **Test dengan H2** -- test cepat dan tidak merusak database MySQL nyata.

## 7. Pemetaan file

| Kebutuhan | File utama |
|---|---|
| Entry point | `KaboyGarageApplication.java`, `ApplicationContextHolder.java` |
| Login | `gui/LoginFrame.java`, `service/AuthService.java`, `repository/AdminRepository.java` |
| Dashboard | `gui/DashboardPanel.java`, `service/DashboardService.java` |
| Spare part | `gui/SparePartPanel.java`, `service/SparePartService.java`, `repository/SparePartRepository.java` |
| Pelanggan | `gui/PelangganPanel.java`, `service/PelangganService.java`, `repository/PelangganRepository.java` |
| Pesanan | `gui/PesananPanel.java`, `service/PesananService.java`, `repository/PesananRepository.java` |
| Waiting list | `gui/WaitingListPanel.java`, `service/WaitingListService.java`, `repository/PendaftaranServisRepository.java` |
| Laporan | `util/ReportGenerator.java`, `web/LaporanWebController.java`, `Reports/*.jrxml` |
| Transaksi | anotasi `@Transactional` di service |
| Uji | `tools/SmokeTest.java`, `tools/GuiSmokeTest.java`, `src/test/java/**` |
