# Kode Lengkap Kaboy Garage

Dokumen ini dihasilkan otomatis dari source project terbaru (Java 17, Spring Boot 3.1.5, Spring Data JPA, Maven).

- Nama: Raka Pratama Putra Sodiq
- NPM: 51423218
- Kelas: 4IA24

Build dan jalankan: `mvnw.cmd clean package -DskipTests` lalu `mvnw.cmd spring-boot:run`.
Test: `mvnw.cmd test` (H2). Smoke test: lihat `demo-output.txt`.

---

## build.bat

`$lang
@echo off
setlocal
cd /d "%~dp0"

set "MVN=mvn.cmd"
where mvn.cmd >nul 2>nul
if errorlevel 1 (
    if exist "%USERPROFILE%\maven\apache-maven-3.9.6\bin\mvn.cmd" (
        set "MVN=%USERPROFILE%\maven\apache-maven-3.9.6\bin\mvn.cmd"
    ) else if exist "%~dp0mvnw.cmd" (
        set "MVN=%~dp0mvnw.cmd"
    ) else (
        echo [GAGAL] Maven tidak ditemukan.
        echo Install Maven 3.9+ dan pastikan perintah "mvn" ada di PATH,
        echo atau jalankan lewat NetBeans / IntelliJ.
        pause
        exit /b 1
    )
)

echo ============================================================
echo  Build Kaboy Garage
echo ============================================================
call "%MVN%" -B clean package -DskipTests
if errorlevel 1 (
    echo.
    echo [GAGAL] Build gagal.
    pause
    exit /b 1
)

echo.
echo ============================================================
echo  Menjalankan aplikasi (Swing + web http://localhost:8080)
echo ============================================================
call "%MVN%" spring-boot:run
endlocal

```

## database/kaboy_garage.sql

`$lang
-- =========================================================
--  Database  : kaboy_garage
--  Aplikasi  : Kaboy Garage (Desktop Swing)
--  Login     : admin / admin123
-- =========================================================

CREATE DATABASE IF NOT EXISTS kaboy_garage
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE kaboy_garage;

-- ---------------------------------------------------------
-- Admin
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS admin (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    nama          VARCHAR(100) NOT NULL,
    no_hp         VARCHAR(20)  NOT NULL,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(64)  NOT NULL,
    aktif         BIT(1)       NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    UNIQUE KEY uk_admin_username (username)
) ENGINE = InnoDB;

-- ---------------------------------------------------------
-- Pelanggan (tanpa akun/login)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS pelanggan (
    id     BIGINT       NOT NULL AUTO_INCREMENT,
    nama   VARCHAR(100) NOT NULL,
    no_hp  VARCHAR(20)  NOT NULL,
    email  VARCHAR(100) NULL,
    alamat VARCHAR(255) NULL,
    PRIMARY KEY (id),
    KEY idx_pelanggan_no_hp (no_hp)
) ENGINE = InnoDB;

-- ---------------------------------------------------------
-- Kendaraan
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS kendaraan (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    pelanggan_id BIGINT      NOT NULL,
    merk         VARCHAR(50) NOT NULL,
    model        VARCHAR(50) NOT NULL,
    plat_nomor   VARCHAR(15) NOT NULL,
    tahun        INT         NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_kendaraan_plat (plat_nomor),
    CONSTRAINT fk_kendaraan_pelanggan
        FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------
-- Spare part
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS spare_part (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    kode         VARCHAR(20)    NOT NULL,
    nama         VARCHAR(100)   NOT NULL,
    merk         VARCHAR(50)    NULL,
    kategori     VARCHAR(20)    NOT NULL,
    harga        DECIMAL(12, 2) NOT NULL,
    stok         INT            NOT NULL,
    stok_minimal INT            NOT NULL DEFAULT 3,
    deskripsi    VARCHAR(255)   NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_spare_part_kode (kode)
) ENGINE = InnoDB;

-- ---------------------------------------------------------
-- Pesanan
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS pesanan (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    kode           VARCHAR(30)  NOT NULL,
    pelanggan_id   BIGINT       NOT NULL,
    tanggal_dibuat DATETIME(6)  NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    catatan        VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pesanan_kode (kode),
    CONSTRAINT fk_pesanan_pelanggan
        FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------
-- Detail pesanan
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS detail_pesanan (
    id            BIGINT         NOT NULL AUTO_INCREMENT,
    pesanan_id    BIGINT         NOT NULL,
    spare_part_id BIGINT         NOT NULL,
    jumlah        INT            NOT NULL,
    harga_satuan  DECIMAL(12, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_detail_pesanan
        FOREIGN KEY (pesanan_id) REFERENCES pesanan (id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_spare_part
        FOREIGN KEY (spare_part_id) REFERENCES spare_part (id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------
-- Pendaftaran servis (waiting list)
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS pendaftaran_servis (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    kode_antrean     VARCHAR(30)  NOT NULL,
    nomor_antrean    INT          NOT NULL,
    pelanggan_id     BIGINT       NOT NULL,
    kendaraan_id     BIGINT       NOT NULL,
    jenis_servis     VARCHAR(30)  NOT NULL,
    keluhan          VARCHAR(255) NOT NULL,
    tanggal_diajukan DATETIME(6)  NOT NULL,
    jadwal_servis    DATETIME(6)  NULL,
    status           VARCHAR(20)  NOT NULL,
    catatan_admin    VARCHAR(255) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pendaftaran_kode (kode_antrean),
    CONSTRAINT fk_pendaftaran_pelanggan
        FOREIGN KEY (pelanggan_id) REFERENCES pelanggan (id),
    CONSTRAINT fk_pendaftaran_kendaraan
        FOREIGN KEY (kendaraan_id) REFERENCES kendaraan (id)
) ENGINE = InnoDB;

-- =========================================================
-- Data awal
-- Password admin: admin123 (SHA-256)
-- =========================================================
INSERT IGNORE INTO admin (nama, no_hp, username, password_hash, aktif)
VALUES ('Admin Kaboy', '081234567890', 'admin',
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', b'1');

INSERT IGNORE INTO spare_part (kode, nama, merk, kategori, harga, stok, stok_minimal, deskripsi)
VALUES ('SP-001', 'Oli Mesin MPX2', 'AHM', 'OLI_CAIRAN', 48000.00, 20, 5,
        'Oli mesin matic 0.8 liter'),
       ('SP-002', 'Kampas Rem Depan', 'Aspira', 'MESIN', 35000.00, 10, 3,
        'Kampas rem depan untuk motor matic'),
       ('SP-003', 'Busi Iridium', 'NGK', 'KELISTRIKAN', 65000.00, 15, 3,
        'Busi iridium performa stabil'),
       ('SP-004', 'Filter Udara', 'Sakura', 'MESIN', 42000.00, 8, 3,
        'Filter udara standar'),
       ('SP-005', 'Lampu LED Depan', 'Autovision', 'KELISTRIKAN', 125000.00, 6, 2,
        'Lampu LED hemat daya');

-- Data contoh pelanggan dan kendaraan agar GUI langsung bisa dicoba.
INSERT IGNORE INTO pelanggan (id, nama, no_hp, email, alamat)
VALUES (1, 'Budi Santoso', '081234567001', 'budi@example.com',
        'Jl. Melati No. 12, Depok'),
       (2, 'Siti Rahma', '081234567002', 'siti@example.com',
        'Jl. Kenanga No. 8, Jakarta'),
       (3, 'Agus Pratama', '081234567003', NULL,
        'Jl. Mawar No. 21, Bekasi');

INSERT IGNORE INTO kendaraan (id, pelanggan_id, merk, model, plat_nomor, tahun)
VALUES (1, 1, 'Honda', 'Vario 125', 'B 1234 KGY', 2021),
       (2, 2, 'Yamaha', 'NMAX', 'B 5678 KGY', 2022),
       (3, 3, 'Honda', 'Beat', 'B 9012 KGY', 2020);

```

## pom.xml

`$lang
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.kaboy</groupId>
    <artifactId>kaboy-garage</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>Kaboy Garage</name>
    <description>Aplikasi desktop Java Swing + Spring Boot + JPA + JasperReports untuk manajemen bengkel Kaboy Garage</description>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.release>17</maven.compiler.release>
        <spring-boot.version>3.1.5</spring-boot.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Data JPA (Hibernate + Jakarta Persistence) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
            <version>${spring-boot.version}</version>
        </dependency>

        <!-- Spring Boot Web: halaman laporan berbasis browser -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
            <version>${spring-boot.version}</version>
        </dependency>

        <!-- MySQL JDBC Driver -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.3.0</version>
        </dependency>

        <!-- JasperReports: engine + viewer + export PDF -->
        <dependency>
            <groupId>net.sf.jasperreports</groupId>
            <artifactId>jasperreports</artifactId>
            <version>6.21.5</version>
        </dependency>

        <!-- Font JasperReports agar tampilan/PDF konsisten -->
        <dependency>
            <groupId>net.sf.jasperreports</groupId>
            <artifactId>jasperreports-fonts</artifactId>
            <version>6.21.5</version>
        </dependency>

        <!-- Test: JUnit 5, AssertJ, Mockito, Spring Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <version>${spring-boot.version}</version>
            <scope>test</scope>
        </dependency>

        <!-- Database in-memory untuk integration test tanpa MySQL -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <version>2.2.224</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <resources>
            <resource>
                <directory>src/main/resources</directory>
            </resource>
            <!-- Sertakan desain laporan ke dalam JAR agar bisa dibaca dari classpath -->
            <resource>
                <directory>Reports</directory>
                <targetPath>reports</targetPath>
                <filtering>false</filtering>
                <includes>
                    <include>**/*.jrxml</include>
                </includes>
            </resource>
        </resources>

        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <release>17</release>
                    <encoding>UTF-8</encoding>
                    <parameters>true</parameters>
                </configuration>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-resources-plugin</artifactId>
                <version>3.3.1</version>
                <configuration>
                    <encoding>UTF-8</encoding>
                </configuration>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.2</version>
            </plugin>

            <!-- Spring Boot executable JAR -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
                <configuration>
                    <mainClass>kaboygarage.KaboyGarageApplication</mainClass>
                </configuration>
                <executions>
                    <execution>
                        <goals>
                            <goal>repackage</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>

            <!-- Untuk menjalankan SmokeTest manual: mvn exec:java -Dexec.mainClass=... -->
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.1.0</version>
            </plugin>
        </plugins>
    </build>
</project>

```

## setup_database.bat

`$lang
@echo off
setlocal
cd /d "%~dp0"

set "MYSQL=C:\xampp\mysql\bin\mysql.exe"
if not exist "%MYSQL%" (
    where mysql >nul 2>nul
    if errorlevel 1 (
        echo [GAGAL] mysql.exe tidak ditemukan.
        echo Pastikan XAMPP terpasang di C:\xampp atau MySQL ada di PATH.
        pause
        exit /b 1
    )
    set "MYSQL=mysql"
)

echo ============================================================
echo  Membuat database kaboy_garage dan mengisi data awal...
echo ============================================================
"%MYSQL%" -u root < "database\kaboy_garage.sql"
if errorlevel 1 (
    echo.
    echo [GAGAL] Import database gagal.
    echo Pastikan MySQL XAMPP sudah berjalan dan password root kosong.
    pause
    exit /b 1
)

echo.
echo [OK] Database kaboy_garage siap dipakai.
echo      Login GUI: admin / admin123
echo ============================================================
pause
endlocal

```

## src/main/java/kaboygarage/ApplicationContextHolder.java

`$lang
package kaboygarage;

import org.springframework.context.ApplicationContext;

/**
 * Static accessor untuk Spring ApplicationContext.
 * Memungkinkan GUI classes akses ke beans tanpa passing context everywhere.
 */
public final class ApplicationContextHolder {
    
    private static ApplicationContext applicationContext;
    
    private ApplicationContextHolder() {
    }
    
    public static void setApplicationContext(ApplicationContext context) {
        applicationContext = context;
    }
    
    public static ApplicationContext getApplicationContext() {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext belum diset");
        }
        return applicationContext;
    }
    
    public static <T> T getBean(Class<T> beanClass) {
        return getApplicationContext().getBean(beanClass);
    }
}

```

## src/main/java/kaboygarage/dto/ItemPesanan.java

`$lang
package kaboygarage.dto;

import kaboygarage.model.SparePart;

import java.math.BigDecimal;

/**
 * Item sementara pada keranjang pesanan sebelum disimpan ke database.
 */
public class ItemPesanan {

    private final SparePart sparePart;
    private int jumlah;

    public ItemPesanan(SparePart sparePart, int jumlah) {
        if (sparePart == null) {
            throw new IllegalArgumentException("Spare part wajib dipilih.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item harus lebih besar dari 0.");
        }
        this.sparePart = sparePart;
        this.jumlah = jumlah;
    }

    public SparePart getSparePart() {
        return sparePart;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus positif.");
        }
        this.jumlah += tambahan;
    }

    public BigDecimal getSubtotal() {
        return sparePart.getHarga().multiply(BigDecimal.valueOf(jumlah));
    }
}

```

## src/main/java/kaboygarage/dto/Statistik.java

`$lang
package kaboygarage.dto;

/**
 * Ringkasan angka untuk dashboard.
 */
public class Statistik {

    private final int totalSparePart;
    private final int pesananAktif;
    private final int antreanAktif;
    private final int totalPelanggan;
    private final int stokMenipis;

    public Statistik(int totalSparePart, int pesananAktif, int antreanAktif,
                     int totalPelanggan, int stokMenipis) {
        this.totalSparePart = totalSparePart;
        this.pesananAktif = pesananAktif;
        this.antreanAktif = antreanAktif;
        this.totalPelanggan = totalPelanggan;
        this.stokMenipis = stokMenipis;
    }

    public int getTotalSparePart() {
        return totalSparePart;
    }

    public int getPesananAktif() {
        return pesananAktif;
    }

    public int getAntreanAktif() {
        return antreanAktif;
    }

    public int getTotalPelanggan() {
        return totalPelanggan;
    }

    public int getStokMenipis() {
        return stokMenipis;
    }
}

```

## src/main/java/kaboygarage/exception/AplikasiException.java

`$lang
package kaboygarage.exception;

/**
 * Exception dasar untuk kesalahan aturan bisnis aplikasi.
 * Dipakai agar lapisan GUI dapat menampilkan pesan yang ramah pengguna.
 */
public class AplikasiException extends RuntimeException {

    public AplikasiException(String message) {
        super(message);
    }

    public AplikasiException(String message, Throwable cause) {
        super(message, cause);
    }
}

```

## src/main/java/kaboygarage/exception/StokTidakCukupException.java

`$lang
package kaboygarage.exception;

/**
 * Dilempar ketika jumlah stok spare part tidak mencukupi permintaan pelanggan.
 */
public class StokTidakCukupException extends AplikasiException {

    private final String namaBarang;
    private final int stokTersedia;
    private final int jumlahDiminta;

    public StokTidakCukupException(String namaBarang, int stokTersedia, int jumlahDiminta) {
        super("Stok " + namaBarang + " tidak mencukupi. Tersedia " + stokTersedia
                + ", diminta " + jumlahDiminta + ".");
        this.namaBarang = namaBarang;
        this.stokTersedia = stokTersedia;
        this.jumlahDiminta = jumlahDiminta;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getStokTersedia() {
        return stokTersedia;
    }

    public int getJumlahDiminta() {
        return jumlahDiminta;
    }
}

```

## src/main/java/kaboygarage/gui/DashboardPanel.java

`$lang
package kaboygarage.gui;

import kaboygarage.dto.Statistik;
import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.Pesanan;
import kaboygarage.model.SparePart;
import kaboygarage.service.DashboardService;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

/**
 * Panel dashboard: ringkasan angka, stok menipis, dan pesanan terbaru.
 */
public class DashboardPanel extends JPanel implements Refreshable {

    private final DashboardService dashboardService;

    private final JLabel sparePartValue = nilaiLabel(Theme.ACCENT_DARK);
    private final JLabel pesananValue = nilaiLabel(Theme.ACCENT);
    private final JLabel antreanValue = nilaiLabel(Theme.WARNING);
    private final JLabel pelangganValue = nilaiLabel(Theme.SIDEBAR);

    private final DefaultTableModel modelStok = modelBaru(
            "Kode", "Nama", "Stok", "Minimal", "Status");
    private final DefaultTableModel modelPesanan = modelBaru(
            "Kode", "Pelanggan", "Tanggal", "Status", "Total");
    private final DefaultTableModel modelAntrean = modelBaru(
            "Kode", "Pelanggan", "Kendaraan", "Jadwal", "Status");

    public DashboardPanel(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel kartu = new JPanel(new GridLayout(1, 4, 14, 0));
        kartu.setOpaque(false);
        kartu.add(kartu("Spare Part", sparePartValue, "item di katalog", Theme.ACCENT_DARK));
        kartu.add(kartu("Pesanan Aktif", pesananValue, "belum selesai", Theme.ACCENT));
        kartu.add(kartu("Antrean Servis", antreanValue, "menunggu / dikerjakan", Theme.WARNING));
        kartu.add(kartu("Pelanggan", pelangganValue, "terdaftar", Theme.SIDEBAR));
        add(kartu, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new GridLayout(1, 3, 14, 0));
        tengah.setOpaque(false);

        JTable tabelStok = Theme.table();
        tabelStok.setModel(modelStok);
        tabelStok.getColumnModel().getColumn(4).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabelStok, 75, 150, 55, 60, 80);

        JTable tabelPesanan = Theme.table();
        tabelPesanan.setModel(modelPesanan);
        tabelPesanan.getColumnModel().getColumn(3).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabelPesanan, 115, 120, 105, 85, 90);

        JTable tabelAntrean = Theme.table();
        tabelAntrean.setModel(modelAntrean);
        tabelAntrean.getColumnModel().getColumn(4).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabelAntrean, 110, 110, 105, 105, 100);

        tengah.add(kartuTabel("Stok Menipis",
                "Spare part yang perlu segera ditambah", tabelStok));
        tengah.add(kartuTabel("Pesanan Terbaru",
                "5 pesanan terakhir yang masuk", tabelPesanan));
        tengah.add(kartuTabel("Antrean Terbaru",
                "5 pendaftaran servis terakhir", tabelAntrean));
        add(tengah, BorderLayout.CENTER);
    }

    private static JLabel nilaiLabel(Color color) {
        JLabel label = new JLabel("0");
        label.setFont(Theme.BIG_NUMBER);
        label.setForeground(color);
        return label;
    }

    private JPanel kartu(String judul, JLabel nilai, String keterangan, Color aksen) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new javax.swing.border.CompoundBorder(
                new javax.swing.border.MatteBorder(0, 4, 0, 0, aksen),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel label = Theme.muted(judul);
        JLabel sub = Theme.muted(keterangan);
        sub.setFont(Theme.FONT_SMALL);

        card.add(label, BorderLayout.NORTH);
        card.add(nilai, BorderLayout.CENTER);
        card.add(sub, BorderLayout.SOUTH);
        return card;
    }

    private JPanel kartuTabel(String judul, String keterangan, JTable tabel) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold(judul), BorderLayout.NORTH);
        JLabel sub = Theme.muted(keterangan);
        sub.setFont(Theme.FONT_SMALL);
        header.add(sub, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        JScrollPane scroll = Theme.scroll(tabel);
        scroll.setPreferredSize(new Dimension(0, 260));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private static DefaultTableModel modelBaru(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    @Override
    public void refreshData() {
        Statistik statistik = dashboardService.statistik();
        sparePartValue.setText(String.valueOf(statistik.getTotalSparePart()));
        pesananValue.setText(String.valueOf(statistik.getPesananAktif()));
        antreanValue.setText(String.valueOf(statistik.getAntreanAktif()));
        pelangganValue.setText(String.valueOf(statistik.getTotalPelanggan()));

        modelStok.setRowCount(0);
        List<SparePart> menipis = dashboardService.stokMenipis();
        for (SparePart sparePart : menipis) {
            modelStok.addRow(new Object[]{
                sparePart.getKode(),
                sparePart.getNama(),
                sparePart.getStok(),
                sparePart.getStokMinimal(),
                sparePart.getStatusStok()
            });
        }

        modelPesanan.setRowCount(0);
        List<Pesanan> pesanan = dashboardService.pesananTerbaru(5);
        for (Pesanan item : pesanan) {
            modelPesanan.addRow(new Object[]{
                item.getKode(),
                item.getPelanggan().getNama(),
                FormatUtil.tanggal(item.getTanggalDibuat()),
                item.getStatus().getLabel(),
                FormatUtil.rupiah(item.hitungTotal())
            });
        }

        modelAntrean.setRowCount(0);
        List<PendaftaranServis> antrean = dashboardService.antreanTerbaru(5);
        for (PendaftaranServis item : antrean) {
            modelAntrean.addRow(new Object[]{
                item.getKodeAntrean(),
                item.getPelanggan().getNama(),
                item.getKendaraan().getPlatNomor(),
                FormatUtil.tanggal(item.getJadwalServis()),
                item.getStatus().getLabel()
            });
        }
    }
}

```

## src/main/java/kaboygarage/gui/FormatUtil.java

`$lang
package kaboygarage.gui;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Format rupiah dan tanggal/jam untuk form dan tabel.
 */
public final class FormatUtil {

    public static final DateTimeFormatter TANGGAL_INPUT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TANGGAL_VIEW =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter WAKTU_INPUT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final DateTimeFormatter WAKTU_VIEW =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final DecimalFormat RUPIAH = new DecimalFormat(
            "#,##0", new DecimalFormatSymbols(Locale.forLanguageTag("id-ID")));

    private FormatUtil() {
    }

    public static String rupiah(BigDecimal nilai) {
        return "Rp " + RUPIAH.format(nilai == null ? BigDecimal.ZERO : nilai);
    }

    public static String tanggal(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(WAKTU_VIEW);
    }

    public static String tanggalInput(LocalDateTime waktu) {
        return waktu == null ? "" : waktu.format(WAKTU_INPUT);
    }

    public static String tanggalSingkat(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(TANGGAL_VIEW);
    }

    public static LocalDateTime parseWaktu(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Jadwal wajib diisi dengan format yyyy-MM-dd HH:mm, contoh 2026-10-30 09:15.");
        }
        try {
            return LocalDateTime.parse(teks.trim(), WAKTU_INPUT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Format jadwal harus yyyy-MM-dd HH:mm, contoh 2026-10-30 09:15.");
        }
    }
}

```

## src/main/java/kaboygarage/gui/LaporanCepatDialog.java

`$lang
package kaboygarage.gui;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.util.ReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog akses cepat laporan JasperReports tanpa perlu login admin.
 * Dipanggil langsung dari layar LoginFrame.
 */
public class LaporanCepatDialog extends JDialog {

    public LaporanCepatDialog(Frame owner) {
        super(owner, "Laporan Kaboy Garage (Tanpa Login)", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(430, 400);
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        setContentPane(root);

        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(buatForm(), BorderLayout.CENTER);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel();
        header.setBackground(Theme.ACCENT_DARK);
        header.setBorder(new EmptyBorder(20, 24, 18, 24));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("LAPORAN KABOY GARAGE");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Akses cepat tanpa login admin");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(new Color(255, 224, 196));
        sub.setAlignmentX(LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(4));
        header.add(sub);
        return header;
    }

    private JPanel buatForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.CARD);
        wrapper.setBorder(new EmptyBorder(20, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel keterangan = new JLabel(
                "<html>Data diambil langsung dari database <b>kaboy_garage</b>.<br>"
                        + "Klik tombol untuk membuka ketiga laporan dalam satu tampilan.</html>");
        keterangan.setFont(Theme.FONT_SMALL);
        keterangan.setForeground(Theme.MUTED);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        wrapper.add(keterangan, gbc);

        tambahTombol(wrapper, gbc, 1, "Lihat Semua Laporan",
                ReportGenerator::generateGabunganReport);

        JButton tutup = Theme.secondaryButton("Tutup");
        tutup.setPreferredSize(new Dimension(0, 34));
        tutup.addActionListener(e -> dispose());
        gbc.gridy = 2;
        gbc.insets = new Insets(14, 0, 0, 0);
        wrapper.add(tutup, gbc);

        return wrapper;
    }

    private void tambahTombol(JPanel panel, GridBagConstraints gbc, int baris,
                              String label, LaporanTask task) {
        JButton tombol = Theme.primaryButton(label);
        tombol.setPreferredSize(new Dimension(0, 38));
        tombol.addActionListener(e -> jalankan(task));
        gbc.gridy = baris;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(tombol, gbc);
    }

    private void jalankan(LaporanTask task) {
        try {
            ReportGenerator generator = ApplicationContextHolder.getBean(ReportGenerator.class);
            task.jalankan(generator);
        } catch (Exception ex) {
            Theme.showError(this, "Gagal membuat laporan: " + ex.getMessage());
        }
    }

    @FunctionalInterface
    private interface LaporanTask {
        void jalankan(ReportGenerator generator) throws Exception;
    }
}

```

## src/main/java/kaboygarage/gui/LoginFrame.java

`$lang
package kaboygarage.gui;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.exception.AplikasiException;
import kaboygarage.model.Admin;
import kaboygarage.service.AuthService;

import org.springframework.context.ApplicationContext;

import javax.sql.DataSource;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;

/**
 * Halaman login admin Kaboy Garage.
 */
public class LoginFrame extends JFrame {

    private final ApplicationContext applicationContext;
    private final JTextField usernameField = Theme.textField();
    private final JPasswordField passwordField = Theme.passwordField();
    private final JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JButton loginButton = Theme.primaryButton("Masuk");

    public LoginFrame(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
        setTitle("Kaboy Garage - Login Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Dimension layar = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.min(480, layar.width - 60), Math.min(650, layar.height - 80));
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        setContentPane(root);

        root.add(buatHeader(), BorderLayout.NORTH);
        root.add(buatForm(), BorderLayout.CENTER);

        cekDatabase();
    }

    private JPanel buatHeader() {
        JPanel header = new GradientPanel();
        header.setPreferredSize(new Dimension(0, 215));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(38, 40, 28, 40));

        JLabel logo = new JLabel("KABOY GARAGE");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 36));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul = new JLabel("Sistem Manajemen Bengkel");
        judul.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        judul.setForeground(new Color(255, 224, 196));
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel kampus = new JLabel("Spare Part  |  Pesanan  |  Waiting List  |  Laporan");
        kampus.setFont(Theme.FONT);
        kampus.setForeground(new Color(230, 210, 190));
        kampus.setAlignmentX(LEFT_ALIGNMENT);

        header.add(logo);
        header.add(Box.createVerticalStrut(4));
        header.add(judul);
        header.add(Box.createVerticalStrut(10));
        header.add(kampus);
        return header;
    }

    private JPanel buatForm() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.CARD);
        wrapper.setBorder(new EmptyBorder(24, 42, 28, 42));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 4, 0);

        JLabel heading = new JLabel("Masuk sebagai Admin");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(Theme.TEXT);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 18, 0);
        form.add(heading, gbc);

        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.gridy = 1;
        form.add(Theme.bold("Username"), gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(usernameField, gbc);

        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.gridy = 3;
        form.add(Theme.bold("Password"), gbc);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(passwordField, gbc);

        JCheckBox tampilPassword = new JCheckBox("Tampilkan password");
        tampilPassword.setOpaque(false);
        tampilPassword.setFont(Theme.FONT);
        tampilPassword.setForeground(Theme.MUTED);
        tampilPassword.setFocusPainted(false);
        tampilPassword.addActionListener(e -> passwordField.setEchoChar(
                tampilPassword.isSelected() ? (char) 0 : '\u2022'));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 16, 0);
        form.add(tampilPassword, gbc);

        loginButton.setPreferredSize(new Dimension(0, 42));
        loginButton.addActionListener(e -> login());
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(loginButton, gbc);
        getRootPane().setDefaultButton(loginButton);

        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.MUTED);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(statusLabel, gbc);

        JLabel hint = new JLabel("Login default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.MUTED);
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(hint, gbc);

        JButton laporanButton = Theme.secondaryButton("Lihat Laporan (Tanpa Login)");
        laporanButton.setPreferredSize(new Dimension(0, 36));
        laporanButton.addActionListener(e -> new LaporanCepatDialog(this).setVisible(true));
        gbc.gridy = 9;
        gbc.insets = new Insets(16, 0, 0, 0);
        form.add(laporanButton, gbc);

        wrapper.add(form);
        return wrapper;
    }

    private void cekDatabase() {
        statusLabel.setText("Mengecek database...");
        statusLabel.setForeground(Theme.MUTED);

        // Cek koneksi di background agar layar login tidak freeze.
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                DataSource dataSource = applicationContext.getBean(DataSource.class);
                try (Connection connection = dataSource.getConnection()) {
                    if (!connection.isValid(2)) {
                        return null;
                    }
                    return connection.getMetaData().getDatabaseProductName() + " "
                            + connection.getMetaData().getDatabaseProductVersion();
                }
            }

            @Override
            protected void done() {
                try {
                    String info = get();
                    if (info == null) {
                        statusLabel.setText("Database belum siap");
                        statusLabel.setForeground(Theme.DANGER);
                    } else {
                        statusLabel.setText("Terhubung ke database");
                        statusLabel.setToolTipText(info);
                        statusLabel.setForeground(Theme.ACCENT_DARK);
                    }
                } catch (Exception e) {
                    statusLabel.setText("Database belum siap");
                    statusLabel.setForeground(Theme.DANGER);
                    statusLabel.setToolTipText(e.getMessage());
                }
            }
        }.execute();
    }

    private void login() {
        try {
            AuthService authService = ApplicationContextHolder.getBean(AuthService.class);
            Admin admin = authService.login(
                    usernameField.getText(), new String(passwordField.getPassword()));
            if (admin == null) {
                throw new AplikasiException("Username atau password salah.");
            }
            MainFrame mainFrame = new MainFrame(admin);
            mainFrame.setVisible(true);
            dispose();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
            passwordField.selectAll();
            passwordField.requestFocusInWindow();
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal login: " + e.getMessage());
        }
    }

    private static final class GradientPanel extends JPanel {
        GradientPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR, getWidth(), getHeight(), Theme.ACCENT_DARK));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

```

## src/main/java/kaboygarage/gui/MainFrame.java

`$lang
package kaboygarage.gui;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.model.Admin;
import kaboygarage.service.DashboardService;
import kaboygarage.service.PelangganService;
import kaboygarage.service.PesananService;
import kaboygarage.service.SparePartService;
import kaboygarage.service.WaitingListService;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Jendela utama admin: sidebar navigasi + konten panel.
 */
public class MainFrame extends JFrame {

    private final Admin admin;
    private final DashboardService dashboardService = ApplicationContextHolder.getBean(DashboardService.class);
    private final PelangganService pelangganService = ApplicationContextHolder.getBean(PelangganService.class);
    private final SparePartService sparePartService = ApplicationContextHolder.getBean(SparePartService.class);
    private final PesananService pesananService = ApplicationContextHolder.getBean(PesananService.class);
    private final WaitingListService waitingListService = ApplicationContextHolder.getBean(WaitingListService.class);
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, Refreshable> panels = new LinkedHashMap<>();
    private final Map<String, String[]> infoHalaman = new LinkedHashMap<>();
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSubtitle = new JLabel();

    public MainFrame(Admin admin) {
        this.admin = admin;
        setTitle("Kaboy Garage - Admin Panel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(buatMain(), BorderLayout.CENTER);
        setContentPane(root);

        tampilkan("dashboard");
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(235, 0));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(26, 20, 24, 20));

        JLabel kaboy = new JLabel("KABOY");
        kaboy.setFont(new Font("Segoe UI", Font.BOLD, 25));
        kaboy.setForeground(Color.WHITE);
        kaboy.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel garage = new JLabel("GARAGE");
        garage.setFont(new Font("Segoe UI", Font.BOLD, 25));
        garage.setForeground(Theme.ACCENT);
        garage.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Admin Panel");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(new Color(150, 158, 170));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(kaboy);
        brand.add(garage);
        brand.add(Box.createVerticalStrut(8));
        brand.add(sub);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(6, 0, 6, 0));
        tambahNav(nav, "dashboard", "Dashboard");
        tambahNav(nav, "sparepart", "Spare Part");
        tambahNav(nav, "pesanan", "Pesanan");
        tambahNav(nav, "waitinglist", "Waiting List");
        tambahNav(nav, "pelanggan", "Pelanggan");
        tambahNav(nav, "reports", "Laporan");
        sidebar.add(nav, BorderLayout.CENTER);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setBorder(new EmptyBorder(14, 20, 20, 20));

        JLabel nama = new JLabel(admin.getNama());
        nama.setFont(Theme.FONT_BOLD);
        nama.setForeground(Color.WHITE);
        nama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel peran = new JLabel("Administrator");
        peran.setFont(Theme.FONT_SMALL);
        peran.setForeground(new Color(150, 158, 170));
        peran.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton keluar = Theme.navButton("Keluar");
        keluar.setForeground(new Color(255, 170, 170));
        keluar.setAlignmentX(Component.LEFT_ALIGNMENT);
        keluar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        keluar.addActionListener(e -> keluar());

        bawah.add(nama);
        bawah.add(peran);
        bawah.add(Box.createVerticalStrut(12));
        bawah.add(keluar);
        sidebar.add(bawah, BorderLayout.SOUTH);

        return sidebar;
    }

    private void tambahNav(JPanel nav, String key, String label) {
        JButton button = Theme.navButton(label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.addActionListener(e -> tampilkan(key));
        nav.add(button);
        nav.add(Box.createVerticalStrut(2));
        navButtons.put(key, button);
    }

    private JPanel buatMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD);
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));
        header.setPreferredSize(new Dimension(0, 78));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.setBorder(new EmptyBorder(14, 22, 12, 12));
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        pageTitle.setForeground(Theme.TEXT);
        pageSubtitle.setFont(Theme.FONT_SMALL);
        pageSubtitle.setForeground(Theme.MUTED);
        judul.add(pageTitle);
        judul.add(Box.createVerticalStrut(3));
        judul.add(pageSubtitle);
        header.add(judul, BorderLayout.WEST);

        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.X_AXIS));
        kanan.setBorder(new EmptyBorder(0, 0, 0, 22));
        JLabel badge = Theme.badge("ADMIN", Theme.ACCENT_DARK);
        badge.setFont(Theme.FONT_SMALL);
        kanan.add(badge);
        header.add(kanan, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);

        content.setBackground(Theme.BACKGROUND);
        content.setBorder(new EmptyBorder(18, 20, 20, 20));

        // Gunakan bean Spring yang sudah di-inject, jangan membuat service manual.
        DashboardPanel dashboard = new DashboardPanel(dashboardService);
        SparePartPanel sparePart = new SparePartPanel(sparePartService);
        PelangganPanel pelanggan = new PelangganPanel(pelangganService);
        PesananPanel pesanan = new PesananPanel(
                pesananService, pelangganService, sparePartService);
        WaitingListPanel waitingList = new WaitingListPanel(
                waitingListService, pelangganService);
        ReportsPanel reports = new ReportsPanel();

        daftarPanel("dashboard", dashboard);
        daftarPanel("sparepart", sparePart);
        daftarPanel("pesanan", pesanan);
        daftarPanel("waitinglist", waitingList);
        daftarPanel("pelanggan", pelanggan);
        daftarPanel("reports", reports);

        infoHalaman.put("dashboard",
                new String[]{"Dashboard", "Ringkasan operasional bengkel hari ini"});
        infoHalaman.put("sparepart",
                new String[]{"Spare Part", "Kelola katalog, harga, dan stok spare part"});
        infoHalaman.put("pesanan",
                new String[]{"Pesanan", "Buat pesanan baru dan pantau status pesanan"});
        infoHalaman.put("waitinglist",
                new String[]{"Waiting List Servis", "Daftar antrean dan jadwal servis kendaraan"});
        infoHalaman.put("pelanggan",
                new String[]{"Pelanggan", "Kelola data pelanggan dan kendaraannya"});
        infoHalaman.put("reports",
                new String[]{"Laporan", "Buat laporan pelanggan, pesanan, dan stok spare part"});

        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private void daftarPanel(String key, Refreshable panel) {
        panels.put(key, panel);
        content.add((Component) panel, key);
    }

    private void tampilkan(String key) {
        if (!panels.containsKey(key)) {
            return;
        }
        cardLayout.show(content, key);
        String[] info = infoHalaman.get(key);
        if (info != null) {
            pageTitle.setText(info[0]);
            pageSubtitle.setText(info[1]);
        }
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean aktif = entry.getKey().equals(key);
            entry.getValue().setBackground(aktif ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR);
        }
        try {
            panels.get(key).refreshData();
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat data: " + e.getMessage());
        }
    }

    private void keluar() {
        if (Theme.confirm(this, "Keluar dari aplikasi?")) {
            dispose();
            new LoginFrame(ApplicationContextHolder.getApplicationContext()).setVisible(true);
        }
    }
}

```

## src/main/java/kaboygarage/gui/PelangganPanel.java

`$lang
package kaboygarage.gui;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.service.PelangganService;
import kaboygarage.util.Validasi;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel data pelanggan beserta kendaraannya.
 */
public class PelangganPanel extends JPanel implements Refreshable {

    private final PelangganService service;

    private final JTextField namaField = Theme.textField();
    private final JTextField noHpField = Theme.textField();
    private final JTextField emailField = Theme.textField();
    private final JTextField alamatField = Theme.textField();

    private final JTable tabelPelanggan = Theme.table();
    private final DefaultTableModel modelPelanggan = new DefaultTableModel(
            new Object[]{"Nama", "No HP", "Email", "Alamat"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<Pelanggan> dataPelanggan = new ArrayList<>();
    private Long selectedPelangganId;

    private final JLabel ownerLabel = Theme.muted("Pilih pelanggan terlebih dahulu");
    private final JTextField merkField = Theme.textField();
    private final JTextField modelField = Theme.textField();
    private final JTextField platField = Theme.textField();
    private final JTextField tahunField = Theme.textField();

    private final JTable tabelKendaraan = Theme.table();
    private final DefaultTableModel modelKendaraan = new DefaultTableModel(
            new Object[]{"Plat Nomor", "Merk", "Model", "Tahun"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<Kendaraan> dataKendaraan = new ArrayList<>();
    private Long selectedKendaraanId;

    public PelangganPanel(PelangganService service) {
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout());

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buatPanelPelanggan(), buatPanelKendaraan());
        split.setBorder(null);
        split.setOpaque(false);
        split.setResizeWeight(0.5);
        split.setDividerLocation(330);
        add(split, BorderLayout.CENTER);

        resetPelangganForm();
        resetKendaraanForm();
    }

    private JPanel buatPanelPelanggan() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        panel.add(buatFormPelanggan(), BorderLayout.WEST);
        panel.add(buatTabelPelanggan(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatFormPelanggan() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(330, 0));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Data Pelanggan"), BorderLayout.NORTH);
        header.add(Theme.muted("Pelanggan bisa langsung memesan di bengkel"), BorderLayout.CENTER);

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        int baris = 0;
        Theme.addFormRow(form, gbc, baris++, "Nama", namaField);
        Theme.addFormRow(form, gbc, baris++, "No HP", noHpField);
        Theme.addFormRow(form, gbc, baris++, "Email", emailField);
        Theme.addFormRow(form, gbc, baris++, "Alamat", alamatField);
        Theme.fillForm(form);

        JButton simpan = Theme.primaryButton("Simpan");
        simpan.addActionListener(e -> simpanPelanggan());
        JButton hapus = Theme.dangerButton("Hapus");
        hapus.addActionListener(e -> hapusPelanggan());
        JButton baru = Theme.secondaryButton("Baru");
        baru.addActionListener(e -> resetPelangganForm());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(simpan);
        tombol.add(hapus);
        tombol.add(baru);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(tombol, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatTabelPelanggan() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Daftar Pelanggan"), BorderLayout.NORTH);
        header.add(Theme.muted("Klik pelanggan untuk melihat kendaraannya"), BorderLayout.CENTER);

        tabelPelanggan.setModel(modelPelanggan);
        tabelPelanggan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTableColumns(tabelPelanggan, 170, 120, 170, 230);
        tabelPelanggan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanPilihanPelanggan();
            }
        });

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(tabelPelanggan), BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelKendaraan() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        panel.add(buatFormKendaraan(), BorderLayout.WEST);
        panel.add(buatTabelKendaraan(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatFormKendaraan() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        card.setPreferredSize(new Dimension(330, 0));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Kendaraan Pelanggan"), BorderLayout.NORTH);
        header.add(ownerLabel, BorderLayout.CENTER);

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        int baris = 0;
        Theme.addFormRow(form, gbc, baris++, "Merk", merkField);
        Theme.addFormRow(form, gbc, baris++, "Model", modelField);
        Theme.addFormRow(form, gbc, baris++, "Plat nomor", platField);
        Theme.addFormRow(form, gbc, baris++, "Tahun", tahunField);
        Theme.fillForm(form);

        JButton simpan = Theme.primaryButton("Simpan");
        simpan.addActionListener(e -> simpanKendaraan());
        JButton hapus = Theme.dangerButton("Hapus");
        hapus.addActionListener(e -> hapusKendaraan());
        JButton baru = Theme.secondaryButton("Baru");
        baru.addActionListener(e -> resetKendaraanForm());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(simpan);
        tombol.add(hapus);
        tombol.add(baru);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(tombol, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatTabelKendaraan() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Daftar Kendaraan"), BorderLayout.NORTH);
        header.add(Theme.muted("Kendaraan dipakai saat pendaftaran servis"), BorderLayout.CENTER);

        tabelKendaraan.setModel(modelKendaraan);
        tabelKendaraan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTableColumns(tabelKendaraan, 130, 150, 180, 80);
        tabelKendaraan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanPilihanKendaraan();
            }
        });

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(tabelKendaraan), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        muatPelanggan(selectedPelangganId);
    }

    private void muatPelanggan(Long pilihId) {
        try {
            List<Pelanggan> hasil = service.semua();
            dataPelanggan.clear();
            dataPelanggan.addAll(hasil);
            modelPelanggan.setRowCount(0);
            for (Pelanggan pelanggan : hasil) {
                modelPelanggan.addRow(new Object[]{
                    pelanggan.getNama(),
                    pelanggan.getNoHp(),
                    pelanggan.getEmail() == null ? "-" : pelanggan.getEmail(),
                    pelanggan.getAlamat() == null ? "-" : pelanggan.getAlamat()
                });
            }

            int baris = cariBarisPelanggan(pilihId);
            if (baris < 0 && !hasil.isEmpty()) {
                baris = 0;
            }
            if (baris >= 0) {
                tabelPelanggan.setRowSelectionInterval(baris, baris);
                tampilkanPilihanPelanggan();
            } else {
                resetPelangganForm();
            }
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat pelanggan: " + e.getMessage());
        }
    }

    private int cariBarisPelanggan(Long id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < dataPelanggan.size(); i++) {
            if (id.equals(dataPelanggan.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }

    private void tampilkanPilihanPelanggan() {
        int baris = tabelPelanggan.getSelectedRow();
        if (baris < 0 || baris >= dataPelanggan.size()) {
            return;
        }
        Pelanggan pelanggan = dataPelanggan.get(baris);
        selectedPelangganId = pelanggan.getId();
        namaField.setText(pelanggan.getNama());
        noHpField.setText(pelanggan.getNoHp());
        emailField.setText(pelanggan.getEmail());
        alamatField.setText(pelanggan.getAlamat());
        ownerLabel.setText("Kendaraan milik: " + pelanggan.getNama());
        muatKendaraan(true);
    }

    private void simpanPelanggan() {
        try {
            Pelanggan pelanggan = new Pelanggan(
                    namaField.getText(), noHpField.getText(),
                    emailField.getText().trim(), alamatField.getText().trim());
            pelanggan.setId(selectedPelangganId);
            service.simpan(pelanggan);
            selectedPelangganId = pelanggan.getId();
            Theme.showInfo(this, "Data pelanggan berhasil disimpan.");
            muatPelanggan(selectedPelangganId);
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menyimpan pelanggan: " + e.getMessage());
        }
    }

    private void hapusPelanggan() {
        if (selectedPelangganId == null) {
            Theme.showError(this, "Pilih pelanggan yang ingin dihapus.");
            return;
        }
        if (!Theme.confirm(this, "Hapus pelanggan yang dipilih?")) {
            return;
        }
        try {
            service.hapus(selectedPelangganId);
            selectedPelangganId = null;
            resetPelangganForm();
            muatPelanggan(null);
            Theme.showInfo(this, "Pelanggan berhasil dihapus.");
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menghapus pelanggan: " + e.getMessage());
        }
    }

    private void muatKendaraan(boolean resetForm) {
        dataKendaraan.clear();
        modelKendaraan.setRowCount(0);
        if (selectedPelangganId == null) {
            if (resetForm) {
                resetKendaraanForm();
            }
            return;
        }
        try {
            List<Kendaraan> hasil = service.kendaraan(selectedPelangganId);
            dataKendaraan.addAll(hasil);
            for (Kendaraan kendaraan : hasil) {
                modelKendaraan.addRow(new Object[]{
                    kendaraan.getPlatNomor(),
                    kendaraan.getMerk(),
                    kendaraan.getModel(),
                    kendaraan.getTahun()
                });
            }
            if (resetForm) {
                resetKendaraanForm();
            } else if (selectedKendaraanId != null) {
                pilihKendaraan(selectedKendaraanId);
            }
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat kendaraan: " + e.getMessage());
        }
    }

    private void tampilkanPilihanKendaraan() {
        int baris = tabelKendaraan.getSelectedRow();
        if (baris < 0 || baris >= dataKendaraan.size()) {
            return;
        }
        Kendaraan kendaraan = dataKendaraan.get(baris);
        selectedKendaraanId = kendaraan.getId();
        merkField.setText(kendaraan.getMerk());
        modelField.setText(kendaraan.getModel());
        platField.setText(kendaraan.getPlatNomor());
        tahunField.setText(String.valueOf(kendaraan.getTahun()));
    }

    private void pilihKendaraan(Long id) {
        for (int i = 0; i < dataKendaraan.size(); i++) {
            if (id.equals(dataKendaraan.get(i).getId())) {
                tabelKendaraan.setRowSelectionInterval(i, i);
                tampilkanPilihanKendaraan();
                return;
            }
        }
    }

    private void simpanKendaraan() {
        if (selectedPelangganId == null) {
            Theme.showError(this, "Pilih pelanggan pemilik kendaraan terlebih dahulu.");
            return;
        }
        Pelanggan pelanggan = null;
        for (Pelanggan item : dataPelanggan) {
            if (selectedPelangganId.equals(item.getId())) {
                pelanggan = item;
                break;
            }
        }
        if (pelanggan == null) {
            Theme.showError(this, "Data pelanggan tidak ditemukan.");
            return;
        }
        try {
            Kendaraan kendaraan = new Kendaraan(
                    pelanggan,
                    merkField.getText(),
                    modelField.getText(),
                    platField.getText(),
                    Validasi.parseTahun(tahunField.getText()));
            kendaraan.setId(selectedKendaraanId);
            service.simpanKendaraan(kendaraan);
            selectedKendaraanId = kendaraan.getId();
            Theme.showInfo(this, "Data kendaraan berhasil disimpan.");
            muatKendaraan(false);
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menyimpan kendaraan: " + e.getMessage());
        }
    }

    private void hapusKendaraan() {
        if (selectedKendaraanId == null) {
            Theme.showError(this, "Pilih kendaraan yang ingin dihapus.");
            return;
        }
        if (!Theme.confirm(this, "Hapus kendaraan yang dipilih?")) {
            return;
        }
        try {
            service.hapusKendaraan(selectedKendaraanId);
            selectedKendaraanId = null;
            resetKendaraanForm();
            muatKendaraan(false);
            Theme.showInfo(this, "Kendaraan berhasil dihapus.");
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menghapus kendaraan: " + e.getMessage());
        }
    }

    private void resetPelangganForm() {
        selectedPelangganId = null;
        namaField.setText("");
        noHpField.setText("");
        emailField.setText("");
        alamatField.setText("");
        tabelPelanggan.clearSelection();
        dataKendaraan.clear();
        modelKendaraan.setRowCount(0);
        ownerLabel.setText("Pilih pelanggan terlebih dahulu");
        resetKendaraanForm();
        namaField.requestFocusInWindow();
    }

    private void resetKendaraanForm() {
        selectedKendaraanId = null;
        merkField.setText("");
        modelField.setText("");
        platField.setText("");
        tahunField.setText(String.valueOf(Year.now().getValue()));
        tabelKendaraan.clearSelection();
    }
}

```

## src/main/java/kaboygarage/gui/PesananPanel.java

`$lang
package kaboygarage.gui;

import kaboygarage.dto.ItemPesanan;
import kaboygarage.exception.AplikasiException;
import kaboygarage.model.DetailPesanan;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.Pesanan;
import kaboygarage.model.SparePart;
import kaboygarage.model.StatusPesanan;
import kaboygarage.service.PelangganService;
import kaboygarage.service.PesananService;
import kaboygarage.service.SparePartService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel pembuatan pesanan dan pemantauan status pesanan.
 */
public class PesananPanel extends JPanel implements Refreshable {

    private final PesananService pesananService;
    private final PelangganService pelangganService;
    private final SparePartService sparePartService;

    private final JComboBox<Pelanggan> pelangganCombo = new JComboBox<>();
    private final JComboBox<SparePart> sparePartCombo = new JComboBox<>();
    private final JSpinner jumlahSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JTextField catatanField = Theme.textField();

    private final JTable tabelKeranjang = Theme.table();
    private final DefaultTableModel modelKeranjang = new DefaultTableModel(
            new Object[]{"Kode", "Nama", "Harga", "Qty", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<ItemPesanan> keranjang = new ArrayList<>();
    private final JLabel totalLabel = new JLabel("Total: Rp 0");

    private final JTable tabelPesanan = Theme.table();
    private final DefaultTableModel modelPesanan = new DefaultTableModel(
            new Object[]{"Kode", "Pelanggan", "Tanggal", "Status", "Item", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<Pesanan> dataPesanan = new ArrayList<>();
    private Long selectedPesananId;

    private final JComboBox<StatusPesanan> statusCombo = new JComboBox<>();
    private final JButton ubahStatusButton = Theme.primaryButton("Ubah Status");
    private final JButton batalkanButton = Theme.dangerButton("Batalkan");
    private final JButton detailButton = Theme.secondaryButton("Detail");

    public PesananPanel(PesananService pesananService,
                        PelangganService pelangganService,
                        SparePartService sparePartService) {
        this.pesananService = pesananService;
        this.pelangganService = pelangganService;
        this.sparePartService = sparePartService;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(buatPanelBuat(), BorderLayout.NORTH);
        add(buatPanelDaftar(), BorderLayout.CENTER);

        perbaruiKeranjang();
        perbaruiTombolStatus();
    }

    private JPanel buatPanelBuat() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Buat Pesanan Baru"), BorderLayout.NORTH);
        header.add(Theme.muted("Pilih pelanggan, tambahkan spare part, lalu simpan"), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);

        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pilih.setOpaque(false);
        pelangganCombo.setPreferredSize(new Dimension(210, 32));
        sparePartCombo.setPreferredSize(new Dimension(250, 32));
        jumlahSpinner.setPreferredSize(new Dimension(70, 32));
        JButton tambah = Theme.primaryButton("Tambah Item");
        tambah.addActionListener(e -> tambahItem());
        pilih.add(Theme.bold("Pelanggan"));
        pilih.add(pelangganCombo);
        pilih.add(Theme.bold("Spare part"));
        pilih.add(sparePartCombo);
        pilih.add(Theme.bold("Qty"));
        pilih.add(jumlahSpinner);
        pilih.add(tambah);
        isi.add(pilih, BorderLayout.NORTH);

        tabelKeranjang.setModel(modelKeranjang);
        Theme.styleTableColumns(tabelKeranjang, 80, 230, 110, 60, 130);
        JScrollPane scrollKeranjang = Theme.scroll(tabelKeranjang);
        scrollKeranjang.setPreferredSize(new Dimension(0, 145));
        isi.add(scrollKeranjang, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout(12, 0));
        bawah.setOpaque(false);

        JPanel kiri = new JPanel(new BorderLayout(8, 0));
        kiri.setOpaque(false);
        kiri.add(Theme.bold("Catatan"), BorderLayout.WEST);
        catatanField.setPreferredSize(new Dimension(330, 32));
        kiri.add(catatanField, BorderLayout.CENTER);
        bawah.add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setForeground(Theme.ACCENT_DARK);
        JButton hapusItem = Theme.secondaryButton("Hapus Item");
        hapusItem.addActionListener(e -> hapusItem());
        JButton kosongkan = Theme.secondaryButton("Kosongkan");
        kosongkan.addActionListener(e -> {
            keranjang.clear();
            perbaruiKeranjang();
        });
        JButton simpan = Theme.primaryButton("Simpan Pesanan");
        simpan.addActionListener(e -> simpanPesanan());
        kanan.add(totalLabel);
        kanan.add(hapusItem);
        kanan.add(kosongkan);
        kanan.add(simpan);
        bawah.add(kanan, BorderLayout.EAST);

        isi.add(bawah, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);
        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelDaftar() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        JPanel judul = new JPanel(new BorderLayout(0, 3));
        judul.setOpaque(false);
        judul.add(Theme.bold("Daftar Pesanan"), BorderLayout.NORTH);
        judul.add(Theme.muted("Klik pesanan untuk melihat detail atau mengubah status"), BorderLayout.CENTER);
        header.add(judul, BorderLayout.WEST);

        JButton refresh = Theme.secondaryButton("Muat Ulang");
        refresh.addActionListener(e -> refreshData());
        JPanel tombolHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tombolHeader.setOpaque(false);
        tombolHeader.add(refresh);
        header.add(tombolHeader, BorderLayout.EAST);

        tabelPesanan.setModel(modelPesanan);
        tabelPesanan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPesanan.getColumnModel().getColumn(3).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabelPesanan, 135, 160, 120, 100, 55, 110);
        tabelPesanan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanPilihanPesanan();
            }
        });

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        detailButton.addActionListener(e -> tampilkanDetail());
        ubahStatusButton.addActionListener(e -> ubahStatus());
        batalkanButton.addActionListener(e -> batalkanPesanan());
        statusCombo.setPreferredSize(new Dimension(150, 32));
        aksi.add(detailButton);
        aksi.add(statusCombo);
        aksi.add(ubahStatusButton);
        aksi.add(batalkanButton);

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(tabelPesanan), BorderLayout.CENTER);
        card.add(aksi, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refreshData() {
        try {
            muatPelangganCombo();
            muatSparePartCombo();
            muatPesanan();
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat data pesanan: " + e.getMessage());
        }
    }

    private void muatPelangganCombo() {
        Long terpilih = pelangganCombo.getSelectedItem() == null
                ? null : ((Pelanggan) pelangganCombo.getSelectedItem()).getId();
        List<Pelanggan> semua = pelangganService.semua();
        pelangganCombo.removeAllItems();
        for (Pelanggan pelanggan : semua) {
            pelangganCombo.addItem(pelanggan);
        }
        if (terpilih != null) {
            for (int i = 0; i < pelangganCombo.getItemCount(); i++) {
                if (terpilih.equals(pelangganCombo.getItemAt(i).getId())) {
                    pelangganCombo.setSelectedIndex(i);
                    return;
                }
            }
        }
    }

    private void muatSparePartCombo() {
        Long terpilih = sparePartCombo.getSelectedItem() == null
                ? null : ((SparePart) sparePartCombo.getSelectedItem()).getId();
        List<SparePart> semua = sparePartService.semua();
        sparePartCombo.removeAllItems();
        for (SparePart sparePart : semua) {
            sparePartCombo.addItem(sparePart);
        }
        if (terpilih != null) {
            for (int i = 0; i < sparePartCombo.getItemCount(); i++) {
                if (terpilih.equals(sparePartCombo.getItemAt(i).getId())) {
                    sparePartCombo.setSelectedIndex(i);
                    return;
                }
            }
        }
    }

    private void muatPesanan() {
        List<Pesanan> semua = pesananService.semua();
        dataPesanan.clear();
        dataPesanan.addAll(semua);
        modelPesanan.setRowCount(0);
        for (Pesanan pesanan : semua) {
            modelPesanan.addRow(new Object[]{
                pesanan.getKode(),
                pesanan.getPelanggan().getNama(),
                FormatUtil.tanggal(pesanan.getTanggalDibuat()),
                pesanan.getStatus().getLabel(),
                pesanan.hitungTotalItem(),
                FormatUtil.rupiah(pesanan.hitungTotal())
            });
        }

        int baris = -1;
        if (selectedPesananId != null) {
            for (int i = 0; i < dataPesanan.size(); i++) {
                if (selectedPesananId.equals(dataPesanan.get(i).getId())) {
                    baris = i;
                    break;
                }
            }
        }
        if (baris >= 0) {
            tabelPesanan.setRowSelectionInterval(baris, baris);
            tampilkanPilihanPesanan();
        } else {
            tabelPesanan.clearSelection();
            selectedPesananId = null;
            perbaruiTombolStatus();
        }
    }

    private void tambahItem() {
        SparePart sparePart = (SparePart) sparePartCombo.getSelectedItem();
        if (sparePart == null) {
            Theme.showError(this, "Pilih spare part terlebih dahulu.");
            return;
        }
        int jumlah = (Integer) jumlahSpinner.getValue();
        int totalJumlah = jumlah;
        for (ItemPesanan item : keranjang) {
            if (item.getSparePart().getId().equals(sparePart.getId())) {
                totalJumlah += item.getJumlah();
                break;
            }
        }
        if (!sparePart.isTersedia(totalJumlah)) {
            Theme.showError(this, "Stok " + sparePart.getNama() + " tidak mencukupi. "
                    + "Tersedia " + sparePart.getStok() + ".");
            return;
        }

        boolean ditemukan = false;
        for (ItemPesanan item : keranjang) {
            if (item.getSparePart().getId().equals(sparePart.getId())) {
                item.tambahJumlah(jumlah);
                ditemukan = true;
                break;
            }
        }
        if (!ditemukan) {
            keranjang.add(new ItemPesanan(sparePart, jumlah));
        }
        jumlahSpinner.setValue(1);
        perbaruiKeranjang();
    }

    private void hapusItem() {
        int baris = tabelKeranjang.getSelectedRow();
        if (baris < 0 || baris >= keranjang.size()) {
            Theme.showError(this, "Pilih item yang ingin dihapus dari keranjang.");
            return;
        }
        keranjang.remove(baris);
        perbaruiKeranjang();
    }

    private void perbaruiKeranjang() {
        modelKeranjang.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPesanan item : keranjang) {
            total = total.add(item.getSubtotal());
            modelKeranjang.addRow(new Object[]{
                item.getSparePart().getKode(),
                item.getSparePart().getNama(),
                FormatUtil.rupiah(item.getSparePart().getHarga()),
                item.getJumlah(),
                FormatUtil.rupiah(item.getSubtotal())
            });
        }
        totalLabel.setText("Total: " + FormatUtil.rupiah(total));
    }

    private void simpanPesanan() {
        Pelanggan pelanggan = (Pelanggan) pelangganCombo.getSelectedItem();
        if (pelanggan == null) {
            Theme.showError(this, "Pilih pelanggan terlebih dahulu.");
            return;
        }
        if (keranjang.isEmpty()) {
            Theme.showError(this, "Tambahkan minimal satu spare part ke pesanan.");
            return;
        }
        try {
            Pesanan pesanan = pesananService.buatPesanan(
                    pelanggan, new ArrayList<>(keranjang), catatanField.getText());
            Theme.showInfo(this, "Pesanan " + pesanan.getKode() + " berhasil dibuat.\n"
                    + "Total: " + FormatUtil.rupiah(pesanan.hitungTotal()));
            keranjang.clear();
            catatanField.setText("");
            perbaruiKeranjang();
            selectedPesananId = pesanan.getId();
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal membuat pesanan: " + e.getMessage());
        }
    }

    private void tampilkanPilihanPesanan() {
        int baris = tabelPesanan.getSelectedRow();
        if (baris < 0 || baris >= dataPesanan.size()) {
            selectedPesananId = null;
            perbaruiTombolStatus();
            return;
        }
        Pesanan pesanan = dataPesanan.get(baris);
        selectedPesananId = pesanan.getId();
        statusCombo.removeAllItems();
        for (StatusPesanan status : StatusPesanan.values()) {
            if (pesanan.getStatus().bisaBerubahKe(status)) {
                statusCombo.addItem(status);
            }
        }
        perbaruiTombolStatus();
    }

    private void perbaruiTombolStatus() {
        Pesanan pesanan = pesananTerpilih();
        boolean adaPilihan = statusCombo.getItemCount() > 0 && pesanan != null;
        ubahStatusButton.setEnabled(adaPilihan);
        batalkanButton.setEnabled(pesanan != null
                && pesanan.getStatus().bisaBerubahKe(StatusPesanan.DIBATALKAN));
        detailButton.setEnabled(pesanan != null);
    }

    private void ubahStatus() {
        Pesanan pesanan = pesananTerpilih();
        if (pesanan == null) {
            Theme.showError(this, "Pilih pesanan terlebih dahulu.");
            return;
        }
        StatusPesanan statusBaru = (StatusPesanan) statusCombo.getSelectedItem();
        if (statusBaru == null) {
            Theme.showError(this, "Tidak ada status berikutnya yang bisa dipilih.");
            return;
        }
        try {
            pesananService.ubahStatus(pesanan.getId(), statusBaru);
            Theme.showInfo(this, "Status pesanan diubah menjadi " + statusBaru.getLabel() + ".");
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal mengubah status: " + e.getMessage());
        }
    }

    private void batalkanPesanan() {
        Pesanan pesanan = pesananTerpilih();
        if (pesanan == null) {
            Theme.showError(this, "Pilih pesanan terlebih dahulu.");
            return;
        }
        if (!Theme.confirm(this, "Batalkan pesanan " + pesanan.getKode()
                + "? Stok akan dikembalikan.")) {
            return;
        }
        try {
            pesananService.batalkan(pesanan.getId());
            Theme.showInfo(this, "Pesanan berhasil dibatalkan dan stok dikembalikan.");
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal membatalkan pesanan: " + e.getMessage());
        }
    }

    private Pesanan pesananTerpilih() {
        if (selectedPesananId == null) {
            return null;
        }
        for (Pesanan pesanan : dataPesanan) {
            if (selectedPesananId.equals(pesanan.getId())) {
                return pesanan;
            }
        }
        return null;
    }

    private void tampilkanDetail() {
        Pesanan pesanan = pesananTerpilih();
        if (pesanan == null) {
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Detail Pesanan " + pesanan.getKode(), JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(650, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setBackground(Theme.CARD);
        header.setBorder(new EmptyBorder(18, 20, 12, 20));
        JLabel kode = new JLabel(pesanan.getKode());
        kode.setFont(new Font("Segoe UI", Font.BOLD, 20));
        kode.setForeground(Theme.TEXT);
        JLabel info = Theme.muted(pesanan.getPelanggan().getNama()
                + "  |  " + FormatUtil.tanggal(pesanan.getTanggalDibuat()));
        JLabel status = Theme.badge(pesanan.getStatus().getLabel(),
                Theme.statusColor(pesanan.getStatus().getLabel()));
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusPanel.setOpaque(false);
        statusPanel.add(status);
        header.add(kode, BorderLayout.NORTH);
        header.add(info, BorderLayout.CENTER);
        header.add(statusPanel, BorderLayout.SOUTH);
        dialog.add(header, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Kode", "Nama", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (DetailPesanan detail : pesanan.getDetail()) {
            model.addRow(new Object[]{
                detail.getSparePart().getKode(),
                detail.getSparePart().getNama(),
                FormatUtil.rupiah(detail.getHargaSatuan()),
                detail.getJumlah(),
                FormatUtil.rupiah(detail.getSubtotal())
            });
        }
        JTable tabel = Theme.table();
        tabel.setModel(model);
        Theme.styleTableColumns(tabel, 80, 250, 110, 60, 120);
        JScrollPane scroll = Theme.scroll(tabel);
        scroll.setBorder(new EmptyBorder(0, 20, 0, 20));
        dialog.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.CARD);
        footer.setBorder(new EmptyBorder(12, 20, 16, 20));
        JLabel total = new JLabel("Total: " + FormatUtil.rupiah(pesanan.hitungTotal()));
        total.setFont(new Font("Segoe UI", Font.BOLD, 16));
        total.setForeground(Theme.ACCENT_DARK);
        JButton tutup = Theme.primaryButton("Tutup");
        tutup.addActionListener(e -> dialog.dispose());
        footer.add(total, BorderLayout.WEST);
        footer.add(tutup, BorderLayout.EAST);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}

```

## src/main/java/kaboygarage/gui/Refreshable.java

`$lang
package kaboygarage.gui;

/**
 * Kontrak untuk panel yang datanya perlu dimuat ulang saat dibuka.
 */
public interface Refreshable {

    void refreshData();
}

```

## src/main/java/kaboygarage/gui/ReportsPanel.java

`$lang
package kaboygarage.gui;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.util.ReportGenerator;
import kaboygarage.util.StudioConnector;
import javax.swing.*;
import java.awt.*;

public class ReportsPanel extends JPanel implements Refreshable {

    private ReportGenerator reportGenerator;

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        
        JPanel container = new JPanel();
        container.setLayout(new GridBagLayout());
        container.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JLabel title = new JLabel("Laporan Kaboy Garage");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Theme.TEXT);
        gbc.gridy = 0;
        container.add(title, gbc);
        
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 10, 10, 10);

        JButton btnSemua = Theme.primaryButton("Lihat Semua Laporan");
        btnSemua.setPreferredSize(new Dimension(260, 38));
        btnSemua.addActionListener(e -> generateGabunganReport());
        container.add(btnSemua, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(30, 10, 6, 10);
        JLabel studioLabel = new JLabel("Edit desain di Jaspersoft Studio:");
        studioLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        studioLabel.setForeground(Theme.TEXT);
        container.add(studioLabel, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(4, 10, 6, 10);
        JComboBox<String> cmbStudioReport = new JComboBox<>(new String[]{
            "PelangganReport.jrxml",
            "PesananReport.jrxml",
            "SparepartReport.jrxml"
        });
        cmbStudioReport.setPreferredSize(new Dimension(260, 30));
        container.add(cmbStudioReport, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 10, 10, 10);
        JButton btnBukaStudio = Theme.secondaryButton("Buka di Jaspersoft Studio");
        btnBukaStudio.addActionListener(e ->
                bukaDiStudio((String) cmbStudioReport.getSelectedItem()));
        container.add(btnBukaStudio, gbc);

        add(container, BorderLayout.CENTER);
    }

    private ReportGenerator getReportGenerator() {
        if (reportGenerator == null) {
            try {
                reportGenerator = ApplicationContextHolder.getBean(ReportGenerator.class);
            } catch (Exception ex) {
                Theme.showError(this, "ReportGenerator tidak tersedia: " + ex.getMessage());
                return null;
            }
        }
        return reportGenerator;
    }

    private void generateGabunganReport() {
        ReportGenerator generator = getReportGenerator();
        if (generator != null) {
            try {
                generator.generateGabunganReport();
            } catch (Exception ex) {
                Theme.showError(this, "Gagal membuat laporan: " + ex.getMessage());
            }
        }
    }

    private void bukaDiStudio(String namaFile) {
        try {
            StudioConnector.bukaDiStudio(namaFile);
        } catch (Exception ex) {
            Theme.showError(this, "Gagal membuka Jaspersoft Studio: " + ex.getMessage());
        }
    }

    @Override
    public void refreshData() {
        // No data to refresh for reports panel
    }
}

```

## src/main/java/kaboygarage/gui/SparePartPanel.java

`$lang
package kaboygarage.gui;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.KategoriSparePart;
import kaboygarage.model.SparePart;
import kaboygarage.service.SparePartService;
import kaboygarage.util.Validasi;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel CRUD katalog spare part.
 */
public class SparePartPanel extends JPanel implements Refreshable {

    private final SparePartService service;

    private final JTextField kodeField = Theme.textField();
    private final JTextField namaField = Theme.textField();
    private final JTextField merkField = Theme.textField();
    private final JComboBox<KategoriSparePart> kategoriCombo =
            new JComboBox<>(KategoriSparePart.values());
    private final JTextField hargaField = Theme.textField();
    private final JTextField stokField = Theme.textField();
    private final JTextField stokMinimalField = Theme.textField();
    private final JTextArea deskripsiArea = Theme.textArea(3);

    private final JTextField cariField = Theme.textField();
    private final JTable tabel = Theme.table();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode", "Nama", "Merk", "Kategori", "Harga", "Stok", "Min", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<SparePart> dataTabel = new ArrayList<>();

    private Long selectedId;

    public SparePartPanel(SparePartService service) {
        this.service = service;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buatForm(), buatTabel());
        split.setBorder(null);
        split.setOpaque(false);
        split.setResizeWeight(0);
        split.setDividerLocation(350);
        add(split, BorderLayout.CENTER);

        resetForm();
    }

    private JPanel buatForm() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(350, 0));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Tambah / Ubah Spare Part"), BorderLayout.NORTH);
        header.add(Theme.muted("Isi data lalu klik Simpan"), BorderLayout.CENTER);

        JPanel form = Theme.formPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        int baris = 0;
        Theme.addFormRow(form, gbc, baris++, "Kode", kodeField);
        Theme.addFormRow(form, gbc, baris++, "Nama", namaField);
        Theme.addFormRow(form, gbc, baris++, "Merk", merkField);
        Theme.addFormRow(form, gbc, baris++, "Kategori", kategoriCombo);
        Theme.addFormRow(form, gbc, baris++, "Harga", hargaField);
        Theme.addFormRow(form, gbc, baris++, "Stok", stokField);
        Theme.addFormRow(form, gbc, baris++, "Stok minimal", stokMinimalField);

        JScrollPane deskripsiScroll = Theme.scroll(deskripsiArea);
        deskripsiScroll.setPreferredSize(new Dimension(0, 78));
        Theme.addFormRow(form, gbc, baris++, "Deskripsi", deskripsiScroll);
        Theme.fillForm(form);

        JButton simpan = Theme.primaryButton("Simpan");
        simpan.addActionListener(e -> simpan());
        JButton hapus = Theme.dangerButton("Hapus");
        hapus.addActionListener(e -> hapus());
        JButton reset = Theme.secondaryButton("Baru");
        reset.addActionListener(e -> resetForm());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(simpan);
        tombol.add(hapus);
        tombol.add(reset);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(tombol, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buatTabel() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel judul = new JPanel(new BorderLayout(0, 3));
        judul.setOpaque(false);
        judul.add(Theme.bold("Daftar Spare Part"), BorderLayout.NORTH);
        judul.add(Theme.muted("Klik baris untuk mengubah data"), BorderLayout.CENTER);
        header.add(judul, BorderLayout.WEST);

        JPanel cari = new JPanel(new BorderLayout(8, 0));
        cari.setOpaque(false);
        JLabel label = Theme.muted("Cari");
        cari.add(label, BorderLayout.WEST);
        cariField.setPreferredSize(new Dimension(230, 32));
        cari.add(cariField, BorderLayout.CENTER);
        header.add(cari, BorderLayout.EAST);

        tabel.setModel(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(7).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabel, 70, 170, 90, 100, 100, 55, 55, 85);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanPilihan();
            }
        });

        cariField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                muatTabel();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                muatTabel();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                muatTabel();
            }
        });

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        muatTabel();
        if (selectedId != null) {
            pilihBaris(selectedId);
        }
    }

    private void muatTabel() {
        try {
            List<SparePart> hasil = service.cari(cariField.getText());
            dataTabel.clear();
            dataTabel.addAll(hasil);
            model.setRowCount(0);
            for (SparePart sparePart : hasil) {
                model.addRow(new Object[]{
                    sparePart.getKode(),
                    sparePart.getNama(),
                    sparePart.getMerk() == null ? "-" : sparePart.getMerk(),
                    sparePart.getKategori().getLabel(),
                    FormatUtil.rupiah(sparePart.getHarga()),
                    sparePart.getStok(),
                    sparePart.getStokMinimal(),
                    sparePart.getStatusStok()
                });
            }
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat spare part: " + e.getMessage());
        }
    }

    private void tampilkanPilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= dataTabel.size()) {
            return;
        }
        SparePart sparePart = dataTabel.get(baris);
        selectedId = sparePart.getId();
        kodeField.setText(sparePart.getKode());
        namaField.setText(sparePart.getNama());
        merkField.setText(sparePart.getMerk());
        kategoriCombo.setSelectedItem(sparePart.getKategori());
        hargaField.setText(sparePart.getHarga().toPlainString());
        stokField.setText(String.valueOf(sparePart.getStok()));
        stokMinimalField.setText(String.valueOf(sparePart.getStokMinimal()));
        deskripsiArea.setText(sparePart.getDeskripsi());
    }

    private void pilihBaris(Long id) {
        for (int i = 0; i < dataTabel.size(); i++) {
            if (id.equals(dataTabel.get(i).getId())) {
                tabel.setRowSelectionInterval(i, i);
                tabel.scrollRectToVisible(tabel.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private void simpan() {
        try {
            SparePart sparePart = new SparePart(
                    kodeField.getText(),
                    namaField.getText(),
                    merkField.getText(),
                    (KategoriSparePart) kategoriCombo.getSelectedItem(),
                    Validasi.parseHarga(hargaField.getText()),
                    Validasi.parseAngka(stokField.getText(), "Stok"));
            sparePart.setId(selectedId);
            sparePart.setStokMinimal(
                    Validasi.parseAngka(stokMinimalField.getText(), "Stok minimal"));
            sparePart.setDeskripsi(deskripsiArea.getText().trim());

            service.simpan(sparePart);
            selectedId = sparePart.getId();
            Theme.showInfo(this, "Spare part berhasil disimpan.");
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menyimpan spare part: " + e.getMessage());
        }
    }

    private void hapus() {
        if (selectedId == null) {
            Theme.showError(this, "Pilih spare part yang ingin dihapus.");
            return;
        }
        if (!Theme.confirm(this, "Hapus spare part yang dipilih?")) {
            return;
        }
        try {
            service.hapus(selectedId);
            resetForm();
            refreshData();
            Theme.showInfo(this, "Spare part berhasil dihapus.");
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menghapus spare part: " + e.getMessage());
        }
    }

    private void resetForm() {
        selectedId = null;
        kodeField.setText("");
        namaField.setText("");
        merkField.setText("");
        kategoriCombo.setSelectedIndex(0);
        hargaField.setText("");
        stokField.setText("0");
        stokMinimalField.setText("3");
        deskripsiArea.setText("");
        tabel.clearSelection();
        try {
            kodeField.setText(service.kodeBerikutnya());
        } catch (RuntimeException ignored) {
            // kode bisa diisi manual bila database belum siap
        }
        kodeField.requestFocusInWindow();
    }
}

```

## src/main/java/kaboygarage/gui/Theme.java

`$lang
package kaboygarage.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Tema warna, font, dan komponen standar aplikasi GUI Kaboy Garage.
 */
public final class Theme {

    public static final Color SIDEBAR = new Color(24, 28, 36);
    public static final Color SIDEBAR_ACTIVE = new Color(40, 46, 58);
    public static final Color SIDEBAR_TEXT = new Color(214, 219, 226);
    public static final Color ACCENT = new Color(230, 126, 34);
    public static final Color ACCENT_DARK = new Color(193, 100, 18);
    public static final Color ACCENT_SOFT = new Color(253, 240, 227);
    public static final Color DANGER = new Color(200, 60, 60);
    public static final Color WARNING = new Color(191, 120, 0);
    public static final Color BACKGROUND = new Color(244, 246, 248);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(33, 37, 41);
    public static final Color MUTED = new Color(108, 117, 125);
    public static final Color BORDER = new Color(222, 226, 230);
    public static final Color TABLE_HEADER = new Color(248, 249, 250);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BIG_NUMBER = new Font("Segoe UI", Font.BOLD, 28);

    private Theme() {
    }

    public static void install() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // fallback ke look and feel default
        }
        UIManager.put("control", BACKGROUND);
        UIManager.put("info", CARD);
        UIManager.put("nimbusBase", SIDEBAR);
        UIManager.put("nimbusBlueGrey", new Color(210, 216, 222));
        UIManager.put("nimbusLightBackground", CARD);
        UIManager.put("text", TEXT);
        UIManager.put("Table.alternateRowColor", new Color(250, 251, 252));
        UIManager.put("Table.showGrid", false);
        UIManager.put("defaultFont", FONT);
    }

    public static JButton primaryButton(String text) {
        return new RoundedButton(text, ACCENT, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return new RoundedButton(text, new Color(233, 236, 239), TEXT);
    }

    public static JButton dangerButton(String text) {
        return new RoundedButton(text, DANGER, Color.WHITE);
    }

    public static JButton navButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(SIDEBAR_TEXT);
        button.setBackground(SIDEBAR);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!SIDEBAR_ACTIVE.equals(button.getBackground())) {
                    button.setBackground(new Color(32, 37, 47));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!SIDEBAR_ACTIVE.equals(button.getBackground())) {
                    button.setBackground(SIDEBAR);
                }
            }
        });
        return button;
    }

    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE);
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel bold(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT);
        label.setForeground(MUTED);
        return label;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(FONT);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(7, 9, 7, 9)));
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(7, 9, 7, 9)));
        return field;
    }

    public static JTextArea textArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
        area.setBackground(CARD);
        area.setForeground(TEXT);
        return area;
    }

    public static JScrollPane scroll(Component component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(new LineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(CARD);
        return scrollPane;
    }

    public static JTable table() {
        JTable table = new JTable();
        table.setFont(FONT);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(237, 240, 243));
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        return table;
    }

    public static JComboBox<String> comboBox(String... items) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setFont(FONT);
        comboBox.setBackground(CARD);
        return comboBox;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Terjadi Kesalahan",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    public static Color statusColor(String status) {
        if (status == null) {
            return TEXT;
        }
        String value = status.trim();
        if (value.equalsIgnoreCase("Selesai")
                || value.equalsIgnoreCase("Tersedia")
                || value.equalsIgnoreCase("Aktif")
                || value.equalsIgnoreCase("Baik")) {
            return ACCENT_DARK;
        }
        if (value.equalsIgnoreCase("Diproses")
                || value.equalsIgnoreCase("Siap Diambil")
                || value.equalsIgnoreCase("Dijadwalkan")
                || value.equalsIgnoreCase("Menunggu Jadwal")
                || value.equalsIgnoreCase("Menipis")) {
            return WARNING;
        }
        if (value.equalsIgnoreCase("Dibatalkan")
                || value.equalsIgnoreCase("Habis")) {
            return DANGER;
        }
        return TEXT;
    }

    public static DefaultTableCellRenderer statusRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected,
                                                           boolean hasFocus, int row,
                                                           int column) {
                Component component = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                component.setFont(FONT_BOLD);
                if (!isSelected) {
                    component.setForeground(statusColor(String.valueOf(value)));
                }
                return component;
            }
        };
    }

    public static JPanel formPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new java.awt.GridBagLayout());
        return panel;
    }

    public static void addFormRow(JPanel panel, java.awt.GridBagConstraints gbc,
                                  int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = java.awt.GridBagConstraints.NONE;
        gbc.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gbc.insets = new java.awt.Insets(6, 0, 6, 12);
        panel.add(bold(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gbc.insets = new java.awt.Insets(6, 0, 6, 0);
        panel.add(field, gbc);
    }

    public static void fillForm(JPanel panel) {
        java.awt.GridBagConstraints spacer = new java.awt.GridBagConstraints();
        spacer.gridx = 0;
        spacer.gridy = 999;
        spacer.weighty = 1;
        panel.add(new JLabel(""), spacer);
    }

    public static JPanel labelValue(String label, JComponent value) {
        JPanel panel = new JPanel(new java.awt.BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(bold(label), java.awt.BorderLayout.NORTH);
        panel.add(value, java.awt.BorderLayout.CENTER);
        return panel;
    }

    public static JPanel toolbar() {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel rightToolbar() {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static void styleTableColumns(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static JLabel badge(String text, Color color) {
        JLabel label = new JLabel("  " + text + "  ");
        label.setFont(FONT_BOLD);
        label.setForeground(color);
        label.setOpaque(true);
        label.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 24));
        label.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        return label;
    }

    private static final class RoundedButton extends JButton {

        private final Color baseColor;

        private RoundedButton(String text, Color background, Color foreground) {
            super(text);
            this.baseColor = background;
            setFont(FONT_BOLD);
            setForeground(foreground);
            setBackground(background);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        setBackground(baseColor.brighter());
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBackground(baseColor);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? getBackground() : new Color(205, 210, 216));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }
}

```

## src/main/java/kaboygarage/gui/WaitingListPanel.java

`$lang
package kaboygarage.gui;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.JenisServis;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.StatusServis;
import kaboygarage.service.PelangganService;
import kaboygarage.service.WaitingListService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Panel pendaftaran servis (waiting list) dan penjadwalannya.
 */
public class WaitingListPanel extends JPanel implements Refreshable {

    private final WaitingListService waitingListService;
    private final PelangganService pelangganService;

    private final JComboBox<Pelanggan> pelangganCombo = new JComboBox<>();
    private final JComboBox<Kendaraan> kendaraanCombo = new JComboBox<>();
    private final JComboBox<JenisServis> jenisCombo = new JComboBox<>(JenisServis.values());
    private final JTextArea keluhanArea = Theme.textArea(2);

    private final JTable tabel = Theme.table();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode", "No", "Pelanggan", "Kendaraan", "Jenis",
                "Keluhan", "Jadwal", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final List<PendaftaranServis> data = new java.util.ArrayList<>();
    private Long selectedId;

    private final JComboBox<StatusServis> statusCombo = new JComboBox<>();
    private final JButton jadwalkanButton = Theme.primaryButton("Jadwalkan");
    private final JButton ubahStatusButton = Theme.primaryButton("Ubah Status");
    private final JButton batalkanButton = Theme.dangerButton("Batalkan");

    public WaitingListPanel(WaitingListService waitingListService,
                            PelangganService pelangganService) {
        this.waitingListService = waitingListService;
        this.pelangganService = pelangganService;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(buatPanelDaftar(), BorderLayout.NORTH);
        add(buatPanelWaitingList(), BorderLayout.CENTER);

        pelangganCombo.addActionListener(e -> muatKendaraanCombo());
        perbaruiTombol();
    }

    private JPanel buatPanelDaftar() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        header.add(Theme.bold("Daftar Servis Baru"), BorderLayout.NORTH);
        header.add(Theme.muted("Pelanggan mendaftar servis, kendaraan masuk waiting list"),
                BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.setOpaque(false);

        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pilih.setOpaque(false);
        pelangganCombo.setPreferredSize(new Dimension(200, 32));
        kendaraanCombo.setPreferredSize(new Dimension(220, 32));
        jenisCombo.setPreferredSize(new Dimension(200, 32));
        pilih.add(Theme.bold("Pelanggan"));
        pilih.add(pelangganCombo);
        pilih.add(Theme.bold("Kendaraan"));
        pilih.add(kendaraanCombo);
        pilih.add(Theme.bold("Jenis servis"));
        pilih.add(jenisCombo);
        isi.add(pilih, BorderLayout.NORTH);

        JPanel keluhan = new JPanel(new BorderLayout(8, 0));
        keluhan.setOpaque(false);
        keluhan.add(Theme.bold("Keluhan"), BorderLayout.WEST);
        JScrollPane scrollKeluhan = Theme.scroll(keluhanArea);
        scrollKeluhan.setPreferredSize(new Dimension(0, 55));
        keluhan.add(scrollKeluhan, BorderLayout.CENTER);

        JButton daftar = Theme.primaryButton("Daftar Servis");
        daftar.addActionListener(e -> daftarServis());
        keluhan.add(daftar, BorderLayout.EAST);
        isi.add(keluhan, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        card.add(isi, BorderLayout.CENTER);
        return card;
    }

    private JPanel buatPanelWaitingList() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        JPanel judul = new JPanel(new BorderLayout(0, 3));
        judul.setOpaque(false);
        judul.add(Theme.bold("Waiting List Servis"), BorderLayout.NORTH);
        judul.add(Theme.muted("Atur jadwal dan status pengerjaan"), BorderLayout.CENTER);
        header.add(judul, BorderLayout.WEST);

        JButton refresh = Theme.secondaryButton("Muat Ulang");
        refresh.addActionListener(e -> refreshData());
        JPanel tombolHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        tombolHeader.setOpaque(false);
        tombolHeader.add(refresh);
        header.add(tombolHeader, BorderLayout.EAST);

        tabel.setModel(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getColumnModel().getColumn(7).setCellRenderer(Theme.statusRenderer());
        Theme.styleTableColumns(tabel, 125, 40, 130, 170, 120, 180, 120, 110);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanPilihan();
            }
        });

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        jadwalkanButton.addActionListener(e -> jadwalkan());
        ubahStatusButton.addActionListener(e -> ubahStatus());
        batalkanButton.addActionListener(e -> batalkan());
        statusCombo.setPreferredSize(new Dimension(160, 32));
        aksi.add(jadwalkanButton);
        aksi.add(statusCombo);
        aksi.add(ubahStatusButton);
        aksi.add(batalkanButton);

        card.add(header, BorderLayout.NORTH);
        card.add(Theme.scroll(tabel), BorderLayout.CENTER);
        card.add(aksi, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refreshData() {
        try {
            muatPelangganCombo();
            muatTabel();
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat waiting list: " + e.getMessage());
        }
    }

    private void muatPelangganCombo() {
        Long terpilih = pelangganCombo.getSelectedItem() == null
                ? null : ((Pelanggan) pelangganCombo.getSelectedItem()).getId();
        List<Pelanggan> semua = pelangganService.semua();
        pelangganCombo.removeAllItems();
        for (Pelanggan pelanggan : semua) {
            pelangganCombo.addItem(pelanggan);
        }
        if (terpilih != null) {
            for (int i = 0; i < pelangganCombo.getItemCount(); i++) {
                if (terpilih.equals(pelangganCombo.getItemAt(i).getId())) {
                    pelangganCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        muatKendaraanCombo();
    }

    private void muatKendaraanCombo() {
        Long terpilih = kendaraanCombo.getSelectedItem() == null
                ? null : ((Kendaraan) kendaraanCombo.getSelectedItem()).getId();
        kendaraanCombo.removeAllItems();
        Pelanggan pelanggan = (Pelanggan) pelangganCombo.getSelectedItem();
        if (pelanggan == null) {
            return;
        }
        try {
            for (Kendaraan kendaraan : pelangganService.kendaraan(pelanggan.getId())) {
                kendaraanCombo.addItem(kendaraan);
            }
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal memuat kendaraan: " + e.getMessage());
            return;
        }
        if (terpilih != null) {
            for (int i = 0; i < kendaraanCombo.getItemCount(); i++) {
                if (terpilih.equals(kendaraanCombo.getItemAt(i).getId())) {
                    kendaraanCombo.setSelectedIndex(i);
                    return;
                }
            }
        }
    }

    private void muatTabel() {
        List<PendaftaranServis> semua = waitingListService.semua();
        data.clear();
        data.addAll(semua);
        model.setRowCount(0);
        for (PendaftaranServis servis : semua) {
            model.addRow(new Object[]{
                servis.getKodeAntrean(),
                servis.getNomorAntrean(),
                servis.getPelanggan().getNama(),
                servis.getKendaraan().getPlatNomor() + " - "
                        + servis.getKendaraan().getMerk(),
                servis.getJenisServis().getLabel(),
                servis.getKeluhan(),
                FormatUtil.tanggal(servis.getJadwalServis()),
                servis.getStatus().getLabel()
            });
        }

        int baris = -1;
        if (selectedId != null) {
            for (int i = 0; i < data.size(); i++) {
                if (selectedId.equals(data.get(i).getId())) {
                    baris = i;
                    break;
                }
            }
        }
        if (baris >= 0) {
            tabel.setRowSelectionInterval(baris, baris);
            tampilkanPilihan();
        } else {
            tabel.clearSelection();
            selectedId = null;
            perbaruiTombol();
        }
    }

    private void daftarServis() {
        Pelanggan pelanggan = (Pelanggan) pelangganCombo.getSelectedItem();
        Kendaraan kendaraan = (Kendaraan) kendaraanCombo.getSelectedItem();
        JenisServis jenis = (JenisServis) jenisCombo.getSelectedItem();
        try {
            PendaftaranServis servis = waitingListService.daftar(
                    pelanggan, kendaraan, jenis, keluhanArea.getText());
            Theme.showInfo(this, "Pendaftaran servis berhasil.\n"
                    + "Kode: " + servis.getKodeAntrean() + "\n"
                    + "Nomor antrean: " + servis.getNomorAntrean());
            keluhanArea.setText("");
            selectedId = servis.getId();
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal mendaftarkan servis: " + e.getMessage());
        }
    }

    private void tampilkanPilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            selectedId = null;
            perbaruiTombol();
            return;
        }
        PendaftaranServis servis = data.get(baris);
        selectedId = servis.getId();
        statusCombo.removeAllItems();
        for (StatusServis status : StatusServis.values()) {
            if (servis.getStatus().bisaBerubahKe(status)) {
                statusCombo.addItem(status);
            }
        }
        perbaruiTombol();
    }

    private void perbaruiTombol() {
        PendaftaranServis servis = servisTerpilih();
        boolean adaPilihan = servis != null;
        boolean bisaJadwal = adaPilihan
                && (servis.getStatus() == StatusServis.MENUNGGU
                || servis.getStatus() == StatusServis.DIJADWALKAN);
        jadwalkanButton.setEnabled(bisaJadwal);
        ubahStatusButton.setEnabled(adaPilihan && statusCombo.getItemCount() > 0);
        batalkanButton.setEnabled(adaPilihan
                && servis.getStatus().bisaBerubahKe(StatusServis.DIBATALKAN));
    }

    private PendaftaranServis servisTerpilih() {
        if (selectedId == null) {
            return null;
        }
        for (PendaftaranServis servis : data) {
            if (selectedId.equals(servis.getId())) {
                return servis;
            }
        }
        return null;
    }

    private void jadwalkan() {
        PendaftaranServis servis = servisTerpilih();
        if (servis == null) {
            Theme.showError(this, "Pilih antrean servis terlebih dahulu.");
            return;
        }
        LocalDateTime awal = servis.getJadwalServis() != null
                ? servis.getJadwalServis()
                : LocalDateTime.now().plusDays(1).withHour(9).withMinute(0)
                        .withSecond(0).withNano(0);
        String teks = JOptionPane.showInputDialog(this,
                "Jadwal servis (format yyyy-MM-dd HH:mm):",
                FormatUtil.tanggalInput(awal));
        if (teks == null) {
            return;
        }
        try {
            LocalDateTime jadwal = FormatUtil.parseWaktu(teks);
            waitingListService.jadwalkan(servis.getId(), jadwal);
            Theme.showInfo(this, "Jadwal servis disimpan.");
            refreshData();
        } catch (IllegalArgumentException | AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal menyimpan jadwal: " + e.getMessage());
        }
    }

    private void ubahStatus() {
        PendaftaranServis servis = servisTerpilih();
        if (servis == null) {
            Theme.showError(this, "Pilih antrean servis terlebih dahulu.");
            return;
        }
        StatusServis statusBaru = (StatusServis) statusCombo.getSelectedItem();
        if (statusBaru == null) {
            Theme.showError(this, "Tidak ada status berikutnya yang bisa dipilih.");
            return;
        }
        try {
            waitingListService.ubahStatus(servis.getId(), statusBaru);
            Theme.showInfo(this, "Status servis diubah menjadi " + statusBaru.getLabel() + ".");
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal mengubah status: " + e.getMessage());
        }
    }

    private void batalkan() {
        PendaftaranServis servis = servisTerpilih();
        if (servis == null) {
            Theme.showError(this, "Pilih antrean servis terlebih dahulu.");
            return;
        }
        if (!Theme.confirm(this, "Batalkan pendaftaran servis "
                + servis.getKodeAntrean() + "?")) {
            return;
        }
        try {
            waitingListService.batalkan(servis.getId());
            Theme.showInfo(this, "Pendaftaran servis dibatalkan.");
            refreshData();
        } catch (AplikasiException e) {
            Theme.showError(this, e.getMessage());
        } catch (RuntimeException e) {
            Theme.showError(this, "Gagal membatalkan servis: " + e.getMessage());
        }
    }
}

```

## src/main/java/kaboygarage/KaboyGarageApplication.java

`$lang
package kaboygarage;

import kaboygarage.gui.LoginFrame;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import javax.swing.SwingUtilities;

/**
 * Spring Boot Application starter untuk Kaboy Garage Desktop Swing App.
 */
@SpringBootApplication
public class KaboyGarageApplication {

    public static void main(String[] args) {
        ApplicationContext applicationContext = SpringApplication.run(KaboyGarageApplication.class, args);
        
        // Set static ApplicationContext untuk akses di GUI
        ApplicationContextHolder.setApplicationContext(applicationContext);
        
        // Launch Swing GUI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginFrame(applicationContext).setVisible(true);
            } catch (Throwable ex) {
                ex.printStackTrace();
            }
        });
    }
}

```

## src/main/java/kaboygarage/model/Admin.java

`$lang
package kaboygarage.model;

import kaboygarage.util.Validasi;

import jakarta.persistence.*;

/**
 * INHERITANCE: Admin adalah Orang yang memiliki akun untuk masuk ke aplikasi.
 */
@Entity
@Table(name = "admin", uniqueConstraints = {
    @UniqueConstraint(name = "uk_admin_username", columnNames = "username")
})
public class Admin extends Orang {

    @Column(nullable = false, length = 50)
    private String username;

    @Column(nullable = false, name = "password_hash", length = 64)
    private String passwordHash;

    @Column(nullable = false)
    private boolean aktif = true;

    public Admin() {
    }

    public Admin(String nama, String noHp, String username, String passwordHash) {
        super(nama, noHp);
        this.username = Validasi.wajibIsi(username, "Username");
        this.passwordHash = Validasi.wajibIsi(passwordHash, "Password hash");
    }

    @Override
    public String getPeran() {
        return "Admin";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = Validasi.wajibIsi(username, "Username");
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Validasi.wajibIsi(passwordHash, "Password hash");
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return getNama() + " (" + username + ")";
    }
}

```

## src/main/java/kaboygarage/model/DetailPesanan.java

`$lang
package kaboygarage.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Satu baris item pada pesanan. Harga disimpan sebagai snapshot agar total
 * pesanan lama tidak berubah ketika harga katalog diperbarui.
 */
@Entity
@Table(name = "detail_pesanan")
public class DetailPesanan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pesanan_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_detail_pesanan"))
    private Pesanan pesanan;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "spare_part_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_detail_spare_part"))
    private SparePart sparePart;

    @Column(nullable = false)
    private int jumlah;

    @Column(nullable = false, name = "harga_satuan", precision = 12, scale = 2)
    private BigDecimal hargaSatuan;

    public DetailPesanan() {
    }

    public DetailPesanan(Pesanan pesanan, SparePart sparePart, int jumlah,
                         BigDecimal hargaSatuan) {
        this.pesanan = pesanan;
        this.sparePart = sparePart;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        if (hargaSatuan == null) {
            return BigDecimal.ZERO;
        }
        return hargaSatuan.multiply(BigDecimal.valueOf(jumlah));
    }

    public void tambahJumlah(int tambahan) {
        if (tambahan <= 0) {
            throw new IllegalArgumentException("Tambahan jumlah harus positif.");
        }
        this.jumlah += tambahan;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pesanan getPesanan() {
        return pesanan;
    }

    public void setPesanan(Pesanan pesanan) {
        this.pesanan = pesanan;
    }

    public SparePart getSparePart() {
        return sparePart;
    }

    public void setSparePart(SparePart sparePart) {
        this.sparePart = sparePart;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }
}

```

## src/main/java/kaboygarage/model/JenisServis.java

`$lang
package kaboygarage.model;

/**
 * Jenis layanan servis yang tersedia di Kaboy Garage beserta estimasi durasinya.
 */
public enum JenisServis {

    GANTI_OLI("Ganti Oli", 30),
    SERVIS_RINGAN("Servis Ringan", 60),
    TUNE_UP("Tune Up", 90),
    SERVIS_BESAR("Servis Besar", 180),
    PERBAIKAN_MESIN("Perbaikan Mesin", 240);

    private final String label;
    private final int estimasiMenit;

    JenisServis(String label, int estimasiMenit) {
        this.label = label;
        this.estimasiMenit = estimasiMenit;
    }

    public String getLabel() {
        return label;
    }

    public int getEstimasiMenit() {
        return estimasiMenit;
    }

    @Override
    public String toString() {
        return label + " (" + estimasiMenit + " menit)";
    }
}

```

## src/main/java/kaboygarage/model/KategoriSparePart.java

`$lang
package kaboygarage.model;

/**
 * Kategori spare part motor yang dijual pada Kaboy Garage.
 */
public enum KategoriSparePart {

    MESIN("Mesin"),
    KELISTRIKAN("Kelistrikan"),
    BODY("Body & Panel"),
    OLI_CAIRAN("Oli & Cairan"),
    AKSESORIS("Aksesoris");

    private final String label;

    KategoriSparePart(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

```

## src/main/java/kaboygarage/model/Kendaraan.java

`$lang
package kaboygarage.model;

import kaboygarage.util.Validasi;

import jakarta.persistence.*;

/**
 * Kendaraan milik pelanggan yang didaftarkan untuk servis.
 *
 * <p>Relasi ke {@link Pelanggan} menunjukkan composition/association: satu
 * kendaraan pasti dimiliki satu pelanggan.</p>
 */
@Entity
@Table(name = "kendaraan", uniqueConstraints = {
    @UniqueConstraint(name = "uk_kendaraan_plat", columnNames = "plat_nomor")
})
public class Kendaraan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pelanggan_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_kendaraan_pelanggan"))
    private Pelanggan pelanggan;

    @Column(nullable = false, length = 50)
    private String merk;

    @Column(nullable = false, length = 50)
    private String model;

    @Column(nullable = false, name = "plat_nomor", length = 15)
    private String platNomor;

    @Column(nullable = false)
    private int tahun;

    // Tidak memakai cascade delete: kendaraan yang punya riwayat servis
    // tidak boleh dihapus begitu saja.
    @OneToMany(mappedBy = "kendaraan")
    private java.util.List<PendaftaranServis> daftarServis = new java.util.ArrayList<>();

    public Kendaraan() {
    }

    public Kendaraan(Pelanggan pelanggan, String merk, String model,
                     String platNomor, int tahun) {
        setPelanggan(pelanggan);
        this.merk = Validasi.wajibIsi(merk, "Merk kendaraan");
        this.model = Validasi.wajibIsi(model, "Model kendaraan");
        this.platNomor = Validasi.wajibIsi(platNomor, "Plat nomor").toUpperCase();
        if (tahun < 1950 || tahun > java.time.Year.now().getValue() + 1) {
            throw new IllegalArgumentException("Tahun kendaraan tidak wajar.");
        }
        this.tahun = tahun;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan kendaraan wajib dipilih.");
        }
        this.pelanggan = pelanggan;
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = Validasi.wajibIsi(merk, "Merk kendaraan");
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = Validasi.wajibIsi(model, "Model kendaraan");
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = Validasi.wajibIsi(platNomor, "Plat nomor").toUpperCase();
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        this.tahun = tahun;
    }

    public String getDeskripsi() {
        return merk + " " + model + " (" + platNomor + ")";
    }

    @Override
    public String toString() {
        return platNomor + " - " + merk + " " + model;
    }
}

```

## src/main/java/kaboygarage/model/Orang.java

`$lang
package kaboygarage.model;

import kaboygarage.util.Validasi;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * ABSTRACT CLASS: induk dari Admin dan Pelanggan.
 *
 * <p>Semua atribut private (encapsulation). Class ini tidak bisa dibuat
 * langsung karena perannya ditentukan oleh subclass melalui
 * {@link #getPeran()} (abstraction + polymorphism).</p>
 */
@MappedSuperclass
public abstract class Orang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = false, name = "no_hp", length = 20)
    private String noHp;

    protected Orang() {
    }

    protected Orang(String nama, String noHp) {
        setNama(nama);
        setNoHp(noHp);
    }

    /**
     * ABSTRACT METHOD: setiap turunan wajib menjelaskan perannya sendiri.
     */
    public abstract String getPeran();

    public String tampilInfo() {
        return getNama() + " (" + getPeran() + ")";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajibIsi(nama, "Nama");
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = Validasi.wajibIsi(noHp, "Nomor HP");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Orang)) {
            return false;
        }
        Orang lain = (Orang) obj;
        return id != null && Objects.equals(id, lain.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}

```

## src/main/java/kaboygarage/model/Pelanggan.java

`$lang
package kaboygarage.model;

import jakarta.persistence.*;

/**
 * INHERITANCE: Pelanggan adalah Orang yang memesan spare part dan/atau
 * mendaftarkan kendaraannya untuk servis.
 */
@Entity
@Table(name = "pelanggan")
public class Pelanggan extends Orang {

    @Column(nullable = true, length = 100)
    private String email;

    @Column(nullable = true, length = 255)
    private String alamat;

    // Tidak memakai cascade delete: pelanggan yang masih punya kendaraan,
    // pesanan, atau servis harus ditolak oleh service (menjaga riwayat data).
    @OneToMany(mappedBy = "pelanggan")
    private java.util.List<Kendaraan> daftarKendaraan = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "pelanggan")
    private java.util.List<Pesanan> daftarPesanan = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "pelanggan")
    private java.util.List<PendaftaranServis> daftarServis = new java.util.ArrayList<>();

    public Pelanggan() {
    }

    public Pelanggan(String nama, String noHp, String email, String alamat) {
        super(nama, noHp);
        this.email = email;
        this.alamat = alamat;
    }

    @Override
    public String getPeran() {
        return "Pelanggan";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String toString() {
        return getNama() + " - " + getNoHp();
    }
}

```

## src/main/java/kaboygarage/model/PendaftaranServis.java

`$lang
package kaboygarage.model;

import kaboygarage.exception.AplikasiException;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Pendaftaran servis kendaraan (waiting list) beserta nomor antrean dan jadwal.
 */
@Entity
@Table(name = "pendaftaran_servis", uniqueConstraints = {
    @UniqueConstraint(name = "uk_pendaftaran_kode", columnNames = "kode_antrean")
})
public class PendaftaranServis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "kode_antrean", length = 30)
    private String kodeAntrean;

    @Column(nullable = false, name = "nomor_antrean")
    private int nomorAntrean;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pelanggan_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_pendaftaran_pelanggan"))
    private Pelanggan pelanggan;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "kendaraan_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_pendaftaran_kendaraan"))
    private Kendaraan kendaraan;

    @Column(nullable = false, name = "jenis_servis", length = 30)
    @Enumerated(EnumType.STRING)
    private JenisServis jenisServis;

    @Column(nullable = false, length = 255)
    private String keluhan;

    @Column(nullable = false, name = "tanggal_diajukan")
    private LocalDateTime tanggalDiajukan;

    @Column(nullable = true, name = "jadwal_servis")
    private LocalDateTime jadwalServis;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private StatusServis status = StatusServis.MENUNGGU;

    @Column(nullable = true, name = "catatan_admin", length = 255)
    private String catatanAdmin;

    public PendaftaranServis() {
    }

    public PendaftaranServis(String kodeAntrean, int nomorAntrean, Pelanggan pelanggan,
                             Kendaraan kendaraan, JenisServis jenisServis, String keluhan) {
        if (kodeAntrean == null || kodeAntrean.isBlank()) {
            throw new AplikasiException("Kode antrean wajib diisi.");
        }
        if (pelanggan == null || kendaraan == null) {
            throw new AplikasiException("Pelanggan dan kendaraan wajib dipilih.");
        }
        if (jenisServis == null) {
            throw new AplikasiException("Jenis servis wajib dipilih.");
        }
        if (keluhan == null || keluhan.isBlank()) {
            throw new AplikasiException("Keluhan wajib diisi.");
        }
        this.kodeAntrean = kodeAntrean;
        this.nomorAntrean = nomorAntrean;
        this.pelanggan = pelanggan;
        this.kendaraan = kendaraan;
        this.jenisServis = jenisServis;
        this.keluhan = keluhan.trim();
        this.tanggalDiajukan = LocalDateTime.now();
        this.status = StatusServis.MENUNGGU;
    }

    /**
     * Admin menetapkan jadwal servis. Status otomatis berpindah ke DIJADWALKAN.
     */
    public void jadwalkan(LocalDateTime jadwal) {
        if (jadwal == null) {
            throw new AplikasiException("Jadwal servis wajib diisi.");
        }
        if (jadwal.isBefore(tanggalDiajukan)) {
            throw new AplikasiException("Jadwal servis tidak boleh sebelum tanggal pendaftaran.");
        }
        if (status != StatusServis.MENUNGGU && status != StatusServis.DIJADWALKAN) {
            throw new AplikasiException("Jadwal servis tidak dapat diubah pada status "
                    + status.getLabel() + ".");
        }
        this.jadwalServis = jadwal;
        if (status == StatusServis.MENUNGGU) {
            ubahStatus(StatusServis.DIJADWALKAN);
        }
    }

    public void ubahStatus(StatusServis statusBaru) {
        if (!status.bisaBerubahKe(statusBaru)) {
            throw new AplikasiException("Status servis tidak dapat diubah dari "
                    + status.getLabel() + " menjadi "
                    + (statusBaru == null ? "-" : statusBaru.getLabel()) + ".");
        }
        this.status = statusBaru;
    }

    public void batalkan() {
        ubahStatus(StatusServis.DIBATALKAN);
    }

    /**
     * Estimasi waktu selesai dihitung dari jadwal + durasi jenis servis.
     */
    public LocalDateTime getEstimasiSelesai() {
        if (jadwalServis == null || jenisServis == null) {
            return null;
        }
        return jadwalServis.plusMinutes(jenisServis.getEstimasiMenit());
    }

    public boolean isSelesai() {
        return status.isSelesai();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKodeAntrean() {
        return kodeAntrean;
    }

    public void setKodeAntrean(String kodeAntrean) {
        this.kodeAntrean = kodeAntrean;
    }

    public int getNomorAntrean() {
        return nomorAntrean;
    }

    public void setNomorAntrean(int nomorAntrean) {
        this.nomorAntrean = nomorAntrean;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public void setKendaraan(Kendaraan kendaraan) {
        this.kendaraan = kendaraan;
    }

    public JenisServis getJenisServis() {
        return jenisServis;
    }

    public void setJenisServis(JenisServis jenisServis) {
        this.jenisServis = jenisServis;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public LocalDateTime getTanggalDiajukan() {
        return tanggalDiajukan;
    }

    public void setTanggalDiajukan(LocalDateTime tanggalDiajukan) {
        this.tanggalDiajukan = tanggalDiajukan;
    }

    public LocalDateTime getJadwalServis() {
        return jadwalServis;
    }

    public void setJadwalServis(LocalDateTime jadwalServis) {
        this.jadwalServis = jadwalServis;
    }

    public StatusServis getStatus() {
        return status;
    }

    public void setStatus(StatusServis status) {
        this.status = status;
    }

    public String getCatatanAdmin() {
        return catatanAdmin;
    }

    public void setCatatanAdmin(String catatanAdmin) {
        this.catatanAdmin = catatanAdmin;
    }

    @Override
    public String toString() {
        return kodeAntrean + " - " + kendaraan.getPlatNomor()
                + " (" + status.getLabel() + ")";
    }
}

```

## src/main/java/kaboygarage/model/Pesanan.java

`$lang
package kaboygarage.model;

import kaboygarage.exception.AplikasiException;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pesanan spare part yang dibuat pelanggan.
 *
 * <p>Pesanan memiliki banyak detail item (one-to-many). Total selalu dihitung
 * dari detail sehingga tidak ada data uang yang terduplikasi.</p>
 */
@Entity
@Table(name = "pesanan", uniqueConstraints = {
    @UniqueConstraint(name = "uk_pesanan_kode", columnNames = "kode")
})
public class Pesanan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String kode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pelanggan_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_pesanan_pelanggan"))
    private Pelanggan pelanggan;

    @Column(nullable = false, name = "tanggal_dibuat")
    private LocalDateTime tanggalDibuat;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private StatusPesanan status = StatusPesanan.BARU;

    @Column(nullable = true, length = 255)
    private String catatan;

    @OneToMany(mappedBy = "pesanan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetailPesanan> detail = new ArrayList<>();

    public Pesanan() {
    }

    public Pesanan(String kode, Pelanggan pelanggan) {
        this(kode, pelanggan, LocalDateTime.now());
    }

    public Pesanan(String kode, Pelanggan pelanggan, LocalDateTime tanggalDibuat) {
        if (kode == null || kode.isBlank()) {
            throw new AplikasiException("Kode pesanan wajib diisi.");
        }
        if (pelanggan == null) {
            throw new AplikasiException("Pelanggan pesanan wajib dipilih.");
        }
        this.kode = kode;
        this.pelanggan = pelanggan;
        this.tanggalDibuat = tanggalDibuat;
        this.status = StatusPesanan.BARU;
    }

    /**
     * Menambahkan item ke pesanan. Bila spare part yang sama sudah ada,
     * jumlahnya digabung agar daftar item tetap rapi.
     */
    public void tambahDetail(SparePart sparePart, int jumlah) {
        tambahDetail(sparePart, jumlah, sparePart == null ? null : sparePart.getHarga());
    }

    /**
     * Menambahkan item dengan harga snapshot (dipakai saat membaca dari
     * database agar total pesanan lama tidak berubah).
     */
    public void tambahDetail(SparePart sparePart, int jumlah, BigDecimal hargaSatuan) {
        if (sparePart == null) {
            throw new AplikasiException("Spare part tidak boleh kosong.");
        }
        if (jumlah <= 0) {
            throw new AplikasiException("Jumlah item harus lebih besar dari 0.");
        }
        for (DetailPesanan item : detail) {
            SparePart ada = item.getSparePart();
            if (ada == null) {
                continue;
            }
            boolean sama;
            Long idAda = ada.getId();
            Long idBaru = sparePart.getId();
            if (idAda != null && idBaru != null) {
                sama = idAda.equals(idBaru);
            } else if (ada == sparePart) {
                // Objek belum disimpan: cukup bandingkan referensinya.
                sama = true;
            } else {
                sama = ada.getKode() != null && ada.getKode().equals(sparePart.getKode());
            }
            if (sama) {
                item.tambahJumlah(jumlah);
                return;
            }
        }
        detail.add(new DetailPesanan(this, sparePart, jumlah, hargaSatuan));
    }

    public void hapusDetail(DetailPesanan item) {
        if (item != null) {
            detail.remove(item);
        }
    }

    public BigDecimal hitungTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailPesanan item : detail) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public int hitungTotalItem() {
        int total = 0;
        for (DetailPesanan item : detail) {
            total += item.getJumlah();
        }
        return total;
    }

    /**
     * Mengubah status dengan memeriksa alur status yang diizinkan.
     */
    public void ubahStatus(StatusPesanan statusBaru) {
        if (!status.bisaBerubahKe(statusBaru)) {
            throw new AplikasiException("Status pesanan tidak dapat diubah dari "
                    + status.getLabel() + " menjadi "
                    + (statusBaru == null ? "-" : statusBaru.getLabel()) + ".");
        }
        this.status = statusBaru;
    }

    public void batalkan() {
        ubahStatus(StatusPesanan.DIBATALKAN);
    }

    public boolean isSelesai() {
        return status.isSelesai();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }

    public LocalDateTime getTanggalDibuat() {
        return tanggalDibuat;
    }

    public void setTanggalDibuat(LocalDateTime tanggalDibuat) {
        this.tanggalDibuat = tanggalDibuat;
    }

    public StatusPesanan getStatus() {
        return status;
    }

    public void setStatus(StatusPesanan status) {
        this.status = status;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    /**
     * Read-only agar detail hanya bisa diubah lewat method tambahDetail().
     */
    public List<DetailPesanan> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    @Override
    public String toString() {
        return kode + " - " + pelanggan.getNama() + " (" + status.getLabel() + ")";
    }
}

```

## src/main/java/kaboygarage/model/SparePart.java

`$lang
package kaboygarage.model;

import kaboygarage.exception.StokTidakCukupException;
import kaboygarage.util.Validasi;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Spare part motor yang dijual pada katalog Kaboy Garage.
 *
 * <p>Stok hanya boleh berubah melalui {@link #kurangiStok(int)} dan
 * {@link #tambahStok(int)} agar aturan stok tidak tersebar di GUI
 * (encapsulation perilaku).</p>
 */
@Entity
@Table(name = "spare_part", uniqueConstraints = {
    @UniqueConstraint(name = "uk_spare_part_kode", columnNames = "kode")
})
public class SparePart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String kode;

    @Column(nullable = false, length = 100)
    private String nama;

    @Column(nullable = true, length = 50)
    private String merk;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private KategoriSparePart kategori;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal harga;

    @Column(nullable = false)
    private int stok;

    @Column(nullable = false, name = "stok_minimal")
    private int stokMinimal = 3;

    @Column(nullable = true, length = 255)
    private String deskripsi;

    @OneToMany(mappedBy = "sparePart")
    private java.util.List<DetailPesanan> daftarDetail = new java.util.ArrayList<>();

    public SparePart() {
    }

    public SparePart(String kode, String nama, String merk, KategoriSparePart kategori,
                     BigDecimal harga, int stok) {
        this.kode = Validasi.wajibIsi(kode, "Kode spare part");
        this.nama = Validasi.wajibIsi(nama, "Nama spare part");
        this.merk = merk;
        setKategori(kategori);
        setHarga(harga);
        setStok(stok);
    }

    /**
     * Mengurangi stok setelah pesanan dibuat.
     *
     * @throws StokTidakCukupException bila stok lebih kecil dari jumlah yang diminta
     */
    public void kurangiStok(int jumlah) {
        Validasi.wajibPositif(jumlah, "Jumlah pengurangan stok");
        if (stok < jumlah) {
            throw new StokTidakCukupException(nama, stok, jumlah);
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        Validasi.wajibPositif(jumlah, "Jumlah penambahan stok");
        stok += jumlah;
    }

    public boolean isStokMenipis() {
        return stok > 0 && stok <= stokMinimal;
    }

    public boolean isHabis() {
        return stok <= 0;
    }

    public boolean isTersedia(int jumlah) {
        return stok >= jumlah;
    }

    public String getStatusStok() {
        if (isHabis()) {
            return "Habis";
        }
        return isStokMenipis() ? "Menipis" : "Tersedia";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = Validasi.wajibIsi(kode, "Kode spare part");
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.wajibIsi(nama, "Nama spare part");
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        this.merk = merk;
    }

    public KategoriSparePart getKategori() {
        return kategori;
    }

    public void setKategori(KategoriSparePart kategori) {
        if (kategori == null) {
            throw new IllegalArgumentException("Kategori spare part wajib dipilih.");
        }
        this.kategori = kategori;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        if (harga == null || harga.signum() <= 0) {
            throw new IllegalArgumentException("Harga spare part harus lebih besar dari 0.");
        }
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public int getStokMinimal() {
        return stokMinimal;
    }

    public void setStokMinimal(int stokMinimal) {
        if (stokMinimal < 0) {
            throw new IllegalArgumentException("Stok minimal tidak boleh negatif.");
        }
        this.stokMinimal = stokMinimal;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}

```

## src/main/java/kaboygarage/model/StatusPesanan.java

`$lang
package kaboygarage.model;

/**
 * Status perjalanan sebuah pesanan spare part.
 *
 * <p>Perubahan status divalidasi oleh enum ini agar alur pesanan tidak
 * melompati tahapan (misalnya BARU langsung SELESAI).</p>
 */
public enum StatusPesanan {

    BARU("Baru"),
    DIPROSES("Diproses"),
    SIAP_DIAMBIL("Siap Diambil"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusPesanan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @return {@code true} bila status saat ini boleh berpindah ke {@code tujuan}.
     */
    public boolean bisaBerubahKe(StatusPesanan tujuan) {
        if (tujuan == null) {
            return false;
        }
        switch (this) {
            case BARU:
                return tujuan == DIPROSES || tujuan == DIBATALKAN;
            case DIPROSES:
                return tujuan == SIAP_DIAMBIL || tujuan == DIBATALKAN;
            case SIAP_DIAMBIL:
                return tujuan == SELESAI;
            default:
                return false;
        }
    }

    public boolean isSelesai() {
        return this == SELESAI || this == DIBATALKAN;
    }

    @Override
    public String toString() {
        return label;
    }
}

```

## src/main/java/kaboygarage/model/StatusServis.java

`$lang
package kaboygarage.model;

/**
 * Status antrean / pengerjaan servis kendaraan.
 */
public enum StatusServis {

    MENUNGGU("Menunggu Jadwal"),
    DIJADWALKAN("Dijadwalkan"),
    DIKERJAKAN("Sedang Dikerjakan"),
    SELESAI("Selesai"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusServis(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean bisaBerubahKe(StatusServis tujuan) {
        if (tujuan == null) {
            return false;
        }
        switch (this) {
            case MENUNGGU:
                return tujuan == DIJADWALKAN || tujuan == DIBATALKAN;
            case DIJADWALKAN:
                return tujuan == DIKERJAKAN || tujuan == DIBATALKAN;
            case DIKERJAKAN:
                return tujuan == SELESAI;
            default:
                return false;
        }
    }

    public boolean isSelesai() {
        return this == SELESAI || this == DIBATALKAN;
    }

    @Override
    public String toString() {
        return label;
    }
}

```

## src/main/java/kaboygarage/repository/AdminRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository untuk Admin.
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Admin findByUsername(String username);
}

```

## src/main/java/kaboygarage/repository/DetailPesananRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.DetailPesanan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository untuk DetailPesanan.
 */
@Repository
public interface DetailPesananRepository extends JpaRepository<DetailPesanan, Long> {
}

```

## src/main/java/kaboygarage/repository/KendaraanRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.Kendaraan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository untuk Kendaraan.
 */
@Repository
public interface KendaraanRepository extends JpaRepository<Kendaraan, Long> {
    List<Kendaraan> findByPelangganId(Long pelangganId);

    boolean existsByPelangganId(Long pelangganId);
}

```

## src/main/java/kaboygarage/repository/PelangganRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.Pelanggan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA Repository untuk Pelanggan.
 */
@Repository
public interface PelangganRepository extends JpaRepository<Pelanggan, Long> {
}

```

## src/main/java/kaboygarage/repository/PendaftaranServisRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.StatusServis;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

/**
 * Spring Data JPA Repository untuk PendaftaranServis.
 */
@Repository
public interface PendaftaranServisRepository extends JpaRepository<PendaftaranServis, Long> {

    long countByStatusNotIn(Collection<StatusServis> statuses);

    default long countAktif() {
        return countByStatusNotIn(EnumSet.of(StatusServis.SELESAI, StatusServis.DIBATALKAN));
    }

    List<PendaftaranServis> findAllByOrderByTanggalDiajukanDesc(Pageable pageable);

    boolean existsByPelangganId(Long pelangganId);

    boolean existsByKendaraanId(Long kendaraanId);

    /**
     * Nomor antrean maksimum pada satu rentang tanggal, dipakai agar nomor
     * harian tidak bentrok setelah ada pendaftaran yang dibatalkan.
     */
    @Query("SELECT COALESCE(MAX(p.nomorAntrean), 0) FROM PendaftaranServis p "
            + "WHERE p.tanggalDiajukan >= :start AND p.tanggalDiajukan < :end")
    int maxNomorAntreanByTanggal(@Param("start") LocalDateTime start,
                                 @Param("end") LocalDateTime end);
}

```

## src/main/java/kaboygarage/repository/PesananRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.Pesanan;
import kaboygarage.model.StatusPesanan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

/**
 * Spring Data JPA Repository untuk Pesanan.
 */
@Repository
public interface PesananRepository extends JpaRepository<Pesanan, Long> {

    /**
     * Derived query agar tidak membandingkan enum dengan string literal
     * (rawan error di Hibernate 6).
     */
    long countByStatusNotIn(Collection<StatusPesanan> statuses);

    default long countAktif() {
        return countByStatusNotIn(EnumSet.of(StatusPesanan.SELESAI, StatusPesanan.DIBATALKAN));
    }

    List<Pesanan> findAllByOrderByTanggalDibuatDesc(Pageable pageable);

    boolean existsByPelangganId(Long pelangganId);
}

```

## src/main/java/kaboygarage/repository/SparePartRepository.java

`$lang
package kaboygarage.repository;

import kaboygarage.model.SparePart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository untuk SparePart.
 */
@Repository
public interface SparePartRepository extends JpaRepository<SparePart, Long> {

    @Query("FROM SparePart WHERE LOWER(kode) LIKE LOWER(:pola) OR LOWER(nama) LIKE LOWER(:pola) OR LOWER(merk) LIKE LOWER(:pola) ORDER BY kode")
    List<SparePart> findByKeyword(@Param("pola") String pola);

    @Query("FROM SparePart WHERE stok <= stokMinimal ORDER BY stok, kode")
    List<SparePart> findMenipis();

    @Query("SELECT COUNT(*) FROM SparePart WHERE stok <= stokMinimal")
    long countMenipis();

    /**
     * Kunci baris spare part saat membuat pesanan agar dua pesanan bersamaan
     * tidak bisa menjual stok yang sama (race condition).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SparePart s WHERE s.id = :id")
    Optional<SparePart> findByIdForUpdate(@Param("id") Long id);
}

```

## src/main/java/kaboygarage/service/AuthService.java

`$lang
package kaboygarage.service;

import kaboygarage.model.Admin;
import kaboygarage.repository.AdminRepository;
import kaboygarage.util.PasswordUtil;
import kaboygarage.util.Validasi;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Service autentikasi admin.
 */
@Service
public class AuthService {

    @Autowired
    private AdminRepository adminRepository;

    public Admin login(String username, String password) {
        String user = Validasi.wajibIsi(username, "Username");
        String pass = Validasi.wajibIsi(password, "Password");
        
        Admin admin = adminRepository.findByUsername(user);
        if (admin == null || !admin.isAktif()) {
            return null;
        }
        if (!PasswordUtil.cocok(pass, admin.getPasswordHash())) {
            return null;
        }
        return admin;
    }
}

```

## src/main/java/kaboygarage/service/DashboardService.java

`$lang
package kaboygarage.service;

import kaboygarage.dto.Statistik;
import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.Pesanan;
import kaboygarage.model.SparePart;
import kaboygarage.repository.PelangganRepository;
import kaboygarage.repository.PendaftaranServisRepository;
import kaboygarage.repository.PesananRepository;
import kaboygarage.repository.SparePartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service yang menyiapkan ringkasan data untuk dashboard.
 */
@Service
public class DashboardService {

    @Autowired
    private SparePartRepository sparePartRepository;

    @Autowired
    private PesananRepository pesananRepository;

    @Autowired
    private PendaftaranServisRepository servisRepository;

    @Autowired
    private PelangganRepository pelangganRepository;

    public Statistik statistik() {
        return new Statistik(
                (int) sparePartRepository.count(),
                (int) pesananRepository.countAktif(),
                (int) servisRepository.countAktif(),
                (int) pelangganRepository.count(),
                (int) sparePartRepository.countMenipis());
    }

    public List<SparePart> stokMenipis() {
        return sparePartRepository.findMenipis();
    }

    public List<Pesanan> pesananTerbaru(int jumlah) {
        if (jumlah <= 0) {
            return List.of();
        }
        return pesananRepository.findAllByOrderByTanggalDibuatDesc(
                PageRequest.of(0, jumlah));
    }

    public List<PendaftaranServis> antreanTerbaru(int jumlah) {
        if (jumlah <= 0) {
            return List.of();
        }
        return servisRepository.findAllByOrderByTanggalDiajukanDesc(
                PageRequest.of(0, jumlah));
    }
}

```

## src/main/java/kaboygarage/service/PelangganService.java

`$lang
package kaboygarage.service;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.repository.KendaraanRepository;
import kaboygarage.repository.PelangganRepository;
import kaboygarage.repository.PendaftaranServisRepository;
import kaboygarage.repository.PesananRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service pengelolaan pelanggan dan kendaraannya.
 */
@Service
public class PelangganService {

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private KendaraanRepository kendaraanRepository;

    @Autowired
    private PesananRepository pesananRepository;

    @Autowired
    private PendaftaranServisRepository servisRepository;

    public List<Pelanggan> semua() {
        return pelangganRepository.findAll();
    }

    public Pelanggan cari(Long id) {
        return pelangganRepository.findById(id).orElse(null);
    }

    @Transactional
    public void simpan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new AplikasiException("Data pelanggan tidak boleh kosong.");
        }
        pelangganRepository.save(pelanggan);
    }

    /**
     * Pelanggan hanya boleh dihapus jika sudah tidak punya kendaraan,
     * pesanan, atau riwayat servis. Riwayat transaksi tidak boleh hilang
     * hanya karena pelanggan dihapus.
     */
    @Transactional
    public void hapus(Long id) {
        if (id == null) {
            throw new AplikasiException("Pelanggan wajib dipilih.");
        }
        if (!pelangganRepository.existsById(id)) {
            throw new AplikasiException("Pelanggan tidak ditemukan.");
        }
        if (kendaraanRepository.existsByPelangganId(id)
                || pesananRepository.existsByPelangganId(id)
                || servisRepository.existsByPelangganId(id)) {
            throw new AplikasiException(
                    "Pelanggan masih memiliki kendaraan, pesanan, atau riwayat servis. "
                    + "Hapus/arsipkan data terkait terlebih dahulu.");
        }
        pelangganRepository.deleteById(id);
    }

    public List<Kendaraan> kendaraan(Long pelangganId) {
        if (pelangganId == null) {
            throw new AplikasiException("Pelanggan wajib dipilih.");
        }
        return kendaraanRepository.findByPelangganId(pelangganId);
    }

    public List<Kendaraan> semuaKendaraan() {
        return kendaraanRepository.findAll();
    }

    @Transactional
    public void simpanKendaraan(Kendaraan kendaraan) {
        if (kendaraan == null) {
            throw new AplikasiException("Data kendaraan tidak boleh kosong.");
        }
        if (kendaraan.getPelanggan() == null || kendaraan.getPelanggan().getId() == null) {
            throw new AplikasiException("Pilih pelanggan pemilik kendaraan terlebih dahulu.");
        }
        kendaraanRepository.save(kendaraan);
    }

    @Transactional
    public void hapusKendaraan(Long id) {
        if (id == null) {
            throw new AplikasiException("Kendaraan wajib dipilih.");
        }
        if (!kendaraanRepository.existsById(id)) {
            throw new AplikasiException("Kendaraan tidak ditemukan.");
        }
        if (servisRepository.existsByKendaraanId(id)) {
            throw new AplikasiException(
                    "Kendaraan masih memiliki riwayat servis sehingga tidak bisa dihapus.");
        }
        kendaraanRepository.deleteById(id);
    }

    public int totalPelanggan() {
        return (int) pelangganRepository.count();
    }

    public int totalKendaraan() {
        return (int) kendaraanRepository.count();
    }
}

```

## src/main/java/kaboygarage/service/PesananService.java

`$lang
package kaboygarage.service;

import kaboygarage.dto.ItemPesanan;
import kaboygarage.exception.AplikasiException;
import kaboygarage.exception.StokTidakCukupException;
import kaboygarage.model.DetailPesanan;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.Pesanan;
import kaboygarage.model.SparePart;
import kaboygarage.model.StatusPesanan;
import kaboygarage.repository.PesananRepository;
import kaboygarage.repository.SparePartRepository;
import kaboygarage.util.KodeGenerator;
import kaboygarage.util.Validasi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service pembuatan pesanan dan perubahan statusnya.
 */
@Service
public class PesananService {

    @Autowired
    private PesananRepository pesananRepository;

    @Autowired
    private SparePartRepository sparePartRepository;

    @Transactional
    public Pesanan buatPesanan(Pelanggan pelanggan, List<ItemPesanan> items, String catatan) {
        Validasi.wajibAda(pelanggan, "Pelanggan");
        if (items == null || items.isEmpty()) {
            throw new AplikasiException("Tambahkan minimal satu spare part ke pesanan.");
        }

        Pesanan pesanan = new Pesanan(KodeGenerator.kodePesanan(), pelanggan);
        for (ItemPesanan item : items) {
            if (item.getSparePart() == null || item.getSparePart().getId() == null) {
                throw new AplikasiException("Spare part pesanan tidak valid.");
            }
            SparePart terkini = sparePartRepository.findByIdForUpdate(item.getSparePart().getId())
                    .orElseThrow(() -> new AplikasiException("Spare part sudah tidak tersedia di katalog."));
            
            if (terkini.getStok() < item.getJumlah()) {
                throw new StokTidakCukupException(terkini.getNama(), terkini.getStok(), item.getJumlah());
            }
            
            pesanan.tambahDetail(terkini, item.getJumlah());
        }
        pesanan.setCatatan(catatan == null ? null : catatan.trim());

        // Kurangi stok
        for (DetailPesanan detail : pesanan.getDetail()) {
            SparePart sp = detail.getSparePart();
            sp.kurangiStok(detail.getJumlah());
            sparePartRepository.save(sp);
        }

        return pesananRepository.save(pesanan);
    }

    public List<Pesanan> semua() {
        return pesananRepository.findAll();
    }

    public Pesanan cari(Long id) {
        return pesananRepository.findById(id).orElse(null);
    }

    public List<Pesanan> terbaru(int jumlah) {
        if (jumlah <= 0) {
            return List.of();
        }
        return pesananRepository.findAllByOrderByTanggalDibuatDesc(
                PageRequest.of(0, jumlah));
    }

    @Transactional
    public Pesanan ubahStatus(Long id, StatusPesanan statusBaru) {
        Pesanan pesanan = pesananRepository.findById(id)
                .orElseThrow(() -> new AplikasiException("Pesanan tidak ditemukan."));
        pesanan.ubahStatus(statusBaru);

        if (statusBaru == StatusPesanan.DIBATALKAN) {
            // Kembalikan stok
            for (DetailPesanan detail : pesanan.getDetail()) {
                SparePart sp = detail.getSparePart();
                sp.tambahStok(detail.getJumlah());
                sparePartRepository.save(sp);
            }
        }

        return pesananRepository.save(pesanan);
    }

    public Pesanan batalkan(Long id) {
        return ubahStatus(id, StatusPesanan.DIBATALKAN);
    }

    public int totalAktif() {
        return (int) pesananRepository.countAktif();
    }
}


```

## src/main/java/kaboygarage/service/SparePartService.java

`$lang
package kaboygarage.service;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.SparePart;
import kaboygarage.repository.SparePartRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service pengelolaan katalog spare part.
 */
@Service
public class SparePartService {

    @Autowired
    private SparePartRepository sparePartRepository;

    public List<SparePart> semua() {
        return sparePartRepository.findAll();
    }

    public List<SparePart> cari(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return sparePartRepository.findAll();
        }
        String pola = "%" + keyword.trim() + "%";
        return sparePartRepository.findByKeyword(pola);
    }

    public SparePart cari(Long id) {
        return sparePartRepository.findById(id).orElse(null);
    }

    public void simpan(SparePart sparePart) {
        if (sparePart == null) {
            throw new AplikasiException("Data spare part tidak boleh kosong.");
        }
        try {
            sparePartRepository.save(sparePart);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate entry")) {
                throw new AplikasiException("Kode spare part sudah dipakai. Gunakan kode lain.");
            }
            throw e;
        }
    }

    public void hapus(Long id) {
        if (id == null) {
            throw new AplikasiException("Spare part wajib dipilih.");
        }
        sparePartRepository.deleteById(id);
    }

    public List<SparePart> stokMenipis() {
        return sparePartRepository.findMenipis();
    }

    public int total() {
        return (int) sparePartRepository.count();
    }

    public int totalStokMenipis() {
        return (int) sparePartRepository.countMenipis();
    }

    public String kodeBerikutnya() {
        List<SparePart> semua = sparePartRepository.findAll();
        int maxNum = 0;
        for (SparePart sp : semua) {
            if (sp.getKode() == null) {
                continue;
            }
            // Mendukung format lama SP-001 maupun SP001.
            String angka = sp.getKode().toUpperCase().replace("-", "");
            if (angka.startsWith("SP")) {
                try {
                    int num = Integer.parseInt(angka.substring(2));
                    if (num > maxNum) {
                        maxNum = num;
                    }
                } catch (NumberFormatException ignored) {
                    // kode dengan format lain dilewati
                }
            }
        }
        return String.format("SP-%03d", maxNum + 1);
    }
}

```

## src/main/java/kaboygarage/service/WaitingListService.java

`$lang
package kaboygarage.service;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.JenisServis;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.StatusServis;
import kaboygarage.repository.PendaftaranServisRepository;
import kaboygarage.util.KodeGenerator;
import kaboygarage.util.Validasi;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service pendaftaran servis (waiting list) dan penjadwalannya.
 */
@Service
public class WaitingListService {

    @Autowired
    private PendaftaranServisRepository servisRepository;

    @Transactional
    public PendaftaranServis daftar(Pelanggan pelanggan, Kendaraan kendaraan,
                                    JenisServis jenisServis, String keluhan) {
        Validasi.wajibAda(pelanggan, "Pelanggan");
        Validasi.wajibAda(kendaraan, "Kendaraan");
        Validasi.wajibAda(jenisServis, "Jenis servis");
        if (pelanggan.getId() == null || kendaraan.getId() == null) {
            throw new AplikasiException("Pelanggan dan kendaraan harus sudah tersimpan.");
        }
        if (kendaraan.getPelanggan() == null
                || !pelanggan.getId().equals(kendaraan.getPelanggan().getId())) {
            throw new AplikasiException("Kendaraan yang dipilih bukan milik pelanggan tersebut.");
        }

        LocalDateTime sekarang = LocalDateTime.now();
        LocalDateTime awalHari = sekarang.toLocalDate().atStartOfDay();
        LocalDateTime akhirHari = awalHari.plusDays(1);
        int nomor = servisRepository.maxNomorAntreanByTanggal(awalHari, akhirHari) + 1;
        PendaftaranServis pendaftaran = new PendaftaranServis(
                KodeGenerator.kodeAntreanServis(sekarang, nomor),
                nomor, pelanggan, kendaraan, jenisServis, keluhan);
        return servisRepository.save(pendaftaran);
    }

    public List<PendaftaranServis> semua() {
        return servisRepository.findAll();
    }

    public PendaftaranServis cari(Long id) {
        return servisRepository.findById(id).orElse(null);
    }

    public List<PendaftaranServis> terbaru(int jumlah) {
        if (jumlah <= 0) {
            return List.of();
        }
        return servisRepository.findAllByOrderByTanggalDiajukanDesc(
                PageRequest.of(0, jumlah));
    }

    @Transactional
    public PendaftaranServis jadwalkan(Long id, LocalDateTime jadwal) {
        PendaftaranServis pendaftaran = servisRepository.findById(id)
                .orElseThrow(() -> new AplikasiException("Pendaftaran servis tidak ditemukan."));
        pendaftaran.jadwalkan(jadwal);
        return servisRepository.save(pendaftaran);
    }

    @Transactional
    public PendaftaranServis ubahStatus(Long id, StatusServis statusBaru) {
        PendaftaranServis pendaftaran = servisRepository.findById(id)
                .orElseThrow(() -> new AplikasiException("Pendaftaran servis tidak ditemukan."));
        pendaftaran.ubahStatus(statusBaru);
        return servisRepository.save(pendaftaran);
    }

    public PendaftaranServis batalkan(Long id) {
        return ubahStatus(id, StatusServis.DIBATALKAN);
    }

    public int totalAktif() {
        return (int) servisRepository.countAktif();
    }
}

```

## src/main/java/kaboygarage/tools/GuiSmokeTest.java

`$lang
package kaboygarage.tools;

import kaboygarage.ApplicationContextHolder;
import kaboygarage.KaboyGarageApplication;
import kaboygarage.gui.LoginFrame;
import kaboygarage.gui.MainFrame;
import kaboygarage.model.Admin;
import kaboygarage.service.AuthService;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.SwingUtilities;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Uji inisialisasi seluruh frame/panel Swing dengan bean Spring.
 * Jalankan dengan:
 * mvn exec:java -Dexec.mainClass=kaboygarage.tools.GuiSmokeTest
 */
public final class GuiSmokeTest {

    private GuiSmokeTest() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[SKIP] Environment headless, GUI smoke test tidak dijalankan.");
            return;
        }

        ConfigurableApplicationContext context = new SpringApplicationBuilder(KaboyGarageApplication.class)
                .web(WebApplicationType.NONE)
                .headless(false)
                .run(args);
        ApplicationContextHolder.setApplicationContext(context);

        AtomicReference<Throwable> error = new AtomicReference<>();
        try {
            Admin admin = context.getBean(AuthService.class).login("admin", "admin123");
            if (admin == null) {
                throw new IllegalStateException("Login admin gagal. Pastikan database sudah di-seed.");
            }

            SwingUtilities.invokeAndWait(() -> {
                try {
                    LoginFrame login = new LoginFrame(context);
                    login.dispose();

                    MainFrame main = new MainFrame(admin);
                    main.dispose();
                } catch (Throwable ex) {
                    error.set(ex);
                }
            });

            if (error.get() != null) {
                throw new IllegalStateException("GUI gagal diinisialisasi", error.get());
            }
            System.out.println("SEMUA GUI SMOKE TEST LULUS.");
        } catch (Throwable ex) {
            System.out.println("GUI SMOKE TEST GAGAL: " + ex.getMessage());
            ex.printStackTrace(System.out);
            System.exit(1);
        } finally {
            context.close();
        }
    }
}

```

## src/main/java/kaboygarage/tools/SmokeTest.java

`$lang
package kaboygarage.tools;

import kaboygarage.KaboyGarageApplication;
import kaboygarage.dto.ItemPesanan;
import kaboygarage.dto.Statistik;
import kaboygarage.exception.StokTidakCukupException;
import kaboygarage.model.Admin;
import kaboygarage.model.JenisServis;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.Pesanan;
import kaboygarage.model.SparePart;
import kaboygarage.model.StatusPesanan;
import kaboygarage.model.StatusServis;
import kaboygarage.service.AuthService;
import kaboygarage.service.DashboardService;
import kaboygarage.service.PelangganService;
import kaboygarage.service.PesananService;
import kaboygarage.service.SparePartService;
import kaboygarage.service.WaitingListService;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Smoke test database + service. Jalankan dengan:
 * mvn exec:java -Dexec.mainClass=kaboygarage.tools.SmokeTest
 */
public final class SmokeTest {

    private SmokeTest() {
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext context = new SpringApplicationBuilder(KaboyGarageApplication.class)
                .web(WebApplicationType.NONE)
                .headless(true)
                .run(args);

        DataSource dataSource = context.getBean(DataSource.class);
        Long pelangganId = null;
        boolean gagal = false;

        try {
            try (Connection connection = dataSource.getConnection()) {
                System.out.println("Database : "
                        + connection.getMetaData().getDatabaseProductName() + " "
                        + connection.getMetaData().getDatabaseProductVersion());
            }

            AuthService authService = context.getBean(AuthService.class);
            Admin admin = authService.login("admin", "admin123");
            cek(admin != null, "login admin / admin123");
            cek("Admin".equals(admin.getPeran()), "polymorphism Admin.getPeran()");

            // AuthService sengaja mengembalikan null (bukan exception) untuk
            // kredensial salah; GUI yang menerjemahkan ke pesan error.
            cek(authService.login("admin", "password-salah") == null,
                    "login password salah ditolak");

            SparePartService sparePartService = context.getBean(SparePartService.class);
            List<SparePart> katalog = sparePartService.semua();
            cek(katalog.size() >= 5, "katalog spare part terbaca (" + katalog.size() + ")");
            SparePart part1 = katalog.get(0);
            SparePart part2 = katalog.get(1);
            int stokAwal1 = part1.getStok();

            String suffix = String.valueOf(System.currentTimeMillis());
            suffix = suffix.substring(Math.max(0, suffix.length() - 8));

            PelangganService pelangganService = context.getBean(PelangganService.class);
            Pelanggan pelanggan = new Pelanggan(
                    "Pelanggan Uji " + suffix, "0812" + suffix,
                    "uji" + suffix + "@example.com", "Jl. Pengujian No. 1");
            pelangganService.simpan(pelanggan);
            pelangganId = pelanggan.getId();
            cek(pelangganId != null, "CREATE pelanggan");
            cek("Pelanggan".equals(pelanggan.getPeran()),
                    "polymorphism Pelanggan.getPeran()");

            Kendaraan kendaraan = new Kendaraan(
                    pelanggan, "Honda", "Vario Uji", "B " + suffix + " UJI", 2022);
            pelangganService.simpanKendaraan(kendaraan);
            cek(kendaraan.getId() != null, "CREATE kendaraan");
            cek(pelangganService.kendaraan(pelangganId).size() == 1,
                    "relasi pelanggan - kendaraan");

            PesananService pesananService = context.getBean(PesananService.class);
            List<ItemPesanan> items = new ArrayList<>();
            items.add(new ItemPesanan(part1, 2));
            items.add(new ItemPesanan(part2, 1));
            Pesanan pesanan = pesananService.buatPesanan(pelanggan, items, "Smoke test");
            cek(pesanan.getId() != null, "CREATE pesanan + detail");
            cek(pesanan.hitungTotal().signum() > 0, "total pesanan dihitung");
            cek(pesanan.getStatus() == StatusPesanan.BARU, "status awal pesanan BARU");

            SparePart setelahPesan = sparePartService.cari(part1.getId());
            cek(setelahPesan.getStok() == stokAwal1 - 2,
                    "stok berkurang otomatis setelah pesanan");

            int stokSebelumGagal = sparePartService.cari(part1.getId()).getStok();
            try {
                pesananService.buatPesanan(pelanggan,
                        Arrays.asList(new ItemPesanan(part1, stokSebelumGagal + 1)),
                        "Stok tidak cukup");
                cek(false, "stok tidak cukup ditolak");
            } catch (StokTidakCukupException e) {
                cek(true, "stok tidak cukup ditolak");
            }
            cek(sparePartService.cari(part1.getId()).getStok() == stokSebelumGagal,
                    "rollback stok saat pesanan gagal");

            pesananService.ubahStatus(pesanan.getId(), StatusPesanan.DIPROSES);
            cek(pesananService.cari(pesanan.getId()).getStatus() == StatusPesanan.DIPROSES,
                    "status pesanan BARU -> DIPROSES");
            pesananService.ubahStatus(pesanan.getId(), StatusPesanan.SIAP_DIAMBIL);
            cek(pesananService.cari(pesanan.getId()).getStatus() == StatusPesanan.SIAP_DIAMBIL,
                    "status pesanan DIPROSES -> SIAP DIAMBIL");
            pesananService.ubahStatus(pesanan.getId(), StatusPesanan.SELESAI);
            cek(pesananService.cari(pesanan.getId()).getStatus() == StatusPesanan.SELESAI,
                    "status pesanan SIAP DIAMBIL -> SELESAI");

            Pesanan pesananBatal = pesananService.buatPesanan(
                    pelanggan, Arrays.asList(new ItemPesanan(part2, 1)), "Akan dibatalkan");
            int stokSebelumBatal = sparePartService.cari(part2.getId()).getStok();
            pesananService.batalkan(pesananBatal.getId());
            cek(sparePartService.cari(part2.getId()).getStok() == stokSebelumBatal + 1,
                    "pembatalan pesanan mengembalikan stok");
            cek(pesananService.cari(pesananBatal.getId()).getStatus()
                    == StatusPesanan.DIBATALKAN, "status pesanan DIBATALKAN");

            WaitingListService waitingListService = context.getBean(WaitingListService.class);
            PendaftaranServis servis = waitingListService.daftar(
                    pelanggan, kendaraan, JenisServis.SERVIS_RINGAN,
                    "Keluhan uji integrasi waiting list");
            cek(servis.getId() != null, "CREATE pendaftaran servis");
            cek(servis.getStatus() == StatusServis.MENUNGGU, "status awal servis MENUNGGU");

            LocalDateTime jadwal = LocalDateTime.now().plusDays(1)
                    .withHour(10).withMinute(0).withSecond(0).withNano(0);
            waitingListService.jadwalkan(servis.getId(), jadwal);
            cek(waitingListService.cari(servis.getId()).getStatus()
                    == StatusServis.DIJADWALKAN, "jadwal servis disimpan");
            waitingListService.ubahStatus(servis.getId(), StatusServis.DIKERJAKAN);
            cek(waitingListService.cari(servis.getId()).getStatus()
                    == StatusServis.DIKERJAKAN, "status servis DIJADWALKAN -> DIKERJAKAN");
            waitingListService.ubahStatus(servis.getId(), StatusServis.SELESAI);
            cek(waitingListService.cari(servis.getId()).getStatus()
                    == StatusServis.SELESAI, "status servis DIKERJAKAN -> SELESAI");

            Statistik statistik = context.getBean(DashboardService.class).statistik();
            cek(statistik.getTotalSparePart() >= 5, "statistik dashboard terbaca");
            System.out.println("           spare part=" + statistik.getTotalSparePart()
                    + ", pesanan aktif=" + statistik.getPesananAktif()
                    + ", antrean aktif=" + statistik.getAntreanAktif()
                    + ", pelanggan=" + statistik.getTotalPelanggan());

            System.out.println();
            System.out.println("SEMUA SMOKE TEST LULUS.");
        } catch (Throwable ex) {
            System.out.println();
            System.out.println("SMOKE TEST GAGAL: " + ex.getMessage());
            ex.printStackTrace(System.out);
            gagal = true;
        } finally {
            bersihkan(dataSource, pelangganId);
            context.close();
        }
        if (gagal) {
            System.exit(1);
        }
    }

    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new IllegalStateException("Gagal: " + pesan);
        }
        System.out.println("[OK] " + pesan);
    }

    /**
     * Menghapus data uji dan mengembalikan stok pesanan yang belum dibatalkan.
     */
    private static void bersihkan(DataSource dataSource, Long pelangganId) {
        if (pelangganId == null) {
            return;
        }
        System.out.println();
        System.out.println("Membersihkan data uji...");
        try (Connection connection = dataSource.getConnection()) {
            String restore = "UPDATE spare_part sp JOIN ("
                    + "SELECT d.spare_part_id, SUM(d.jumlah) AS qty "
                    + "FROM detail_pesanan d JOIN pesanan p ON p.id = d.pesanan_id "
                    + "WHERE p.pelanggan_id = ? AND p.status <> 'DIBATALKAN' "
                    + "GROUP BY d.spare_part_id"
                    + ") x ON x.spare_part_id = sp.id "
                    + "SET sp.stok = sp.stok + x.qty";
            try (PreparedStatement statement = connection.prepareStatement(restore)) {
                statement.setLong(1, pelangganId);
                statement.executeUpdate();
            }
            hapus(connection, "DELETE FROM pesanan WHERE pelanggan_id = ?", pelangganId);
            hapus(connection, "DELETE FROM pendaftaran_servis WHERE pelanggan_id = ?", pelangganId);
            hapus(connection, "DELETE FROM kendaraan WHERE pelanggan_id = ?", pelangganId);
            hapus(connection, "DELETE FROM pelanggan WHERE id = ?", pelangganId);
            System.out.println("[OK] data uji dibersihkan");
        } catch (Exception ex) {
            System.out.println("[PERINGATAN] gagal membersihkan data uji: " + ex.getMessage());
        }
    }

    private static void hapus(Connection connection, String sql, Long id) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}

```

## src/main/java/kaboygarage/util/KodeGenerator.java

`$lang
package kaboygarage.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Pembuat kode transaksi yang mudah dibaca, misalnya PSN-20261030-4821.
 */
public final class KodeGenerator {

    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("yyyyMMdd");

    private KodeGenerator() {
    }

    public static String kodePesanan() {
        return "PSN-" + LocalDateTime.now().format(TANGGAL) + "-" + nomorAcak();
    }

    public static String kodeAntreanServis(LocalDateTime waktu) {
        return "SRV-" + waktu.format(TANGGAL) + "-" + nomorAcak();
    }

    /**
     * Kode antrean memakai nomor urut harian agar dijamin unik per hari.
     */
    public static String kodeAntreanServis(LocalDateTime waktu, int nomorAntrean) {
        return "SRV-" + waktu.format(TANGGAL) + "-" + String.format("%04d", nomorAntrean);
    }

    private static String nomorAcak() {
        return String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}

```

## src/main/java/kaboygarage/util/PasswordUtil.java

`$lang
package kaboygarage.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitas hash password admin.
 *
 * <p>Catatan: untuk kebutuhan praktikum dipakai SHA-256. Pada aplikasi produksi
 * sebaiknya gunakan algoritma khusus password seperti BCrypt/Argon2.</p>
 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String passwordAsli) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(passwordAsli.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia", ex);
        }
    }

    public static boolean cocok(String passwordAsli, String passwordTersimpan) {
        if (passwordAsli == null || passwordTersimpan == null) {
            return false;
        }
        return hash(passwordAsli).equalsIgnoreCase(passwordTersimpan);
    }
}

```

## src/main/java/kaboygarage/util/ReportGenerator.java

`$lang
package kaboygarage.util;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@Component
public class ReportGenerator {

    @Autowired
    private DataSource dataSource;

    /** Fallback saat desain dibuka dari folder project (mis. Jaspersoft Studio). */
    private static final String REPORTS_DIR = "Reports/";

    public void generatePelangganReport() throws Exception {
        generateReport("PelangganReport.jrxml", "Laporan Pelanggan");
    }

    public void generatePesananReport() throws Exception {
        generateReport("PesananReport.jrxml", "Laporan Pesanan");
    }

    public void generateSparepartReport() throws Exception {
        generateReport("SparepartReport.jrxml", "Laporan Spare Part");
    }

    /**
     * Menampilkan ketiga laporan dalam satu JasperViewer.
     */
    public void generateGabunganReport() throws Exception {
        JasperPrint gabungan = buatGabungan();
        JasperViewer.viewReport(gabungan, false);
    }

    /**
     * Mengekspor ketiga laporan menjadi satu file PDF.
     */
    public void generateGabunganReportPDF(String outputPath) throws Exception {
        JasperPrint gabungan = buatGabungan();
        JasperExportManager.exportReportToPdfFile(gabungan, outputPath);
    }

    /**
     * Menghasilkan PDF gabungan sebagai byte array untuk endpoint web.
     */
    public byte[] generateGabunganReportPdfBytes() throws Exception {
        JasperPrint gabungan = buatGabungan();
        return JasperExportManager.exportReportToPdf(gabungan);
    }

    private JasperPrint buatGabungan() throws Exception {
        String[] fileLaporan = {
            "PelangganReport.jrxml",
            "PesananReport.jrxml",
            "SparepartReport.jrxml"
        };
        String[] judulLaporan = {
            "Laporan Pelanggan",
            "Laporan Pesanan",
            "Laporan Spare Part"
        };

        try (Connection connection = dataSource.getConnection()) {
            JasperPrint gabungan = null;

            for (int i = 0; i < fileLaporan.length; i++) {
                JasperReport report = compileReport(fileLaporan[i]);
                Map<String, Object> parameters = new HashMap<>();
                parameters.put("ReportTitle", judulLaporan[i]);

                JasperPrint print = JasperFillManager.fillReport(
                        report, parameters, connection);

                if (gabungan == null) {
                    gabungan = new JasperPrint();
                    gabungan.copyFrom(print);
                } else {
                    for (JRStyle style : print.getStyles()) {
                        gabungan.addStyle(style, true);
                    }
                    for (JRPrintPage page : print.getPages()) {
                        gabungan.addPage(page);
                    }
                }
            }

            if (gabungan == null) {
                throw new JRException("Tidak ada laporan yang bisa dibuat.");
            }
            gabungan.setName("Laporan Gabungan Kaboy Garage");
            return gabungan;
        }
    }

    public void generatePelangganReportPDF(String outputPath) throws Exception {
        generateReportPDF("PelangganReport.jrxml", outputPath);
    }

    public void generatePesananReportPDF(String outputPath) throws Exception {
        generateReportPDF("PesananReport.jrxml", outputPath);
    }

    public void generateSparepartReportPDF(String outputPath) throws Exception {
        generateReportPDF("SparepartReport.jrxml", outputPath);
    }

    private void generateReport(String fileName, String reportTitle) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            JasperReport jasperReport = compileReport(fileName);
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("ReportTitle", reportTitle);

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    jasperReport, parameters, connection);
            JasperViewer.viewReport(jasperPrint, false);
        }
    }

    private void generateReportPDF(String fileName, String outputPath) throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            JasperReport jasperReport = compileReport(fileName);
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    jasperReport, new HashMap<>(), connection);
            JasperExportManager.exportReportToPdfFile(jasperPrint, outputPath);
        }
    }

    /**
     * Prioritas: resource di dalam JAR (classpath:/reports/...), lalu file
     * Reports/ di folder project agar tetap nyaman saat diedit dari Studio.
     */
    private JasperReport compileReport(String fileName) throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/reports/" + fileName)) {
            if (input != null) {
                return JasperCompileManager.compileReport(input);
            }
        }

        File file = new File(REPORTS_DIR + fileName);
        if (file.isFile()) {
            return JasperCompileManager.compileReport(file.getAbsolutePath());
        }

        throw new JRException("File laporan tidak ditemukan: " + fileName
                + " (classpath:/reports/ atau " + file.getAbsolutePath() + ")");
    }
}

```

## src/main/java/kaboygarage/util/StudioConnector.java

`$lang
package kaboygarage.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Jembatan antara aplikasi NetBeans dan Jaspersoft Studio.
 *
 * <p>Kedua aplikasi memakai file .jrxml yang SAMA di folder {@code Reports/}.
 * Class ini membuka file desain tersebut langsung di Jaspersoft Studio,
 * sehingga hasil edit di Studio langsung dipakai aplikasi Swing saat dijalankan.</p>
 */
public final class StudioConnector {

    private static final String DEFAULT_STUDIO =
            "C:/Program Files/Jaspersoft/Jaspersoft Studio-6.21.2/Jaspersoft Studio.exe";
    private static final String REPORTS_DIR = "Reports/";

    private StudioConnector() {
    }

    /**
     * Path executable Jaspersoft Studio.
     * Urutan prioritas: system property {@code kaboy.studio.path},
     * file studio.properties di root project, lalu path default instalasi.
     */
    public static String getStudioPath() {
        Properties props = new Properties();
        props.setProperty("studio.path", DEFAULT_STUDIO);

        File file = new File("studio.properties");
        if (file.isFile()) {
            try (Reader reader = new InputStreamReader(
                    new FileInputStream(file), StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException e) {
                System.err.println("Gagal membaca studio.properties: " + e.getMessage());
            }
        } else {
            try (InputStream input = StudioConnector.class.getResourceAsStream("/studio.properties")) {
                if (input != null) {
                    try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                        props.load(reader);
                    }
                }
            } catch (IOException e) {
                System.err.println("Gagal membaca studio.properties dari classpath: " + e.getMessage());
            }
        }
        return System.getProperty("kaboy.studio.path", props.getProperty("studio.path"));
    }

    /**
     * Membuka file .jrxml di Jaspersoft Studio.
     *
     * @param namaFile nama file, mis. PelangganReport.jrxml
     */
    public static void bukaDiStudio(String namaFile) throws IOException {
        File studio = new File(getStudioPath());
        if (!studio.isFile()) {
            throw new IllegalStateException(
                    "Jaspersoft Studio tidak ditemukan di: " + studio.getAbsolutePath()
                            + "\nUbah studio.path di studio.properties.");
        }

        File laporan = new File(REPORTS_DIR, namaFile);
        if (!laporan.isFile()) {
            throw new IllegalStateException(
                    "File laporan tidak ditemukan: " + laporan.getAbsolutePath());
        }

        new ProcessBuilder(studio.getAbsolutePath(), laporan.getAbsolutePath()).start();
    }
}

```

## src/main/java/kaboygarage/util/Validasi.java

`$lang
package kaboygarage.util;

import kaboygarage.exception.AplikasiException;

import java.math.BigDecimal;

/**
 * Kumpulan validasi sederhana agar aturan data tidak ditulis berulang di
 * service maupun GUI.
 */
public final class Validasi {

    private Validasi() {
    }

    public static String wajibIsi(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new AplikasiException(namaField + " wajib diisi.");
        }
        return nilai.trim();
    }

    public static <T> T wajibAda(T nilai, String namaField) {
        if (nilai == null) {
            throw new AplikasiException(namaField + " wajib dipilih.");
        }
        return nilai;
    }

    public static int wajibPositif(int nilai, String namaField) {
        if (nilai <= 0) {
            throw new AplikasiException(namaField + " harus lebih besar dari 0.");
        }
        return nilai;
    }

    public static void wajibBenar(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AplikasiException(pesan);
        }
    }

    public static BigDecimal parseHarga(String teks) {
        String bersih = wajibIsi(teks, "Harga")
                .replaceAll("(?i)rp", "")
                .replace(" ", "");

        // Normalisasi pemisah ribuan/desimal:
        // 48.000       -> 48000
        // 48.000,50    -> 48000.50
        // 48000,50     -> 48000.50
        // 48000.50     -> 48000.50
        if (bersih.contains(",") && bersih.contains(".")) {
            bersih = bersih.replace(".", "").replace(",", ".");
        } else if (bersih.contains(",")) {
            bersih = bersih.replace(",", ".");
        } else if (bersih.chars().filter(c -> c == '.').count() > 1) {
            bersih = bersih.replace(".", "");
        } else if (bersih.contains(".")) {
            int titik = bersih.lastIndexOf('.');
            int digitDiBelakang = bersih.length() - titik - 1;
            if (digitDiBelakang == 3) {
                bersih = bersih.replace(".", "");
            }
        }

        try {
            BigDecimal nilai = new BigDecimal(bersih);
            if (nilai.signum() <= 0) {
                throw new AplikasiException("Harga harus lebih besar dari 0.");
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new AplikasiException("Harga harus berupa angka, contoh: 48000 atau 48.000,50.");
        }
    }

    public static int parseAngka(String teks, String namaField) {
        try {
            return Integer.parseInt(wajibIsi(teks, namaField));
        } catch (NumberFormatException e) {
            throw new AplikasiException(namaField + " harus berupa angka bulat.");
        }
    }

    public static int parseTahun(String teks) {
        int tahun = parseAngka(teks, "Tahun kendaraan");
        int maksimal = java.time.Year.now().getValue() + 1;
        if (tahun < 1950 || tahun > maksimal) {
            throw new AplikasiException("Tahun kendaraan harus antara 1950 dan " + maksimal + ".");
        }
        return tahun;
    }
}

```

## src/main/java/kaboygarage/web/LaporanWebController.java

`$lang
package kaboygarage.web;

import kaboygarage.util.ReportGenerator;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Endpoint web untuk laporan Kaboy Garage.
 *
 * <p>Tidak memakai login: cukup buka halaman utama lalu klik tombol laporan.
 * PDF yang dihasilkan berisi ketiga laporan dalam satu file.</p>
 */
@RestController
public class LaporanWebController {

    private final ReportGenerator reportGenerator;

    public LaporanWebController(ReportGenerator reportGenerator) {
        this.reportGenerator = reportGenerator;
    }

    @GetMapping("/api/laporan/pdf")
    public ResponseEntity<ByteArrayResource> unduhLaporanPdf() {
        try {
            byte[] pdf = reportGenerator.generateGabunganReportPdfBytes();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentLength(pdf.length);
            headers.setContentDisposition(ContentDisposition.inline()
                    .filename("Laporan-Kaboy-Garage.pdf")
                    .build());

            return new ResponseEntity<>(new ByteArrayResource(pdf), headers, HttpStatus.OK);
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Gagal membuat laporan: " + ex.getMessage(), ex);
        }
    }
}

```

## src/main/resources/application.properties

`$lang
# ============================================================
# Konfigurasi Kaboy Garage
# Nilai dapat ditimpa dengan environment variable DB_URL, DB_USER, DB_PASSWORD
# ============================================================

# MySQL / MariaDB (XAMPP)
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/kaboy_garage?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8}
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.use_sql_comments=true

# Web (halaman laporan di browser)
server.port=8080

# Logging
logging.level.root=INFO
logging.level.kaboygarage=INFO

```

## src/test/java/kaboygarage/KaboyGarageApplicationTests.java

`$lang
package kaboygarage;

import kaboygarage.model.Admin;
import kaboygarage.repository.AdminRepository;
import kaboygarage.repository.PendaftaranServisRepository;
import kaboygarage.repository.PesananRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class KaboyGarageApplicationTests {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PesananRepository pesananRepository;

    @Autowired
    private PendaftaranServisRepository servisRepository;

    @Test
    void contextLoads() {
        assertThat(adminRepository).isNotNull();
    }

    @Test
    void adminBisaDisimpanDanDicari() {
        Admin admin = new Admin("Admin Test", "081200000000", "admin-test",
                "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9");
        adminRepository.save(admin);

        assertThat(adminRepository.findByUsername("admin-test")).isNotNull();
    }

    @Test
    void countAktifMemakaiQueryEnumYangValid() {
        // Memastikan query derived (bukan string literal) berjalan di Hibernate 6.
        assertThat(pesananRepository.countAktif()).isZero();
        assertThat(servisRepository.countAktif()).isZero();
    }
}

```

## src/test/java/kaboygarage/model/PesananTest.java

`$lang
package kaboygarage.model;

import kaboygarage.exception.AplikasiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PesananTest {

    private SparePart part(String kode, String harga) {
        return new SparePart(kode, "Part " + kode, "Merk",
                KategoriSparePart.MESIN, new BigDecimal(harga), 10);
    }

    @Test
    void totalDihitungDariDetailDanHargaSnapshot() {
        Pelanggan pelanggan = new Pelanggan("Budi", "0812", "budi@example.com", "Depok");
        Pesanan pesanan = new Pesanan("PSN-1", pelanggan);
        SparePart oli = part("SP-001", "48000");

        pesanan.tambahDetail(oli, 2);
        assertThat(pesanan.hitungTotal()).isEqualByComparingTo("96000");
        assertThat(pesanan.hitungTotalItem()).isEqualTo(2);

        oli.setHarga(new BigDecimal("50000"));
        assertThat(pesanan.hitungTotal()).isEqualByComparingTo("96000");
    }

    @Test
    void itemSamaDigabungJumlahnya() {
        Pelanggan pelanggan = new Pelanggan("Budi", "0812", null, null);
        Pesanan pesanan = new Pesanan("PSN-2", pelanggan);
        SparePart oli = part("SP-001", "48000");

        pesanan.tambahDetail(oli, 2);
        pesanan.tambahDetail(oli, 3);

        assertThat(pesanan.getDetail()).hasSize(1);
        assertThat(pesanan.getDetail().get(0).getJumlah()).isEqualTo(5);
    }

    @Test
    void alurStatusPesananDivalidasi() {
        Pelanggan pelanggan = new Pelanggan("Budi", "0812", null, null);
        Pesanan pesanan = new Pesanan("PSN-3", pelanggan);

        pesanan.ubahStatus(StatusPesanan.DIPROSES);
        pesanan.ubahStatus(StatusPesanan.SIAP_DIAMBIL);
        pesanan.ubahStatus(StatusPesanan.SELESAI);

        assertThat(pesanan.getStatus()).isEqualTo(StatusPesanan.SELESAI);
        assertThat(pesanan.isSelesai()).isTrue();
    }

    @Test
    void statusTidakBolehMelompat() {
        Pelanggan pelanggan = new Pelanggan("Budi", "0812", null, null);
        Pesanan pesanan = new Pesanan("PSN-4", pelanggan);

        assertThatThrownBy(() -> pesanan.ubahStatus(StatusPesanan.SELESAI))
                .isInstanceOf(AplikasiException.class);
    }
}

```

## src/test/java/kaboygarage/model/SparePartTest.java

`$lang
package kaboygarage.model;

import kaboygarage.exception.StokTidakCukupException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SparePartTest {

    private SparePart sparePart(int stok, int stokMinimal) {
        SparePart part = new SparePart("SP-001", "Oli Mesin", "AHM",
                KategoriSparePart.OLI_CAIRAN, new BigDecimal("48000"), stok);
        part.setStokMinimal(stokMinimal);
        return part;
    }

    @Test
    void kurangiStokMengurangiJumlah() {
        SparePart part = sparePart(10, 3);
        part.kurangiStok(4);
        assertThat(part.getStok()).isEqualTo(6);
    }

    @Test
    void kurangiStokMelebihiJumlahDitolak() {
        SparePart part = sparePart(2, 1);
        assertThatThrownBy(() -> part.kurangiStok(3))
                .isInstanceOf(StokTidakCukupException.class);
        assertThat(part.getStok()).isEqualTo(2);
    }

    @Test
    void statusStokSesuaiBatasMinimal() {
        assertThat(sparePart(0, 3).getStatusStok()).isEqualTo("Habis");
        assertThat(sparePart(2, 3).getStatusStok()).isEqualTo("Menipis");
        assertThat(sparePart(5, 3).getStatusStok()).isEqualTo("Tersedia");
    }
}

```

## src/test/java/kaboygarage/service/PelangganServiceTest.java

`$lang
package kaboygarage.service;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PelangganServiceTest {

    @Autowired
    private PelangganService pelangganService;

    @Autowired
    private WaitingListService waitingListService;

    private Pelanggan pelangganBaru(String suffix) {
        Pelanggan pelanggan = new Pelanggan("Pelanggan " + suffix,
                "0812" + suffix, suffix + "@example.com", "Jl. Uji");
        pelangganService.simpan(pelanggan);
        return pelanggan;
    }

    @Test
    void pelangganTanpaRelasiBolehDihapus() {
        Pelanggan pelanggan = pelangganBaru("000000010");
        Long id = pelanggan.getId();

        pelangganService.hapus(id);

        assertThat(pelangganService.cari(id)).isNull();
    }

    @Test
    void pelangganYangMasihPunyaKendaraanTidakBolehDihapus() {
        Pelanggan pelanggan = pelangganBaru("000000011");
        Kendaraan kendaraan = new Kendaraan(pelanggan, "Yamaha", "NMAX",
                "B " + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), 2023);
        pelangganService.simpanKendaraan(kendaraan);

        assertThatThrownBy(() -> pelangganService.hapus(pelanggan.getId()))
                .isInstanceOf(AplikasiException.class)
                .hasMessageContaining("masih memiliki kendaraan");

        assertThat(pelangganService.cari(pelanggan.getId())).isNotNull();
    }

    @Test
    void kendaraanYangPunyaRiwayatServisTidakBolehDihapus() {
        Pelanggan pelanggan = pelangganBaru("000000012");
        Kendaraan kendaraan = new Kendaraan(pelanggan, "Suzuki", "Nex II",
                "B " + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), 2021);
        pelangganService.simpanKendaraan(kendaraan);
        waitingListService.daftar(pelanggan, kendaraan,
                kaboygarage.model.JenisServis.GANTI_OLI, "Riwayat servis");

        assertThatThrownBy(() -> pelangganService.hapusKendaraan(kendaraan.getId()))
                .isInstanceOf(AplikasiException.class)
                .hasMessageContaining("riwayat servis");

        assertThat(pelangganService.kendaraan(pelanggan.getId())).hasSize(1);
    }
}

```

## src/test/java/kaboygarage/service/PesananServiceIntegrationTest.java

`$lang
package kaboygarage.service;

import kaboygarage.dto.ItemPesanan;
import kaboygarage.exception.StokTidakCukupException;
import kaboygarage.model.KategoriSparePart;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.Pesanan;
import kaboygarage.model.SparePart;
import kaboygarage.model.StatusPesanan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PesananServiceIntegrationTest {

    @Autowired
    private PesananService pesananService;

    @Autowired
    private SparePartService sparePartService;

    @Autowired
    private PelangganService pelangganService;

    private Pelanggan pelanggan;
    private SparePart part;

    @BeforeEach
    void siapkanData() {
        pelanggan = new Pelanggan("Pelanggan Uji", "081200000001",
                "uji@example.com", "Jl. Uji No. 1");
        pelangganService.simpan(pelanggan);

        part = new SparePart("SP-UJI-" + UUID.randomUUID().toString().substring(0, 8),
                "Oli Uji", "Merk Uji", KategoriSparePart.OLI_CAIRAN,
                new BigDecimal("50000"), 10);
        part.setStokMinimal(2);
        sparePartService.simpan(part);
    }

    @Test
    void buatPesananMengurangiStokDanMenggabungkanItemSama() {
        Pesanan pesanan = pesananService.buatPesanan(pelanggan, List.of(
                new ItemPesanan(part, 2),
                new ItemPesanan(part, 1)), "Pesanan uji");

        assertThat(pesanan.getId()).isNotNull();
        assertThat(pesanan.getDetail()).hasSize(1);
        assertThat(pesanan.getDetail().get(0).getJumlah()).isEqualTo(3);
        assertThat(pesanan.hitungTotal()).isEqualByComparingTo("150000");
        assertThat(sparePartService.cari(part.getId()).getStok()).isEqualTo(7);
    }

    @Test
    void stokTidakCukupDitolakTanpaMengubahStok() {
        assertThatThrownBy(() -> pesananService.buatPesanan(pelanggan,
                List.of(new ItemPesanan(part, 11)), "Stok tidak cukup"))
                .isInstanceOf(StokTidakCukupException.class);

        assertThat(sparePartService.cari(part.getId()).getStok()).isEqualTo(10);
    }

    @Test
    void pembatalanMengembalikanStok() {
        Pesanan pesanan = pesananService.buatPesanan(pelanggan,
                List.of(new ItemPesanan(part, 4)), null);
        assertThat(sparePartService.cari(part.getId()).getStok()).isEqualTo(6);

        pesananService.batalkan(pesanan.getId());

        assertThat(pesananService.cari(pesanan.getId()).getStatus())
                .isEqualTo(StatusPesanan.DIBATALKAN);
        assertThat(sparePartService.cari(part.getId()).getStok()).isEqualTo(10);
    }

    @Test
    void daftarTerbaruDiurutkanDariTanggalTerbaru() {
        pesananService.buatPesanan(pelanggan, List.of(new ItemPesanan(part, 1)), "Pertama");
        pesananService.buatPesanan(pelanggan, List.of(new ItemPesanan(part, 1)), "Kedua");

        List<Pesanan> terbaru = pesananService.terbaru(5);

        assertThat(terbaru).hasSize(2);
        assertThat(terbaru).extracting(Pesanan::getTanggalDibuat)
                .isSortedAccordingTo(Comparator.reverseOrder());
    }
}

```

## src/test/java/kaboygarage/service/WaitingListServiceTest.java

`$lang
package kaboygarage.service;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.JenisServis;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.StatusServis;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WaitingListServiceTest {

    @Autowired
    private WaitingListService waitingListService;

    @Autowired
    private PelangganService pelangganService;

    private Pelanggan pelanggan;
    private Kendaraan kendaraan;

    @BeforeEach
    void siapkanData() {
        pelanggan = new Pelanggan("Pelanggan Servis", "081200000002",
                "servis@example.com", "Jl. Servis No. 2");
        pelangganService.simpan(pelanggan);

        kendaraan = new Kendaraan(pelanggan, "Honda", "Vario",
                "B " + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), 2022);
        pelangganService.simpanKendaraan(kendaraan);
    }

    @Test
    void nomorAntreanHarianTidakBertabrakWalauAdaPembatalan() {
        PendaftaranServis pertama = waitingListService.daftar(
                pelanggan, kendaraan, JenisServis.SERVIS_RINGAN, "Keluhan pertama");
        PendaftaranServis kedua = waitingListService.daftar(
                pelanggan, kendaraan, JenisServis.GANTI_OLI, "Keluhan kedua");

        assertThat(pertama.getNomorAntrean()).isEqualTo(1);
        assertThat(kedua.getNomorAntrean()).isEqualTo(2);

        waitingListService.batalkan(pertama.getId());

        PendaftaranServis ketiga = waitingListService.daftar(
                pelanggan, kendaraan, JenisServis.TUNE_UP, "Keluhan ketiga");
        assertThat(ketiga.getNomorAntrean()).isEqualTo(3);
    }

    @Test
    void kendaraanMilikPelangganLainDitolak() {
        Pelanggan lain = new Pelanggan("Pelanggan Lain", "081200000003",
                "lain@example.com", "Jl. Lain No. 3");
        pelangganService.simpan(lain);

        assertThatThrownBy(() -> waitingListService.daftar(
                lain, kendaraan, JenisServis.SERVIS_RINGAN, "Keluhan"))
                .isInstanceOf(AplikasiException.class)
                .hasMessageContaining("bukan milik pelanggan");
    }

    @Test
    void penjadwalanMengubahStatusKeDijadwalkan() {
        PendaftaranServis pendaftaran = waitingListService.daftar(
                pelanggan, kendaraan, JenisServis.SERVIS_BESAR, "Keluhan besar");
        assertThat(pendaftaran.getStatus()).isEqualTo(StatusServis.MENUNGGU);

        LocalDateTime jadwal = LocalDateTime.now().plusDays(1)
                .withHour(9).withMinute(0).withSecond(0).withNano(0);
        waitingListService.jadwalkan(pendaftaran.getId(), jadwal);

        PendaftaranServis tersimpan = waitingListService.cari(pendaftaran.getId());
        assertThat(tersimpan.getStatus()).isEqualTo(StatusServis.DIJADWALKAN);
        assertThat(tersimpan.getJadwalServis()).isEqualTo(jadwal);
        assertThat(tersimpan.getEstimasiSelesai()).isEqualTo(jadwal.plusMinutes(180));
    }
}

```

## src/test/java/kaboygarage/util/ValidasiTest.java

`$lang
package kaboygarage.util;

import kaboygarage.exception.AplikasiException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidasiTest {

    @Test
    void parseHargaMendukungFormatIndonesiaDanDesimal() {
        assertThat(Validasi.parseHarga("48000")).isEqualByComparingTo("48000");
        assertThat(Validasi.parseHarga("48.000")).isEqualByComparingTo("48000");
        assertThat(Validasi.parseHarga("48.000,50")).isEqualByComparingTo("48000.50");
        assertThat(Validasi.parseHarga("48000,50")).isEqualByComparingTo("48000.50");
        assertThat(Validasi.parseHarga("48000.50")).isEqualByComparingTo("48000.50");
        assertThat(Validasi.parseHarga("Rp 1.250.000")).isEqualByComparingTo("1250000");
    }

    @Test
    void parseHargaNolAtauNegatifDitolak() {
        assertThatThrownBy(() -> Validasi.parseHarga("0"))
                .isInstanceOf(AplikasiException.class);
        assertThatThrownBy(() -> Validasi.parseHarga("-1000"))
                .isInstanceOf(AplikasiException.class);
    }

    @Test
    void parseHargaBukanAngkaDitolak() {
        assertThatThrownBy(() -> Validasi.parseHarga("abc"))
                .isInstanceOf(AplikasiException.class);
    }
}

```

## src/test/resources/application-test.properties

`$lang
spring.datasource.url=jdbc:h2:mem:kaboy_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.show-sql=false
spring.main.web-application-type=none
logging.level.root=WARN

```


