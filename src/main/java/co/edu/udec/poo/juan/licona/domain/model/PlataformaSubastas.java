package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class PlataformaSubastas {

    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final String nombre;
    private final List<Persona> personas = new ArrayList<>();
    private final List<Categoria> categoriasPrincipales = new ArrayList<>();
    private final List<Subasta> subastas = new ArrayList<>();
    private final List<SolicitudSoporte> solicitudes = new ArrayList<>();

    public PlataformaSubastas(String nombre) {
        this.nombre = exigirTexto(nombre, "nombre de la plataforma");
    }


    public Usuario registrarUsuario(String nombre, String apellidos, String correo, String contrasena,
                                    Direccion direccion, LocalDate fechaNacimiento) {
        exigirCorreoDisponible(correo, null);
        Usuario.validarEdad(fechaNacimiento);
        Usuario usuario = new Usuario(nombre, apellidos, correo, contrasena, direccion, fechaNacimiento);
        personas.add(usuario);
        return usuario;
    }

    public Administrador registrarAdministrador(String nombre, String apellidos, String correo,
                                                String contrasena, String cargo) {
        exigirCorreoDisponible(correo, null);
        Administrador administrador = new Administrador(nombre, apellidos, correo, contrasena,
                exigirTexto(cargo, "cargo"));
        personas.add(administrador);
        return administrador;
    }

    public void actualizarPerfil(Usuario usuario, String nombre, String apellidos, String correo,
                                 Direccion direccion) {
        if (usuario.getEstado() == EstadoCuenta.CERRADA) {
            throw new IllegalStateException("La cuenta está cerrada.");
        }
        exigirCorreoDisponible(correo, usuario);
        usuario.actualizarPerfil(nombre, apellidos, correo, direccion);
    }

    public void cerrarCuenta(Usuario usuario, String contrasena, String motivo) {
        if (usuario.getEstado() == EstadoCuenta.CERRADA) {
            throw new IllegalStateException("La cuenta ya está cerrada.");
        }
        if (!usuario.verificarContrasena(contrasena)) {
            throw new IllegalArgumentException("La contraseña no es correcta.");
        }
        for (Subasta subasta : subastas) {
            boolean abierta = subasta.getEstado() == EstadoSubasta.ACTIVA
                    || subasta.getEstado() == EstadoSubasta.PENDIENTE_VENDEDOR;
            Oferta mayor = subasta.obtenerOfertaMayor();
            boolean comprometido = subasta.getVendedor() == usuario
                    || (mayor != null && mayor.getOfertante() == usuario);
            if (abierta && comprometido) {
                throw new IllegalStateException("No se puede cerrar la cuenta: tiene pendiente la subasta #"
                        + subasta.getId() + ".");
            }
        }
        usuario.cerrar(motivo);
    }

    public List<Persona> listarPersonas() {
        return Collections.unmodifiableList(personas);
    }

    public List<Usuario> listarUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        for (Persona persona : personas) {
            if (persona instanceof Usuario usuario) {
                usuarios.add(usuario);
            }
        }
        return usuarios;
    }

    public List<Administrador> listarAdministradores() {
        List<Administrador> administradores = new ArrayList<>();
        for (Persona persona : personas) {
            if (persona instanceof Administrador administrador) {
                administradores.add(administrador);
            }
        }
        return administradores;
    }

    public Usuario buscarUsuario(int id) {
        for (Usuario usuario : listarUsuarios()) {
            if (usuario.getId() == id) {
                return usuario;
            }
        }
        throw new IllegalArgumentException("No existe un usuario con ID " + id + ".");
    }

    public Administrador buscarAdministrador(int id) {
        for (Administrador administrador : listarAdministradores()) {
            if (administrador.getId() == id) {
                return administrador;
            }
        }
        throw new IllegalArgumentException("No existe un administrador con ID " + id + ".");
    }

    private void exigirCorreoDisponible(String correo, Persona propietario) {
        String buscado = exigirTexto(correo, "correo");
        for (Persona persona : personas) {
            if (persona != propietario && persona.getCorreo().equalsIgnoreCase(buscado)) {
                throw new IllegalArgumentException("Ya hay una cuenta con el correo " + buscado + ".");
            }
        }
    }



    public Categoria crearCategoria(String nombre) {
        String nombreValido = exigirTexto(nombre, "nombre de la categoría");
        Categoria.exigirNombreLibre(categoriasPrincipales, nombreValido);
        Categoria categoria = new Categoria(nombreValido, null);
        categoriasPrincipales.add(categoria);
        return categoria;
    }


    public List<Categoria> listarCategorias() {
        List<Categoria> todas = new ArrayList<>();
        for (Categoria principal : categoriasPrincipales) {
            agregarRama(principal, todas);
        }
        return todas;
    }

    public Categoria buscarCategoria(int id) {
        for (Categoria categoria : listarCategorias()) {
            if (categoria.getId() == id) {
                return categoria;
            }
        }
        throw new IllegalArgumentException("No existe una categoría con ID " + id + ".");
    }

    private void agregarRama(Categoria categoria, List<Categoria> destino) {
        destino.add(categoria);
        for (Categoria hija : categoria.getSubcategorias()) {
            agregarRama(hija, destino);
        }
    }


    public Subasta publicarArticulo(Usuario vendedor, String nombre, String descripcion,
                                    EstadoArticulo estado, List<Categoria> categorias,
                                    long precioInicial, LocalDateTime fechaLimite) {
        vendedor.exigirCuentaActiva();
        Subasta.validarCondiciones(precioInicial, fechaLimite);
        Articulo articulo = new Articulo(nombre, descripcion, estado, categorias);
        Subasta subasta = new Subasta(articulo, vendedor, precioInicial, fechaLimite);
        subastas.add(subasta);
        return subasta;
    }

    public List<Subasta> listarSubastas() {
        return Collections.unmodifiableList(subastas);
    }

    public List<Subasta> listarSubastasActivas() {
        List<Subasta> activas = new ArrayList<>();
        for (Subasta subasta : subastas) {
            if (subasta.getEstado() == EstadoSubasta.ACTIVA) {
                activas.add(subasta);
            }
        }
        return activas;
    }

    public List<Subasta> listarSubastasPorCategoria(Categoria categoria) {
        List<Articulo> articulos = categoria.listarArticulosConSubcategorias();
        List<Subasta> resultado = new ArrayList<>();
        for (Subasta subasta : subastas) {
            if (articulos.contains(subasta.getArticulo())) {
                resultado.add(subasta);
            }
        }
        return resultado;
    }

    public List<Articulo> listarArticulos() {
        List<Articulo> articulos = new ArrayList<>();
        for (Subasta subasta : subastas) {
            articulos.add(subasta.getArticulo());
        }
        return articulos;
    }

    public Articulo buscarArticulo(int id) {
        for (Articulo articulo : listarArticulos()) {
            if (articulo.getId() == id) {
                return articulo;
            }
        }
        throw new IllegalArgumentException("No existe un artículo con ID " + id + ".");
    }

    public Subasta buscarSubasta(int id) {
        for (Subasta subasta : subastas) {
            if (subasta.getId() == id) {
                return subasta;
            }
        }
        throw new IllegalArgumentException("No existe una subasta con número " + id + ".");
    }

    public int cerrarSubastasVencidas() {
        LocalDateTime ahora = LocalDateTime.now();
        int cerradas = 0;
        for (Subasta subasta : listarSubastasActivas()) {
            if (subasta.haVencido(ahora)) {
                subasta.cerrar(ahora);
                cerradas++;
            }
        }
        return cerradas;
    }


    public List<Transaccion> listarTransacciones() {
        List<Transaccion> transacciones = new ArrayList<>();
        for (Subasta subasta : subastas) {
            if (subasta.getTransaccion() != null) {
                transacciones.add(subasta.getTransaccion());
            }
        }
        return transacciones;
    }

    public Transaccion buscarTransaccion(int id) {
        for (Transaccion transaccion : listarTransacciones()) {
            if (transaccion.getId() == id) {
                return transaccion;
            }
        }
        throw new IllegalArgumentException("No existe una transacción con número " + id + ".");
    }

    public List<Transaccion> listarCompras(Usuario usuario) {
        List<Transaccion> compras = new ArrayList<>();
        for (Transaccion transaccion : listarTransacciones()) {
            if (transaccion.getComprador() == usuario) {
                compras.add(transaccion);
            }
        }
        return compras;
    }

    public List<Transaccion> listarVentas(Usuario usuario) {
        List<Transaccion> ventas = new ArrayList<>();
        for (Transaccion transaccion : listarTransacciones()) {
            if (transaccion.getVendedor() == usuario) {
                ventas.add(transaccion);
            }
        }
        return ventas;
    }

    public List<Subasta> listarParticipaciones(Usuario usuario) {
        List<Subasta> participaciones = new ArrayList<>();
        for (Subasta subasta : subastas) {
            if (subasta.listarParticipantes().contains(usuario)) {
                participaciones.add(subasta);
            }
        }
        return participaciones;
    }


    public SolicitudSoporte crearSolicitud(Usuario solicitante, TipoSolicitud tipo, String descripcion) {
        if (solicitante.getEstado() == EstadoCuenta.CERRADA) {
            throw new IllegalStateException("La cuenta está cerrada.");
        }
        SolicitudSoporte solicitud = new SolicitudSoporte(solicitante, tipo, descripcion);
        solicitudes.add(solicitud);
        return solicitud;
    }

    public List<SolicitudSoporte> listarSolicitudes() {
        return Collections.unmodifiableList(solicitudes);
    }

    public SolicitudSoporte buscarSolicitud(int id) {
        for (SolicitudSoporte solicitud : solicitudes) {
            if (solicitud.getId() == id) {
                return solicitud;
            }
        }
        throw new IllegalArgumentException("No existe una solicitud con número " + id + ".");
    }


    static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public List<Categoria> getCategoriasPrincipales() {
        return Collections.unmodifiableList(categoriasPrincipales);
    }
}
