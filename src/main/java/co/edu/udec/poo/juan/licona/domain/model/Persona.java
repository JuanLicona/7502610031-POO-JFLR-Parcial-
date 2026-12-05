package co.edu.udec.poo.juan.licona.domain.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public abstract class Persona {

    private static int contador = 0;

    private final int id;
    private String nombre;
    private String apellidos;
    private String correo;
    private String contrasenaCifrada;

    protected Persona(String nombre, String apellidos, String correo, String contrasena) {
        validarContrasena(contrasena);
        actualizarDatos(nombre, apellidos, correo);
        this.id = ++contador;
        this.contrasenaCifrada = cifrar(contrasena);
    }

    public String nombreCompleto() {
        return nombre + " " + apellidos;
    }


    public abstract String obtenerRol();

    public boolean verificarContrasena(String contrasena) {
        return contrasenaCifrada.equals(cifrar(contrasena));
    }

    public void cambiarContrasena(String actual, String nueva) {
        if (!verificarContrasena(actual)) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }
        validarContrasena(nueva);
        contrasenaCifrada = cifrar(nueva);
    }

    protected final void actualizarDatos(String nombre, String apellidos, String correo) {
        String nombreValido = PlataformaSubastas.exigirTexto(nombre, "nombre");
        String apellidosValidos = PlataformaSubastas.exigirTexto(apellidos, "apellidos");
        String correoValido = PlataformaSubastas.exigirTexto(correo, "correo").toLowerCase();
        if (!correoValido.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
        this.nombre = nombreValido;
        this.apellidos = apellidosValidos;
        this.correo = correoValido;
    }

    private static void validarContrasena(String contrasena) {
        if (contrasena == null || contrasena.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
    }

    private String cifrar(String texto) {
        try {
            MessageDigest algoritmo = MessageDigest.getInstance("SHA-256");
            byte[] resumen = algoritmo.digest((id + ":" + texto).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumen);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("No está disponible el algoritmo SHA-256.", e);
        }
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + nombreCompleto() + " <" + correo + "> - " + obtenerRol();
    }
}
