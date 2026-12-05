package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.Articulo;
import co.edu.udec.poo.juan.licona.domain.model.Categoria;
import co.edu.udec.poo.juan.licona.domain.model.EstadoArticulo;
import co.edu.udec.poo.juan.licona.domain.model.Oferta;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.Subasta;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MenuSubastas extends Menu {

    public MenuSubastas(Consola consola, PlataformaSubastas plataforma) {
        super(consola, plataforma);
    }

    @Override
    protected String titulo() {
        return "Artículos, subastas y ofertas";
    }

    @Override
    protected String[] opciones() {
        return new String[] {
            "Publicar artículo en subasta",
            "Consultar artículos publicados",
            "Agregar otra categoría a un artículo",
            "Consultar subastas",
            "Consultar detalle y ofertas de una subasta",
            "Hacer una oferta",
            "Cerrar una subasta (llegó la fecha límite)",
            "Decisión del vendedor (cancelar o aceptar)"
        };
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> publicar();
            case 2 -> consola.listar(plataforma.listarArticulos(), "No hay artículos publicados.");
            case 3 -> agregarCategoria();
            case 4 -> consola.listar(plataforma.listarSubastas(), "No hay subastas.");
            case 5 -> verDetalle();
            case 6 -> ofertar();
            case 7 -> cerrar();
            case 8 -> decidir();
            default -> consola.escribir("Opción no válida.");
        }
    }

    private void publicar() {
        Usuario vendedor = pedirUsuario("ID del vendedor");
        String nombre = consola.leerTexto("Nombre del artículo");
        String descripcion = consola.leerTexto("Descripción");
        EstadoArticulo estado = consola.elegir("Estado del artículo", EstadoArticulo.values());
        List<Categoria> categorias = pedirCategorias();
        long precioInicial = consola.leerPesos("Precio inicial");
        LocalDateTime fechaLimite = consola.leerFechaHora("Fecha límite", LocalDateTime.now().plusDays(7));
        Subasta subasta = plataforma.publicarArticulo(
                vendedor, nombre, descripcion, estado, categorias, precioInicial, fechaLimite);
        consola.escribir("[OK] " + subasta);
    }

    private List<Categoria> pedirCategorias() {
        exigirElementos(plataforma.listarCategorias(), "Primero crea una categoría.");
        mostrarArbolCategorias();
        while (true) {
            String texto = consola.leerTexto("IDs de las categorías separados por coma (ej: 3,4)");
            try {
                List<Categoria> elegidas = new ArrayList<>();
                for (String parte : texto.split(",")) {
                    elegidas.add(plataforma.buscarCategoria(Integer.parseInt(parte.trim())));
                }
                return elegidas;
            } catch (NumberFormatException e) {
                consola.escribir("Usa solo números separados por coma.");
            } catch (IllegalArgumentException e) {
                consola.escribir(e.getMessage());
            }
        }
    }

    private void agregarCategoria() {
        exigirElementos(plataforma.listarArticulos(), "No hay artículos publicados.");
        consola.listar(plataforma.listarArticulos(), "");
        Articulo articulo = plataforma.buscarArticulo(consola.leerEntero("ID del artículo"));
        articulo.agregarCategoria(pedirCategoria("ID de la categoría"));
        consola.escribir("[OK] " + articulo);
    }

    private void verDetalle() {
        Subasta subasta = pedirSubasta(plataforma.listarSubastas(), "No hay subastas.");
        consola.titulo("Subasta #" + subasta.getId());
        consola.escribir(subasta.toString());
        consola.escribir("Artículo: " + subasta.getArticulo());
        consola.escribir("Descripción: " + subasta.getArticulo().getDescripcion());
        consola.escribir("Publicada: "
                + subasta.getFechaPublicacion().format(PlataformaSubastas.FORMATO_FECHA_HORA));
        consola.escribir("Ofertas registradas: " + subasta.getOfertas().size());
        consola.listar(subasta.getOfertas(), "  Todavía no hay ofertas.");
        if (subasta.getTransaccion() != null) {
            consola.escribir("Resultado: " + subasta.getTransaccion());
        }
    }

    private void ofertar() {
        Subasta subasta = pedirSubasta(plataforma.listarSubastasActivas(), "No hay subastas activas.");
        Usuario ofertante = pedirUsuario("ID del ofertante");
        Oferta mayor = subasta.obtenerOfertaMayor();
        consola.escribir(mayor == null ? "Todavía no hay ofertas."
                : String.format("Oferta mayor actual: $%,d", mayor.getMonto()));
        Oferta oferta = subasta.ofertar(ofertante, consola.leerPesos("Tu oferta"));
        consola.escribir("[OK] " + oferta);
    }

    private void cerrar() {
        Subasta subasta = pedirSubasta(plataforma.listarSubastasActivas(), "No hay subastas activas.");
        LocalDateTime momento = LocalDateTime.now();
        if (!subasta.haVencido(momento)) {
            consola.escribir("La fecha límite es "
                    + subasta.getFechaLimite().format(PlataformaSubastas.FORMATO_FECHA_HORA) + ".");
            if (!consola.confirmar("¿Simular que ya llegó esa fecha para la demostración?")) {
                return;
            }
            momento = subasta.getFechaLimite();
        }
        subasta.cerrar(momento);
        consola.escribir("[OK] " + subasta);
        switch (subasta.getEstado()) {
            case ADJUDICADA -> consola.escribir("Se adjudicó al mejor postor: " + subasta.getTransaccion());
            case PENDIENTE_VENDEDOR -> consola.escribir(
                    "La mejor oferta no alcanzó el precio inicial: decide el vendedor (opción 8).");
            case DESIERTA -> consola.escribir("Terminó sin ofertas.");
            default -> consola.escribir("Estado: " + subasta.getEstado());
        }
    }

    private void decidir() {
        Subasta subasta = pedirSubasta(plataforma.listarSubastas(), "No hay subastas.");
        Usuario vendedor = pedirUsuario("ID del vendedor");
        String cancelar = "Cancelar la subasta";
        String decision = consola.elegir("Decisión", new String[] {cancelar, "Aceptar la mejor oferta"});
        if (decision.equals(cancelar)) {
            subasta.cancelar(vendedor);
        } else {
            subasta.aceptarMejorOferta(vendedor);
        }
        consola.escribir("[OK] " + subasta);
    }
}
