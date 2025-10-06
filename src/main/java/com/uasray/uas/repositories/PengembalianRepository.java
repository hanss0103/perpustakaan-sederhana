package com.uasray.uas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Pengembalian;

public interface PengembalianRepository extends JpaRepository<Pengembalian,Long>{
    Pengembalian findByPeminjamanId(Long peminjamanId);
    List<Pengembalian> findAll();
}
