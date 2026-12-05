package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.Categoria;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.Subasta;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

import java.util.List;


public abstract class Menu {

    protected final Consola consola;
    protected final PlataformaSubastas plataforma;

    protected Menu(Consola consola, PlataformaSubastas plataforma) {
        this.consola = consola;
        this.plataforma = plataforma;
    }

    public void abrir() {
        while (true) {
            consola.titulo(titulo());
            String[] opciones = opciones();
            for (int i = 0; i < opciones.length; i++) {
                consola.escribir((i + 1) + ". " + opciones[i]);
            }
            consola.escribir("0. " + textoSalida());
            int opcion = consola.leerEntero("Elige una opción", 0, opciones.length);
            if (opcion == 0) {
                return;
            }
            try {
                plataforma.cerrarSubastasVencidas();
                ejecutar(opcion);
            } catch (IllegalArgumentException | IllegalStateException e) {
                // Las reglas de negocio del dominio llegan aquí como excepciones
                consola.escribir("[ERROR] " + e.getMessage());
            }
        }
    }

    protected String textoSalida() {
        return "Volver";
    }

    protected abstract String titulo();

    protected abstract String[] opciones();

    protected abstract void ejecutar(int opcion);

    protected void exigirElementos(List<?> elementos, String mensaje) {
        if (elementos.isEmpty()) {
            throw new IllegalStateException(mensaje);
        }
    }

    protected Usuario pedirUsuario(String mensaje) {
        List<Usuario> usuarios = plataforma.listarUsuarios();
        exigirElementos(usuarios, "Primero registra un usuario.");
        consola.listar(usuarios, "");
        return plataforma.buscarUsuario(consola.leerEntero(mensaje));
    }

    protected Subasta pedirSubasta(List<Subasta> disponibles, String mensajeSiVacia) {
        exigirElementos(disponibles, mensajeSiVacia);
        consola.listar(disponibles, mensajeSiVacia);
        Subasta elegida = plataforma.buscarSubasta(consola.leerEntero("Número de la subasta"));
        if (!disponibles.contains(elegida)) {
            throw new IllegalArgumentException("Esa subasta no está en la lista.");
        }
        return elegida;
    }

    protected Categoria pedirCategoria(String mensaje) {
        exigirElementos(plataforma.listarCategorias(), "Primero crea una categoría.");
        mostrarArbolCategorias();
        return plataforma.buscarCategoria(consola.leerEntero(mensaje));
    }

    protected void mostrarArbolCategorias() {
        for (Categoria principal : plataforma.getCategoriasPrincipales()) {
            mostrarRama(principal, 0);
        }
    }

    private void mostrarRama(Categoria categoria, int nivel) {
        consola.escribir("  ".repeat(nivel) + "- [" + categoria.getId() + "] " + categoria.getNombre()
                + " (artículos: " + categoria.listarArticulosConSubcategorias().size() + ")");
        for (Categoria hija : categoria.getSubcategorias()) {
            mostrarRama(hija, nivel + 1);
        }
    }
}
