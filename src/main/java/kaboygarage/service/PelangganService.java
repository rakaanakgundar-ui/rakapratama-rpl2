package kaboygarage.service;

import kaboygarage.exception.AplikasiException;
import kaboygarage.model.Kendaraan;
import kaboygarage.model.Pelanggan;
import kaboygarage.repository.KendaraanRepository;
import kaboygarage.repository.PelangganRepository;
import kaboygarage.repository.PendaftaranServisRepository;
import kaboygarage.repository.PesananRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service pengelolaan pelanggan dan kendaraannya.
 */
@Service
public class PelangganService {

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private KendaraanRepository kendaraanRepository;

    @Autowired
    private PesananRepository pesananRepository;

    @Autowired
    private PendaftaranServisRepository servisRepository;

    public List<Pelanggan> semua() {
        return pelangganRepository.findAll();
    }

    public Pelanggan cari(Long id) {
        return pelangganRepository.findById(id).orElse(null);
    }

    @Transactional
    public void simpan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new AplikasiException("Data pelanggan tidak boleh kosong.");
        }
        pelangganRepository.save(pelanggan);
    }

    /**
     * Pelanggan hanya boleh dihapus jika sudah tidak punya kendaraan,
     * pesanan, atau riwayat servis. Riwayat transaksi tidak boleh hilang
     * hanya karena pelanggan dihapus.
     */
    @Transactional
    public void hapus(Long id) {
        if (id == null) {
            throw new AplikasiException("Pelanggan wajib dipilih.");
        }
        if (!pelangganRepository.existsById(id)) {
            throw new AplikasiException("Pelanggan tidak ditemukan.");
        }
        if (kendaraanRepository.existsByPelangganId(id)
                || pesananRepository.existsByPelangganId(id)
                || servisRepository.existsByPelangganId(id)) {
            throw new AplikasiException(
                    "Pelanggan masih memiliki kendaraan, pesanan, atau riwayat servis. "
                    + "Hapus/arsipkan data terkait terlebih dahulu.");
        }
        pelangganRepository.deleteById(id);
    }

    public List<Kendaraan> kendaraan(Long pelangganId) {
        if (pelangganId == null) {
            throw new AplikasiException("Pelanggan wajib dipilih.");
        }
        return kendaraanRepository.findByPelangganId(pelangganId);
    }

    public List<Kendaraan> semuaKendaraan() {
        return kendaraanRepository.findAll();
    }

    @Transactional
    public void simpanKendaraan(Kendaraan kendaraan) {
        if (kendaraan == null) {
            throw new AplikasiException("Data kendaraan tidak boleh kosong.");
        }
        if (kendaraan.getPelanggan() == null || kendaraan.getPelanggan().getId() == null) {
            throw new AplikasiException("Pilih pelanggan pemilik kendaraan terlebih dahulu.");
        }
        kendaraanRepository.save(kendaraan);
    }

    @Transactional
    public void hapusKendaraan(Long id) {
        if (id == null) {
            throw new AplikasiException("Kendaraan wajib dipilih.");
        }
        if (!kendaraanRepository.existsById(id)) {
            throw new AplikasiException("Kendaraan tidak ditemukan.");
        }
        if (servisRepository.existsByKendaraanId(id)) {
            throw new AplikasiException(
                    "Kendaraan masih memiliki riwayat servis sehingga tidak bisa dihapus.");
        }
        kendaraanRepository.deleteById(id);
    }

    public int totalPelanggan() {
        return (int) pelangganRepository.count();
    }

    public int totalKendaraan() {
        return (int) kendaraanRepository.count();
    }
}
