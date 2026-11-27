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
