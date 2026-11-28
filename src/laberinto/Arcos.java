package laberinto;

/** Conexión (arista) entre dos vértices con un costo. En este proyecto el costo es siempre 1. */
public class Arcos {
    private final Vertice origen;
    private final Vertice destino;
    private final int costo;

    public Arcos(Vertice origen, Vertice destino, int costo) {
        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Los extremos del arco no pueden ser nulos");
        }
        if (costo < 0) {
            throw new IllegalArgumentException("El costo no puede ser negativo");
        }
        this.origen = origen;
        this.destino = destino;
        this.costo = costo;
    }

    public Vertice getOrigen() { return origen; }
    public Vertice getDestino() { return destino; }
    public int getCosto() { return costo; }

    /** Dado un extremo, devuelve el otro (el grafo es no dirigido). */
    public Vertice otroExtremo(Vertice vertice) {
        if (vertice == origen) return destino;
        if (vertice == destino) return origen;
        throw new IllegalArgumentException(vertice + " no es extremo de este arco");
    }

    @Override
    public String toString() {
        return origen + " <-> " + destino + " (costo " + costo + ")";
    }
}
