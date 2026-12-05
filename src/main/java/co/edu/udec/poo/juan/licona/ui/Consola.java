package co.edu.udec.poo.juan.licona.ui;

import co.edu.udec.poo.juan.licona.domain.model.PlataformaSubastas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public class Consola {

    private static final DateTimeFormatter ENTRADA_FECHA =
            DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter ENTRADA_FECHA_HORA =
            DateTimeFormatter.ofPattern("d/M/uuuu H:mm").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner teclado = new Scanner(System.in);

    public void escribir(String texto) {
        System.out.println(texto);
    }

    public void titulo(String texto) {
        System.out.println();
        System.out.println("===== " + texto + " =====");
    }

    public <T> void listar(List<T> elementos, String mensajeSiVacia) {
        if (elementos.isEmpty()) {
            escribir(mensajeSiVacia);
            return;
        }
        for (T elemento : elementos) {
            escribir("  " + elemento);
        }
    }

    public String leerTexto(String mensaje) {
        String texto = leerLinea(mensaje);
        while (texto.isEmpty()) {
            escribir("Este dato es obligatorio.");
            texto = leerLinea(mensaje);
        }
        return texto;
    }


    public String leerTexto(String mensaje, String porDefecto) {
        String texto = leerLinea(mensaje + " [Enter = " + porDefecto + "]");
        return texto.isEmpty() ? porDefecto : texto;
    }

    public int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                escribir("Escribe un número entero.");
            }
        }
    }

    public int leerEntero(String mensaje, int minimo, int maximo) {
        int numero = leerEntero(mensaje);
        while (numero < minimo || numero > maximo) {
            escribir("Debe estar entre " + minimo + " y " + maximo + ".");
            numero = leerEntero(mensaje);
        }
        return numero;
    }


    public long leerPesos(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje + " en pesos").replace("$", "").trim();
            if (texto.matches("\\d{1,12}|\\d{1,3}([.,]\\d{3}){1,3}")) {
                long valor = Long.parseLong(texto.replace(".", "").replace(",", ""));
                if (valor > 0) {
                    return valor;
                }
            }
            escribir("Escribe un valor mayor que cero, por ejemplo 150000.");
        }
    }

    public LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(leerTexto(mensaje + " (dd/mm/aaaa)"), ENTRADA_FECHA);
            } catch (DateTimeParseException e) {
                escribir("Fecha no válida. Ejemplo: 25/03/2000.");
            }
        }
    }

    public LocalDateTime leerFechaHora(String mensaje, LocalDateTime porDefecto) {
        while (true) {
            String texto = leerTexto(mensaje + " (dd/mm/aaaa hh:mm)",
                    porDefecto.format(PlataformaSubastas.FORMATO_FECHA_HORA));
            try {
                return LocalDateTime.parse(texto, ENTRADA_FECHA_HORA);
            } catch (DateTimeParseException e) {
                escribir("Fecha no válida. Ejemplo: 25/12/2026 18:30.");
            }
        }
    }

    public boolean confirmar(String pregunta) {
        return leerTexto(pregunta + " (s/n)").toLowerCase().startsWith("s");
    }

    public <T> T elegir(String titulo, T[] opciones) {
        escribir(titulo + ":");
        for (int i = 0; i < opciones.length; i++) {
            escribir("  " + (i + 1) + ". " + opciones[i]);
        }
        return opciones[leerEntero("Número de la opción", 1, opciones.length) - 1];
    }

    private String leerLinea(String mensaje) {
        System.out.print(mensaje + ": ");
        if (!teclado.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return teclado.nextLine().trim();
    }
}
