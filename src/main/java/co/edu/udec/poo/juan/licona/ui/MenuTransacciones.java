package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.Transaccion;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

import java.util.List;

public class MenuTransacciones extends Menu {

    public MenuTransacciones(Consola consola, PlataformaSubastas plataforma) {
        super(consola, plataforma);
    }

    @Override
    protected String titulo() {
        return "Transacciones y evaluaciones";
    }

    @Override
    protected String[] opciones() {
        return new String[] {
            "Consultar transacciones",
            "Consultar historial de un usuario",
            "Evaluar a la otra parte de una transacción",
            "Consultar evaluaciones recibidas por un usuario"
        };
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> consola.listar(plataforma.listarTransacciones(), "Todavía no hay transacciones.");
            case 2 -> verHistorial();
            case 3 -> evaluar();
            case 4 -> verEvaluaciones();
            default -> consola.escribir("Opción no válida.");
        }
    }

    private void verHistorial() {
        Usuario usuario = pedirUsuario("ID del usuario");
        consola.titulo("Historial de " + usuario.nombreCompleto());
        consola.escribir("Compras:");
        consola.listar(plataforma.listarCompras(usuario), "  Ninguna.");
        consola.escribir("Ventas:");
        consola.listar(plataforma.listarVentas(usuario), "  Ninguna.");
        consola.escribir("Subastas en las que ha ofertado:");
        consola.listar(plataforma.listarParticipaciones(usuario), "  Ninguna.");
    }

    private void evaluar() {
        List<Transaccion> transacciones = plataforma.listarTransacciones();
        exigirElementos(transacciones, "Todavía no hay transacciones.");
        consola.listar(transacciones, "");
        Transaccion transaccion = plataforma.buscarTransaccion(consola.leerEntero("Número de la transacción"));
        Usuario autor = pedirUsuario("ID de quien evalúa (comprador o vendedor)");
        if (!transaccion.participo(autor)) {
            throw new IllegalArgumentException("Solo el comprador o el vendedor pueden evaluar.");
        }
        int puntuacion = consola.leerEntero("Puntuación de 1 a 5", 1, 5);
        String comentario = consola.leerTexto("Comentario");
        consola.escribir("[OK] " + transaccion.evaluar(autor, puntuacion, comentario));
    }

    private void verEvaluaciones() {
        Usuario usuario = pedirUsuario("ID del usuario");
        consola.listar(usuario.getEvaluacionesRecibidas(), "Todavía no tiene evaluaciones.");
        consola.escribir(String.format("Reputación: %.1f de 5", usuario.calcularReputacion()));
    }
}
