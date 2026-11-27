package kaboygarage.repository;

import kaboygarage.model.PendaftaranServis;
import kaboygarage.model.StatusServis;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

/**
 * Spring Data JPA Repository untuk PendaftaranServis.
 */
@Repository
public interface PendaftaranServisRepository extends JpaRepository<PendaftaranServis, Long> {

    long countByStatusNotIn(Collection<StatusServis> statuses);

    default long countAktif() {
        return countByStatusNotIn(EnumSet.of(StatusServis.SELESAI, StatusServis.DIBATALKAN));
    }

    List<PendaftaranServis> findAllByOrderByTanggalDiajukanDesc(Pageable pageable);

    boolean existsByPelangganId(Long pelangganId);

    boolean existsByKendaraanId(Long kendaraanId);

    /**
     * Nomor antrean maksimum pada satu rentang tanggal, dipakai agar nomor
     * harian tidak bentrok setelah ada pendaftaran yang dibatalkan.
     */
    @Query("SELECT COALESCE(MAX(p.nomorAntrean), 0) FROM PendaftaranServis p "
            + "WHERE p.tanggalDiajukan >= :start AND p.tanggalDiajukan < :end")
    int maxNomorAntreanByTanggal(@Param("start") LocalDateTime start,
                                 @Param("end") LocalDateTime end);
}
