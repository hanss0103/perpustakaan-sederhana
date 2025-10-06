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
public class LaporanDenda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "peminjaman_id", referencedColumnName = "id", nullable = false)
    private Peminjaman peminjaman;  // Relasi ke Peminjaman

    @ManyToOne
    @JoinColumn(name = "pengembalian_id", referencedColumnName = "id", nullable = false)
    private Pengembalian pengembalian; 
    private Double denda;
    private LocalDate tanggalDenda;
    private String keterangan;
    
}
