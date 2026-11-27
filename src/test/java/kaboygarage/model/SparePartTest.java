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
