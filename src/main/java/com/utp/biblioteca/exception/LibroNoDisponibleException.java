package com.utp.biblioteca.exception;

/**
 * Se lanza cuando un libro no tiene ejemplares disponibles para préstamo.
 */
public class LibroNoDisponibleException extends ReglaNegocioException {

    public LibroNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}