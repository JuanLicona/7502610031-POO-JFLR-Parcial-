package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.Categoria;
import co.edu.udec.poo.juan.licona.domain.model.Direccion;
import co.edu.udec.poo.juan.licona.domain.model.EstadoArticulo;
import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;
import co.edu.udec.poo.juan.licona.domain.model.Subasta;
import co.edu.udec.poo.juan.licona.domain.model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


final class DatosDemo {

    private DatosDemo() {
    }

    static void cargar(PlataformaSubastas plataforma) {
        Usuario ana = plataforma.registrarUsuario("Ana", "Pérez", "ana@correo.com", "clave123",
                new Direccion("Colombia", "Cartagena", "Calle 30 #20-15"), LocalDate.of(1998, 4, 12));
        Usuario carlos = plataforma.registrarUsuario("Carlos", "Ruiz", "carlos@correo.com", "clave123",
                new Direccion("Colombia", "Barranquilla", "Carrera 46 #72-10"), LocalDate.of(1995, 9, 3));
        Usuario marta = plataforma.registrarUsuario("Marta", "López", "marta@correo.com", "clave123",
                new Direccion("España", "Madrid", "Calle Mayor 8"), LocalDate.of(1990, 1, 25));
        plataforma.registrarAdministrador("Laura", "Gómez", "admin@subastas.co", "admin123", "Soporte");

        Categoria libros = plataforma.crearCategoria("Libros");
        libros.crearSubcategoria("Ficción");
        Categoria primerasEdiciones = libros.crearSubcategoria("Primeras ediciones");
        Categoria firmados = libros.crearSubcategoria("Libros firmados");
        Categoria electronica = plataforma.crearCategoria("Electrónica");
        Categoria celulares = electronica.crearSubcategoria("Celulares");


        Subasta libro = plataforma.publicarArticulo(ana, "Novela primera edición firmada",
                "Ejemplar firmado por su autor", EstadoArticulo.USADO,
                List.of(primerasEdiciones, firmados), 200_000, LocalDateTime.now().plusDays(7));
        libro.ofertar(carlos, 150_000);
        libro.ofertar(marta, 220_000);


        Subasta celular = plataforma.publicarArticulo(carlos, "Celular de gama media",
                "Incluye cargador y caja", EstadoArticulo.USADO,
                List.of(celulares), 500_000, LocalDateTime.now().plusDays(3));
        celular.ofertar(ana, 350_000);
    }
}
