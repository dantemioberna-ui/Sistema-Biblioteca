package com.utp.biblioteca.model;

/**
 * Contrato para toda entidad que posea un identificador único.
 */
public interface Identificable {

    Long getId();

    void setId(Long id);
}