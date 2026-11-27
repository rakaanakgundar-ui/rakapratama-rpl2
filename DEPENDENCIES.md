# Dependensi - Kaboy Garage

## Wajib

| Komponen | Versi | Peran | Sumber |
|---|---|---|---|
| **JDK** | 17+ | Compiler & runtime | Terpasang di sistem / JAVA_HOME |
| **Maven** | 3.9+ | Build & dependency manager | PATH atau `mvnw.cmd` (wrapper) |
| **MySQL / MariaDB** | 5.7+ / 10.x | Database server | XAMPP / server lain |

## Dependensi runtime (pom.xml)

| Dependency | Versi | Fungsi |
|---|---|---|
| `spring-boot-starter-data-jpa` | 3.1.5 | JPA/Hibernate, repository, transaksi |
| `spring-boot-starter-web` | 3.1.5 | Endpoint PDF & halaman statis |
| `mysql-connector-j` | 8.3.0 | Driver JDBC MySQL |
| `jasperreports` | 6.21.5 | Compile/fill/export laporan |
| `jasperreports-fonts` | 6.21.5 | Font konsisten di viewer & PDF |

Spring Boot starter juga membawa SLF4J + Logback, Jackson, dan Tomcat
embedded secara transatif. Tidak ada JAR di folder `lib/` yang perlu di-copy
manual; semuanya diunduh Maven ke `~/.m2/repository`.

## Dependensi test

| Dependency | Versi | Fungsi |
|---|---|---|
| `spring-boot-starter-test` | 3.1.5 | JUnit 5, AssertJ, Mockito, Spring Test |
| `h2` | 2.2.224 | Database in-memory untuk test, tanpa MySQL |

## Opsional

| Tool | Kegunaan |
|---|---|
| XAMPP | MySQL + phpMyAdmin |
| Jaspersoft Studio 6.21.x | Mengedit file `.jrxml` |
| NetBeans / IntelliJ | IDE; cukup import project sebagai **Maven** |
| Git | Version control |

## Verifikasi

```bat
java -version
mvnw.cmd -v
netstat -an | find ":3306"
```

## Override koneksi database

Ubah environment variable sebelum menjalankan aplikasi:

```bat
set DB_URL=jdbc:mysql://localhost:3306/kaboy_garage?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8
set DB_USER=root
set DB_PASSWORD=rahasia
mvnw.cmd spring-boot:run
```

Atau edit langsung `src/main/resources/application.properties`.

## Catatan kompatibilitas

- Compile target **Java 17** (`maven.compiler.release=17`).
- Spring Boot 3.1.5 **tidak berjalan di Java 11**.
- Plugin Maven: compiler 3.11.0, resources 3.3.1, surefire 3.2.2,
  spring-boot 3.1.5, exec 3.1.0, wrapper 3.3.4.

## Troubleshooting

| Error | Penyebab | Solusi |
|---|---|---|
| `UnsupportedClassVersionError` | JDK < 17 | Install JDK 17+ |
| `mvn: command not found` | Maven belum di PATH | Pakai `mvnw.cmd` / `build.bat` |
| `Communications link failure` | MySQL mati / port salah | Start MySQL XAMPP, cek 3306 |
| `Access denied for user 'root'` | Password root tidak kosong | Set `DB_PASSWORD` |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Dependency belum terunduh | `mvnw.cmd clean package` (online sekali) |
| `File laporan tidak ditemukan` | `.jrxml` tidak ikut ke classpath | Pastikan folder `Reports/` ada saat build |
