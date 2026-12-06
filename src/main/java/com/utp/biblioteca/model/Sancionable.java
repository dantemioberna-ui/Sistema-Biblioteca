package com.utp.biblioteca.model;

import java.math.BigDecimal;

/**
 * Contrato para las personas que pueden recibir sanciones (por ejemplo, mora por retraso).
 */
public interface Sancionable {

    boolean estaSancionado();

    BigDecimal getMontoSancion();

    /** Aplica una sanción económica con un motivo determinado. */
    void aplicarSancion(BigDecimal monto, String motivo);

    /** Elimina la sanción vigente y reinicia el monto. */
    void levantarSancion();
}