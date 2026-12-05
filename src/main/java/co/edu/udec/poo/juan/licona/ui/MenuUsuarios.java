package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.Direccion;
import co.edu.udec.poo.juan.licona.domain.model.EstadoCuenta;
import co.edu.udec.poo.juan.licona.domain.model.Notificacion;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

import java.time.LocalDate;

public class MenuUsuarios extends Menu {

    public MenuUsuarios(Consola consola, PlataformaSubastas plataforma) {
        super(consola, plataforma);
    }

    @Override
    protected String titulo() {
        return "Usuarios y cuentas";
    }

    @Override
    protected String[] opciones() {
        return new String[] {
            "Registrar usuario",
            "Consultar usuarios",
            "Consultar detalle de un usuario",
            "Consultar ubicación de los usuarios",
            "Actualizar datos personales",
            "Cambiar contraseña",
            "Ver notificaciones de un usuario",
            "Cerrar cuenta"
        };
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> consola.listar(plataforma.listarUsuarios(), "No hay usuarios registrados.");
            case 3 -> verDetalle();
            case 4 -> verUbicaciones();
            case 5 -> actualizarDatos();
            case 6 -> cambiarContrasena();
            case 7 -> verNotificaciones();
            case 8 -> cerrarCuenta();
            default -> consola.escribir("Opción no válida.");
        }
    }

    private void registrar() {
        String nombre = consola.leerTexto("Nombre");
        String apellidos = consola.leerTexto("Apellidos");
        String correo = consola.leerTexto("Correo electrónico");
        String contrasena = consola.leerTexto("Contraseña (mínimo 6 caracteres)");
        LocalDate nacimiento = consola.leerFecha("Fecha de nacimiento");
        Direccion direccion = new Direccion(
                consola.leerTexto("País", "Colombia"),
                consola.leerTexto("Ciudad"),
                consola.leerTexto("Dirección"));
        Usuario usuario = plataforma.registrarUsuario(
                nombre, apellidos, correo, contrasena, direccion, nacimiento);
        consola.escribir("[OK] Usuario registrado: " + usuario);
    }

    private void verDetalle() {
        Usuario usuario = pedirUsuario("ID del usuario");
        consola.titulo(usuario.nombreCompleto());
        consola.escribir("Correo: " + usuario.getCorreo());
        consola.escribir("Dirección: " + usuario.getDireccion());
        consola.escribir("Usuario internacional: " + (usuario.getDireccion().esInternacional() ? "sí" : "no"));
        consola.escribir("Edad: " + usuario.calcularEdad() + " años");
        consola.escribir("Registrado: "
                + usuario.getFechaRegistro().format(PlataformaSubastas.FORMATO_FECHA_HORA));
        consola.escribir("Datos actualizados: " + (usuario.getFechaActualizacion() == null ? "nunca"
                : usuario.getFechaActualizacion().format(PlataformaSubastas.FORMATO_FECHA_HORA)));
        consola.escribir("Estado de la cuenta: " + usuario.getEstado());
        if (usuario.getEstado() == EstadoCuenta.SUSPENDIDA) {
            consola.escribir("Suspendida hasta "
                    + usuario.getSuspendidoHasta().format(PlataformaSubastas.FORMATO_FECHA)
                    + " por: " + usuario.getMotivoSuspension());
        }
        if (usuario.getEstado() == EstadoCuenta.CERRADA) {
            consola.escribir("Motivo del cierre: " + usuario.getMotivoCierre());
        }
        consola.escribir(String.format("Reputación: %.1f de 5 (evaluaciones: %d)",
                usuario.calcularReputacion(), usuario.getEvaluacionesRecibidas().size()));
        consola.escribir("Notificaciones sin leer: " + usuario.contarNotificacionesSinLeer());
    }

    private void verUbicaciones() {
        exigirElementos(plataforma.listarUsuarios(), "No hay usuarios registrados.");
        for (Usuario usuario : plataforma.listarUsuarios()) {
            Direccion direccion = usuario.getDireccion();
            consola.escribir("  " + usuario.nombreCompleto() + ": " + direccion
                    + (direccion.esInternacional() ? " (internacional)" : ""));
        }
    }

    private void actualizarDatos() {
        Usuario usuario = pedirUsuario("ID del usuario");
        Direccion actual = usuario.getDireccion();
        String nombre = consola.leerTexto("Nombre", usuario.getNombre());
        String apellidos = consola.leerTexto("Apellidos", usuario.getApellidos());
        String correo = consola.leerTexto("Correo electrónico", usuario.getCorreo());
        Direccion nueva = new Direccion(
                consola.leerTexto("País", actual.getPais()),
                consola.leerTexto("Ciudad", actual.getCiudad()),
                consola.leerTexto("Dirección", actual.getCalle()));
        plataforma.actualizarPerfil(usuario, nombre, apellidos, correo, nueva);
        consola.escribir("[OK] Datos actualizados: " + usuario);
    }

    private void cambiarContrasena() {
        Usuario usuario = pedirUsuario("ID del usuario");
        String actual = consola.leerTexto("Contraseña actual");
        String nueva = consola.leerTexto("Contraseña nueva (mínimo 6 caracteres)");
        usuario.cambiarContrasena(actual, nueva);
        consola.escribir("[OK] Contraseña cambiada.");
    }

    private void verNotificaciones() {
        Usuario usuario = pedirUsuario("ID del usuario");
        consola.titulo("Notificaciones de " + usuario.nombreCompleto());
        consola.listar(usuario.getNotificaciones(), "No tiene notificaciones.");
        for (Notificacion notificacion : usuario.getNotificaciones()) {
            notificacion.marcarComoLeida();
        }
    }

    private void cerrarCuenta() {
        Usuario usuario = pedirUsuario("ID del usuario");
        String contrasena = consola.leerTexto("Contraseña");
        String motivo = consola.leerTexto("Motivo principal del cierre");
        if (consola.confirmar("¿Seguro que quieres cerrar la cuenta de " + usuario.nombreCompleto() + "?")) {
            plataforma.cerrarCuenta(usuario, contrasena, motivo);
            consola.escribir("[OK] Cuenta cerrada.");
        }
    }
}
