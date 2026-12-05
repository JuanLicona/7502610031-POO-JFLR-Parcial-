package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public class Usuario extends Persona {

    public static final int EDAD_MINIMA = 18;

    private final LocalDate fechaNacimiento;
    private final LocalDateTime fechaRegistro;
    private LocalDateTime fechaActualizacion;
    private Direccion direccion;
    private EstadoCuenta estado;
    private LocalDate suspendidoHasta;
    private String motivoSuspension;
    private String motivoCierre;
    private final List<Notificacion> notificaciones = new ArrayList<>();
    private final List<Evaluacion> evaluacionesRecibidas = new ArrayList<>();

    Usuario(String nombre, String apellidos, String correo, String contrasena,
            Direccion direccion, LocalDate fechaNacimiento) {
        super(nombre, apellidos, correo, contrasena);
        this.direccion = Objects.requireNonNull(direccion, "La dirección es obligatoria.");
        this.fechaNacimiento = fechaNacimiento;
        this.fechaRegistro = LocalDateTime.now();
        this.estado = EstadoCuenta.ACTIVA;
    }

    public static void validarEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null || fechaNacimiento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no es válida.");
        }
        if (Period.between(fechaNacimiento, LocalDate.now()).getYears() < EDAD_MINIMA) {
            throw new IllegalArgumentException(
                    "Debes tener al menos " + EDAD_MINIMA + " años para comprar y vender.");
        }
    }

    public int calcularEdad() {
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public boolean puedeOperar() {
        return getEstado() == EstadoCuenta.ACTIVA;
    }

    public int contarNotificacionesSinLeer() {
        int total = 0;
        for (Notificacion notificacion : notificaciones) {
            if (!notificacion.isLeida()) {
                total++;
            }
        }
        return total;
    }


    public double calcularReputacion() {
        if (evaluacionesRecibidas.isEmpty()) {
            return 0;
        }
        int suma = 0;
        for (Evaluacion evaluacion : evaluacionesRecibidas) {
            suma += evaluacion.getPuntuacion();
        }
        return (double) suma / evaluacionesRecibidas.size();
    }

    @Override
    public String obtenerRol() {
        return "Usuario";
    }

    void exigirCuentaActiva() {
        if (!puedeOperar()) {
            throw new IllegalStateException("La cuenta de " + nombreCompleto() + " está "
                    + estado + " y no puede realizar esta operación.");
        }
    }

    void actualizarPerfil(String nombre, String apellidos, String correo, Direccion nuevaDireccion) {
        Objects.requireNonNull(nuevaDireccion, "La dirección es obligatoria.");
        actualizarDatos(nombre, apellidos, correo);
        this.direccion = nuevaDireccion;
        this.fechaActualizacion = LocalDateTime.now();
    }

    void suspender(String motivo, int dias) {
        if (estado == EstadoCuenta.CERRADA) {
            throw new IllegalStateException("No se puede suspender una cuenta cerrada.");
        }
        if (dias < 1) {
            throw new IllegalArgumentException("La suspensión debe durar al menos un día.");
        }
        motivoSuspension = PlataformaSubastas.exigirTexto(motivo, "motivo");
        suspendidoHasta = LocalDate.now().plusDays(dias);
        estado = EstadoCuenta.SUSPENDIDA;
        recibirNotificacion("Tu cuenta fue suspendida hasta el "
                + suspendidoHasta.format(PlataformaSubastas.FORMATO_FECHA)
                + ". Motivo: " + motivoSuspension);
    }

    void cerrar(String motivo) {
        motivoCierre = PlataformaSubastas.exigirTexto(motivo, "motivo de cierre");
        estado = EstadoCuenta.CERRADA;
    }

    void recibirNotificacion(String mensaje) {
        notificaciones.add(new Notificacion(mensaje));
    }

    void agregarEvaluacion(Evaluacion evaluacion) {
        evaluacionesRecibidas.add(evaluacion);
        recibirNotificacion("Recibiste una evaluación de " + evaluacion.getAutor().nombreCompleto()
                + ": " + evaluacion.getPuntuacion() + "/5.");
    }

    private void levantarSuspensionVencida() {
        if (estado == EstadoCuenta.SUSPENDIDA && LocalDate.now().isAfter(suspendidoHasta)) {
            estado = EstadoCuenta.ACTIVA;
            suspendidoHasta = null;
            motivoSuspension = null;
        }
    }

    public EstadoCuenta getEstado() {
        levantarSuspensionVencida();
        return estado;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public LocalDate getSuspendidoHasta() {
        return suspendidoHasta;
    }

    public String getMotivoSuspension() {
        return motivoSuspension;
    }

    public String getMotivoCierre() {
        return motivoCierre;
    }

    public List<Notificacion> getNotificaciones() {
        return Collections.unmodifiableList(notificaciones);
    }

    public List<Evaluacion> getEvaluacionesRecibidas() {
        return Collections.unmodifiableList(evaluacionesRecibidas);
    }

    @Override
    public String toString() {
        return super.toString() + " | cuenta " + getEstado();
    }
}
