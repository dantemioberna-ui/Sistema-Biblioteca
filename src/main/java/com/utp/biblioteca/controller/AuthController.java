package com.utp.biblioteca.controller;

import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.exception.CredencialesInvalidasException;
import com.utp.biblioteca.model.Bibliotecario;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.model.Persona;
import com.utp.biblioteca.model.Prestatario;
import com.utp.biblioteca.service.PersonaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final PersonaService personaService;

    /** Raíz: redirige según la sesión activa. */
    @GetMapping("/")
    public String inicio(HttpSession session) {
        Persona usuario = (Persona) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        return esBibliotecario(usuario) ? "redirect:/admin" : "redirect:/catalogo";
    }

    /** Muestra el formulario de login. */
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {
        if (session.getAttribute("usuario") != null) {
            return "redirect:/";
        }
        return "login";
    }

    /** Autentica por código universitario (username) y contraseña. */
    @PostMapping("/login")
    public String autenticar(@RequestParam String username,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {
        try {
            OperacionResultado<Persona> resultado = personaService.autenticar(username, password);
            Persona persona = resultado.getData();

            session.setAttribute("usuario", persona);
            session.setAttribute("usuarioId", persona.getId());
            session.setAttribute("rol", persona.getTipo().toUpperCase());

            if (persona instanceof Prestatario prestatario) {
                session.setAttribute("limitePrestamos", prestatario.getLimitePrestamos());
            }

            return esBibliotecario(persona) ? "redirect:/admin" : "redirect:/catalogo";
        } catch (CredencialesInvalidasException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "login";
        }
    }

    /** Cierra la sesión. */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
    
        /** Cambia la contraseña desde la sesión activa (Estudiante o Docente). */
    @PostMapping("/cambiar-password")
    public String cambiarPassword(@RequestParam String passwordActual,
                                  @RequestParam String nuevaPassword,
                                  @RequestParam String confirmarPassword,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Persona usuario = (Persona) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        try {
            OperacionResultado<Persona> res = personaService.cambiarPassword(
                    usuario.getId(), passwordActual, nuevaPassword, confirmarPassword);
            session.setAttribute("usuario", res.getData());
            redirectAttributes.addFlashAttribute("exito", res.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return esBibliotecario(usuario) ? "redirect:/admin" : "redirect:/catalogo";
    }

    /** Restablece la contraseña validando código universitario y documento (DNI). */
    @PostMapping("/restablecer-password")
    public String restablecerPassword(@RequestParam String username,
                                      @RequestParam String documento,
                                      @RequestParam String nuevaPassword,
                                      RedirectAttributes redirectAttributes) {
        try {
            OperacionResultado<Persona> res = personaService.restablecerPassword(username, documento, nuevaPassword);
            redirectAttributes.addFlashAttribute("exito", res.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/login";
    }

    private boolean esBibliotecario(Persona persona) {
        return persona instanceof Bibliotecario;
    }
}