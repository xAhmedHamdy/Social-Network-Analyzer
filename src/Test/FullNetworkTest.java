package Test;


import Graphs.Digraph;
import Graphs.Graph;
import Model.NetworkDataLoader;

public class FullNetworkTest {
    public static void main(String[] args) {
        try {

            NetworkDataLoader data = NetworkDataLoader.load("Data");

            //testing users
            System.out.println(" ");
            System.out.println("======== USERS ==========");
            System.out.println("Total users: " + data.userCount());
            for (int id = 0; id < data.userCount(); id++) {
                String name = data.nameOf(id);
                System.out.println("  id=" + id + " -- name=" + name );
            }
            System.out.println("  Unknown user: ");
            System.out.println("  nameOf(99): " + data.nameOf(99));

            //testing  FRIENDS GRAPH
            System.out.println(" ");
            System.out.println("========  FRIENDS GRAPH ==========");
            Graph friends = data.getFriendsGraph();
            System.out.println("Vertices : " + friends.V() + " -- Edges: " + friends.E());
            for (int userId = 0; userId < data.userCount();userId++) {
                System.out.print("  " + data.nameOf(userId) + " (" + userId + ") -> ");
                for (int friendId : friends.adj(userId)) {
                    System.out.print(data.nameOf(friendId) + "(" + friendId + ") ");
                }
                System.out.println();
            }

            // testing FOLLOWS DIGRAPH
            System.out.println(" ");
            System.out.println("========= FOLLOWS DIGRAPH  ==========");
            Digraph follows = data.getFollowsDigraph();
            System.out.println("Vertices : " + follows.V() + " | Edges : " + follows.E());
            for (int userId = 0; userId < data.userCount(); userId++) {
                System.out.print("  " + data.nameOf(userId) + " (" + userId + ") follows -> ");
                for (int following : follows.adj(userId)) {
                    System.out.print(data.nameOf(following) + "(" +following + ") ");
                }
                System.out.println(" | followers=" + follows.indegree(userId) + ", following=" + follows.outdegree(userId));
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