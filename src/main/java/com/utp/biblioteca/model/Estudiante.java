package com.utp.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("ESTUDIANTE")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Estudiante extends Persona implements Prestatario, Sancionable {

    @Column(length = 60)
    private String carrera;

    private Integer ciclo;

    @Column(name = "codigo_estudiante", unique = true, length = 20)
    private String codigoEstudiante;

    @Column(name = "limite_prestamos")
    private Integer limitePrestamos = 3;

    @Column(name = "dias_prestamo")
    private Integer diasPrestamo = 7;

    @Column(name = "sancionado")
    private Boolean sancionado = false;

    @Column(name = "monto_sancion", precision = 10, scale = 2)
    private BigDecimal montoSancion = BigDecimal.ZERO;

    @Column(name = "motivo_sancion", length = 200)
    private String motivoSancion;

    @OneToMany(mappedBy = "prestatario", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Prestamo> prestamos = new ArrayList<>();

    // ----- Prestatario -----

    @Override
    public int getLimitePrestamos() {
        return limitePrestamos;
    }

    @Override
    public int getDiasPrestamo() {
        return diasPrestamo;
    }

    @Override
    public boolean puedePrestar() {
        return !Boolean.TRUE.equals(sancionado) && prestamosActivos() < limitePrestamos;
    }

    @Override
    public void registrarPrestamo(Prestamo prestamo) {
        prestamos.add(prestamo);
        prestamo.setPrestatario(this);
    }

    @Override
    public void registrarDevolucion(Prestamo prestamo) {
        prestamo.marcarDevuelto();
    }

    private long prestamosActivos() {
        return prestamos.stream()
                .filter(p -> p.getEstado() == Prestamo.EstadoPrestamo.ACTIVO
                          || p.getEstado() == Prestamo.EstadoPrestamo.RETRASADO)
                .count();
    }

    // ----- Sancionable -----

    @Override
    public boolean estaSancionado() {
        return sancionado;
    }

    @Override
    public BigDecimal getMontoSancion() {
        return montoSancion;
    }

    @Override
    public void aplicarSancion(BigDecimal monto, String motivo) {
        this.sancionado = true;
        this.montoSancion = (monto == null ? BigDecimal.ZERO : monto);
        this.motivoSancion = motivo;
    }

    @Override
    public void levantarSancion() {
        this.sancionado = false;
        this.montoSancion = BigDecimal.ZERO;
        this.motivoSancion = null;
    }
}