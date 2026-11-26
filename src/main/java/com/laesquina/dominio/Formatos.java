package com.laesquina.dominio;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Utilidades de zona horaria y formato de fechas.
 * La base de datos guarda los instantes en UTC (DATETIME); para mostrarlos
 * se convierten a la hora de Lima.
 */
public final class Formatos {

    /** Zona horaria de la tienda. */
    public static final ZoneId LIMA = ZoneId.of("America/Lima");

    private static final DateTimeFormatter FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private Formatos() {
    }

    /** Devuelve el instante como «dd/MM/aaaa HH:mm» en hora de Lima. */
    public static String fechaHora(Instant instante) {
        return instante == null ? "" : FECHA_HORA.format(instante.atZone(LIMA));
    }

    /** Devuelve el instante como «HH:mm» en hora de Lima. */
    public static String hora(Instant instante) {
        return instante == null ? "" : HORA.format(instante.atZone(LIMA));
    }
}
