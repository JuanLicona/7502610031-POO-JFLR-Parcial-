package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Transaccion {

    private static int contador = 0;

    private final int id;
    private final Subasta subasta;
    private final Usuario comprador;
    private final long precioFinal;
    private final LocalDateTime fecha;
    private final List<Evaluacion> evaluaciones = new ArrayList<>();

    Transaccion(Subasta subasta, Usuario comprador, long precioFinal) {
        this.id = ++contador;
        this.subasta = subasta;
        this.comprador = comprador;
        this.precioFinal = precioFinal;
        this.fecha = LocalDateTime.now();
    }

    public Evaluacion evaluar(Usuario autor, int puntuacion, String comentario) {
        if (!participo(autor)) {
            throw new IllegalArgumentException("Solo el comprador o el vendedor pueden evaluar.");
        }
        autor.exigirCuentaActiva();
        for (Evaluacion existente : evaluaciones) {
            if (existente.getAutor() == autor) {
                throw new IllegalStateException("Ese usuario ya evaluó esta transacción.");
            }
        }
        Usuario evaluado = autor == comprador ? getVendedor() : comprador;
        Evaluacion evaluacion = new Evaluacion(autor, evaluado, puntuacion, comentario);
        evaluaciones.add(evaluacion);
        evaluado.agregarEvaluacion(evaluacion);
        return evaluacion;
    }

    public boolean participo(Usuario usuario) {
        return usuario == comprador || usuario == getVendedor();
    }

    public int getId() {
        return id;
    }

    public Subasta getSubasta() {
        return subasta;
    }

    public Usuario getComprador() {
        return comprador;
    }

    public Usuario getVendedor() {
        return subasta.getVendedor();
    }

    public long getPrecioFinal() {
        return precioFinal;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public List<Evaluacion> getEvaluaciones() {
        return Collections.unmodifiableList(evaluaciones);
    }

    @Override
    public String toString() {
        return String.format("Transacción #%d | %s | %s | vendedor: %s | comprador: %s | $%,d",
                id, fecha.format(PlataformaSubastas.FORMATO_FECHA_HORA),
                subasta.getArticulo().getNombre(), getVendedor().nombreCompleto(),
                comprador.nombreCompleto(), precioFinal);
    }
}
