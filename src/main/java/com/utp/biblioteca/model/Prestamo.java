package com.utp.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "prestamos")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class Prestamo implements Identificable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Libro libro;

    /** Persona que solicita el préstamo (Estudiante o Docente). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Persona prestatario;

    @Column(name = "fecha_prestamo", nullable = false)
    private LocalDate fechaPrestamo;

    @Column(name = "fecha_devolucion_esperada", nullable = false)
    private LocalDate fechaDevolucionEsperada;

    @Column(name = "fecha_devolucion_real")
    private LocalDate fechaDevolucionReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPrestamo estado = EstadoPrestamo.ACTIVO;

    /** Sanción generada por este préstamo (mora, pérdida, etc.). */
    @Column(precision = 10, scale = 2)
    private BigDecimal sancion = BigDecimal.ZERO;

    /** Marca el préstamo como devuelto y actualiza la fecha real. */
    public void marcarDevuelto() {
        this.fechaDevolucionReal = LocalDate.now();
        this.estado = EstadoPrestamo.DEVUELTO;
    }

    /** Indica si el préstamo está vencido a la fecha dada. */
    public boolean estaVencido(LocalDate referencia) {
        return estado == EstadoPrestamo.ACTIVO
                && fechaDevolucionEsperada != null
                && referencia.isAfter(fechaDevolucionEsperada);
    }

    public enum EstadoPrestamo {
        ACTIVO,
        DEVUELTO,
        RETRASADO,
        PERDIDO
    }
}