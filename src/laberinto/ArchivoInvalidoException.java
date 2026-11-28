package laberinto;

/** Se lanza cuando el archivo no existe, no se puede leer o el laberinto incumple las reglas. */
public class ArchivoInvalidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
