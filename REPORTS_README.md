# JasperReports Integration - Kaboy Garage

## 1. Laporan yang tersedia

| File | Isi |
|---|---|
| `Reports/PelangganReport.jrxml` | Daftar pelanggan + jumlah kendaraan & layanan servis (`COUNT(DISTINCT ...)`) |
| `Reports/PesananReport.jrxml` | Pesanan beserta detail item, subtotal per pesanan, dan grand total |
| `Reports/SparepartReport.jrxml` | Inventaris per kategori, nilai stok, status Menipis/Aman |

Ketiga desain digabung menjadi **satu JasperViewer** atau **satu file PDF**
dengan urutan: Pelanggan -> Pesanan -> Spare Part.

## 2. Cara mengakses

### Desktop tanpa login
1. Di layar login klik **"Lihat Laporan (Tanpa Login)"**.
2. Klik **"Lihat Semua Laporan"**.
3. JasperViewer menampilkan ketiga laporan dengan data live.

### Desktop dengan login
1. Login `admin` / `admin123`.
2. Sidebar -> menu **Laporan**.
3. Klik **"Lihat Semua Laporan"**.

### Browser
1. Jalankan aplikasi (`build.bat` atau `mvn spring-boot:run`).
2. Buka `http://localhost:8080`.
3. Klik tombol unduh PDF, atau langsung buka `http://localhost:8080/api/laporan/pdf`.

Endpoint web sengaja **tanpa login** karena memang dirancang sebagai laporan
cepat. Jika dibutuhkan proteksi, tambahkan Spring Security dan batasi endpoint
tersebut.

## 3. Implementasi

| File | Lokasi | Fungsi |
|---|---|---|
| `ReportGenerator.java` | `src/main/java/kaboygarage/util/` | Compile JRXML, isi parameter, gabungkan `JasperPrint`, export PDF |
| `LaporanWebController.java` | `src/main/java/kaboygarage/web/` | Endpoint `/api/laporan/pdf` |
| `ReportsPanel.java` | `src/main/java/kaboygarage/gui/` | Menu laporan setelah login + combo buka desain di Studio |
| `LaporanCepatDialog.java` | `src/main/java/kaboygarage/gui/` | Dialog laporan tanpa login |
| `index.html` | `src/main/resources/static/` | Halaman web di `http://localhost:8080` |
| `StudioConnector.java` | `src/main/java/kaboygarage/util/` | Membuka `.jrxml` di Jaspersoft Studio |
| `studio.properties` | Root | Path executable Jaspersoft Studio |

`ReportGenerator` adalah bean Spring (`@Component`) dan memakai `DataSource`
yang di-inject. Koneksi JDBC diambil dari pool Spring Boot; tidak ada koneksi
manual yang dibiarkan terbuka.

## 4. Lokasi desain & packaging

Prioritas pembacaan desain:

1. `classpath:/reports/<nama>.jrxml` -- hasil copy dari folder `Reports/` ke
   dalam JAR (`targetPath=reports` di `pom.xml`). Ini yang dipakai saat
   aplikasi dijalankan dari JAR.
2. Folder `Reports/` relatif terhadap working directory -- fallback saat
   dijalankan dari IDE / Jaspersoft Studio.

Jika file tidak ditemukan di kedua lokasi, error menyebutkan kedua path tersebut.

Jadi mengubah `.jrxml` di folder `Reports/` langsung berpengaruh saat dijalankan
dari IDE, tetapi **build ulang diperlukan** agar perubahan ikut ke dalam JAR.

## 5. Query utama

**PelangganReport**
```sql
SELECT p.id, p.nama, p.no_hp, p.email, p.alamat,
       COUNT(DISTINCT k.id) AS jumlah_kendaraan,
       COUNT(DISTINCT ps.id) AS jumlah_layanan
FROM pelanggan p
LEFT JOIN kendaraan k ON p.id = k.pelanggan_id
LEFT JOIN pendaftaran_servis ps ON p.id = ps.pelanggan_id
GROUP BY p.id, p.nama, p.no_hp, p.email, p.alamat
ORDER BY p.nama
```

**PesananReport**
```sql
SELECT p.id, p.kode, pl.nama, pl.no_hp, p.tanggal_dibuat, p.status, p.catatan,
       dp.spare_part_id, sp.nama AS spare_part_nama, sp.merk,
       dp.jumlah, dp.harga_satuan, (dp.jumlah * dp.harga_satuan) AS subtotal
FROM pesanan p
JOIN pelanggan pl ON p.pelanggan_id = pl.id
LEFT JOIN detail_pesanan dp ON p.id = dp.pesanan_id
LEFT JOIN spare_part sp ON dp.spare_part_id = sp.id
ORDER BY p.tanggal_dibuat DESC, p.id, dp.id
```

**SparepartReport**
```sql
SELECT id, kode, nama, merk, kategori, harga, stok, stok_minimal, deskripsi,
       (stok * harga) AS nilai_stok
FROM spare_part
ORDER BY kategori, nama
```

## 6. Versi & build

- JasperReports **6.21.5**
- jasperreports-fonts **6.21.5**
- Spring Boot **3.1.5**, Hibernate **6.2.13**
- Java **17**, Maven **3.9+**

```bat
mvnw.cmd clean package -DskipTests
java -jar target\kaboy-garage-1.0.0.jar
```

Verifikasi isi JAR (PowerShell):

```powershell
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead("target\kaboy-garage-1.0.0.jar")
$zip.Entries | Where-Object { $_.FullName -like "*reports/*.jrxml" } | Select-Object FullName
$zip.Dispose()
```

## 7. Jaspersoft Studio

Path Studio ada di `studio.properties` (default 6.21.2; ubah jika instalasi
berbeda). Data adapter bernama `KaboyGarageMySQL`. Karena desain dibaca dari
file yang sama, perubahan di Studio langsung dipakai aplikasi desktop saat
dijalankan dari IDE.

## 8. Status

- [x] Tiga desain `.jrxml` terintegrasi dengan data live
- [x] Satu tombol menampilkan/mengekspor ketiga laporan
- [x] Laporan masuk ke dalam JAR (classpath `reports/`)
- [x] Viewer desktop, dialog tanpa login, dan endpoint web tersedia
- [x] Build & smoke test lulus

Last updated: 2026-11-27
