# Kaboy Garage - Desktop Swing + Spring Boot + JPA

Aplikasi **Java Swing** untuk pengelolaan bengkel motor **Kaboy Garage**:
katalog spare part, pesanan, pelanggan/kendaraan, waiting list servis, dashboard,
dan laporan JasperReports. Data disimpan di **MySQL/MariaDB (XAMPP)** melalui
**Spring Data JPA / Hibernate**. Ada juga halaman web ringan untuk mengunduh PDF
laporan.

- **Nama** : Raka Pratama Putra Sodiq
- **NPM** : 51423218
- **Kelas** : 4IA24
- **Materi** : Desain Perangkat Lunak - Praktikum RPL 2
- **Java** : 17 (wajib, Spring Boot 3.1.5 membutuhkan minimal Java 17)
- **Build** : Maven 3.9+ (Maven Wrapper disertakan: `mvnw.cmd` / `mvnw`)

## Arsitektur singkat

```text
Java Swing (gui)  ->  Spring Service (@Transactional)  ->  Spring Data JPA  ->  MySQL
                           |
                           +--> JasperReports (.jrxml dari classpath /Reports/)
                           |
                           +--> Web ringan: http://localhost:8080
```

Spring Boot mengelola seluruh bean (repository, service, `DataSource`,
`ReportGenerator`). GUI memakai bean yang di-inject ke `MainFrame`, bukan
membuat service dengan `new`, agar transaksi dan koneksi database tetap aktif.

## Fitur

1. **Login admin** dari tabel `admin`, password hash SHA-256.
2. **Dashboard**: total spare part, pesanan aktif, antrean aktif, pelanggan,
   tabel stok menipis, pesanan terbaru, dan antrean terbaru.
3. **Spare part**: CRUD, pencarian, kategori, harga, stok, stok minimal, status stok.
4. **Pelanggan & kendaraan**: CRUD; pelanggan/kendaraan yang masih punya
   riwayat tidak bisa dihapus (riwayat transaksi dijaga).
5. **Pesanan**: keranjang item, harga snapshot, total otomatis, potong stok
   dalam satu transaksi dengan pessimistic lock, transisi status tervalidasi.
6. **Waiting list**: nomor antrean harian, jadwal, estimasi selesai, status servis.
7. **Laporan**: tiga desain `.jrxml` digabung dalam satu JasperViewer / satu PDF.
8. **Web ringan**: halaman `http://localhost:8080` dan endpoint
   `GET /api/laporan/pdf` (sengaja tanpa login, sesuai fitur laporan cepat).

## Kebutuhan

| Komponen | Versi | Keterangan |
|---|---|---|
| JDK | 17+ | Compile target Java 17 |
| Maven | 3.9+ | Atau pakai wrapper `mvnw.cmd` |
| MySQL / MariaDB | 5.7+ / 10.x | XAMPP, port 3306 |
| Jaspersoft Studio | 6.21.x | Opsional, hanya untuk edit desain laporan |

## Cara menjalankan

### 1. Start MySQL dan buat database

Jalankan XAMPP Control Panel -> **Start MySQL**, lalu dari root project:

```bat
setup_database.bat
```

Script tersebut meng-import `database/kaboy_garage.sql` (tabel + akun admin +
data contoh). Bisa juga via phpMyAdmin.

### 2. Build dan jalankan

Cara paling mudah (Windows):

```bat
build.bat
```

Script ini menjalankan `mvn clean package -DskipTests`, lalu
`mvn spring-boot:run`.

Manual dengan Maven Wrapper:

```bat
mvnw.cmd clean package -DskipTests
mvnw.cmd spring-boot:run
```

Atau jika Maven sudah ada di PATH:

```bat
mvn clean package -DskipTests
mvn spring-boot:run
```

Executable JAR juga bisa dijalankan langsung:

```bat
java -jar target\kaboy-garage-1.0.0.jar
```

Saat aplikasi start, jendela login Swing muncul dan server web aktif di
`http://localhost:8080`.

### 3. Login

| Username | Password |
|---|---|
| `admin` | `admin123` |

Tombol **"Lihat Laporan (Tanpa Login)"** tersedia di layar login.

## Konfigurasi database

Semua konfigurasi ada di `src/main/resources/application.properties`.
Nilai default bisa ditimpa lewat environment variable:

```bat
set DB_URL=jdbc:mysql://localhost:3306/kaboy_garage?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8
set DB_USER=root
set DB_PASSWORD=rahasia
mvn spring-boot:run
```

`ddl-auto=update` dipakai agar skema mengikuti entity JPA. File lama
`db.properties` dan package `kaboygarage.db` (JDBC manual) sudah dihapus;
satu-satunya sumber konfigurasi adalah `application.properties`.

## Struktur project

```text
rakapratama-rpl2/
├── .mvn/wrapper/            # konfigurasi Maven Wrapper
├── database/                # kaboy_garage.sql (schema + seed)
├── docs/                    # struktur-oop.md, screenshots/
├── Reports/                 # 3 file .jrxml (juga disalin ke JAR: reports/)
├── src/main/java/kaboygarage/
│   ├── KaboyGarageApplication.java   # entry point Spring Boot + Swing
│   ├── ApplicationContextHolder.java
│   ├── dto/                 # ItemPesanan, Statistik
│   ├── exception/           # AplikasiException, StokTidakCukupException
│   ├── gui/                 # LoginFrame, MainFrame, panel, Theme, FormatUtil
│   ├── model/               # entity JPA + enum + aturan domain
│   ├── repository/          # Spring Data JPA repository
│   ├── service/             # logika bisnis + @Transactional
│   ├── tools/               # SmokeTest, GuiSmokeTest
│   ├── util/                # Validasi, KodeGenerator, PasswordUtil, ReportGenerator, StudioConnector
│   └── web/                 # LaporanWebController
├── src/main/resources/
│   ├── application.properties
│   └── static/index.html
├── src/test/java/           # unit + integration test (JUnit 5)
├── src/test/resources/application-test.properties  # profil H2
├── mvnw / mvnw.cmd
├── pom.xml
├── build.bat
├── setup_database.bat
├── CODE_LENGKAP.md
├── DEPENDENCIES.md
├── TECH_STACK_SUMMARY.txt
├── REPORTS_README.md
└── demo-output.txt
```

### Pembagian layer

| Layer | Package | Isi |
|---|---|---|
| Presentation | `gui`, `web` | Frame/panel Swing, halaman & endpoint web |
| Application | `service`, `model`, `dto`, `util`, `exception` | Aturan bisnis, entity domain, validasi |
| Data | `repository` | Spring Data JPA + query turunan & `@Lock` |
| Database | MySQL | 7 tabel: `admin`, `pelanggan`, `kendaraan`, `spare_part`, `pesanan`, `detail_pesanan`, `pendaftaran_servis` |

## Aturan bisnis penting

- Harga satuan di `detail_pesanan` adalah **snapshot**, sehingga total pesanan
  lama tidak berubah saat harga katalog diubah.
- Stok hanya berubah lewat `SparePart.kurangiStok()` / `tambahStok()`.
  `PesananService.buatPesanan()` mengunci baris spare part
  (`PESSIMISTIC_WRITE`) dan menjalankan seluruh proses dalam satu transaksi.
- Transisi pesanan: `BARU -> DIPROSES -> SIAP DIAMBIL -> SELESAI`;
  pembatalan tersedia dari `BARU`/`DIPROSES` dan mengembalikan stok.
- Transisi servis: `MENUNGGU -> DIJADWALKAN -> DIKERJAKAN -> SELESAI`;
  jadwal tidak boleh sebelum tanggal pendaftaran.
- Nomor antrean dihitung dari **nomor maksimum hari itu**, jadi tidak
  bertabrakan walaupun ada pendaftaran yang dibatalkan.
- Pelanggan/kendaraan dengan riwayat tidak bisa dihapus (guard di service).
- Relasi antar entity sengaja **tanpa cascade delete** agar riwayat tidak hilang.

## Pengujian

Test otomatis memakai **H2 in-memory** (`@ActiveProfiles("test")`), jadi tidak
membutuhkan MySQL:

```bat
mvnw.cmd test
```

Saat tulis dokumen ini: **23 test, 0 failure, 0 error**.

Smoke test memakai **MySQL nyata** dan membersihkan data uji sendiri:

```bat
mvnw.cmd compile exec:java -Dexec.mainClass=kaboygarage.tools.SmokeTest
mvnw.cmd exec:java -Dexec.mainClass=kaboygarage.tools.GuiSmokeTest
```

Output asli keduanya ada di `demo-output.txt`. `GuiSmokeTest` otomatis
melewati diri sendiri bila lingkungan headless.

## Laporan

Desain `.jrxml` dibaca dari classpath `reports/` (masuk ke dalam JAR), dengan
fallback ke folder `Reports/` saat dikembangkan di Jaspersoft Studio. Detail
lengkap ada di `REPORTS_README.md`.

## Troubleshooting

| Gejala | Solusi |
|---|---|
| `Communications link failure` | Start MySQL XAMPP / cek port 3306. |
| `Unknown database 'kaboy_garage'` | Jalankan `setup_database.bat`. |
| `Access denied for user 'root'` | Set environment variable `DB_PASSWORD`. |
| `UnsupportedClassVersionError` | JDK yang dipakai < 17; install JDK 17+. |
| `mvn` tidak dikenali | Pakai `mvnw.cmd` atau `build.bat`. |
| `File laporan tidak ditemukan` | Pastikan `Reports/*.jrxml` ada saat build, atau build ulang agar masuk classpath. |
| GUI tidak muncul | Jalankan dari `build.bat` / `mvn spring-boot:run`, bukan `java -jar` di mode headless. |
| Login gagal | Cek seed `admin` / `admin123` di tabel `admin`. |

## Catatan

- `CODE_LENGKAP.md` berisi kumpulan source Java sesuai struktur terbaru.
- `docs/struktur-oop.md` menjelaskan class diagram dan keputusan desain.
- Versi web lama (Servlet/Tomcat) tetap berada di folder terpisah dan tidak diubah.
