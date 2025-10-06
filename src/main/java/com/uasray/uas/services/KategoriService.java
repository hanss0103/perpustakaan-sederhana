package com.uasray.uas.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uasray.uas.models.Kategori;
import com.uasray.uas.repositories.KategoriRepository;

@Service
public class KategoriService {
    @Autowired
    KategoriRepository kategoriRepository;

    public List<Kategori> getAllCategories() {
        return kategoriRepository.findAll();  // Mengambil semua kategori dari database
    }

    public Kategori findKategoriById(Long id) {
        Optional<Kategori> kategori = kategoriRepository.findById(id);
        return kategori.orElse(null);  // Mengembalikan kategori jika ditemukan, atau null jika tidak ditemukan
    }
}
