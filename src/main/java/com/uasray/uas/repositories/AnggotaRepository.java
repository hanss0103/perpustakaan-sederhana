package com.uasray.uas.repositories;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Anggota;

public interface AnggotaRepository extends JpaRepository <Anggota,Long>{
    Anggota findByEmail(String email);
    Anggota findByNama(String nama); 
    Anggota findByEmailAndPassword(String email, String password);
    Optional<Anggota> findById(Long id);
}
