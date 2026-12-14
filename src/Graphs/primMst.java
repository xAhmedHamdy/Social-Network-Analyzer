package Graphs;

import DataStructures.List;
import DataStructures.MinPQ;

public class primMst {
    private boolean[] marked;
    private MinPQ<Edge> pq;
    private List<Edge> mst;

    public primMst(WeightedGraph graph, int v) {
        marked = new boolean[v];
        pq = new MinPQ<>();
        mst = new List<>();
        for (int vert = 0; vert < v; vert++) {
            if (!marked[vert]) {
                visit(graph, vert);
                while (!pq.isEmpty()) {
                    Edge e = pq.delMin();
                    int v1 = e.either();
                    int v2 = e.other(v1);
                    if (marked[v1] && marked[v2]) {
                        continue;
                    }
                    mst.add(e);
                    if (!marked[v1]) {
                        visit(graph, v1);
                    }
                    if (!marked[v2]) {
                        visit(graph, v2);
                    }

                }
            }
        }

    }

    private void visit(WeightedGraph graph, int v) {
        marked[v] = true;
        for (Edge e : graph.adj(v)) {
            int v2 = e.other(v);
            if (!marked[v2]) {
                pq.insert(e);
            }
        }

    }

    public Edge[] edgesArr() {
        Edge[] result = new Edge[mst.size()];

        for (int i = 0; i < mst.size(); i++) {
            result[i] = mst.get(i);
        }

        return result;
    }

    public List<Edge> getMst() {
        return mst;
    }

    public double weight() {
        double total = 0.0;
        for (int i = 0; i < mst.size(); i++) {
            total += mst.get(i).weight();
        }
        return total;
    }
}
