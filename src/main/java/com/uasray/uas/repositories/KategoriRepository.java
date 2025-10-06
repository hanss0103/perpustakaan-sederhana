package com.uasray.uas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Kategori;

public interface KategoriRepository extends JpaRepository <Kategori,Long>{
    Kategori findByNamaKategori(String namaKategori);
}
