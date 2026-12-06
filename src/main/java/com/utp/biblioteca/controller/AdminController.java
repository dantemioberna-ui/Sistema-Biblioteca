package com.utp.biblioteca.controller;

import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.model.Bibliotecario;
import com.utp.biblioteca.model.Docente;
import com.utp.biblioteca.model.Estudiante;
import com.utp.biblioteca.model.Libro;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.model.Persona;
import com.utp.biblioteca.model.Prestamo;
import com.utp.biblioteca.service.CategoriaService;
import com.utp.biblioteca.service.DashboardService;
import com.utp.biblioteca.service.LibroService;
import com.utp.biblioteca.service.PersonaService;
import com.utp.biblioteca.service.PrestamoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final LibroService libroService;
    private final CategoriaService categoriaService;
    private final PrestamoService prestamoService;
    private final PersonaService personaService;
    private final DashboardService dashboardService;

    // ================= Dashboard =================
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        if (!autorizado(session)) {
            return "redirect:/login";
        }
        model.addAttribute("usuario", session.getAttribute("usuario"));
        model.addAttribute("rol", session.getAttribute("rol"));
        model.addAttribute("stats", dashboardService.obtenerEstadisticas());
        model.addAttribute("libros", libroService.listarTodos());
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("prestamos", prestamoService.listarTodos());
        model.addAttribute("vencidos", prestamoService.detectarPrestamosVencidos());
        model.addAttribute("personas", personaService.listarTodos());
        return "admin";
    }

    // ================= CRUD Libros =================
    @PostMapping("/libros/guardar")
    public String guardarLibro(@RequestParam(required = false) Long id,
                               @RequestParam String isbn,
                               @RequestParam String titulo,
                               @RequestParam String autor,
                               @RequestParam(required = false) String editorial,
                               @RequestParam(required = false) Integer anioPublicacion,
                               @RequestParam(defaultValue = "0") int stock,
                               @RequestParam(defaultValue = "0") BigDecimal precio,
                               @RequestParam(required = false) String descripcion,
                               @RequestParam(required = false) Long categoriaId,
                               RedirectAttributes redirect) {
        try {
            Libro libro = (id != null) ? libroService.buscarPorId(id) : new Libro();
            int prestados = libro.getStock() - libro.getStockDisponible();

            libro.setIsbn(isbn);
            libro.setTitulo(titulo);
            libro.setAutor(autor);
            libro.setEditorial(editorial);
            libro.setAnioPublicacion(anioPublicacion);
            libro.setDescripcion(descripcion);
            libro.setPrecio(precio);
            libro.setStock(stock);
            libro.setStockDisponible(Math.max(0, stock - prestados));
            if (categoriaId != null) {
                libro.setCategoria(categoriaService.buscarPorId(categoriaId));
            }

            OperacionResultado<Libro> resultado = libroService.guardar(libro);
            redirect.addFlashAttribute("exito", resultado.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/libros/eliminar/{id}")
    public String eliminarLibro(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            libroService.eliminar(id);
            redirect.addFlashAttribute("exito", "Libro eliminado correctamente");
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // ================= Registro de usuarios =================
    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@RequestParam String tipo,
                                 @RequestParam String nombre,
                                 @RequestParam String apellido,
                                 @RequestParam String documento,
                                 @RequestParam(required = false) String email,
                                 @RequestParam(required = false) String telefono,
                                 @RequestParam String username,
                                 @RequestParam String password,
                                 @RequestParam(required = false) String carrera,
                                 @RequestParam(required = false) Integer ciclo,
                                 @RequestParam(required = false) String especialidad,
                                 @RequestParam(required = false) String departamento,
                                 RedirectAttributes redirect) {
        try {
            Persona persona = construirPersona(tipo, nombre, apellido, documento, email, telefono,
                    username, password, carrera, ciclo, especialidad, departamento);
            OperacionResultado<Persona> resultado = personaService.guardar(persona);
            redirect.addFlashAttribute("exito", resultado.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // ================= Devoluciones =================
    @PostMapping("/prestamos/devolver/{id}")
    public String devolverPrestamo(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            OperacionResultado<Prestamo> resultado = prestamoService.registrarDevolucion(id);
            redirect.addFlashAttribute("exito", resultado.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // ================= Sanciones =================
    @PostMapping("/sanciones/aplicar")
    public String aplicarSancion(@RequestParam Long personaId,
                                 @RequestParam BigDecimal monto,
                                 @RequestParam String motivo,
                                 RedirectAttributes redirect) {
        try {
            OperacionResultado<Persona> resultado = personaService.aplicarSancion(personaId, monto, motivo);
            redirect.addFlashAttribute("exito", resultado.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/sanciones/levantar/{id}")
    public String levantarSancion(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            OperacionResultado<Persona> resultado = personaService.levantarSancion(id);
            redirect.addFlashAttribute("exito", resultado.getMensaje());
        } catch (ReglaNegocioException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    // ================= helpers =================
    private boolean autorizado(HttpSession session) {
        return session.getAttribute("usuario") instanceof Bibliotecario;
    }

    private Persona construirPersona(String tipo, String nombre, String apellido, String documento,
                                     String email, String telefono, String username, String password,
                                     String carrera, Integer ciclo, String especialidad, String departamento) {
        if ("DOCENTE".equalsIgnoreCase(tipo)) {
            Docente docente = new Docente();
            docente.setNombre(nombre);
            docente.setApellido(apellido);
            docente.setDocumento(documento);
            docente.setEmail(email);
            docente.setTelefono(telefono);
            docente.setUsername(username);
            docente.setPassword(password);
            docente.setEspecialidad(especialidad);
            docente.setDepartamento(departamento);
            return docente;
        }
        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(nombre);
        estudiante.setApellido(apellido);
        estudiante.setDocumento(documento);
        estudiante.setEmail(email);
        estudiante.setTelefono(telefono);
        estudiante.setUsername(username);
        estudiante.setPassword(password);
        estudiante.setCarrera(carrera);
        estudiante.setCiclo(ciclo);
        estudiante.setCodigoEstudiante(username);
        return estudiante;
    }
}