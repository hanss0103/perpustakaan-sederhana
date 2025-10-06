package com.uasray.uas.services;

import com.uasray.uas.dto.LoginReq;
import com.uasray.uas.dto.Registrasi;

public interface LoginService {
    void registrasi(Registrasi req) throws Exception;
    String login(LoginReq req) throws Exception;
    String getNamaPengguna(LoginReq req) throws Exception;
    String getRole(LoginReq req) throws Exception;
    String getEmail(LoginReq req) throws Exception;
}
