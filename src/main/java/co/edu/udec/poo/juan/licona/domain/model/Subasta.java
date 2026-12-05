package co.edu.udec.poo.juan.licona.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Subasta {

    private static int contador = 0;

    private final int id;
    private final Articulo articulo;
    private final Usuario vendedor;
    private final long precioInicial;
    private final LocalDateTime fechaPublicacion;
    private final LocalDateTime fechaLimite;
    private EstadoSubasta estado;
    private final List<Oferta> ofertas = new ArrayList<>();
    private Transaccion transaccion;

    Subasta(Articulo articulo, Usuario vendedor, long precioInicial, LocalDateTime fechaLimite) {
        validarCondiciones(precioInicial, fechaLimite);
        this.id = ++contador;
        this.articulo = articulo;
        this.vendedor = vendedor;
        this.precioInicial = precioInicial;
        this.fechaPublicacion = LocalDateTime.now();
        this.fechaLimite = fechaLimite;
        this.estado = EstadoSubasta.ACTIVA;
    }

    static void validarCondiciones(long precioInicial, LocalDateTime fechaLimite) {
        if (precioInicial <= 0) {
            throw new IllegalArgumentException("El precio inicial debe ser mayor que cero.");
        }
        if (fechaLimite == null || !fechaLimite.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha límite debe estar en el futuro.");
        }
    }


    public Oferta ofertar(Usuario ofertante, long monto) {
        if (estado != EstadoSubasta.ACTIVA || haVencido(LocalDateTime.now())) {
            throw new IllegalStateException("La subasta ya no recibe ofertas.");
        }
        ofertante.exigirCuentaActiva();
        if (ofertante == vendedor) {
            throw new IllegalArgumentException("El vendedor no puede ofertar en su propia subasta.");
        }
        if (monto <= 0) {
            throw new IllegalArgumentException("La oferta debe ser mayor que cero.");
        }
        Oferta mayor = obtenerOfertaMayor();
        if (mayor != null && monto <= mayor.getMonto()) {
            throw new IllegalArgumentException(
                    String.format("La oferta debe ser mayor a $%,d.", mayor.getMonto()));
        }
        List<Usuario> participantesAnteriores = listarParticipantes();
        Oferta oferta = new Oferta(ofertante, monto);
        ofertas.add(oferta);

        vendedor.recibirNotificacion(String.format("Nueva oferta de $%,d en tu %s.", monto, resumen()));
        for (Usuario participante : participantesAnteriores) {
            if (participante != ofertante) {
                participante.recibirNotificacion(
                        String.format("Tu oferta fue superada ($%,d) en la %s.", monto, resumen()));
            }
        }
        return oferta;
    }


    public Oferta obtenerOfertaMayor() {
        if (ofertas.isEmpty()) {
            return null;
        }
        return ofertas.get(ofertas.size() - 1);
    }

    public List<Usuario> listarParticipantes() {
        List<Usuario> participantes = new ArrayList<>();
        for (Oferta oferta : ofertas) {
            if (!participantes.contains(oferta.getOfertante())) {
                participantes.add(oferta.getOfertante());
            }
        }
        return participantes;
    }

    public boolean haVencido(LocalDateTime momento) {
        return !momento.isBefore(fechaLimite);
    }

    public void cerrar(LocalDateTime momento) {
        if (estado != EstadoSubasta.ACTIVA) {
            throw new IllegalStateException("La subasta ya fue cerrada (estado " + estado + ").");
        }
        if (!haVencido(momento)) {
            throw new IllegalStateException("La subasta todavía no llega a su fecha límite.");
        }
        Oferta mayor = obtenerOfertaMayor();
        if (mayor == null) {
            estado = EstadoSubasta.DESIERTA;
            vendedor.recibirNotificacion("Terminó sin ofertas tu " + resumen() + ".");
        } else if (mayor.getMonto() >= precioInicial) {
            adjudicar(mayor);
        } else {
            estado = EstadoSubasta.PENDIENTE_VENDEDOR;
            vendedor.recibirNotificacion(String.format(
                    "La mejor oferta ($%,d) no alcanzó el precio inicial de tu %s. "
                            + "Puedes cancelarla o aceptar la oferta.", mayor.getMonto(), resumen()));
            notificarParticipantes("Terminó el plazo de la " + resumen()
                    + "; el vendedor decidirá porque no se alcanzó el precio inicial.", null);
        }
    }


    public void cancelar(Usuario solicitante) {
        exigirDecisionDelVendedor(solicitante);
        estado = EstadoSubasta.CANCELADA;
        notificarParticipantes("El vendedor canceló la " + resumen() + ".", null);
    }

    public void aceptarMejorOferta(Usuario solicitante) {
        exigirDecisionDelVendedor(solicitante);
        adjudicar(obtenerOfertaMayor());
    }

    private void exigirDecisionDelVendedor(Usuario solicitante) {
        if (solicitante != vendedor) {
            throw new IllegalArgumentException("Solo el vendedor puede decidir sobre esta subasta.");
        }
        if (estado == EstadoSubasta.ADJUDICADA) {
            throw new IllegalStateException(
                    "La subasta ya fue adjudicada: el vendedor está obligado a vender.");
        }
        if (estado != EstadoSubasta.PENDIENTE_VENDEDOR) {
            throw new IllegalStateException("Solo se decide cuando la subasta venció y la mejor "
                    + "oferta no alcanzó el precio inicial (estado actual: " + estado + ").");
        }
    }

    private void adjudicar(Oferta ganadora) {
        estado = EstadoSubasta.ADJUDICADA;
        Usuario comprador = ganadora.getOfertante();
        transaccion = new Transaccion(this, comprador, ganadora.getMonto());
        comprador.recibirNotificacion(
                String.format("¡Ganaste! Compraste por $%,d en la %s.", ganadora.getMonto(), resumen()));
        vendedor.recibirNotificacion(String.format("Vendiste a %s por $%,d en tu %s.",
                comprador.nombreCompleto(), ganadora.getMonto(), resumen()));
        notificarParticipantes("La " + resumen() + " se adjudicó a otro usuario.", comprador);
    }

    private void notificarParticipantes(String mensaje, Usuario excepto) {
        for (Usuario participante : listarParticipantes()) {
            if (participante != excepto) {
                participante.recibirNotificacion(mensaje);
            }
        }
    }

    private String resumen() {
        return "subasta #" + id + " (" + articulo.getNombre() + ")";
    }

    public int getId() {
        return id;
    }

    public Articulo getArticulo() {
        return articulo;
    }

    public Usuario getVendedor() {
        return vendedor;
    }

    public long getPrecioInicial() {
        return precioInicial;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public LocalDateTime getFechaLimite() {
        return fechaLimite;
    }

    public EstadoSubasta getEstado() {
        return estado;
    }

    public List<Oferta> getOfertas() {
        return Collections.unmodifiableList(ofertas);
    }

    public Transaccion getTransaccion() {
        return transaccion;
    }

    @Override
    public String toString() {
        Oferta mayor = obtenerOfertaMayor();
        String mejor = mayor == null ? "sin ofertas" : String.format("$%,d", mayor.getMonto());
        return String.format("Subasta #%d | %s | vendedor: %s | precio inicial: $%,d | "
                        + "mejor oferta: %s | límite: %s | %s",
                id, articulo.getNombre(), vendedor.nombreCompleto(), precioInicial, mejor,
                fechaLimite.format(PlataformaSubastas.FORMATO_FECHA_HORA), estado);
    }
}
