package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.Administrador;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.SolicitudSoporte;
import co.edu.udec.poo.juan.licona.domain.model.TipoSolicitud;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

import java.util.List;

public class MenuSoporte extends Menu {

    public MenuSoporte(Consola consola, PlataformaSubastas plataforma) {
        super(consola, plataforma);
    }

    @Override
    protected String titulo() {
        return "Soporte y administración";
    }

    @Override
    protected String[] opciones() {
        return new String[] {
            "Registrar administrador",
            "Consultar todas las personas (usuarios y administradores)",
            "Crear solicitud de soporte",
            "Consultar solicitudes de soporte",
            "Responder una solicitud (administrador)",
            "Suspender un usuario (administrador)",
            "Enviar notificación a un usuario (administrador)"
        };
    }

    @Override
    protected void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrarAdministrador();
            case 2 -> consola.listar(plataforma.listarPersonas(), "No hay personas registradas.");
            case 3 -> crearSolicitud();
            case 4 -> consola.listar(plataforma.listarSolicitudes(), "No hay solicitudes.");
            case 5 -> responderSolicitud();
            case 6 -> suspenderUsuario();
            case 7 -> enviarNotificacion();
            default -> consola.escribir("Opción no válida.");
        }
    }

    private void registrarAdministrador() {
        Administrador administrador = plataforma.registrarAdministrador(
                consola.leerTexto("Nombre"),
                consola.leerTexto("Apellidos"),
                consola.leerTexto("Correo electrónico"),
                consola.leerTexto("Contraseña (mínimo 6 caracteres)"),
                consola.leerTexto("Cargo", "Soporte"));
        consola.escribir("[OK] Administrador registrado: " + administrador);
    }

    private void crearSolicitud() {
        Usuario usuario = pedirUsuario("ID del usuario");
        TipoSolicitud tipo = consola.elegir("Tipo de solicitud", TipoSolicitud.values());
        String descripcion = consola.leerTexto("Describe la duda o el problema");
        consola.escribir("[OK] " + plataforma.crearSolicitud(usuario, tipo, descripcion));
    }

    private void responderSolicitud() {
        exigirElementos(plataforma.listarSolicitudes(), "No hay solicitudes.");
        Administrador administrador = pedirAdministrador();
        consola.listar(plataforma.listarSolicitudes(), "");
        SolicitudSoporte solicitud = plataforma.buscarSolicitud(consola.leerEntero("Número de la solicitud"));
        administrador.atenderSolicitud(solicitud, consola.leerTexto("Respuesta"));
        consola.escribir("[OK] " + solicitud);
    }

    private void suspenderUsuario() {
        Administrador administrador = pedirAdministrador();
        Usuario usuario = pedirUsuario("ID del usuario a suspender");
        String motivo = consola.leerTexto("Motivo (fraude, spam, comportamiento abusivo...)");
        int dias = consola.leerEntero("Días de suspensión", 1, 365);
        administrador.suspenderUsuario(usuario, motivo, dias);
        consola.escribir("[OK] " + usuario);
    }

    private void enviarNotificacion() {
        Administrador administrador = pedirAdministrador();
        Usuario usuario = pedirUsuario("ID del usuario");
        administrador.enviarNotificacion(usuario, consola.leerTexto("Mensaje"));
        consola.escribir("[OK] Notificación enviada.");
    }

    private Administrador pedirAdministrador() {
        List<Administrador> administradores = plataforma.listarAdministradores();
        exigirElementos(administradores, "Primero registra un administrador.");
        consola.listar(administradores, "");
        Administrador administrador =
                plataforma.buscarAdministrador(consola.leerEntero("ID del administrador"));
        if (!administrador.verificarContrasena(consola.leerTexto("Contraseña del administrador"))) {
            throw new IllegalArgumentException("Contraseña de administrador incorrecta.");
        }
        return administrador;
    }
}
