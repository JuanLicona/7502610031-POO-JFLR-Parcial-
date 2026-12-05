package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.EstadoSubasta;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.SolicitudSoporte;
import co.edu.udec.poo.juan.licona.domain.model.Subasta;
import co.edu.udec.poo.juan.licona.domain.model.Transaccion;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

public class MenuPrincipal extends Menu {

    private boolean datosDeEjemploCargados;

    public MenuPrincipal(Consola consola, PlataformaSubastas plataforma) {
        super(consola, plataforma);
    }

    @Override
    protected String titulo() {
        return plataforma.getNombre() + ": menú principal";
    }

    @Override
    protected String textoSalida() {
        return "Salir";
    }

    @Override
    protected String[] opciones() {
        return new String[] {
            "Usuarios y cuentas",
            "Categorías",
            "Artículos, subastas y ofertas",
            "Transacciones y evaluaciones",
            "Soporte y administración",
            "Resumen de la plataforma",
            "Cargar datos de ejemplo (para practicar)"
        };
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> new MenuUsuarios(consola, plataforma).abrir();
            case 2 -> new MenuCategorias(consola, plataforma).abrir();
            case 3 -> new MenuSubastas(consola, plataforma).abrir();
            case 4 -> new MenuTransacciones(consola, plataforma).abrir();
            case 5 -> new MenuSoporte(consola, plataforma).abrir();
            case 6 -> mostrarResumen();
            case 7 -> cargarDatosDeEjemplo();
            default -> consola.escribir("Opción no válida.");
        }
    }

    private void mostrarResumen() {
        int activos = 0;
        int suspendidos = 0;
        int cerrados = 0;
        for (Usuario usuario : plataforma.listarUsuarios()) {
            switch (usuario.getEstado()) {
                case ACTIVA -> activos++;
                case SUSPENDIDA -> suspendidos++;
                case CERRADA -> cerrados++;
            }
        }
        consola.titulo("Resumen de " + plataforma.getNombre());
        consola.escribir("Usuarios registrados: " + plataforma.listarUsuarios().size()
                + " (activos " + activos + ", suspendidos " + suspendidos + ", cerrados " + cerrados + ")");
        consola.escribir("Administradores: " + plataforma.listarAdministradores().size());
        consola.escribir("Categorías: " + plataforma.listarCategorias().size());
        consola.escribir("Artículos publicados: " + plataforma.listarArticulos().size());
        for (EstadoSubasta estado : EstadoSubasta.values()) {
            int total = 0;
            for (Subasta subasta : plataforma.listarSubastas()) {
                if (subasta.getEstado() == estado) {
                    total++;
                }
            }
            consola.escribir("Subastas en estado " + estado + ": " + total);
        }
        long totalVendido = 0;
        for (Transaccion transaccion : plataforma.listarTransacciones()) {
            totalVendido += transaccion.getPrecioFinal();
        }
        consola.escribir(String.format("Transacciones: %d, por un total de $%,d",
                plataforma.listarTransacciones().size(), totalVendido));
        int pendientes = 0;
        for (SolicitudSoporte solicitud : plataforma.listarSolicitudes()) {
            if (!solicitud.estaResuelta()) {
                pendientes++;
            }
        }
        consola.escribir("Solicitudes de soporte pendientes: " + pendientes);
    }

    private void cargarDatosDeEjemplo() {
        if (datosDeEjemploCargados) {
            throw new IllegalStateException("Los datos de ejemplo ya se cargaron.");
        }
        DatosDemo.cargar(plataforma);
        datosDeEjemploCargados = true;
        consola.escribir("[OK] Datos de ejemplo cargados.");
        consola.escribir("Contraseña de los usuarios: clave123 | del administrador: admin123");
    }
}
