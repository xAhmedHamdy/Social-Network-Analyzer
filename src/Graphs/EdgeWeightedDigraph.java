package Graphs;



import DataStructures.List;

public class EdgeWeightedDigraph {

    private final int V;
    private int E;
    private List<DiEdge>[] adj;
    private int[] indegree;

    public EdgeWeightedDigraph(int V) {


        this.V = V;
        this.E = 0;

        adj = (List<DiEdge>[]) new List[V];
        indegree = new int[V];

        for (int i = 0; i < V; i++) {
            adj[i] = new List<>();
        }
    }

    public int V() {
        return V;
    }

    public int E() {
        return E;
    }

    public void addEdge(DiEdge e) {

        int v = e.from();
        int w = e.to();
        adj[v].add(e);
        indegree[w]++;
        E++;
    }

    public Iterable<DiEdge> adj(int v) {

        return adj[v];
    }

    public int outdegree(int v) {

        return adj[v].size();
    }

    public int indegree(int v) {

        return indegree[v];
    }

}
