package co.edu.udec.poo.juan.licona.domain.model;

public class Administrador extends Persona {

    private final String cargo;

    Administrador(String nombre, String apellidos, String correo, String contrasena, String cargo) {
        super(nombre, apellidos, correo, contrasena);
        this.cargo = cargo;
    }

    public void atenderSolicitud(SolicitudSoporte solicitud, String respuesta) {
        solicitud.responder(this, respuesta);
    }

    public void suspenderUsuario(Usuario usuario, String motivo, int dias) {
        usuario.suspender(motivo, dias);
    }

    public void enviarNotificacion(Usuario usuario, String mensaje) {
        usuario.recibirNotificacion("Mensaje de administración: "
                + PlataformaSubastas.exigirTexto(mensaje, "mensaje"));
    }

    @Override
    public String obtenerRol() {
        return "Administrador (" + cargo + ")";
    }

    public String getCargo() {
        return cargo;
    }
}
