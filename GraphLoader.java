
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class GraphLoader {
    public static Graph parse(String filename) throws IOException {
        List<String> lines = readUsefulLines(filename);

        // 1) Nodos (primera línea)
        if (lines.isEmpty()) throw new IOException("grafo.txt vacío");
        String[] nodeTokens = lines.get(0).split("\\s+");
        List<String> nodes = Arrays.asList(nodeTokens);
        int n = nodes.size();

        // 2) Matriz 0/1 (siguientes n líneas)
        int[][] adj01 = new int[n][n];
        for (int r = 0; r < n; r++) {
            String ln = lines.get(1 + r);
            if (ln.contains(":")) ln = ln.substring(ln.indexOf(':') + 1).trim();
            String[] toks = ln.split("\\s+");
            if (toks.length != n) throw new IOException("Fila de matriz con columnas != N");
            for (int c = 0; c < n; c++) {
                int v = Integer.parseInt(toks[c]);
                if (v != 0 && v != 1) throw new IOException("La matriz debe contener solo 0/1");
                adj01[r][c] = v;
            }
        }

        // 3) Peajes (opcional) y h: (obligatorio)
        Map<String, Map<String, Double>> cost = new HashMap<>();
        for (String u : nodes) cost.put(u, new HashMap<>());
        Map<String, Double> h = new HashMap<>();

        int i = 1 + n;
        boolean haveH = false;
        while (i < lines.size()) {
            String ln = lines.get(i);

            if (ln.toLowerCase().startsWith("peajes:")) {
                i++;
                while (i < lines.size()) {
                    String s = lines.get(i);
                    if (s.toLowerCase().startsWith("h:") || s.toLowerCase().startsWith("peajes:")) break;
                    String[] t = s.split("\\s+");
                    if (t.length < 3) throw new IOException("Línea de peaje inválida: " + s);
                    String u = t[0], v = t[1];
                    double w = Double.parseDouble(t[2]);
                    if (!nodes.contains(u) || !nodes.contains(v))
                        throw new IOException("Nodo desconocido en peajes: " + s);
                    cost.get(u).put(v, w);
                    i++;
                }
                continue;
            }

            if (ln.toLowerCase().startsWith("h:")) {
                String rest = ln.substring(2).trim();
                String[] t = rest.split("\\s+");
                if (t.length != n) throw new IOException("Cantidad de valores h != N");
                for (int k = 0; k < n; k++) {
                    h.put(nodes.get(k), Double.parseDouble(t[k]));
                }
                haveH = true;
                i++;
                continue;
            }

            i++;
        }

        if (!haveH) throw new IOException("Falta la línea de heurística: h: v1 v2 ... vN");

        // 4) Completar costos faltantes con 1.0 para cada arista activa
        for (int r = 0; r < n; r++) {
            String u = nodes.get(r);
            for (int c = 0; c < n; c++) {
                if (adj01[r][c] == 1) {
                    String v = nodes.get(c);
                    cost.get(u).putIfAbsent(v, 1.0);
                }
            }
        }

        return new Graph(nodes, adj01, cost, h);
    }

    private static List<String> readUsefulLines(String filename) throws IOException {
        List<String> out = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filename), StandardCharsets.UTF_8))) {
            String s;
            while ((s = br.readLine()) != null) {
                s = s.trim();
                if (s.isEmpty() || s.startsWith("#")) continue;
                out.add(s);
            }
        }
        return out;
    }
}
