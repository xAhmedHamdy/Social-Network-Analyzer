package Model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import DataStructures.List;
import Graphs.*;

public class NetworkDataLoader {
    private final UserRecords users = new UserRecords();
    private final Graph friends;
    private final WeightedGraph friendsWeighted;
    private final EdgeWeightedDigraph followWeighted;
    private final Digraph follows;

    private NetworkDataLoader(int n) {
        this.friends = new Graph(n);
        this.follows = new Digraph(n);
        this.friendsWeighted = new WeightedGraph(n);
        this.followWeighted = new EdgeWeightedDigraph(n);
    }

    private static List<String[]> readRows(String file) throws IOException {
        List<String[]> rows = new List<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean Header = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty())
                    continue;
                // to skip the header row
                if (Header) {
                    Header = false;
                    continue;
                }
                String[] p = line.split(",");// 0,1 ---> [0,1]
                for (int i = 0; i < p.length; i++)
                    p[i] = p[i].trim();
                rows.add(p);
            }
        }
        return rows;
    }

    public static NetworkDataLoader load(String dir) throws IOException {
        List<String[]> userRows = readRows(dir + "/users.csv");
        NetworkDataLoader data = new NetworkDataLoader(userRows.size());

        // adding userRecords [id , name]
        for (String[] row : userRows) {
            data.users.adduser(row[1]);
        }
        System.out.println("rows = " + userRows.size() + ", stored = " + data.users.size());

        // forming both unweighted & weighted friendship graphs in one pass
        for (String[] row : readRows(dir + "/friendships.csv")) {
            int user1 = Integer.parseInt(row[0]);
            int user2 = Integer.parseInt(row[1]);
            int interactions = Integer.parseInt(row[2]);

            data.friends.addEdge(user1, user2);

            double cost = 1.0 / interactions;
            data.friendsWeighted.addEdge(new Edge(user1, user2, cost));
        }

        // forming both unweighted & weighted follow digraphs in one pass
        for (String[] row : readRows(dir + "/follows.csv")) {
            int follower = Integer.parseInt(row[0]);
            int following = Integer.parseInt(row[1]);
            int interactions = Integer.parseInt(row[2]);

            data.follows.addEdge(follower, following);

            double cost = 1.0 / interactions;
            data.followWeighted.addEdge(new DiEdge(follower, following, cost));
        }

        return data;
    }

    public int userCount() {
        return users.size();
    }

    public User getUser(int id) {
        return users.getUser(id);
    }

    public Integer idOf(String name) {
        return users.getId(name);
    }

    public String nameOf(int id) {
        User u = users.getUser(id);
        if (u == null) {
            return null;
        }
        return u.getName();
    }

    public Graph getFriendsGraph() {
        return friends;
    }

    public Digraph getFollowsDigraph() {
        return follows;
    }

    public WeightedGraph getFriendsWeightedGraph() {
        return friendsWeighted;
    }

    public EdgeWeightedDigraph getFollowWeightedDiGraph() {
        return followWeighted;
    }

    public List<User> autocomplete(String prefix) {
        return users.autocomplete(prefix);
    }

    public List<User> usersWithName(String name) {
        return users.getUsersByName(name);
    }

}