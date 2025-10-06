package com.uasray.uas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uasray.uas.models.Role;

public interface RoleRepository extends JpaRepository <Role,String>{
    Role findRoleByNama (String nama);

}
