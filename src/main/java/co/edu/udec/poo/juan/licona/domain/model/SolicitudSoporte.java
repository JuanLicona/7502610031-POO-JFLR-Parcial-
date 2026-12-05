package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class SolicitudSoporte {

    private static int contador = 0;

    private final int id;
    private final Usuario solicitante;
    private final TipoSolicitud tipo;
    private final String descripcion;
    private final LocalDateTime fecha;
    private String respuesta;
    private Administrador atendidaPor;

    SolicitudSoporte(Usuario solicitante, TipoSolicitud tipo, String descripcion) {
        this.descripcion = PlataformaSubastas.exigirTexto(descripcion, "descripción");
        this.tipo = Objects.requireNonNull(tipo, "El tipo es obligatorio.");
        this.id = ++contador;
        this.solicitante = solicitante;
        this.fecha = LocalDateTime.now();
    }

    public boolean estaResuelta() {
        return respuesta != null;
    }

    void responder(Administrador administrador, String texto) {
        if (estaResuelta()) {
            throw new IllegalStateException("La solicitud ya fue respondida.");
        }
        respuesta = PlataformaSubastas.exigirTexto(texto, "respuesta");
        atendidaPor = administrador;
        solicitante.recibirNotificacion("Soporte respondió tu solicitud #" + id + ": " + respuesta);
    }

    public int getId() {
        return id;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public TipoSolicitud getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getRespuesta() {
        return respuesta;
    }

    public Administrador getAtendidaPor() {
        return atendidaPor;
    }

    @Override
    public String toString() {
        String situacion = estaResuelta()
                ? "RESUELTA por " + atendidaPor.nombreCompleto() + ": " + respuesta
                : "PENDIENTE";
        return "Solicitud #" + id + " | " + tipo + " | " + solicitante.nombreCompleto()
                + " | " + descripcion + " | " + situacion;
    }
}
