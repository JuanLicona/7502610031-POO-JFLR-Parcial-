package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDateTime;

public class Notificacion {

    private static int contador = 0;

    private final int id;
    private final String mensaje;
    private final LocalDateTime fecha;
    private boolean leida;

    Notificacion(String mensaje) {
        this.id = ++contador;
        this.mensaje = mensaje;
        this.fecha = LocalDateTime.now();
        this.leida = false;
    }

    public void marcarComoLeida() {
        leida = true;
    }

    public int getId() {
        return id;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public boolean isLeida() {
        return leida;
    }

    @Override
    public String toString() {
        return (leida ? "[leída] " : "[NUEVA] ")
                + fecha.format(PlataformaSubastas.FORMATO_FECHA_HORA) + " - " + mensaje;
    }
}
