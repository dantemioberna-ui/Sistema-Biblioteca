package com.utp.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Clase base abstracta para todas las personas del sistema.
 * Usa herencia SINGLE_TABLE con una columna discriminadora.
 */
@Entity
@Table(name = "personas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_persona")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public abstract class Persona implements Identificable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String apellido;

    @Column(unique = true, nullable = false, length = 20)
    private String documento;

    @Column(length = 120)
    private String email;

    @Column(length = 20)
    private String telefono;

    // ----- Credenciales de acceso (agregado en Parte 2) -----

    @Column(unique = true, nullable = false, length = 40)
    private String username;

    @Column(nullable = false, length = 120)
    private String password;

        /** Tipo concreto de la persona para mostrar en las vistas. */
    public String getTipo() {
        return getClass().getSimpleName();
    }

        /** Indica si la persona puede solicitar préstamos (Estudiante o Docente). */
    public boolean estaHabilitadaParaPrestamo() {
        return this instanceof Prestatario;
    }

    /** Devuelve la persona como Prestatario. */
    public Prestatario comoPrestatario() {
        if (this instanceof Prestatario p) {
            return p;
        }
        throw new IllegalStateException("La persona no es un prestatario válido");
    }
    
    public boolean estaSancionado() { return false; }
    
    public java.math.BigDecimal getMontoSancion() { return java.math.BigDecimal.ZERO; }

}
