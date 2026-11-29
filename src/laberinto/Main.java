package laberinto;

import java.util.Scanner;

/** Menú principal de consola y manejo del estado (laberinto cargado y resultados). */
public class Main {

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);
        Grafo grafo = null;                 // null mientras no haya un laberinto cargado
        Visualizador visualizador = null;

        while (true) {
            mostrarMenu();
            String linea = leerLinea(teclado);
            if (linea == null) {            // fin de la entrada (Ctrl+D / Ctrl+Z)
                System.out.println("\nFin de la entrada. Saliendo.");
                return;
            }

            int opcion;
            try {
                opcion = Integer.parseInt(linea.trim());
            } catch (NumberFormatException e) {
                System.out.println("Opción no válida: escriba un número del 1 al 6.");
                continue;
            }

            if (opcion == 6) {
                System.out.println("Hasta luego.");
                return;
            }
            if (opcion < 1 || opcion > 6) {
                System.out.println("Opción no válida: escriba un número del 1 al 6.");
                continue;
            }

            if (opcion == 1) {
                System.out.print("Ruta del archivo del laberinto: ");
                String ruta = leerLinea(teclado);
                if (ruta == null) {
                    System.out.println("\nFin de la entrada. Saliendo.");
                    return;
                }
                ruta = quitarComillas(ruta.trim());
                try {
                    Laberinto laberinto = LectorLaberinto.cargar(ruta);
                    // Solo si la carga fue exitosa se reemplaza el estado anterior:
                    // un Grafo nuevo descarta los resultados previos.
                    grafo = new Grafo(laberinto);
                    visualizador = new Visualizador(grafo, teclado);
                    System.out.println("Laberinto cargado correctamente.");
                    System.out.println("  Dimensiones: " + laberinto.getFilas() + " renglones x "
                            + laberinto.getColumnas() + " columnas");
                    System.out.println("  Vértices: " + grafo.getNumeroVertices() + "   Arcos: " + grafo.getNumeroArcos());
                    System.out.println("  Entrada: (" + laberinto.getFilaEntrada() + ", " + laberinto.getColumnaEntrada()
                            + ")   Salida: (" + laberinto.getFilaSalida() + ", " + laberinto.getColumnaSalida() + ")");
                } catch (ArchivoInvalidoException e) {
                    System.out.println("No se pudo cargar el laberinto: " + e.getMessage());
                    System.out.println(grafo == null
                            ? "Todavía no hay ningún laberinto cargado."
                            : "Se conserva el laberinto cargado anteriormente.");
                } catch (RuntimeException e) {
                    System.out.println("Error inesperado al cargar el laberinto: " + e);
                    System.out.println(grafo == null
                            ? "Todavía no hay ningún laberinto cargado."
                            : "Se conserva el laberinto cargado anteriormente.");
                }
                continue;
            }

            // Opciones 2 a 5: requieren un laberinto cargado.
            if (grafo == null) {
                System.out.println("Primero debe cargar un laberinto (opción 1).");
                continue;
            }
            switch (opcion) {
                case 2:
                    visualizador.despliegaLaberinto(grafo.DFS());
                    break;
                case 3:
                    visualizador.despliegaLaberinto(grafo.BFS());
                    break;
                case 4:
                    visualizador.despliegaLaberinto(grafo.caminoMasCorto());
                    break;
                case 5:
                    visualizador.mostrarTresSoluciones();
                    break;
                default:
                    break;
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("===== LABERINTOS CON GRAFOS =====");
        System.out.println("1. Cargar laberinto");
        System.out.println("2. Resolver laberinto con DFS");
        System.out.println("3. Resolver laberinto con BFS");
        System.out.println("4. Resolver laberinto con Dijkstra (camino más corto)");
        System.out.println("5. Mostrar las tres soluciones");
        System.out.println("6. Salir");
        System.out.print("Elija una opción: ");
    }

    private static String leerLinea(Scanner teclado) {
        return teclado.hasNextLine() ? teclado.nextLine() : null;
    }

    /** Quita comillas dobles que algunos sistemas añaden al arrastrar o copiar una ruta. */
    private static String quitarComillas(String ruta) {
        if (ruta.length() >= 2 && ruta.startsWith("\"") && ruta.endsWith("\"")) {
            return ruta.substring(1, ruta.length() - 1);
        }
        return ruta;
    }
}
