package laberinto;

import java.util.Collections;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;

/**
 * Grafo no dirigido del laberinto. Cada posición transitable es un vértice y se
 * conecta con sus vecinos ortogonales (sin diagonales ni paredes) con costo 1.
 *
 * Adyacencia: listas ligadas de adyacencia (LinkedList de Arcos por vértice).
 * Las listas se llenan en el orden arriba, derecha, abajo, izquierda, y ese orden
 * es el que respetan DFS y BFS.
 */
public class Grafo {
    /** Desplazamientos en orden: arriba, derecha, abajo, izquierda. */
    private static final int[] DF = {-1, 0, 1, 0};
    private static final int[] DC = {0, 1, 0, -1};

    private final Laberinto laberinto;
    private final Vertices vertices = new Vertices();
    private final Hashtable<Integer, LinkedList<Arcos>> adyacencia = new Hashtable<>();
    private final Vertice entrada;
    private final Vertice salida;
    private int numeroArcos;

    public Grafo(Laberinto laberinto) {
        this.laberinto = laberinto;
        construir();
        this.entrada = vertices.obtener(idDe(laberinto.getFilaEntrada(), laberinto.getColumnaEntrada()));
        this.salida = vertices.obtener(idDe(laberinto.getFilaSalida(), laberinto.getColumnaSalida()));
    }

    /** Identificador único: fila * columnas + columna. */
    private int idDe(int fila, int columna) {
        return fila * laberinto.getColumnas() + columna;
    }

    private void construir() {
        // 1) Un vértice por cada posición transitable.
        for (int f = 0; f < laberinto.getFilas(); f++) {
            for (int c = 0; c < laberinto.getColumnas(); c++) {
                if (laberinto.esTransitable(f, c)) {
                    Vertice v = new Vertice(idDe(f, c), f, c);
                    vertices.agregar(v);
                    adyacencia.put(v.getId(), new LinkedList<>());
                }
            }
        }
        // 2) Arcos entre vecinos ortogonales transitables, en orden U, R, D, L.
        int extremos = 0;
        for (int f = 0; f < laberinto.getFilas(); f++) {
            for (int c = 0; c < laberinto.getColumnas(); c++) {
                if (!laberinto.esTransitable(f, c)) continue;
                Vertice v = vertices.obtener(idDe(f, c));
                for (int d = 0; d < 4; d++) {
                    int nf = f + DF[d];
                    int nc = c + DC[d];
                    if (laberinto.esTransitable(nf, nc)) {
                        Vertice u = vertices.obtener(idDe(nf, nc));
                        adyacencia.get(v.getId()).add(new Arcos(v, u, 1));
                        extremos++;
                    }
                }
            }
        }
        numeroArcos = extremos / 2;   // cada arista se guarda en las listas de sus dos extremos
    }

    public Laberinto getLaberinto() { return laberinto; }
    public Vertices getVertices() { return vertices; }
    public Vertice getEntrada() { return entrada; }
    public Vertice getSalida() { return salida; }
    public int getNumeroVertices() { return vertices.tamano(); }
    public int getNumeroArcos() { return numeroArcos; }

    /** Arcos del vértice, en orden arriba, derecha, abajo, izquierda. */
    public List<Arcos> getAdyacentes(Vertice vertice) {
        return Collections.unmodifiableList(adyacencia.get(vertice.getId()));
    }

    /** Recorrido en profundidad. Devuelve los vértices en orden de procesamiento. */
    public List<Vertice> DFS() {
        throw new UnsupportedOperationException("Pendiente (Issue 6)");
    }

    /** Recorrido en anchura. Devuelve los vértices en orden de procesamiento. */
    public List<Vertice> BFS() {
        throw new UnsupportedOperationException("Pendiente (Issue 6)");
    }

    /** Dijkstra. Devuelve los vértices en el orden en que se fijan definitivamente. */
    public List<Vertice> caminoMasCorto() {
        throw new UnsupportedOperationException("Pendiente (Issue 7)");
    }
}
