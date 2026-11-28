package laberinto;

/** Conexión (arista) entre dos vértices con un costo. */
public class Arcos {
    private final Vertice origen;
    private final Vertice destino;
    private final int costo;

    public Arcos(Vertice origen, Vertice destino, int costo) {
        this.origen = origen;
        this.destino = destino;
        this.costo = costo;
    }

    // TODO (Issue 4): getters, otroExtremo, toString.
}
