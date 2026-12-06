package com.utp.biblioteca.exception;

/**
 * Se lanza cuando un usuario sancionado intenta realizar un préstamo.
 */
public class UsuarioSancionadoException extends ReglaNegocioException {

    public UsuarioSancionadoException(String mensaje) {
        super(mensaje);
    }
}