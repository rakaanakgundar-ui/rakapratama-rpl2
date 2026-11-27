package kaboygarage.repository;

import kaboygarage.model.SparePart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository untuk SparePart.
 */
@Repository
public interface SparePartRepository extends JpaRepository<SparePart, Long> {

    @Query("FROM SparePart WHERE LOWER(kode) LIKE LOWER(:pola) OR LOWER(nama) LIKE LOWER(:pola) OR LOWER(merk) LIKE LOWER(:pola) ORDER BY kode")
    List<SparePart> findByKeyword(@Param("pola") String pola);

    @Query("FROM SparePart WHERE stok <= stokMinimal ORDER BY stok, kode")
    List<SparePart> findMenipis();

    @Query("SELECT COUNT(*) FROM SparePart WHERE stok <= stokMinimal")
    long countMenipis();

    /**
     * Kunci baris spare part saat membuat pesanan agar dua pesanan bersamaan
     * tidak bisa menjual stok yang sama (race condition).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SparePart s WHERE s.id = :id")
    Optional<SparePart> findByIdForUpdate(@Param("id") Long id);
}
