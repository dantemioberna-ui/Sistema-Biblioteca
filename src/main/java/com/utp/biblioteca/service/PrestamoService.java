package com.utp.biblioteca.service;

import com.utp.biblioteca.exception.ReglaNegocioException;
import com.utp.biblioteca.exception.UsuarioSancionadoException;
import com.utp.biblioteca.model.Libro;
import com.utp.biblioteca.model.OperacionResultado;
import com.utp.biblioteca.model.Persona;
import com.utp.biblioteca.model.Prestamo;
import com.utp.biblioteca.model.Prestatario;
import com.utp.biblioteca.model.Sancionable;
import com.utp.biblioteca.repository.LibroRepository;
import com.utp.biblioteca.repository.PersonaRepository;
import com.utp.biblioteca.repository.PrestamoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final PersonaRepository personaRepository;
    private final LibroService libroService;

    /** Estados que cuentan como préstamo "en curso". */
    public static final List<Prestamo.EstadoPrestamo> ESTADOS_ACTIVOS =
            List.of(Prestamo.EstadoPrestamo.ACTIVO, Prestamo.EstadoPrestamo.RETRASADO);

    /** Mora por cada día de retraso. */
    private static final BigDecimal MORA_POR_DIA = new BigDecimal("2.00");

    /**
     * Registra un préstamo aplicando polimorfismo con Prestatario.
     * Valida stock, sanciones y límite de libros.
     */
    @Transactional
    public OperacionResultado<Prestamo> registrarPrestamo(Long libroId, Long personaId) {

        Libro libro = libroRepository.findById(libroId)
                .orElseThrow(() -> new ReglaNegocioException("No existe el libro con id " + libroId));

        // 1) Validar stock (excepción LibroNoDisponibleException)
        libroService.validarDisponibilidad(libro);

        Persona persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new ReglaNegocioException("No existe la persona con id " + personaId));

        // 2) Validar que la persona sea prestataria (polimorfismo)
        if (!(persona instanceof Prestatario prestatario)) {
            throw new ReglaNegocioException(
                    "La persona '" + persona.getNombre() + "' no está habilitada para préstamos");
        }

        // 3) Validar sanción (excepción UsuarioSancionadoException)
        if (persona instanceof Sancionable sancionable && sancionable.estaSancionado()) {
            throw new UsuarioSancionadoException(
                    "El usuario está sancionado con S/ " + sancionable.getMontoSancion()
                            + ". Regularice su situación antes de solicitar un préstamo.");
        }

        // 4) Validar límite de préstamos activos (getLimitePrestamos -> polimórfico)
        long activos = prestamoRepository.countByPrestatarioIdAndEstadoIn(personaId, ESTADOS_ACTIVOS);
        if (activos >= prestatario.getLimitePrestamos()) {
            throw new ReglaNegocioException(
                    "Alcanzó el límite de " + prestatario.getLimitePrestamos()
                            + " préstamos activos permitidos.");
        }

        // 5) Construir el préstamo usando getDiasPrestamo (polimórfico)
        LocalDate hoy = LocalDate.now();
        LocalDate vencimiento = hoy.plusDays(prestatario.getDiasPrestamo());

        Prestamo prestamo = new Prestamo();
        prestamo.setLibro(libro);
        prestamo.setPrestatario(persona);
        prestamo.setFechaPrestamo(hoy);
        prestamo.setFechaDevolucionEsperada(vencimiento);
        prestamo.setEstado(Prestamo.EstadoPrestamo.ACTIVO);
        prestamo.setSancion(BigDecimal.ZERO);

        // 6) Actualizar stock y registrar el préstamo en el prestatario
        libro.setStockDisponible(libro.getStockDisponible() - 1);
        libroRepository.save(libro);

        prestatario.registrarPrestamo(prestamo);
        Prestamo guardado = prestamoRepository.save(prestamo);

        return OperacionResultado.ok(guardado,
                "Préstamo registrado. Fecha de devolución: " + vencimiento
                        + " (" + prestatario.getDiasPrestamo() + " días).");
    }

    /** Registra la devolución y aplica mora si corresponde. */
    @Transactional
    public OperacionResultado<Prestamo> registrarDevolucion(Long prestamoId) {

        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new ReglaNegocioException("No existe el préstamo con id " + prestamoId));

        if (prestamo.getEstado() == Prestamo.EstadoPrestamo.DEVUELTO) {
            throw new ReglaNegocioException("El préstamo ya fue devuelto previamente.");
        }

        LocalDate hoy = LocalDate.now();
        prestamo.marcarDevuelto();

        // Mora por retraso usando Stream/ChronoUnit
        if (prestamo.getFechaDevolucionEsperada() != null
                && hoy.isAfter(prestamo.getFechaDevolucionEsperada())) {

            long diasRetraso = ChronoUnit.DAYS.between(prestamo.getFechaDevolucionEsperada(), hoy);
            BigDecimal mora = MORA_POR_DIA.multiply(BigDecimal.valueOf(diasRetraso));
            prestamo.setSancion(mora);

            if (prestamo.getPrestatario() instanceof Sancionable sancionable) {
                sancionable.aplicarSancion(mora, "Mora por " + diasRetraso + " días de retraso");
                personaRepository.save(prestamo.getPrestatario());
            }
        }

        // Reponer stock
        Libro libro = prestamo.getLibro();
        libro.setStockDisponible(libro.getStockDisponible() + 1);
        libroRepository.save(libro);

        Prestamo actualizado = prestamoRepository.save(prestamo);
        return OperacionResultado.ok(actualizado, "Devolución registrada correctamente.");
    }

    public List<Prestamo> listarTodos() {
        return prestamoRepository.findAll();
    }

    public List<Prestamo> listarActivos() {
        return prestamoRepository.findByEstadoIn(ESTADOS_ACTIVOS);
    }

    public List<Prestamo> listarPorPersona(Long personaId) {
        return prestamoRepository.findByPrestatarioId(personaId);
    }

    public long contarPrestamosActivos(Long personaId) {
        return prestamoRepository.countByPrestatarioIdAndEstadoIn(personaId, ESTADOS_ACTIVOS);
    }

    /** Préstamos activos cuya fecha esperada de devolución ya pasó. */
    public List<Prestamo> detectarPrestamosVencidos() {
        LocalDate hoy = LocalDate.now();
        return prestamoRepository.findByEstadoIn(ESTADOS_ACTIVOS).stream()
                .filter(p -> p.getFechaDevolucionEsperada() != null
                        && p.getFechaDevolucionEsperada().isBefore(hoy))
                .peek(p -> p.setEstado(Prestamo.EstadoPrestamo.RETRASADO))
                .collect(Collectors.toList());
    }

    /** Ranking de libros más prestados (título -> cantidad). */
    public Map<String, Long> librosMasPrestados(int limite) {
        return prestamoRepository.findAll().stream()
                .filter(p -> p.getLibro() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getLibro().getTitulo(),
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limite)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        java.util.LinkedHashMap::new));
    }
}