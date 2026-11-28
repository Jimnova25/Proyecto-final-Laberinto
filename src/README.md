# Resolución de laberintos mediante grafos en Java

Proyecto en equipo de dos personas. Se carga un laberinto desde un archivo de
texto, se representa como grafo y se resuelve con **DFS**, **BFS** y **Dijkstra**.

## Decisiones de diseño (Issue 1)

### Representación de adyacencia: listas ligadas de adyacencia
Se eligieron **listas ligadas de adyacencia** (`LinkedList<Arcos>` por vértice,
guardadas en una `Hashtable<Integer, LinkedList<Arcos>>` indexada por el
identificador del vértice). Motivos:

* Cada posición tiene como máximo 4 vecinos, por lo que una matriz V×V sería
  casi toda ceros (en un laberinto de 21×31 serían cientos de miles de celdas
  para unas pocas centenas de aristas).
* El orden de inserción en cada lista **fija el orden de exploración**
  (arriba, derecha, abajo, izquierda), sin depender del orden de la `Hashtable`.

La clase `Vertices` administra los vértices con una `Hashtable<Integer, Vertice>`
(obligatoria). El identificador es `fila * columnas + columna`.

### Criterio de desempate en Dijkstra
La cola de prioridad ordena por **(distancia, identificador de vértice)**: ante
distancias iguales se procesa primero el vértice con **menor identificador**.
Un predecesor solo se actualiza cuando se encuentra una distancia **estrictamente
menor**. Así el resultado es reproducible y no depende de la `Hashtable`.

### Clases
| Clase | Responsabilidad |
|-------|-----------------|
| `Laberinto` | Cuadrícula de caracteres, entrada y salida |
| `LectorLaberinto` | Lectura y validación del archivo |
| `Vertice` / `Vertices` / `Arcos` | Modelo del grafo |
| `Grafo` | Construcción del grafo, `DFS()`, `BFS()`, `caminoMasCorto()` |
| `Resultado` | Orden de visita, camino final e indicador de solución |
| `Visualizador` | `despliegaLaberinto(List)` y vista de las tres soluciones |
| `Main` | Menú de consola |
