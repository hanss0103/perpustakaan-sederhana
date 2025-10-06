package com.uasray.uas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Buku;

public interface BukuRepository extends JpaRepository <Buku,Long> {
    Buku findByJudul(String judul);
    List<Buku> findByKategori_Id(Long kategoriId);
    List<Buku> findByJudulContainingOrPengarangContaining(String judul, String pengarang);
}
