import java.util.*;

class Edge implements Comparable<Edge> {
    int src, dest, weight;
    Edge(int s, int d, int w) {
        src = s; dest = d; weight = w;
    }
    public int compareTo(Edge e) {
        return this.weight - e.weight;
    }
    public String toString() {
        return "(" + src + " - " + dest + ", " + weight + ")";
    }
}

class Subset {
    int parent, rank;
    Subset(int p, int r) {
        parent = p; rank = r;
    }
}

public class Main {
    static int find(Subset[] subsets, int i) {
        if (subsets[i].parent != i)
            subsets[i].parent = find(subsets, subsets[i].parent);
        return subsets[i].parent;
    }

    static void union(Subset[] subsets, int x, int y) {
        int xroot = find(subsets, x);
        int yroot = find(subsets, y);
        if (subsets[xroot].rank < subsets[yroot].rank)
            subsets[xroot].parent = yroot;
        else if (subsets[xroot].rank > subsets[yroot].rank)
            subsets[yroot].parent = xroot;
        else {
            subsets[yroot].parent = xroot;
            subsets[xroot].rank++;
        }
    }

    static List<Edge> kruskalMST(List<Edge> edges, int V) {
        Collections.sort(edges);
        Subset[] subsets = new Subset[V];
        for (int v = 0; v < V; ++v)
            subsets[v] = new Subset(v, 0);

        List<Edge> result = new ArrayList<>();
        for (Edge e : edges) {
            int x = find(subsets, e.src);
            int y = find(subsets, e.dest);
            if (x != y) {
                result.add(e);
                union(subsets, x, y);
            }
        }
        return result;
    }

    public static void main(String[] args) {
        int V = 5; // количество вершин
        List<Edge> edges = new ArrayList<>();

        edges.add(new Edge(0, 1, 2));
        edges.add(new Edge(0, 3, 6));
        edges.add(new Edge(1, 2, 3));
        edges.add(new Edge(1, 3, 8));
        edges.add(new Edge(1, 4, 5));
        edges.add(new Edge(2, 4, 7));
        edges.add(new Edge(3, 4, 9));

        // 1️⃣ Строим MST
        List<Edge> mst = kruskalMST(edges, V);
        System.out.println("MST edges:");
        for (Edge e : mst) System.out.println(e);

        // 2️⃣ Удаляем одно ребро (например, 1-е)
        Edge removed = mst.remove(0);
        System.out.println("\nRemoved edge: " + removed);

        // 3️⃣ Показываем оставшиеся компоненты
        System.out.println("\nRemaining MST edges:");
        for (Edge e : mst) System.out.println(e);

        // 4️⃣ Ищем замену (ребро, соединяющее разные компоненты с минимальным весом)
        Subset[] subsets = new Subset[V];
        for (int v = 0; v < V; ++v)
            subsets[v] = new Subset(v, 0);
        for (Edge e : mst)
            union(subsets, e.src, e.dest);

        Edge bestReplacement = null;
        int bestWeight = Integer.MAX_VALUE;
        for (Edge e : edges) {
            int x = find(subsets, e.src);
            int y = find(subsets, e.dest);
            if (x != y && e.weight < bestWeight) {
                bestWeight = e.weight;
                bestReplacement = e;
            }
        }

        mst.add(bestReplacement);
        System.out.println("\nReplacement edge found: " + bestReplacement);

        System.out.println("\nNew MST:");
        for (Edge e : mst) System.out.println(e);
    }
}
