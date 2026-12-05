package co.edu.udec.poo.juan.licona.domain.model;


public class Direccion {

    private static final String PAIS_LOCAL = "Colombia";

    private final String pais;
    private final String ciudad;
    private final String calle;

    public Direccion(String pais, String ciudad, String calle) {
        this.pais = PlataformaSubastas.exigirTexto(pais, "país");
        this.ciudad = PlataformaSubastas.exigirTexto(ciudad, "ciudad");
        this.calle = PlataformaSubastas.exigirTexto(calle, "dirección");
    }

    public boolean esInternacional() {
        return !pais.equalsIgnoreCase(PAIS_LOCAL);
    }

    public String getPais() {
        return pais;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getCalle() {
        return calle;
    }

    @Override
    public String toString() {
        return calle + ", " + ciudad + ", " + pais;
    }
}
