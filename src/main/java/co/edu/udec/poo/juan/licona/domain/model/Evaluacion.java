package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDateTime;

public class Evaluacion {

    private static int contador = 0;

    private final int id;
    private final Usuario autor;
    private final Usuario evaluado;
    private final int puntuacion;
    private final String comentario;
    private final LocalDateTime fecha;

    Evaluacion(Usuario autor, Usuario evaluado, int puntuacion, String comentario) {
        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación va de 1 a 5.");
        }
        this.comentario = PlataformaSubastas.exigirTexto(comentario, "comentario");
        this.id = ++contador;
        this.autor = autor;
        this.evaluado = evaluado;
        this.puntuacion = puntuacion;
        this.fecha = LocalDateTime.now();
    }

    public boolean esPositiva() {
        return puntuacion >= 4;
    }

    public int getId() {
        return id;
    }

    public Usuario getAutor() {
        return autor;
    }

    public Usuario getEvaluado() {
        return evaluado;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return "Evaluación #" + id + " | " + autor.nombreCompleto() + " -> " + evaluado.nombreCompleto()
                + " | " + puntuacion + "/5" + (esPositiva() ? " (positiva)" : "") + " | " + comentario;
    }
}
