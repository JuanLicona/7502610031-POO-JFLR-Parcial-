package co.edu.udec.poo.juan.licona;

import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.ui.Consola;
import co.edu.udec.poo.juan.licona.ui.MenuPrincipal;

public class Main {

    public static void main(String[] args) {
        Consola consola = new Consola();
        consola.titulo("App de Ofertas en Línea: subastas");
        String nombre = consola.leerTexto("Nombre de la plataforma", "SubastasUdeC");

        PlataformaSubastas plataforma = new PlataformaSubastas(nombre);
        new MenuPrincipal(consola, plataforma).abrir();

        consola.escribir("Hasta pronto.");
    }
}
