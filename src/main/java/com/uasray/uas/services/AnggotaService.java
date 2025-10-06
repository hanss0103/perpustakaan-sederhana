package com.uasray.uas.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uasray.uas.models.Anggota;
import com.uasray.uas.repositories.AnggotaRepository;

@Service
public class AnggotaService {
    @Autowired
    AnggotaRepository anggotaRepository;

    public List<Anggota> getAllMembers() {
        return anggotaRepository.findAll(); // Mengambil semua anggota dari database
    }

    public Anggota getMemberById(Long id) {
        return anggotaRepository.findById(id).orElseThrow(() -> new RuntimeException("Anggota not found"));
    }

    public Anggota findByNama(String namaPengguna) {
        return anggotaRepository.findByNama(namaPengguna); // Pastikan method ini ada di repository
    }

    public Anggota findByEmail(String email) {
        return anggotaRepository.findByEmail(email);
    }

}
