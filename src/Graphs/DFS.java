package Graphs;

import DataStructures.Stack;

public class DFS {
    private boolean[] marked;
    private int[] edgeTo;
    private int s;

    public DFS(Graph G, int s) {
        marked = new boolean[G.V()];
        edgeTo = new int[G.V()];
        this.s = s;
        dfs(G, s);
    }

    public DFS(Digraph G, int s) {
        marked = new boolean[G.V()];
        edgeTo = new int[G.V()];
        this.s = s;
        dfs(G, s);
    }

    private void dfs(Graph G, int v) {
        Stack<Integer> stack = new Stack<>();
        marked[v] = true;
        stack.push(v);
        while (!stack.isEmpty()) {
            v = stack.pop();
            for (int w : G.adj(v)) {
                if (!marked[w]) {
                    marked[w] = true;
                    edgeTo[w] = v;
                    stack.push(w);
                }

            }
        }
    }

    private void dfs(Digraph G, int v) {
        Stack<Integer> stack = new Stack<>();
        marked[v] = true;
        stack.push(v);
        while (!stack.isEmpty()) {
            v = stack.pop();
            for (int w : G.adj(v)) {
                if (!marked[w]) {
                    marked[w] = true;
                    edgeTo[w] = v;
                    stack.push(w);
                }

            }
        }
    }

    public boolean hasPathTo(int v) {
        return marked[v];
    }

    public Stack<Integer> pathTo(int v) {
        if (!hasPathTo(v))
            return null;
        Stack<Integer> path = new Stack<Integer>();
        for (int x = v; x != s; x = edgeTo[x])
            path.push(x);
        path.push(s);
        return path;
    }
}
