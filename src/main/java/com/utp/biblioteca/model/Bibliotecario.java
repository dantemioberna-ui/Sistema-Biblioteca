package com.utp.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("BIBLIOTECARIO")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)  
public class Bibliotecario extends Persona {

    @Column(name = "codigo_empleado", unique = true, length = 20)
    private String codigoEmpleado;

    @Column(length = 40)
    private String turno;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;
}