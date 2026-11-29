package laberinto;

import java.util.List;
import java.util.Scanner;

/** Presentación en consola de la exploración y de las soluciones. */
public class Visualizador {
    public static final char ENTRADA = 'E';
    public static final char SALIDA = 'S';
    public static final char VISITADO = '.';
    public static final char ACTUAL = '@';
    public static final char CAMINO = '*';

    private static final String LEYENDA =
            "Leyenda:  + - | pared   E entrada   S salida   . visitado   @ vértice actual   * camino final   (espacio) libre";

    private final Grafo grafo;
    private final Scanner teclado;
    /** Solo se limpia la pantalla en una terminal real (los IDE no interpretan los códigos ANSI). */
    private final boolean limpiarPantalla;

    public Visualizador(Grafo grafo, Scanner teclado) {
        this.grafo = grafo;
        this.teclado = teclado;
        this.limpiarPantalla = System.console() != null;
    }

    /**
     * Muestra paso a paso la lista de visita devuelta por un algoritmo (DFS, BFS o Dijkstra).
     * Consulta el laberinto y el último resultado del grafo. Solo se dibuja el vértice actual
     * de cada paso: no se inventan desplazamientos entre vértices consecutivos de la lista,
     * que pueden no ser vecinos. Al terminar distingue el camino final de lo explorado.
     */
    public void despliegaLaberinto(List<Vertice> ordenVisita) {
        Laberinto lab = grafo.getLaberinto();
        Resultado resultado = grafo.getUltimoResultado();
        int pausa = pedirPausa();
        boolean[][] visitado = new boolean[lab.getFilas()][lab.getColumnas()];
        boolean saltar = false;

        for (int i = 0; i < ordenVisita.size(); i++) {
            Vertice actual = ordenVisita.get(i);
            visitado[actual.getFila()][actual.getColumna()] = true;
            if (saltar) continue;
            limpiar();
            System.out.println("=== " + resultado.getNombre() + " — paso " + (i + 1) + " de " + ordenVisita.size() + " ===");
            System.out.print(dibujar(lab, visitado, null, actual));
            System.out.println(LEYENDA);
            if (pausa > 0) {
                try {
                    Thread.sleep(pausa);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    saltar = true;
                }
            } else {
                System.out.print("ENTER = siguiente paso, f + ENTER = ir al resultado final: ");
                String respuesta = leerLinea();
                if (respuesta == null || respuesta.trim().equalsIgnoreCase("f")) {
                    saltar = true;
                }
            }
        }

        // Resultado final: se distingue el camino de las demás posiciones exploradas.
        limpiar();
        System.out.println("=== " + resultado.getNombre() + " — resultado final ===");
        boolean[][] camino = marcarCamino(lab, resultado);
        System.out.print(dibujar(lab, visitado, camino, null));
        System.out.println(LEYENDA);
        System.out.println("Vértices visitados: " + resultado.numeroVisitados());
        if (resultado.haySolucion()) {
            System.out.println("Camino encontrado con " + resultado.longitudMovimientos() + " movimientos.");
        } else {
            System.out.println("No existe camino entre la entrada y la salida (se muestra la zona explorada).");
        }
    }

    /**
     * Opción 5: muestra DFS, BFS y Dijkstra sobre el mismo laberinto, uno después de otro y
     * sin animación. Ejecuta los algoritmos que falten y reutiliza los resultados actuales.
     */
    public void mostrarTresSoluciones() {
        if (grafo.getResultadoDFS() == null) grafo.DFS();
        if (grafo.getResultadoBFS() == null) grafo.BFS();
        if (grafo.getResultadoDijkstra() == null) grafo.caminoMasCorto();

        Resultado[] resultados = {
            grafo.getResultadoDFS(), grafo.getResultadoBFS(), grafo.getResultadoDijkstra()
        };
        Laberinto lab = grafo.getLaberinto();
        for (Resultado r : resultados) {
            System.out.println();
            System.out.println("=== " + r.getNombre() + " ===");
            if (r.haySolucion()) {
                System.out.print(dibujar(lab, null, marcarCamino(lab, r), null));
            } else {
                System.out.println("No existe camino entre la entrada y la salida. Zona explorada:");
                System.out.print(dibujar(lab, marcarVisitados(lab, r), null, null));
            }
            System.out.println("Vértices visitados: " + r.numeroVisitados());
            if (r.haySolucion()) {
                System.out.println("Longitud del camino: " + r.longitudMovimientos() + " movimientos");
            } else {
                System.out.println("Longitud del camino: no hay solución");
            }
        }

        System.out.println();
        System.out.println("Resumen comparativo");
        System.out.printf("%-10s %-10s %-10s%n", "Algoritmo", "Visitados", "Movimientos");
        for (Resultado r : resultados) {
            System.out.printf("%-10s %-10d %-10s%n", r.getNombre(), r.numeroVisitados(),
                    r.haySolucion() ? String.valueOf(r.longitudMovimientos()) : "sin solución");
        }
        System.out.println(LEYENDA);
    }

    /** Matriz booleana con las posiciones visitadas durante la exploración. */
    private static boolean[][] marcarVisitados(Laberinto lab, Resultado resultado) {
        boolean[][] marcas = new boolean[lab.getFilas()][lab.getColumnas()];
        for (Vertice v : resultado.getOrdenVisita()) {
            marcas[v.getFila()][v.getColumna()] = true;
        }
        return marcas;
    }

    /**
     * Dibuja el laberinto. Prioridad por posición: vértice actual, entrada, salida,
     * camino final, visitado, y por último el carácter original (las posiciones
     * transitables, incluida '#', se muestran como espacio).
     */
    static String dibujar(Laberinto lab, boolean[][] visitado, boolean[][] camino, Vertice actual) {
        StringBuilder sb = new StringBuilder();
        for (int f = 0; f < lab.getFilas(); f++) {
            for (int c = 0; c < lab.getColumnas(); c++) {
                char simbolo;
                if (actual != null && actual.getFila() == f && actual.getColumna() == c) {
                    simbolo = ACTUAL;
                } else if (f == lab.getFilaEntrada() && c == lab.getColumnaEntrada()) {
                    simbolo = ENTRADA;
                } else if (f == lab.getFilaSalida() && c == lab.getColumnaSalida()) {
                    simbolo = SALIDA;
                } else if (camino != null && camino[f][c]) {
                    simbolo = CAMINO;
                } else if (visitado != null && visitado[f][c]) {
                    simbolo = VISITADO;
                } else if (lab.esTransitable(f, c)) {
                    simbolo = ' ';
                } else {
                    simbolo = lab.getCelda(f, c);
                }
                sb.append(simbolo);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /** Matriz booleana con las posiciones del camino final (vacía si no hay solución). */
    static boolean[][] marcarCamino(Laberinto lab, Resultado resultado) {
        boolean[][] marcas = new boolean[lab.getFilas()][lab.getColumnas()];
        if (resultado.haySolucion()) {
            for (Vertice v : resultado.getCamino()) {
                marcas[v.getFila()][v.getColumna()] = true;
            }
        }
        return marcas;
    }

    /** Pide la pausa entre pasos: 0 (o ENTER vacío) significa avanzar con la tecla ENTER. */
    private int pedirPausa() {
        System.out.print("Pausa entre pasos en milisegundos (0 o ENTER = avanzar con la tecla ENTER): ");
        String texto = leerLinea();
        if (texto == null || texto.trim().isEmpty()) return 0;
        try {
            return Math.max(0, Integer.parseInt(texto.trim()));
        } catch (NumberFormatException e) {
            System.out.println("Valor no válido; se avanzará con la tecla ENTER.");
            return 0;
        }
    }

    private String leerLinea() {
        return teclado.hasNextLine() ? teclado.nextLine() : null;
    }

    private void limpiar() {
        if (limpiarPantalla) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } else {
            System.out.println();
        }
    }
}
