package com.uasray.uas.services;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uasray.uas.models.Buku;
import com.uasray.uas.models.Peminjaman;
import com.uasray.uas.models.Pengembalian;
import com.uasray.uas.repositories.BukuRepository;
import com.uasray.uas.repositories.PeminjamanRepository;
import com.uasray.uas.repositories.PengembalianRepository;

@Service
public class PeminjamanService {
    @Autowired
    PeminjamanRepository peminjamanRepository;

    @Autowired
    PengembalianRepository pengembalianRepository;

    @Autowired
    BukuRepository bukuRepository;

    public List<Peminjaman> getAllPeminjaman() {
        return peminjamanRepository.findAll();  // Mengambil semua transaksi dari database
    }

    public Peminjaman createPeminjaman(Peminjaman Peminjaman) {
        return peminjamanRepository.save(Peminjaman);  // Menyimpan transaksi baru
    }

    public Peminjaman getPeminjamanById(Long id) {
        return peminjamanRepository.findById(id).orElse(null); // Mengembalikan null jika peminjaman tidak ditemukan
    }

    public List<Peminjaman> getBorrowedBooksByAnggotaId(Long anggotaId) {
        return peminjamanRepository.findByAnggotaIdAndStatus(anggotaId, "BORROWED");
    }

    public void returnBookAndCalculateFine(Peminjaman peminjaman) {
        // Calculate the fine if the return is late
        LocalDate today = LocalDate.now();
        double fine = 0;
        if (today.isAfter(peminjaman.getTanggalKembali())) {
            long daysLate = ChronoUnit.DAYS.between(peminjaman.getTanggalKembali(), today);
            fine = daysLate * 1000; // Rp1000 fine per day late
        }

        // Record the return
        Pengembalian pengembalian = new Pengembalian();
        pengembalian.setPeminjaman(peminjaman);
        pengembalian.setTanggalDikembalikan(today);
        pengembalian.setDenda(fine);
        pengembalianRepository.save(pengembalian);

        // Update book stock and loan status
        Buku buku = peminjaman.getBuku();
        buku.setStok(buku.getStok() + 1);  // Increase the stock by 1
        bukuRepository.save(buku);  // Save the updated Buku entity to the database

        peminjaman.setStatus("DIKEMBALIKAN");
        peminjaman.setDenda(fine);
        peminjamanRepository.save(peminjaman);  // Update the Peminjaman status
    }
}
