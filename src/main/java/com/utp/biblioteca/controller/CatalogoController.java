package com.utp.biblioteca.controller;

import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.model.Libro;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.model.Persona;
import com.utp.biblioteca.model.Prestamo;
import com.utp.biblioteca.model.Prestatario;
import com.utp.biblioteca.model.Sancionable;
import com.utp.biblioteca.service.CategoriaService;
import com.utp.biblioteca.service.LibroService;
import com.utp.biblioteca.service.PrestamoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/catalogo")
@RequiredArgsConstructor
public class CatalogoController {

    private final LibroService libroService;
    private final CategoriaService categoriaService;
    private final PrestamoService prestamoService;

    /** Catálogo con filtros, ficha (modal) y sección "Mis Préstamos". */
    @GetMapping
    public String verCatalogo(@RequestParam(required = false) String q,
                              @RequestParam(required = false) String autor,
                              @RequestParam(required = false) Long categoriaId,
                              HttpSession session,
                              Model model) {

        Persona usuario = (Persona) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }

        List<Libro> libros = libroService.buscarDinamica(q, autor, categoriaId);

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", session.getAttribute("rol"));
        model.addAttribute("libros", libros);
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("prestamos", prestamoService.listarPorPersona(usuario.getId()));
        model.addAttribute("q", q);
        model.addAttribute("autor", autor);
        model.addAttribute("categoriaId", categoriaId);

        if (usuario instanceof Prestatario prestatario) {
            model.addAttribute("limiteLibros", prestatario.getLimitePrestamos());
            model.addAttribute("diasPrestamo", prestatario.getDiasPrestamo());
        }
        if (usuario instanceof Sancionable sancionable) {
            model.addAttribute("sancionado", sancionable.estaSancionado());
            model.addAttribute("montoSancion", sancionable.getMontoSancion());
        }

        return "catalogo";
    }

    /** Acción para solicitar un préstamo. */
    @PostMapping("/prestar")
    public String solicitarPrestamo(@RequestParam Long libroId,
                                    HttpSession session,
                                    RedirectAttributes redirect) {

        Persona usuario = (Persona) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        try {
            OperacionResultado<Prestamo> resultado =
                    prestamoService.registrarPrestamo(libroId, usuario.getId());
            redirect.addFlashAttribute("exito", resultado.getMensaje());
        } catch (ReglaNegocioException ex) {
            // Cubre LibroNoDisponibleException y UsuarioSancionadoException
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/catalogo";
    }
}