package com.uasray.uas.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Buku {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String judul;
    private String pengarang;
    private String penerbit;
    private Integer tahunTerbit;
    private Integer stok;

    @ManyToOne
    @JoinColumn(name = "kategoriId", referencedColumnName = "id", nullable = false)
    private Kategori kategori;

    @Lob
    private byte[] filePdf;

    @Override
    public String toString() {
        return "Buku{id=" + id + ", judul='" + judul + "', pengarang='" + pengarang + "', penerbit='" + penerbit + "', tahunTerbit=" + tahunTerbit + ", stok=" + stok + "}";
    }
}
