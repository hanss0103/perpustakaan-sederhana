package com.uasray.uas.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uasray.uas.models.LaporanDenda;
import com.uasray.uas.models.Peminjaman;
import com.uasray.uas.repositories.LaporanDendaRepository;

@Service
public class DendaService {
    @Autowired
    private LaporanDendaRepository laporanDendaRepository;

    public List<LaporanDenda> getAllLaporanDenda() {
        return laporanDendaRepository.findAll();  // Mengambil semua laporan denda
    }

    public LaporanDenda createLaporanDenda(LaporanDenda laporanDenda) {
        return laporanDendaRepository.save(laporanDenda);  // Menyimpan laporan denda baru
    }

    public List<LaporanDenda> findLaporanDendaByPeminjaman(Peminjaman peminjaman) {
        return laporanDendaRepository.findByPeminjaman(peminjaman);  // Menemukan laporan denda berdasarkan peminjaman
    }
}
