//Hecho por Angel Daniel Valdez Robles y Jim Dylan Peraza Gamez
package laberinto;

public class Laberinto {
    private final char[][] celdas;
    private final int filas;
    private final int columnas;
    private final int filaEntrada;
    private final int columnaEntrada;
    private final int filaSalida;
    private final int columnaSalida;

    public Laberinto(char[][] celdas, int filaEntrada, int columnaEntrada,
                     int filaSalida, int columnaSalida) {
        this.celdas = celdas;
        this.filas = celdas.length;
        this.columnas = celdas[0].length;
        this.filaEntrada = filaEntrada;
        this.columnaEntrada = columnaEntrada;
        this.filaSalida = filaSalida;
        this.columnaSalida = columnaSalida;
    }

    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }
    public int getFilaEntrada() { return filaEntrada; }
    public int getColumnaEntrada() { return columnaEntrada; }
    public int getFilaSalida() { return filaSalida; }
    public int getColumnaSalida() { return columnaSalida; }
    public char getCelda(int fila, int columna) {
        return celdas[fila][columna];
    }

    public static boolean esCaracterTransitable(char c) {
        return c == ' ' || c == '#' || c == 'E' || c == 'S'; }
    public boolean esTransitable(int fila, int columna) {
        return fila >= 0 && fila < filas && columna >= 0 && columna < columnas
                && esCaracterTransitable(celdas[fila][columna]);
    }
}