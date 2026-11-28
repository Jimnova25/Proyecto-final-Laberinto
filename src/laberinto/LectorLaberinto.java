package laberinto;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Lectura y validación de archivos de laberinto. */
public final class LectorLaberinto {

    private static final String CARACTERES_VALIDOS = "+-| #ES";

    private LectorLaberinto() { }

    /**
     * Carga un laberinto desde la ruta indicada, validando el archivo y su contenido.
     *
     * @throws ArchivoInvalidoException con el motivo del rechazo
     */
    public static Laberinto cargar(String rutaTexto) throws ArchivoInvalidoException {
        if (rutaTexto == null || rutaTexto.trim().isEmpty()) {
            throw new ArchivoInvalidoException("No se indicó ninguna ruta de archivo.");
        }
        Path ruta;
        try {
            ruta = Paths.get(rutaTexto.trim());
        } catch (InvalidPathException e) {
            throw new ArchivoInvalidoException("La ruta no es válida: " + rutaTexto.trim());
        }
        if (!Files.exists(ruta)) {
            throw new ArchivoInvalidoException("El archivo no existe: " + ruta);
        }
        if (Files.isDirectory(ruta)) {
            throw new ArchivoInvalidoException("La ruta corresponde a un directorio, no a un archivo: " + ruta);
        }
        if (!Files.isReadable(ruta)) {
            throw new ArchivoInvalidoException("El archivo no se puede leer (permisos): " + ruta);
        }
        List<String> renglones;
        try {
            renglones = leerRenglones(ruta);
        } catch (IOException e) {
            throw new ArchivoInvalidoException("Error al leer el archivo: " + e.getMessage());
        }
        return desdeRenglones(renglones);
    }

    /**
     * Valida los renglones y construye el laberinto.
     * Reglas: no vacío, renglones de igual longitud mayor que cero, solo caracteres
     * válidos (+ - | espacio # E S), y entrada/salida por marcas explícitas o por perímetro.
     */
    public static Laberinto desdeRenglones(List<String> renglones) throws ArchivoInvalidoException {
        if (renglones == null || renglones.isEmpty()) {
            throw new ArchivoInvalidoException("El archivo está vacío.");
        }
        int filas = renglones.size();
        int columnas = renglones.get(0).length();
        if (columnas == 0) {
            throw new ArchivoInvalidoException("El renglón 1 está vacío: los renglones deben tener longitud mayor que cero.");
        }

        char[][] celdas = new char[filas][columnas];
        int contarE = 0;
        int contarS = 0;
        int filaE = -1, colE = -1, filaS = -1, colS = -1;
        for (int f = 0; f < filas; f++) {
            String renglon = renglones.get(f);
            if (renglon.length() != columnas) {
                throw new ArchivoInvalidoException("Los renglones no tienen la misma longitud: el renglón "
                        + (f + 1) + " tiene " + renglon.length() + " caracteres y el renglón 1 tiene "
                        + columnas + ".");
            }
            for (int c = 0; c < columnas; c++) {
                char ch = renglon.charAt(c);
                if (CARACTERES_VALIDOS.indexOf(ch) < 0) {
                    throw new ArchivoInvalidoException("Carácter no válido " + describir(ch)
                            + " en el renglón " + (f + 1) + ", columna " + (c + 1)
                            + ". Solo se permiten: + - | espacio # E S.");
                }
                celdas[f][c] = ch;
                if (ch == 'E') { contarE++; filaE = f; colE = c; }
                if (ch == 'S') { contarS++; filaS = f; colS = c; }
            }
        }

        if (contarE > 0 || contarS > 0) {
            // Marcas explícitas: exactamente una E y una S.
            if (contarE != 1 || contarS != 1) {
                throw new ArchivoInvalidoException("Con marcas explícitas debe haber exactamente una 'E' y una 'S', "
                        + "pero hay " + contarE + " 'E' y " + contarS + " 'S'.");
            }
            return new Laberinto(celdas, filaE, colE, filaS, colS);
        }

        // Sin marcas: dos primeras posiciones transitables del perímetro
        // (arriba-abajo, izquierda-derecha; cada esquina se cuenta una sola vez).
        int[][] abiertas = new int[2][];
        int encontradas = 0;
        for (int f = 0; f < filas && encontradas < 2; f++) {
            for (int c = 0; c < columnas && encontradas < 2; c++) {
                boolean borde = f == 0 || f == filas - 1 || c == 0 || c == columnas - 1;
                if (borde && Laberinto.esCaracterTransitable(celdas[f][c])) {
                    abiertas[encontradas++] = new int[] {f, c};
                }
            }
        }
        if (encontradas < 2) {
            throw new ArchivoInvalidoException("No hay marcas 'E' y 'S' y el perímetro tiene solo "
                    + encontradas + " posición(es) transitable(s); se necesitan al menos dos "
                    + "(la primera es la entrada y la segunda la salida).");
        }
        return new Laberinto(celdas, abiertas[0][0], abiertas[0][1], abiertas[1][0], abiertas[1][1]);
    }

    private static String describir(char ch) {
        if (ch == '\t') return "(tabulación)";
        if (ch == '\r') return "(retorno de carro)";
        if (Character.isISOControl(ch)) return "(carácter de control U+" + String.format("%04X", (int) ch) + ")";
        return "'" + ch + "'";
    }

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
