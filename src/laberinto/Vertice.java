package laberinto;

/**
 * Posición transitable del laberinto (vértice del grafo).
 * Además de identificador, fila y columna, guarda campos auxiliares
 * que usan los recorridos y la reconstrucción del camino.
 */
public class Vertice {
    private final int id;
    private final int fila;
    private final int columna;

    // Campos auxiliares de los algoritmos (se reinician en cada ejecución).
    private boolean descubierto;   // BFS: ya está en la cola
    private boolean visitado;      // procesado definitivamente
    private Vertice predecesor;    // para reconstruir el camino
    private int distancia;         // Dijkstra

    public Vertice(int id, int fila, int columna) {
        this.id = id;
        this.fila = fila;
        this.columna = columna;
        reiniciar();
    }

    public int getId() { return id; }
    public int getFila() { return fila; }
    public int getColumna() { return columna; }

    public boolean isDescubierto() { return descubierto; }
    public void setDescubierto(boolean descubierto) { this.descubierto = descubierto; }
    public boolean isVisitado() { return visitado; }
    public void setVisitado(boolean visitado) { this.visitado = visitado; }
    public Vertice getPredecesor() { return predecesor; }
    public void setPredecesor(Vertice predecesor) { this.predecesor = predecesor; }
    public int getDistancia() { return distancia; }
    public void setDistancia(int distancia) { this.distancia = distancia; }

    /** Deja el vértice como si ningún algoritmo lo hubiera tocado. */
    public final void reiniciar() {
        descubierto = false;
        visitado = false;
        predecesor = null;
        distancia = Integer.MAX_VALUE;
    }

    @Override
    public String toString() {
        return "V" + id + "(" + fila + "," + columna + ")";
    }
}
