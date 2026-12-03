package com.laesquina.dominio;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class Formatos {


    public static final ZoneId LIMA = ZoneId.of("America/Lima");

    private static final DateTimeFormatter FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private Formatos() {
    }

    public static String fechaHora(Instant instante) {
        return instante == null ? "" : FECHA_HORA.format(instante.atZone(LIMA));
    }


    public static String hora(Instant instante) {
        return instante == null ? "" : HORA.format(instante.atZone(LIMA));
    }
}
