//Hecho por Angel Daniel Valdez Robles y Jim Dylan Peraza Gamez
package laberinto;

import java.util.Collection;
import java.util.Collections;
import java.util.Hashtable;

public class Vertices {
    private final Hashtable<Integer, Vertice> tabla = new Hashtable<>();
    public void agregar(Vertice vertice) {
        if (tabla.containsKey(vertice.getId())) {
            throw new IllegalArgumentException("Ya existe un vértice con el identificador " + vertice.getId());
        }
        tabla.put(vertice.getId(), vertice);
    }

    public Vertice obtener(int id) {
        return tabla.get(id);
    }
    public boolean contiene(int id) {
        return tabla.containsKey(id);
    }
    public int tamano() {
        return tabla.size();
    }
    public Collection<Vertice> valores() {
        return Collections.unmodifiableCollection(tabla.values());
    }
}
