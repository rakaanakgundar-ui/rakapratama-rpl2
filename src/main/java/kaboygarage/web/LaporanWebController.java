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
