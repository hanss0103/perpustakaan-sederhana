package com.uasray.uas.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Peminjaman;

public interface PeminjamanRepository extends JpaRepository<Peminjaman,Long>{
    List<Peminjaman> findByAnggotaId(Long anggotaId);
    List<Peminjaman> findByStatus(String status);
    List<Peminjaman> findByAnggotaIdAndStatus(Long anggotaId, String status);
    Optional<Peminjaman> findById(Long id);
    List<Peminjaman> findByBukuId(Long bukuId);
    int deleteByBukuId(Long bukuId);
}
