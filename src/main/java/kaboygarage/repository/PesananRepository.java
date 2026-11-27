package kaboygarage.repository;

import kaboygarage.model.Pesanan;
import kaboygarage.model.StatusPesanan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

/**
 * Spring Data JPA Repository untuk Pesanan.
 */
@Repository
public interface PesananRepository extends JpaRepository<Pesanan, Long> {

    /**
     * Derived query agar tidak membandingkan enum dengan string literal
     * (rawan error di Hibernate 6).
     */
    long countByStatusNotIn(Collection<StatusPesanan> statuses);

    default long countAktif() {
        return countByStatusNotIn(EnumSet.of(StatusPesanan.SELESAI, StatusPesanan.DIBATALKAN));
    }

    List<Pesanan> findAllByOrderByTanggalDibuatDesc(Pageable pageable);

    boolean existsByPelangganId(Long pelangganId);
}
