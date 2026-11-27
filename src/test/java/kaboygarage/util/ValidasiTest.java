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
