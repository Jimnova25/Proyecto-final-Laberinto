//Hecho por ANGEL VALDEZ y JIM PERAZA
package laberinto;

public class ArchivoInvalidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public ArchivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}