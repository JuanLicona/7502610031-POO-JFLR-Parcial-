package co.edu.udec.poo.juan.licona.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Articulo {

    private static int contador = 0;

    private final int id;
    private final String nombre;
    private final String descripcion;
    private final EstadoArticulo estado;
    private final List<Categoria> categorias = new ArrayList<>();

    Articulo(String nombre, String descripcion, EstadoArticulo estado, List<Categoria> categorias) {
        this.nombre = PlataformaSubastas.exigirTexto(nombre, "nombre del artículo");
        this.descripcion = PlataformaSubastas.exigirTexto(descripcion, "descripción");
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
        if (categorias == null || categorias.isEmpty()) {
            throw new IllegalArgumentException("El artículo necesita al menos una categoría.");
        }
        this.id = ++contador;
        for (Categoria categoria : categorias) {
            agregarCategoria(categoria);
        }
    }

    public final void agregarCategoria(Categoria categoria) {
        if (!categorias.contains(categoria)) {
            categorias.add(categoria);
            categoria.agregarArticulo(this);
        }
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoArticulo getEstado() {
        return estado;
    }

    public List<Categoria> getCategorias() {
        return Collections.unmodifiableList(categorias);
    }

    @Override
    public String toString() {
        List<String> rutas = new ArrayList<>();
        for (Categoria categoria : categorias) {
            rutas.add(categoria.obtenerRuta());
        }
        return "[" + id + "] " + nombre + " (" + estado + ") | categorías: " + String.join("; ", rutas);
    }
}
