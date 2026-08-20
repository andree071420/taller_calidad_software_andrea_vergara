package com.rematestore.controller;

import com.rematestore.model.Usuario;
import com.rematestore.repository.ProductoRepository;
import com.rematestore.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository; // <-- Esta línea faltaba

    @GetMapping("/")
public String inicio(HttpSession session, Model model) {
    Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

    if (usuario == null) {
        return "redirect:/login";
    }

    model.addAttribute("usuario", usuario);

    try {
        if (productoRepository != null) {
            model.addAttribute("productos", productoRepository.findAll());
        } else {
            model.addAttribute("productos", java.util.Collections.emptyList());
        }
    } catch (Exception e) {
        model.addAttribute("productos", java.util.Collections.emptyList());
    }
    
    return "index";
}
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@ModelAttribute Usuario usuario, Model model) {
        if (usuarioRepository.findByUsername(usuario.getUsername()) != null) {
            model.addAttribute("error", "El nombre de usuario ya está registrado");
            return "registro";
        }
        usuario.setRol("ROLE_USER");
        usuarioRepository.save(usuario);
        return "redirect:/login?registrado=true";
    }

    @GetMapping("/crear-admin")
    public String crearAdmin() {
        if (usuarioRepository.findByUsername("admin") == null) {
            Usuario admin = new Usuario("Administrador", "admin", "1234", "ROLE_ADMIN");
            usuarioRepository.save(admin);
        }
        return "redirect:/login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam String username, 
                                @RequestParam String password, 
                                HttpSession session, 
                                Model model) {
        
        Usuario usuario = usuarioRepository.findByUsername(username);

        if (usuario != null && usuario.getPassword().equals(password)) {
            session.setAttribute("usuarioLogueado", usuario);
            
            if ("ROLE_ADMIN".equalsIgnoreCase(usuario.getRol())) {
                return "redirect:/productos";
            } else {
                return "redirect:/";
            }
        } else {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}