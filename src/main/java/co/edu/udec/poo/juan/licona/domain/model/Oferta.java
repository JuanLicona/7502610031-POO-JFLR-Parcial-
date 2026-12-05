package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDateTime;

public class Oferta {

    private static int contador = 0;

    private final int id;
    private final Usuario ofertante;
    private final long monto;
    private final LocalDateTime fechaHora;

    Oferta(Usuario ofertante, long monto) {
        this.id = ++contador;
        this.ofertante = ofertante;
        this.monto = monto;
        this.fechaHora = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public Usuario getOfertante() {
        return ofertante;
    }

    public long getMonto() {
        return monto;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    @Override
    public String toString() {
        return String.format("Oferta #%d | %s | %s | $%,d", id,
                fechaHora.format(PlataformaSubastas.FORMATO_FECHA_HORA),
                ofertante.nombreCompleto(), monto);
    }
}
