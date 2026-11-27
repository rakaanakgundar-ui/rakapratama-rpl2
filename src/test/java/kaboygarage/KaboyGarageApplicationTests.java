package kaboygarage;

import kaboygarage.model.Admin;
import kaboygarage.repository.AdminRepository;
import kaboygarage.repository.PendaftaranServisRepository;
import kaboygarage.repository.PesananRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class KaboyGarageApplicationTests {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PesananRepository pesananRepository;

    @Autowired
    private PendaftaranServisRepository servisRepository;

    @Test
    void contextLoads() {
        assertThat(adminRepository).isNotNull();
    }

    @Test
    void adminBisaDisimpanDanDicari() {
        Admin admin = new Admin("Admin Test", "081200000000", "admin-test",
                "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9");
        adminRepository.save(admin);

        assertThat(adminRepository.findByUsername("admin-test")).isNotNull();
    }

    @Test
    void countAktifMemakaiQueryEnumYangValid() {
        // Memastikan query derived (bukan string literal) berjalan di Hibernate 6.
        assertThat(pesananRepository.countAktif()).isZero();
        assertThat(servisRepository.countAktif()).isZero();
    }
}
