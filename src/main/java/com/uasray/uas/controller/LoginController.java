package com.uasray.uas.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// import com.uasray.uas.constants.RoleConstant;
import com.uasray.uas.dto.LoginReq;
import com.uasray.uas.dto.Registrasi;
import com.uasray.uas.services.LoginService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {
    @Autowired
    private LoginService loginService;

    @PostMapping("/registrasi")
    public String registrasi(@ModelAttribute Registrasi req, RedirectAttributes redirectAttributes) throws Exception {
        try {
            loginService.registrasi(req);
            redirectAttributes.addFlashAttribute("messageType", "success");
            redirectAttributes.addFlashAttribute("message", "Registration Success!");
            return "redirect:/log-in";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("messageType", "error");
            redirectAttributes.addFlashAttribute("message", e.getMessage());
            return "redirect:/registrasi";
        }
    }

    @PostMapping("/log-in")
    public String loginUser(LoginReq req, RedirectAttributes redirectAttributes, HttpSession session) {
        try {
            // Proses login dan redirect URL berdasarkan role
            String redirectUrl = loginService.login(req);

            // Mendapatkan nama pengguna dan role
            String namaPengguna = loginService.getNamaPengguna(req);
            String role = loginService.getRole(req); // Mengambil role berdasarkan login
            String email = loginService.getEmail(req);

            // Menyimpan informasi pengguna dan role dalam session
            session.setAttribute("namaPengguna", namaPengguna);
            session.setAttribute("role", role);
            session.setAttribute("email", email);

            // Menambahkan pesan sukses ke flash attributes
            redirectAttributes.addFlashAttribute("messageType", "success");
            redirectAttributes.addFlashAttribute("message", "Login Success!");

            // Redirect ke URL yang sesuai berdasarkan role
            return "redirect:" + redirectUrl; // Akan redirect ke halaman sesuai role (anggota atau admin)
        } catch (Exception e) {
            // Menangani error login, menambahkan pesan error ke flash attributes
            redirectAttributes.addFlashAttribute("messageType", "error");
            redirectAttributes.addFlashAttribute("message", e.getMessage());
            return "redirect:/log-in";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // Menghapus atribut sesi yang berisi informasi pengguna
        session.invalidate(); // Menghapus semua atribut sesi (logout)

        // Redirect ke halaman login setelah logout
        return "redirect:/log-in";
    }
}
