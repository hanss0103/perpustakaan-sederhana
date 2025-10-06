package com.uasray.uas.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.uasray.uas.models.Anggota;
import com.uasray.uas.models.Buku;
import com.uasray.uas.models.Peminjaman;
import com.uasray.uas.repositories.AnggotaRepository;
import com.uasray.uas.repositories.BukuRepository;
import com.uasray.uas.repositories.PeminjamanRepository;
import com.uasray.uas.repositories.PengembalianRepository;
import com.uasray.uas.services.BukuService;
import com.uasray.uas.services.KategoriService;
import com.uasray.uas.services.PeminjamanService;

@Controller
public class BukuController {
    @Autowired
    BukuService bukuService;

    @Autowired
    BukuRepository bukuRepository;

    @Autowired
    AnggotaRepository anggotaRepository;

    @Autowired
    KategoriService kategoriService;

    @Autowired
    PeminjamanService peminjamanService;

    @Autowired
    PeminjamanRepository peminjamanRepository;

    @Autowired
    PengembalianRepository pengembalianRepository;

    // GET mapping untuk menampilkan form update buku
    @GetMapping("/dashboard/update-buku/{id}")
    public String showUpdateForm(@PathVariable Long id, Model model) {
        Buku buku = bukuService.getBukuById(id); // Ambil data buku berdasarkan ID
        model.addAttribute("buku", buku); // Kirim data buku ke halaman form
        model.addAttribute("kategoriList", kategoriService.getAllCategories()); // Kirim daftar kategori
        return "update-buku"; // Tampilkan form update
    }

    // POST mapping untuk mengupdate buku
    @PostMapping("/dashboard/update-buku/{id}")
    public String updateBuku(@PathVariable Long id,
            @RequestParam(required = false) String judul,
            @RequestParam(required = false) String pengarang,
            @RequestParam(required = false) Long kategori,
            @RequestParam(required = false) Integer stok,
            @RequestParam(required = false) String penerbit,
            @RequestParam(required = false) Integer tahunTerbit,
            @RequestParam(required = false) MultipartFile filePdf, RedirectAttributes redirectAttributes)
            throws IOException {

        Buku buku = bukuService.getBukuById(id); // Ambil data buku yang akan diupdate

        // Hanya set field jika ada nilai yang dikirimkan
        if (judul != null && !judul.isEmpty()) {
            buku.setJudul(judul);
        }
        if (pengarang != null && !pengarang.isEmpty()) {
            buku.setPengarang(pengarang);
        }
        if (kategori != null) {
            buku.setKategori(kategoriService.findKategoriById(kategori)); // Dapatkan kategori dari KategoriService
        }
        if (stok != null) {
            buku.setStok(stok);
        }
        if (penerbit != null && !penerbit.isEmpty()) {
            buku.setPenerbit(penerbit);
        }
        if (tahunTerbit != null) {
            buku.setTahunTerbit(tahunTerbit);
        }

        // Handle PDF file upload jika ada
        if (filePdf != null && !filePdf.isEmpty()) {
            buku.setFilePdf(filePdf.getBytes());
        }

        bukuService.saveBuku(buku); // Simpan perubahan buku

        // Menambahkan pesan sukses menggunakan redirectAttributes
        redirectAttributes.addFlashAttribute("successMessage", "Buku berhasil diedit!");

        return "redirect:/dashboard"; 
    }

    @PostMapping("/dashboard/delete-buku/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean isDeleted = bukuService.deleteBukuById(id);

            if (isDeleted) {
                redirectAttributes.addFlashAttribute("successMessage", "Buku berhasil dihapus.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Buku tidak ditemukan.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Gagal menghapus buku. Pastikan tidak ada data terkait yang sedang aktif.");
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/dashboard/borrow-book")
    public String borrowBook(
            @RequestParam("email") String email,
            @RequestParam("bookId") Long bookId,
            RedirectAttributes redirectAttributes) {
        // Periksa apakah email anggota terdaftar
        Anggota anggota = anggotaRepository.findByEmail(email);
        if (anggota == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Email anggota tidak ditemukan.");
            return "redirect:/dashboard";
        }

        // Periksa apakah buku tersedia
        Buku buku = bukuRepository.findById(bookId).orElse(null);
        if (buku == null || buku.getStok() <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Buku tidak tersedia.");
            return "redirect:/dashboard";
        }

        // Kurangi stok buku
        buku.setStok(buku.getStok() - 1);
        bukuRepository.save(buku);

        // Tambahkan transaksi peminjaman
        Peminjaman peminjaman = new Peminjaman();
        peminjaman.setAnggota(anggota);
        peminjaman.setBuku(buku);
        peminjaman.setTanggalPinjam(LocalDate.now());
        peminjaman.setTanggalKembali(LocalDate.now().plusDays(7));
        peminjaman.setStatus("DIPINJAM");
        peminjamanRepository.save(peminjaman);

        redirectAttributes.addFlashAttribute("successMessage", "Buku berhasil dipinjam.");
        return "redirect:/dashboard";
    }

    // Pencarian Anggota berdasarkan email
    @GetMapping("/dashboard/search-anggota")
    public String showSearchForm(Model model) {
        model.addAttribute("email", ""); 
        return "home-admin";
    }

    @PostMapping("/dashboard/search-anggota")
    public String searchByEmail(@RequestParam String email, RedirectAttributes redirectAttributes) {
        // Cari anggota berdasarkan email
        Anggota anggota = anggotaRepository.findByEmail(email);
        if (anggota == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Anggota dengan email " + email + " tidak ditemukan.");
            return "redirect:/dashboard"; // Redirect ke halaman dashboard dengan pesan error
        }

        // Cari buku yang sedang dipinjam oleh anggota berdasarkan ID anggota
        List<Peminjaman> borrowedBooks = peminjamanRepository.findByAnggotaIdAndStatus(anggota.getId(), "DIPINJAM");

        // Tambahkan logika untuk menghitung denda sementara untuk setiap buku
        LocalDate today = LocalDate.now();
        for (Peminjaman peminjaman : borrowedBooks) {
            if (today.isAfter(peminjaman.getTanggalKembali())) {
                long daysLate = ChronoUnit.DAYS.between(peminjaman.getTanggalKembali(), today);
                peminjaman.setDenda(daysLate * 1000); // Rp1000 per hari keterlambatan
            } else {
                peminjaman.setDenda(0); // Tidak ada denda jika tidak terlambat
            }
        }

        // Simpan data anggota dan buku yang dipinjam ke flash attributes
        redirectAttributes.addFlashAttribute("anggota", anggota);
        redirectAttributes.addFlashAttribute("borrowedBooks", borrowedBooks);

        // Redirect ke halaman dashboard setelah pencarian
        return "redirect:/dashboard";
    }

    @PostMapping("/dashboard/return-book/{id}")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Peminjaman peminjaman = peminjamanRepository.findById(id).orElse(null);

        if (peminjaman == null || !"DIPINJAM".equals(peminjaman.getStatus())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pengembalian tidak valid.");
            return "redirect:/dashboard";
        }

        peminjamanService.returnBookAndCalculateFine(peminjaman);

        redirectAttributes.addFlashAttribute("successMessage", "Buku berhasil dikembalikan.");
        return "redirect:/dashboard";
    }

}
