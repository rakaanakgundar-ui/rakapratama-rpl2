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
