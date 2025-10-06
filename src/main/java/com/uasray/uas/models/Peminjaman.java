package com.uasray.uas.models;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Peminjaman {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "anggotaId", referencedColumnName = "id", nullable = false)
    private Anggota anggota;

    @ManyToOne
    @JoinColumn(name = "bukuId", referencedColumnName = "id", nullable = false)
    private Buku buku; 

    private LocalDate tanggalPinjam;
    private LocalDate tanggalKembali;

    private String status; 

    private double denda; 
}
