package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.Categoria;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.Subasta;

import java.util.List;

public class MenuCategorias extends Menu {

    public MenuCategorias(Consola consola, PlataformaSubastas plataforma) {
        super(consola, plataforma);
    }

    @Override
    protected String titulo() {
        return "Categorías";
    }

    @Override
    protected String[] opciones() {
        return new String[] {
            "Crear categoría principal",
            "Crear subcategoría",
            "Consultar árbol de categorías",
            "Consultar artículos de una categoría"
        };
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> crearPrincipal();
            case 2 -> crearSubcategoria();
            case 3 -> consultarArbol();
            case 4 -> consultarArticulos();
            default -> consola.escribir("Opción no válida.");
        }
    }

    private void crearPrincipal() {
        Categoria categoria = plataforma.crearCategoria(consola.leerTexto("Nombre de la categoría"));
        consola.escribir("[OK] Categoría creada: " + categoria);
    }

    private void crearSubcategoria() {
        Categoria padre = pedirCategoria("ID de la categoría padre");
        Categoria hija = padre.crearSubcategoria(consola.leerTexto("Nombre de la subcategoría"));
        consola.escribir("[OK] Subcategoría creada: " + hija);
    }

    private void consultarArbol() {
        exigirElementos(plataforma.listarCategorias(), "Todavía no hay categorías.");
        mostrarArbolCategorias();
    }

    private void consultarArticulos() {
        Categoria categoria = pedirCategoria("ID de la categoría");
        List<Subasta> subastas = plataforma.listarSubastasPorCategoria(categoria);
        consola.titulo("Artículos en " + categoria.obtenerRuta() + " y sus subcategorías");
        if (subastas.isEmpty()) {
            consola.escribir("No hay artículos en esta categoría.");
        }
        for (Subasta subasta : subastas) {
            consola.escribir("  " + subasta.getArticulo());
            consola.escribir("      " + subasta);
        }
    }
}
