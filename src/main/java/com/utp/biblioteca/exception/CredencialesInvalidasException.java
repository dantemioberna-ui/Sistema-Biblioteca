package com.utp.biblioteca.exception;

/**
 * Se lanza cuando el usuario o la contraseña no son válidos.
 */
public class CredencialesInvalidasException extends ReglaNegocioException {

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}