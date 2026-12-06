package com.utp.biblioteca.service;

import com.utp.biblioteca.model.Libro;
import com.utp.biblioteca.model.Prestamo;
import com.utp.biblioteca.repository.CategoriaRepository;
import com.utp.biblioteca.repository.LibroRepository;
import com.utp.biblioteca.repository.PersonaRepository;
import com.utp.biblioteca.repository.PrestamoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;
    private final PersonaRepository personaRepository;
    private final CategoriaRepository categoriaRepository;

    /** Reúne las estadísticas del dashboard usando Stream API. */
    public Map<String, Object> obtenerEstadisticas() {

        List<Libro> libros = libroRepository.findAll();
        List<Prestamo> prestamos = prestamoRepository.findAll();
        List<Prestamo.EstadoPrestamo> activos = PrestamoService.ESTADOS_ACTIVOS;
        LocalDate hoy = LocalDate.now();

        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalLibros", (long) libros.size());
        stats.put("ejemplaresDisponibles",
                libros.stream().mapToInt(Libro::getStockDisponible).sum());
        stats.put("totalCategorias", categoriaRepository.count());
        stats.put("totalPersonas", personaRepository.count());
        stats.put("totalPrestamos", (long) prestamos.size());

        long prestamosActivos = prestamos.stream()
                .filter(p -> activos.contains(p.getEstado()))
                .count();
        stats.put("prestamosActivos", prestamosActivos);

        long prestamosVencidos = prestamos.stream()
                .filter(p -> activos.contains(p.getEstado()))
                .filter(p -> p.getFechaDevolucionEsperada() != null
                        && p.getFechaDevolucionEsperada().isBefore(hoy))
                .count();
        stats.put("prestamosVencidos", prestamosVencidos);

        // Libros agrupados por categoría
        Map<String, Long> librosPorCategoria = libros.stream()
                .filter(l -> l.getCategoria() != null)
                .collect(Collectors.groupingBy(
                        l -> l.getCategoria().getNombre(),
                        Collectors.counting()));
        stats.put("librosPorCategoria", librosPorCategoria);

        // Top 5 de libros más prestados
        List<Map<String, Object>> masPrestados = prestamos.stream()
                .filter(p -> p.getLibro() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getLibro().getTitulo(),
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(e -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("titulo", e.getKey());
                    item.put("cantidad", e.getValue());
                    return item;
                })
                .collect(Collectors.toList());
        stats.put("librosMasPrestados", masPrestados);

        return stats;
    }
}