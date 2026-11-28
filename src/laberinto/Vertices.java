package laberinto;

import java.util.Collection;
import java.util.Collections;
import java.util.Hashtable;

/** Administra los vértices del grafo mediante una Hashtable<Integer, Vertice>. */
public class Vertices {
    private final Hashtable<Integer, Vertice> tabla = new Hashtable<>();

    /** Agrega un vértice; el identificador debe ser único. */
    public void agregar(Vertice vertice) {
        if (tabla.containsKey(vertice.getId())) {
            throw new IllegalArgumentException("Ya existe un vértice con el identificador " + vertice.getId());
        }
        tabla.put(vertice.getId(), vertice);
    }

    /** Devuelve el vértice con ese identificador, o null si no existe. */
    public Vertice obtener(int id) {
        return tabla.get(id);
    }

    public boolean contiene(int id) {
        return tabla.containsKey(id);
    }

    public int tamano() {
        return tabla.size();
    }

    /** Vista de solo lectura de todos los vértices (sin orden garantizado). */
    public Collection<Vertice> valores() {
        return Collections.unmodifiableCollection(tabla.values());
    }
}
