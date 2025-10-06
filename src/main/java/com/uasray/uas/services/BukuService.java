package com.uasray.uas.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uasray.uas.models.Buku;
import com.uasray.uas.models.Peminjaman;
import com.uasray.uas.repositories.BukuRepository;
import com.uasray.uas.repositories.PeminjamanRepository;

@Service
public class BukuService {
    @Autowired
    BukuRepository bukuRepository;

    @Autowired
    PeminjamanRepository peminjamanRepository;

    public List<Buku> getAllBooks() {
        List<Buku> bukuList = bukuRepository.findAll();
        return (bukuList != null) ? bukuList : new ArrayList<>();
    }

    public Buku getBukuById(Long id) {
        return bukuRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku tidak ditemukan"));
    }

    public Buku addBook(Buku buku) {
        return bukuRepository.save(buku); // Menyimpan buku baru ke database
    }

    public void saveBuku(Buku buku) {
        bukuRepository.save(buku); // Menyimpan buku ke database
    }

    public List<Buku> searchBooks(Long kategoriId, String query) {
        if (kategoriId != null && query != null && !query.isEmpty()) {
            return bukuRepository.findByKategori_Id(kategoriId)
                    .stream()
                    .filter(buku -> buku.getJudul().toLowerCase().contains(query.toLowerCase())
                            || buku.getPengarang().toLowerCase().contains(query.toLowerCase()))
                    .toList();
        } else if (kategoriId != null) {
            return bukuRepository.findByKategori_Id(kategoriId);
        } else if (query != null && !query.isEmpty()) {
            return bukuRepository.findByJudulContainingOrPengarangContaining(query, query);
        } else {
            return bukuRepository.findAll();
        }
    }

    public List<Buku> filterBooks(Long kategoriId, String query) {
        List<Buku> bukuList = bukuRepository.findAll();

        // Filter berdasarkan kategori
        if (kategoriId != null) {
            bukuList = bukuList.stream()
                    .filter(buku -> buku.getKategori().getId().equals(kategoriId))
                    .toList();
        }

        // Filter berdasarkan query
        if (query != null && !query.isEmpty()) {
            String lowerCaseQuery = query.toLowerCase();
            bukuList = bukuList.stream()
                    .filter(buku -> buku.getJudul().toLowerCase().contains(lowerCaseQuery) ||
                            buku.getPengarang().toLowerCase().contains(lowerCaseQuery))
                    .toList();
        }

        return bukuList;
    }

    public Buku updateBook(Long id, Buku updatedBuku) {
        Buku buku = bukuRepository.findById(id).orElseThrow(() -> new RuntimeException("Buku not found"));
        buku.setJudul(updatedBuku.getJudul());
        buku.setPengarang(updatedBuku.getPengarang());
        buku.setKategori(updatedBuku.getKategori());
        buku.setStok(updatedBuku.getStok());
        buku.setPenerbit(updatedBuku.getPenerbit());
        buku.setTahunTerbit(updatedBuku.getTahunTerbit());
        return bukuRepository.save(buku); // Mengupdate buku
    }

    public boolean deleteBukuById(Long id) {
        if (bukuRepository.existsById(id)) {
            // Debugging: cek data peminjaman terkait
            List<Peminjaman> peminjamanList = peminjamanRepository.findByBukuId(id);
            System.out.println("Data peminjaman terkait: " + peminjamanList);

            // Hapus data terkait di tabel peminjaman
            peminjamanRepository.deleteByBukuId(id);

            // Debugging: cek apakah data berhasil dihapus
            peminjamanList = peminjamanRepository.findByBukuId(id);
            System.out.println("Data peminjaman setelah penghapusan: " + peminjamanList);

            // Hapus buku setelah data terkait dihapus
            bukuRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
