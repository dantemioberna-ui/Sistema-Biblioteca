package com.utp.biblioteca.model;

/**
 * Contrato para las personas que pueden solicitar préstamos de libros.
 */
public interface Prestatario {

    /** Cantidad máxima de préstamos simultáneos permitidos. */
    int getLimitePrestamos();

    /** Cantidad de días que dura el préstamo según el tipo de prestatario. */
    int getDiasPrestamo();

    /** Indica si la persona puede realizar un nuevo préstamo en este momento. */
    boolean puedePrestar();

    /** Registra un préstamo asociado a la persona. */
    void registrarPrestamo(Prestamo prestamo);

    /** Registra la devolución de un préstamo asociado a la persona. */
    void registrarDevolucion(Prestamo prestamo);
}