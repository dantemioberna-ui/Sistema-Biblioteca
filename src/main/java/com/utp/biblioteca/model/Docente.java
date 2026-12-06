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

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("DOCENTE")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class Docente extends Persona implements Prestatario {

    @Column(length = 80)
    private String especialidad;

    @Column(length = 80)
    private String departamento;
    
    @Column(name = "limite_prestamos")
    private Integer limitePrestamos = 5;

    @Column(name = "dias_prestamo")
    private Integer diasPrestamo = 15;

    @OneToMany(mappedBy = "prestatario", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Prestamo> prestamos = new ArrayList<>();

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
        return prestamosActivos() < limitePrestamos;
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
}