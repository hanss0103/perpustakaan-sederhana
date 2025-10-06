package com.uasray.uas.init;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.uasray.uas.constants.RoleConstant;
import com.uasray.uas.models.Admin;
import com.uasray.uas.models.Kategori;
import com.uasray.uas.models.Role;
import com.uasray.uas.repositories.AdminRepository;
import com.uasray.uas.repositories.KategoriRepository;
import com.uasray.uas.repositories.RoleRepository;

@Component
public class InitialLoad implements ApplicationRunner{
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    AdminRepository adminRepository;
    @Autowired
    KategoriRepository kategoriRepository;
    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (roleRepository.findAll().isEmpty()) {
            Role admin = new Role(null, RoleConstant.ADMIN, "Role As ADMIN");
            Role user = new Role(null, RoleConstant.USER, "Role As ANGGOTA");
            roleRepository.saveAll(List.of(admin, user));
        }
        if (adminRepository.findAll().isEmpty()) {
            Admin admin = new Admin();
            admin.setEmail("hans@gmail.com");
            admin.setNama("Rayhan");
            admin.setPassword("eang01");
            admin.setRole(roleRepository.findRoleByNama(RoleConstant.ADMIN));
            adminRepository.save(admin);
        }
        if(kategoriRepository.findAll().isEmpty()){
            Kategori pelatihan = new Kategori(null, "pelatihan", null);
            Kategori geografi = new Kategori(null, "Geografi", null);
            Kategori sejarah = new Kategori(null, "Sejarah", null);
            Kategori sastra = new Kategori(null, "Sastra", null);
            Kategori seni = new Kategori(null, "Seni", null);
            Kategori hiburan = new Kategori(null, "Hiburan", null);
            kategoriRepository.saveAll(List.of(pelatihan, geografi, sejarah, sastra, seni, hiburan));
        }
    }


    
}
