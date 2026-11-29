//Hecho por Angel Daniel Valdez Robles y Jim Dylan Peraza Gamez
package laberinto;

public class ArchivoInvalidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}