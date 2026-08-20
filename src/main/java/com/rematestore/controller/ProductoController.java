package com.rematestore.controller;

import com.rematestore.model.Producto;
import com.rematestore.model.Usuario;
import com.rematestore.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping("/productos")
    public String verCrud(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        // Depuración en consola para verificar qué rol está detectando
        if (usuario != null) {
            System.out.println(">>> Usuario ingresando: " + usuario.getUsername() + " | Rol: " + usuario.getRol());
        }

        // Validación flexible del rol Admin
        if (usuario == null || !"ROLE_ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return "redirect:/";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("producto", new Producto());
        return "crud";
    }

    @PostMapping("/guardar-producto")
    public String guardarProducto(@ModelAttribute Producto producto, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null || !"ROLE_ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return "redirect:/";
        }

        productoService.guardar(producto);
        return "redirect:/productos";
    }

    @GetMapping("/editar-producto/{id}")
    public String editarProducto(@PathVariable Long id, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null || !"ROLE_ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return "redirect:/";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("producto", productoService.obtenerPorId(id));
        model.addAttribute("productos", productoService.listarTodos());
        return "crud";
    }

    @GetMapping("/eliminar-producto/{id}")
    public String eliminarProducto(@PathVariable Long id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null || !"ROLE_ADMIN".equalsIgnoreCase(usuario.getRol())) {
            return "redirect:/";
        }

        productoService.eliminar(id);
        return "redirect:/productos";
    }
}