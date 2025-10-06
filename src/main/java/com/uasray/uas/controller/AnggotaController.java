package com.uasray.uas.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.uasray.uas.models.Anggota;
import com.uasray.uas.models.Buku;
import com.uasray.uas.models.Kategori;
import com.uasray.uas.models.Peminjaman;
import com.uasray.uas.repositories.AnggotaRepository;
import com.uasray.uas.repositories.BukuRepository;
import com.uasray.uas.repositories.KategoriRepository;
import com.uasray.uas.repositories.PeminjamanRepository;
import com.uasray.uas.services.AnggotaService;
import com.uasray.uas.services.BukuService;
import com.uasray.uas.services.KategoriService;
import com.uasray.uas.services.PeminjamanService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AnggotaController {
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
    AnggotaRepository anggotaRepository;

    @Autowired
    PeminjamanRepository peminjamanRepository;

    @GetMapping("/search")
    public String searchBooks(@RequestParam("query") String query, Model model) {
        List<Buku> bukuList = bukuRepository.findByJudulContainingOrPengarangContaining(query, query);

        List<Peminjaman> borrowedBooks = peminjamanRepository.findAll();
        List<Kategori> kategori = kategoriRepository.findAll();

        model.addAttribute("bukuList", bukuList);
        model.addAttribute("borrowedBooks", borrowedBooks);
        model.addAttribute("kategori", kategori);
        model.addAttribute("query", query);
        return "index"; 
    }

    @GetMapping("/category/{id}")
    public String filterByCategory(@PathVariable("id") Long kategoryId, Model model) {
        List<Buku> bukuList = bukuRepository.findByKategori_Id(kategoryId);
        List<Kategori> kategori = kategoriRepository.findAll();

        model.addAttribute("bukuList", bukuList);
        model.addAttribute("kategori", kategori);
        model.addAttribute("kategoriId", kategoryId); 

        return "index";
    }

    @GetMapping("/home")
    public String getBooks(@RequestParam(required = false) Long kategoriId,
            @RequestParam(required = false) String query,
            HttpSession session, Model model) {
        if (query == null || query.isEmpty()) {
            query = null;
        }

        String namaPengguna = (String) session.getAttribute("namaPengguna");
        if (namaPengguna == null) {
            namaPengguna = "Nama Pengguna";
        }
        model.addAttribute("namaPengguna", namaPengguna);

        String email = (String) session.getAttribute("email");
        if (email != null) {
            Anggota anggota = anggotaRepository.findByEmail(email);
            if (anggota != null) {
                List<Peminjaman> borrowedBooks = peminjamanRepository.findByAnggotaIdAndStatus(anggota.getId(),
                        "DIPINJAM");
                model.addAttribute("borrowedBooks", borrowedBooks);
            }
        }

        List<Buku> bukuList = bukuService.filterBooks(kategoriId, query);
        List<Kategori> kategori = kategoriService.getAllCategories(); 

        model.addAttribute("bukuList", bukuList);
        model.addAttribute("kategori", kategori);
        model.addAttribute("kategoriId", kategoriId);
        model.addAttribute("query", query);

        return "index";
    }

    @GetMapping("/home/openPdf")
    public ResponseEntity<byte[]> openPdf(@RequestParam Long id) {
        Buku buku = bukuService.getBukuById(id); 

        if (buku == null || buku.getFilePdf() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=" + buku.getJudul() + ".pdf")
                .body(buku.getFilePdf());
    }

}
