import java.util.*;

public class App {
    public static void main(String[] args) {
        try {
            Graph g = GraphLoader.parse("grafo.txt");
            System.out.println("Nodos disponibles: " + String.join(" ", g.getNodes()));

            try (Scanner sc = new Scanner(System.in)) {
                System.out.print("Nodo raíz: ");
                String start = sc.next().trim();
                System.out.print("Nodo objetivo: ");
                String goal  = sc.next().trim();

                if (!g.containsNode(start) || !g.containsNode(goal)) {
                    System.out.println("Error: nodo(s) no válidos.");
                    return;
                }

                while (true) {
                    System.out.println("\nElige algoritmo:");
                    System.out.println("  1) UCS (Uniform Cost Search)");
                    System.out.println("  2) GBFS (Greedy Best-First Search)");
                    System.out.println("  3) Ambos");
                    System.out.println("  4) Salir");
                    System.out.print("Opción: ");
                    String opt = sc.next().trim();

                    boolean doUCS  = "1".equals(opt) || "3".equals(opt);
                    boolean doGBFS = "2".equals(opt) || "3".equals(opt);

                    if ("4".equals(opt)) {
                        System.out.println("Saliendo...");
                        break;
                    }

                    if (!"1".equals(opt) && !"2".equals(opt) && !"3".equals(opt)) {
                        System.out.println("Opción no válida. Intenta de nuevo.");
                        continue;
                    }

                    SearchResult ucsRes = null, gbfsRes = null;

                    if (doUCS) {
                        ucsRes = new UCS().search(g, start, goal);
                    }
                    if (doGBFS) {
                        gbfsRes = new GBFS().search(g, start, goal);
                    }

                    System.out.println("\n==== RESUMEN ====");
                    if (doUCS) {
                        if (ucsRes.path() != null) {
                            System.out.println("UCS  -> Camino: " + String.join(" -> ", ucsRes.path()) +
                                    String.format(" | Costo óptimo: %.2f", ucsRes.cost()));
                        } else {
                            System.out.println("UCS  -> No encontró camino");
                        }
                    }
                    if (doGBFS) {
                        if (gbfsRes.path() != null) {
                            System.out.println("GBFS -> Camino: " + String.join(" -> ", gbfsRes.path()) +
                                    String.format(" | Costo acumulado: %.2f (no garantiza óptimo)", gbfsRes.cost()));
                        } else {
                            System.out.println("GBFS -> No encontró camino");
                        }
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("Error: " + ex.getMessage());
        }
    }
}
