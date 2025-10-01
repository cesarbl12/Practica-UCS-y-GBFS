

import java.util.*;

public class UCS {

    private static class QN {
        String u; double g; long tie;
        QN(String u, double g, long tie){ this.u=u; this.g=g; this.tie=tie; }
    }

    private static Comparator<QN> comp() {
        return Comparator.<QN>comparingDouble(q -> q.g).thenComparingLong(q -> q.tie);
    }

    private static void printQueueSnapshot(PriorityQueue<QN> pq, String title) {
        List<QN> snap = new ArrayList<>(pq);
        snap.sort(comp()); // orden real de prioridad (menor g primero)
        System.out.println(title);
        if (snap.isEmpty()) {
            System.out.println("  [vacía]");
            return;
        }
        System.out.print("  ");
        for (int k = 0; k < snap.size(); k++) {
            QN q = snap.get(k);
            System.out.print("(" + q.u + "$g=" + String.format("%.2f", q.g) + ")");
            if (k + 1 < snap.size()) System.out.print(" ");
        }
        System.out.println();
    }

    public SearchResult search(Graph g, String start, String goal) {
        System.out.println("\n==== UNIFORM COST SEARCH (UCS) ====");
        long ti = 0;
        PriorityQueue<QN> pq = new PriorityQueue<>(comp());
        pq.add(new QN(start, 0.0, ti++));

        Map<String, Double> best = new HashMap<>();
        best.put(start, 0.0);
        Map<String, String> parent = new HashMap<>();
        Set<String> expanded = new HashSet<>();

        while (!pq.isEmpty()) {
            // Cola antes de expandir (prioridad real por g)
            printQueueSnapshot(pq, "Cola antes de expandir:");

            QN cur = pq.poll();
            System.out.println("> Extraigo: " + cur.u);
            if (expanded.contains(cur.u)) {
                System.out.println("  (Ya estaba expandido; se descarta)");
                continue;
            }
            expanded.add(cur.u);

            // Ruta concatenada desde start hasta el nodo actual (p.ej. ABC) + costo al final
            String route = pathString(parent, start, cur.u);
            System.out.printf("> Visito: (%s$%.2f)%n", route, cur.g);

            if (cur.u.equals(goal)) {
                List<String> path = reconstruct(parent, start, goal);
                if (path != null) {
                    System.out.printf("%n✓ Objetivo alcanzado: %s  | Costo total = %.2f%n",
                            String.join(" -> ", path), cur.g);
                    return new SearchResult(path, cur.g);
                }
                break;
            }

            List<String> printed = new ArrayList<>();
            for (Edge e : g.neighbors(cur.u)) {
                double newG = cur.g + e.cost();
                Double old = best.get(e.to());
                if (old == null || newG < old) {
                    best.put(e.to(), newG);
                    parent.put(e.to(), cur.u);
                    pq.add(new QN(e.to(), newG, ti++));
                    printed.add(String.format("    - %2s  Costo arista=%.2f, Costo acumulado=%.2f", e.to(), e.cost(), newG));
                }
            }
            if (printed.isEmpty()) {
                System.out.println("  Descubiertos: [ninguno]");
            } else {
                System.out.println("  Descubiertos -> (nodo, costo_arista, Costo acumulado):");
                printed.forEach(System.out::println);
            }

            // Cola para próximas iteraciones (orden de prioridad, sin índices)
            printQueueSnapshot(pq, "Cola para próximas iteraciones:");
        }

        System.out.println("\n× No hay camino al objetivo con UCS.");
        return SearchResult.none();
    }

    private String pathString(Map<String,String> parent, String start, String node){
        LinkedList<String> path = new LinkedList<>();
        String x = node;
        path.addFirst(x);
        while (!x.equals(start)) {
            String p = parent.get(x);
            if (p == null) break;
            path.addFirst(p);
            x = p;
        }
        return String.join("", path);
    }

    private List<String> reconstruct(Map<String,String> parent, String start, String goal){
        LinkedList<String> path = new LinkedList<>();
        path.addFirst(goal);
        while (!path.getFirst().equals(start)) {
            String p = parent.get(path.getFirst());
            if (p == null) return null;
            path.addFirst(p);
        }
        return path;
    }
}
