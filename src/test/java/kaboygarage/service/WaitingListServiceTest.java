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
