package com.utp.biblioteca.service;

import com.utp.biblioteca.exception.LibroNoDisponibleException;
import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.model.Libro;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.repository.LibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LibroService {

    private final LibroRepository libroRepository;

    public List<Libro> listarTodos() {
        return libroRepository.findAll();
    }

    public Libro buscarPorId(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new ReglaNegocioException("No existe el libro con id " + id));
    }

    public OperacionResultado<Libro> guardar(Libro libro) {
        boolean esNuevo = libro.getId() == null;
        if (esNuevo && libro.getIsbn() != null && libroRepository.existsByIsbn(libro.getIsbn())) {
            throw new ReglaNegocioException("Ya existe un libro registrado con el ISBN " + libro.getIsbn());
        }
        Libro guardado = libroRepository.save(libro);
        return OperacionResultado.ok(guardado, "Libro '" + guardado.getTitulo() + "' guardado correctamente");
    }

    public OperacionResultado<Void> eliminar(Long id) {
        Libro libro = buscarPorId(id);
        libroRepository.delete(libro);
        return OperacionResultado.ok(null, "Libro '" + libro.getTitulo() + "' eliminado correctamente");
    }

    /**
     * Búsqueda dinámica por título, autor y/o categoría usando Stream API.
     * Los parámetros nulos o vacíos se ignoran (combinables).
     */
    public List<Libro> buscarDinamica(String titulo, String autor, Long categoriaId) {
        Predicate<Libro> porTitulo = l -> titulo == null || titulo.isBlank()
                || l.getTitulo().toLowerCase().contains(titulo.toLowerCase());

        Predicate<Libro> porAutor = l -> autor == null || autor.isBlank()
                || l.getAutor().toLowerCase().contains(autor.toLowerCase());

        Predicate<Libro> porCategoria = l -> categoriaId == null
                || (l.getCategoria() != null && categoriaId.equals(l.getCategoria().getId()));

        return libroRepository.findAll().stream()
                .filter(porTitulo.and(porAutor).and(porCategoria))
                .collect(Collectors.toList());
    }

    public List<Libro> listarDisponibles() {
        return libroRepository.findAll().stream()
                .filter(Libro::hayDisponibilidad)
                .collect(Collectors.toList());
    }

    public long contarDisponibles() {
        return libroRepository.findAll().stream()
                .filter(Libro::hayDisponibilidad)
                .count();
    }

    /** Total de ejemplares disponibles en stock. */
    public int totalEjemplaresDisponibles() {
        return libroRepository.findAll().stream()
                .mapToInt(Libro::getStockDisponible)
                .sum();
    }

    /** Cantidad de libros agrupados por nombre de categoría. */
    public Map<String, Long> contarPorCategoria() {
        return libroRepository.findAll().stream()
                .filter(l -> l.getCategoria() != null)
                .collect(Collectors.groupingBy(
                        l -> l.getCategoria().getNombre(),
                        Collectors.counting()));
    }

    /** Verifica disponibilidad y lanza excepción si no hay stock. */
    public void validarDisponibilidad(Libro libro) {
        if (!libro.hayDisponibilidad()) {
            throw new LibroNoDisponibleException(
                    "El libro '" + libro.getTitulo() + "' no tiene ejemplares disponibles");
        }
    }
}