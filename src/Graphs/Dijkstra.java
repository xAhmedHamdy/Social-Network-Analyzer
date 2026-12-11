package Graphs;

import DataStructures.IndexMinPQ;
import DataStructures.Stack;

public class Dijkstra {

    private double[] distTo;
    private DiEdge[] edgeTo;
    private IndexMinPQ<Double> pq;

    public Dijkstra(EdgeWeightedDigraph graph, int source) {

        distTo = new double[graph.V()];
        edgeTo = new DiEdge[graph.V()];

        for (int v = 0; v < graph.V(); v++) {
            distTo[v] = Double.POSITIVE_INFINITY;
        }

        distTo[source] = 0.0;

        pq = new IndexMinPQ<>(graph.V());
        pq.insert(source, 0.0);

        while (!pq.isEmpty()) {

            int v = pq.delMin();

            for (DiEdge edge : graph.adj(v)) {
                relax(edge);
            }
        }
    }

    private void relax(DiEdge edge) {

        int v = edge.from();
        int w = edge.to();

        if (distTo[w] > distTo[v] + edge.weight()) {

            distTo[w] = distTo[v] + edge.weight();
            edgeTo[w] = edge;

            if (pq.contains(w)) {
                pq.decreaseKey(w, distTo[w]);
            } else {
                pq.insert(w, distTo[w]);
            }
        }
    }

    public double distTo(int v) {
        return distTo[v];
    }

    public boolean hasPathTo(int v) {
        return distTo[v] < Double.POSITIVE_INFINITY;
    }

    public Iterable<DiEdge> pathTo(int v) {

        if (!hasPathTo(v)) return null;

        Stack<DiEdge> path = new Stack<>();

        for (DiEdge x = edgeTo[v];
             x != null;
             x= edgeTo[x.from()]) {

            path.push(x);
        }

        return path;
    }
}
