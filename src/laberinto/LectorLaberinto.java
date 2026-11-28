package laberinto;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Lectura y validación de archivos de laberinto. */
public final class LectorLaberinto {

    private LectorLaberinto() { }

    /**
     * Lee el archivo y devuelve sus renglones sin alterarlos:
     * <ul>
     *   <li>no se aplica trim(): se conservan los espacios iniciales y finales;</li>
     *   <li>las tabulaciones no se convierten en espacios;</li>
     *   <li>los saltos de línea (\n o \r\n) solo separan renglones y no cuentan como columnas.</li>
     * </ul>
     * Se lee byte a byte y se separa manualmente, ya que BufferedReader.readLine()
     * funcionaría, pero así queda explícito que no se modifica ningún carácter.
     * Si el archivo termina con salto de línea, no se genera un renglón vacío extra.
     */
    public static List<String> leerRenglones(Path ruta) throws IOException {
        String texto = new String(Files.readAllBytes(ruta), StandardCharsets.UTF_8);
        if (texto.startsWith("\uFEFF")) {      // marca de orden de bytes (BOM) de algunos editores
            texto = texto.substring(1);
        }
        List<String> renglones = new ArrayList<>();
        int inicio = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == '\n') {
                int fin = i;
                if (fin > inicio && texto.charAt(fin - 1) == '\r') {
                    fin--;                     // \r\n de Windows
                }
                renglones.add(texto.substring(inicio, fin));
                inicio = i + 1;
            }
        }
        if (inicio < texto.length()) {         // último renglón sin salto de línea
            renglones.add(texto.substring(inicio));
        }
        return renglones;
    }
}
