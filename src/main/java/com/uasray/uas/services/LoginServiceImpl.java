package com.uasray.uas.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uasray.uas.constants.RoleConstant;
import com.uasray.uas.dto.LoginReq;
import com.uasray.uas.dto.Registrasi;
import com.uasray.uas.models.Admin;
import com.uasray.uas.models.Anggota;
import com.uasray.uas.repositories.AdminRepository;
import com.uasray.uas.repositories.AnggotaRepository;
import com.uasray.uas.repositories.RoleRepository;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    RoleRepository roleRepository;

    @Autowired
    AdminRepository adminRepository;

    @Autowired
    AnggotaRepository anggotaRepository;

    @Override
    public void registrasi(Registrasi req) throws Exception {
        // Validasi email tidak kosong dan formatnya benar
        if (req.getEmail() == null || req.getEmail().isEmpty()) {
            throw new Exception("Email tidak boleh kosong!");
        }
        if (!req.getEmail().contains("@") || !req.getEmail().contains(".")) {
            throw new Exception("Format email tidak valid!");
        }

        // Validasi panjang password
        if (req.getPassword() == null || req.getPassword().length() < 6) {
            throw new Exception("Password harus memiliki minimal 6 karakter!");
        }

        // Validasi nama
        if (req.getNama() == null || req.getNama().isEmpty()) {
            throw new Exception("Nama tidak boleh kosong!");
        }

        for (char c : req.getNama().toCharArray()) {
            if (!(Character.isLetter(c) || c == ' ')) {
                throw new Exception("Nama hanya boleh mengandung huruf");
            }
        }

        // Validasi nomor telepon
        if (req.getTelp() == null || req.getTelp().isEmpty()) {
            throw new Exception("Nomor telepon tidak boleh kosong!");
        }
        if (req.getTelp().length() < 10 || req.getTelp().length() > 13) {
            throw new Exception("Nomor telepon harus memiliki panjang antara 10-13 karakter!");
        }
        for (char c : req.getTelp().toCharArray()) {
            if (!Character.isDigit(c)) {
                throw new Exception("Nomor telepon harus berupa angka saja!");
            }
        }

        // Validasi alamat
        if (req.getAlamat() == null || req.getAlamat().isEmpty()) {
            throw new Exception("Alamat tidak boleh kosong!");
        }

        // Periksa apakah email sudah terdaftar
        Anggota anggota = anggotaRepository.findByEmail(req.getEmail());
        if (anggota != null) {
            throw new Exception("Email sudah terdaftar!");
        }

        // Simpan anggota baru jika validasi berhasil
        Anggota newAnggota = new Anggota();
        newAnggota.setNama(req.getNama());
        newAnggota.setEmail(req.getEmail());
        newAnggota.setPassword(req.getPassword());
        newAnggota.setTelp(req.getTelp());
        newAnggota.setAlamat(req.getAlamat());
        newAnggota.setRole(roleRepository.findRoleByNama(RoleConstant.USER));
        anggotaRepository.save(newAnggota);
    }

    @Override
    public String login(LoginReq req) throws Exception {
        // Cek jika pengguna adalah Admin
        Admin admin = adminRepository.findAdminByEmail(req.getEmail());
        if (admin != null) {
            if (!admin.getPassword().equals(req.getPassword())) {
                throw new Exception("Password salah");
            }
            return "/dashboard"; // Redirect ke halaman admin
        }

        // Cek jika pengguna adalah Anggota
        Anggota anggota = anggotaRepository.findByEmail(req.getEmail());
        if (anggota == null) {
            throw new Exception("Email tidak terdaftar. Silakan lakukan registrasi!");
        }

        if (!anggota.getPassword().equals(req.getPassword())) {
            throw new Exception("Password salah");
        }

        // Validasi role anggota
        if (!anggota.getRole().getNama().equals(RoleConstant.USER)) {
            throw new Exception("Akses tidak diizinkan untuk role ini.");
        }

        return "/home"; // Redirect ke halaman anggota (halaman utama untuk anggota)
    }

    @Override
    public String getNamaPengguna(LoginReq req) throws Exception {
        // Cek Admin
        Admin admin = adminRepository.findAdminByEmail(req.getEmail());
        if (admin != null) {
            return admin.getNama();
        }

        // Cek Anggota
        Anggota anggota = anggotaRepository.findByEmail(req.getEmail());
        if (anggota != null) {
            return anggota.getNama();
        }

        throw new Exception("Pengguna tidak ditemukan!");
    }

    @Override
    public String getRole(LoginReq req) throws Exception {
        // Cek apakah pengguna adalah Admin
        Admin admin = adminRepository.findAdminByEmail(req.getEmail());
        if (admin != null) {
            return "admin"; // Return role admin
        }

        // Cek apakah pengguna adalah Anggota
        Anggota anggota = anggotaRepository.findByEmail(req.getEmail());
        if (anggota == null) {
            throw new Exception("Email tidak terdaftar. Silakan lakukan registrasi!");
        }

        // Validasi role anggota
        if (!anggota.getRole().getNama().equals(RoleConstant.USER)) {
            throw new Exception("Akses tidak diizinkan untuk role ini.");
        }

        return "anggota"; // Return role anggota
    }

    @Override
    public String getEmail(LoginReq req) throws Exception {
        // Cek apakah pengguna adalah Admin
        Admin admin = adminRepository.findAdminByEmail(req.getEmail());
        if (admin != null) {
            // Jika admin ditemukan, kembalikan email admin
            return admin.getEmail();
        }

        // Cek apakah pengguna adalah Anggota
        Anggota anggota = anggotaRepository.findByEmailAndPassword(req.getEmail(), req.getPassword());
        if (anggota == null) {
            // Jika tidak ditemukan sebagai admin atau anggota, lempar exception
            throw new Exception("Invalid email or password.");
        }

        // Jika anggota ditemukan, kembalikan email anggota
        return anggota.getEmail();
    }

}
