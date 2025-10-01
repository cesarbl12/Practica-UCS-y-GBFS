import java.util.*;

public class GBFS {

    private static class QN {
        String u; double h; double gAcc; long tie;
        QN(String u, double h, double gAcc, long tie){ this.u=u; this.h=h; this.gAcc=gAcc; this.tie=tie; }
    }

    private static Comparator<QN> comp() {
        return Comparator.<QN>comparingDouble(q -> q.h).thenComparingLong(q -> q.tie);
    }

    private static void printQueueSnapshot(PriorityQueue<QN> pq, String title) {
        List<QN> snap = new ArrayList<>(pq);
        snap.sort(comp()); // orden real de prioridad (menor h primero)
        System.out.println(title);
        if (snap.isEmpty()) {
            System.out.println("  [vacía]");
            return;
        }
        // Formato claro: (nodo | h=…, g=…)
        System.out.print("  ");
        for (int k = 0; k < snap.size(); k++) {
            QN q = snap.get(k);
            System.out.print("(" + q.u + " | h=" + String.format("%.2f", q.h) + ", g=" + String.format("%.2f", q.gAcc) + ")");
            if (k + 1 < snap.size()) System.out.print(" ");
        }
        System.out.println();
    }

    public SearchResult search(Graph g, String start, String goal) {
        System.out.println("\n==== GREEDY BEST-FIRST SEARCH (GBFS) ====");
        long ti = 0;
        PriorityQueue<QN> pq = new PriorityQueue<>(comp());
        pq.add(new QN(start, g.heuristic(start), 0.0, ti++));

        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();
        Map<String, Double> gAcc = new HashMap<>();
        gAcc.put(start, 0.0);

        while (!pq.isEmpty()) {
            // Cola antes de expandir (prioridad real por h)
            printQueueSnapshot(pq, "Cola antes de expandir:");

            QN cur = pq.poll();
            System.out.println("> Extraigo: " + cur.u + " (h=" + String.format("%.2f", cur.h) + ", g=" + String.format("%.2f", cur.gAcc) + ")");
            if (visited.contains(cur.u)) {
                System.out.println("  (Ya estaba visitado; se descarta)");
                continue;
            }
            visited.add(cur.u);

            // Ruta concatenada desde start hasta el nodo actual + costos
            String route = pathString(parent, start, cur.u);
            System.out.println("> Visito: (" + route + " | g=" + String.format("%.2f", cur.gAcc)
                    + ", h=" + String.format("%.2f", cur.h) + ")");

            if (cur.u.equals(goal)) {
                List<String> path = reconstruct(parent, start, goal);
                if (path != null) {
                    double cost = gAcc.getOrDefault(cur.u, cur.gAcc);
                    System.out.printf("%n Objetivo alcanzado: %s  | Costo acumulado = %.2f%n",
                            String.join(" -> ", path), cost);
                    return new SearchResult(path, cost);
                }
                break;
            }

            List<String> printed = new ArrayList<>();
            for (Edge e : g.neighbors(cur.u)) {
                if (!visited.contains(e.to())) {
                    double hv = g.heuristic(e.to());
                    double newG = cur.gAcc + e.cost();
                    parent.putIfAbsent(e.to(), cur.u);   // GBFS: guardamos el primero para tener camino
                    gAcc.putIfAbsent(e.to(), newG);
                    pq.add(new QN(e.to(), hv, newG, ti++));
                    printed.add(String.format("    -  %s  Costo arista=%.2f, Costo acumulado=%.2f, Heuristica=%.2f",
                            e.to(), e.cost(), newG, hv));
                }
            }
            if (printed.isEmpty()) {
                System.out.println("  Descubiertos: [ninguno]");
            } else {
                System.out.println("  Descubiertos -> (nodo, costo_arista, costo acumulado, h):");
                printed.forEach(System.out::println);
            }

            // Cola para próximas iteraciones (prioridad por h, sin índices)
            printQueueSnapshot(pq, "Cola para próximas iteraciones:");
        }

        System.out.println("\n× No hay camino al objetivo con GBFS.");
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
        return String.join("", path); // concatena: A, luego B => "AB"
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
