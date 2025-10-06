package com.uasray.uas.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.uasray.uas.dto.LoginReq;
import com.uasray.uas.dto.Registrasi;
import com.uasray.uas.models.Anggota;
import com.uasray.uas.models.Buku;
import com.uasray.uas.models.Peminjaman;
import com.uasray.uas.models.Pengembalian;
import com.uasray.uas.repositories.BukuRepository;
import com.uasray.uas.repositories.KategoriRepository;
import com.uasray.uas.repositories.PeminjamanRepository;
import com.uasray.uas.repositories.PengembalianRepository;
import com.uasray.uas.services.AnggotaService;
import com.uasray.uas.services.BukuService;
import com.uasray.uas.services.DendaService;
import com.uasray.uas.services.KategoriService;
import com.uasray.uas.services.PeminjamanService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {
    @Autowired
    BukuService bukuService;

    @Autowired
    BukuRepository bukuRepository;

    @Autowired
    KategoriService kategoriService;

    @Autowired
    KategoriRepository kategoriRepository;

    @Autowired
    AnggotaService anggotaService;

    @Autowired
    PeminjamanService peminjamanService;

    @Autowired
    PeminjamanRepository peminjamanRepository;

    @Autowired
    PengembalianRepository pengembalianRepository;

    @Autowired
    DendaService dendaService;

    @GetMapping("/registrasi")
    public String registerPage(Model model) {
        Registrasi req = new Registrasi();
        model.addAttribute("request", req);
        return "registrasi";
    }

    @GetMapping("/log-in")
    public String LoginPage(Model model) {
        LoginReq req = new LoginReq();
        model.addAttribute("request", req);
        return "log-in";
    }

    @GetMapping("/dashboard")
    public String homeAdmin(HttpSession session, Model model) {
        String namaPengguna = (String) session.getAttribute("namaPengguna");

        if (namaPengguna == null) {
            return "redirect:/log-in"; 
        }

        model.addAttribute("namaPengguna", namaPengguna);

        Anggota anggota = (Anggota) model.getAttribute("anggota");
        @SuppressWarnings("unchecked")
        List<Peminjaman> borrowedBooks = (List<Peminjaman>) model.getAttribute("borrowedBooks");

        if (anggota != null) {
            model.addAttribute("anggota", anggota);
        }

        if (borrowedBooks != null) {
            model.addAttribute("borrowedBooks", borrowedBooks);
        }

        String errorMessage = (String) model.getAttribute("errorMessage");
        if (errorMessage != null && !errorMessage.isEmpty()) {
            model.addAttribute("errorMessage", errorMessage);
        }

        model.addAttribute("bukuList", bukuService.getAllBooks());
        model.addAttribute("kategoriList", kategoriService.getAllCategories());
        model.addAttribute("anggotaList", anggotaService.getAllMembers());
        model.addAttribute("peminjamanList", peminjamanService.getAllPeminjaman());
        model.addAttribute("dendaList", dendaService.getAllLaporanDenda());

        return "home-admin"; 
    }

    // Post untuk tambah buku
    @PostMapping("/dashboard/add-buku")
    public String addBuku(@RequestParam String judul, @RequestParam String pengarang, @RequestParam Long kategori,
            @RequestParam Integer stok, @RequestParam String penerbit, @RequestParam Integer tahunTerbit,
            @RequestParam(required = false) MultipartFile filePdf, RedirectAttributes redirectAttributes)
            throws IOException {

        Buku buku = new Buku();
        buku.setJudul(judul);
        buku.setPengarang(pengarang);
        buku.setKategori(kategoriService.findKategoriById(kategori));
        buku.setStok(stok);
        buku.setPenerbit(penerbit);
        buku.setTahunTerbit(tahunTerbit);

        // Handle PDF file upload
        if (filePdf != null && !filePdf.isEmpty()) {
            buku.setFilePdf(filePdf.getBytes());
        }

        bukuService.saveBuku(buku); 

        // Flash message
        redirectAttributes.addFlashAttribute("successMessage", "Buku berhasil ditambahkan!");
        return "redirect:/dashboard";
    }

    // Mapping untuk open pdf
    @GetMapping("/dashboard/openPdf")
    public ResponseEntity<byte[]> openPdf(@RequestParam Long id) {
        Buku buku = bukuService.getBukuById(id); // Cari buku berdasarkan id

        if (buku == null || buku.getFilePdf() == null) {
            // Jika buku tidak ditemukan atau PDF kosong
            return ResponseEntity.notFound().build();
        }

        // Mengembalikan file PDF sebagai response
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=" + buku.getJudul() + ".pdf")
                .body(buku.getFilePdf());
    }

    @GetMapping("/dashboard/report")
    public String getReport(Model model) {
        List<Pengembalian> pengembalianList = pengembalianRepository.findAll();
        System.out.println("Pengembalian List: " + pengembalianList); // Debugging
        model.addAttribute("pengembalianList", pengembalianList);
        return "home-admin";
    }

}
