package Graphs;

public class Edge implements Comparable<Edge> {
    private final int v;
    private final int w;
    private final double weight;

    public Edge(int v, int w, double weight) {
        this.v = v;
        this.w = w;
        this.weight = weight;
    }

    public double weight() {
        return weight;
    }

    public int either() {
        return v;
    }

    public int other(int vertex) {
        if (vertex == w) {
            return v;
        } else if (vertex == v) {
            return w;
        } else {
            throw new IllegalArgumentException("this is not a valid vertex");
        }
    }

    @Override
    public int compareTo(Edge that) {
        return Double.compare(this.weight, that.weight);
    }

    @Override
    public String toString() {
        return v + " -- " + w + " (weight: " + weight + ")";
    }
}
