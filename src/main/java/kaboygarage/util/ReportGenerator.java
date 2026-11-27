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
