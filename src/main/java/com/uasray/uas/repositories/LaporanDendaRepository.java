package com.uasray.uas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.LaporanDenda;
import com.uasray.uas.models.Peminjaman;

public interface LaporanDendaRepository extends JpaRepository <LaporanDenda,Long> {
    LaporanDenda findByPeminjamanId(Long peminjamanId);  // Query berdasarkan peminjaman ID
    LaporanDenda findByPengembalianId(Long pengembalianId); // Query berdasarkan pengembalian ID
    List<LaporanDenda> findByPeminjaman(Peminjaman peminjaman);
}
