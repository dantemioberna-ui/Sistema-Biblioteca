package com.utp.biblioteca.model;

import lombok.Getter;

/**
 * Envoltorio genérico para el resultado de una operación de negocio.
 *
 * @param <T> tipo de dato devuelto cuando la operación es exitosa.
 */
@Getter
public class OperacionResultado<T> {

    private final boolean exitoso;
    private final String mensaje;
    private final T data;

    private OperacionResultado(boolean exitoso, String mensaje, T data) {
        this.exitoso = exitoso;
        this.mensaje = mensaje;
        this.data = data;
    }

    public static <T> OperacionResultado<T> ok(T data) {
        return new OperacionResultado<>(true, "Operación exitosa", data);
    }

    public static <T> OperacionResultado<T> ok(T data, String mensaje) {
        return new OperacionResultado<>(true, mensaje, data);
    }

    public static <T> OperacionResultado<T> error(String mensaje) {
        return new OperacionResultado<>(false, mensaje, null);
    }

    public boolean esExitoso() {
        return exitoso;
    }

    public boolean tieneData() {
        return data != null;
    }
}