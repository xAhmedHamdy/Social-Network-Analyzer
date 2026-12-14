package Test;

import Graphs.*;
import Model.NetworkDataLoader;

public class FullNetworkTest {
    public static void main(String[] args) {
        try {

            NetworkDataLoader data = NetworkDataLoader.load("Data");

            // testing users
            System.out.println(" ");
            System.out.println("======== USERS ==========");
            System.out.println("Total users: " + data.userCount());
            for (int id = 0; id < data.userCount(); id++) {
                String name = data.nameOf(id);
                System.out.println("  id=" + id + " -- name=" + name);
            }
            System.out.println("  Unknown user: ");
            System.out.println("  nameOf(99): " + data.nameOf(99));

            // testing FRIENDS GRAPH
            System.out.println(" ");
            System.out.println("========  FRIENDS GRAPH ==========");
            Graph friends = data.getFriendsGraph();
            System.out.println("Vertices : " + friends.V() + " -- Edges: " + friends.E());
            for (int userId = 0; userId < data.userCount(); userId++) {
                System.out.print("  " + data.nameOf(userId) + " (" + userId + ") -> ");
                for (int friendId : friends.adj(userId)) {
                    System.out.print(data.nameOf(friendId) + "(" + friendId + ") ");
                }
                System.out.println();
            }

            // testing Follow weighted GRAPH
            System.out.println(" ");
            System.out.println("========  Follow weighted GRAPH ==========");
            EdgeWeightedDigraph followsweighted = data.getFollowWeightedDiGraph();
            System.out.println("Vertices : " + followsweighted.V() + " -- Edges: " + followsweighted.E());
            for (int userId = 0; userId < data.userCount(); userId++) {
                for (DiEdge e : followsweighted.adj(userId)) {
                    int followerId = e.from();
                    int followingId = e.to();

                    System.out.println(
                            data.nameOf(followerId) + " follows "
                                    + data.nameOf(followingId)
                                    + " with cost: " + e.weight());
                }
                System.out.println();
            }

            // testing FRIENDSweighted GRAPH
            System.out.println(" ");
            System.out.println("========  FRIENDS weighted GRAPH ==========");
            WeightedGraph friendsweighted = data.getFriendsWeightedGraph();
            System.out.println("Vertices : " + friendsweighted.V() + " -- Edges: " + friendsweighted.E());
            for (int userId = 0; userId < data.userCount(); userId++) {
                for (Edge e : friendsweighted.adj(userId)) {
                    int otherId = e.other(userId);
                    System.out.println(
                            data.nameOf(userId) + " friend with " + data.nameOf(otherId) + " their cost " + e.weight());
                }
                System.out.println();
            }

            WeightedGraph graph = data.getFriendsWeightedGraph();

            primMst prim = new primMst(graph, graph.V());

            System.out.println("======== MINIMUM SPANNING  ========");

            for (int i = 0; i < prim.getMst().size(); i++) {

                Edge e = prim.getMst().get(i);

                int v = e.either();
                int w = e.other(v);

                System.out.println(
                        data.nameOf(v) + " -- "
                                + data.nameOf(w)
                                + " | Cost: " + e.weight());
            }

            // testing FOLLOWS DIGRAPH
            System.out.println(" ");
            System.out.println("========= FOLLOWS DIGRAPH  ==========");
            Digraph follows = data.getFollowsDigraph();
            System.out.println("Vertices : " + follows.V() + " | Edges : " + follows.E());
            for (int userId = 0; userId < data.userCount(); userId++) {
                System.out.print("  " + data.nameOf(userId) + " (" + userId + ") follows -> ");
                for (int following : follows.adj(userId)) {
                    System.out.print(data.nameOf(following) + "(" + following + ") ");
                }
                System.out.println(
                        " | followers=" + follows.indegree(userId) + ", following=" + follows.outdegree(userId));
            }
            System.out.println("userCount = " + data.userCount());
            System.out.println("graph vertices = " + data.getFriendsGraph().V());

            System.out.println(" ");
            System.out.println("ALL LOADER TESTS PASSED ");

        } catch (Exception e) {
            System.err.println(" FAILED");

        }
    }
}