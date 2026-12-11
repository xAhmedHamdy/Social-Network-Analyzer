package Graphs;

public class DiEdge {

    private final int v;
    private final int w;
    private final double weight;

    public DiEdge(int v, int w, double weight) {

        if (v < 0 || w < 0) {
            throw new IllegalArgumentException("Invalid vertex");
        }

        if (Double.isNaN(weight)) {
            throw new IllegalArgumentException("Weight is NaN");
        }

        this.v = v;
        this.w = w;
        this.weight = weight;
    }

    public int from() {
        return v;
    }

    public int to() {
        return w;
    }

    public double weight() {
        return weight;
    }

    @Override
    public String toString() {
        return v + " -> " + w + " (weight: " + weight + ")";
    }
}
