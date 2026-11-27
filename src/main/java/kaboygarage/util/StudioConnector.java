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
