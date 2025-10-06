package com.uasray.uas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Admin;

public interface AdminRepository extends JpaRepository <Admin,Long> {
    Admin findAdminByEmail(String email);
}
