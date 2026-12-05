package co.edu.udec.poo.juan.licona.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Categoria {

    private static int contador = 0;

    private final int id;
    private final String nombre;
    private final Categoria categoriaPadre;
    private final List<Categoria> subcategorias = new ArrayList<>();
    private final List<Articulo> articulos = new ArrayList<>();

    Categoria(String nombre, Categoria categoriaPadre) {
        this.nombre = PlataformaSubastas.exigirTexto(nombre, "nombre de la categoría");
        this.categoriaPadre = categoriaPadre;
        this.id = ++contador;
    }

    public Categoria crearSubcategoria(String nombre) {
        String nombreValido = PlataformaSubastas.exigirTexto(nombre, "nombre de la categoría");
        exigirNombreLibre(subcategorias, nombreValido);
        Categoria hija = new Categoria(nombreValido, this);
        subcategorias.add(hija);
        return hija;
    }

    public String obtenerRuta() {
        if (categoriaPadre == null) {
            return nombre;
        }
        return categoriaPadre.obtenerRuta() + " > " + nombre;
    }

    public List<Articulo> listarArticulosConSubcategorias() {
        List<Articulo> resultado = new ArrayList<>(articulos);
        for (Categoria hija : subcategorias) {
            for (Articulo articulo : hija.listarArticulosConSubcategorias()) {
                if (!resultado.contains(articulo)) {
                    resultado.add(articulo);
                }
            }
        }
        return resultado;
    }

    static void exigirNombreLibre(List<Categoria> hermanas, String nombre) {
        for (Categoria categoria : hermanas) {
            if (categoria.nombre.equalsIgnoreCase(nombre)) {
                throw new IllegalArgumentException(
                        "Ya existe la categoría \"" + categoria.nombre + "\" en ese nivel.");
            }
        }
    }

    void agregarArticulo(Articulo articulo) {
        articulos.add(articulo);
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public Categoria getCategoriaPadre() {
        return categoriaPadre;
    }

    public List<Categoria> getSubcategorias() {
        return Collections.unmodifiableList(subcategorias);
    }

    public List<Articulo> getArticulos() {
        return Collections.unmodifiableList(articulos);
    }

    @Override
    public String toString() {
        return "[" + id + "] " + obtenerRuta();
    }
}
