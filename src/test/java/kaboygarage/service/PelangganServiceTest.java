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
