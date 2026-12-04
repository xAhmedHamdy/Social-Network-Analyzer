package Graphs;

import DataStructures.Stack;

public class CC {
    private boolean[] marked;
    private int[] id;
    private int count;

    public CC(Graph G) {
        marked = new boolean[G.V()];
        id = new int[G.V()];
        for (int v = 0; v < G.V(); v++) {
            if (!marked[v]) {
                dfs(G, v);
                count++;
            }
        }
    }

    public int count() {
        return count;
    }

    public boolean connected(int v, int w) {
        return id[v] == id[w];
    }

    public int id(int v) {
        return id[v];
    }

    private void dfs(Graph G, int v) {
        Stack<Integer> stack = new Stack<>();
        marked[v] = true;
        id[v] = count;
        stack.push(v);
        while (!stack.isEmpty()) {
            v = stack.pop();
            for (int w : G.adj(v)) {
                if (!marked[w]) {
                    marked[w] = true;
                    id[w] = count;
                    stack.push(w);
                }

            }
        }
    }
}
