package Features;

import DataStructures.List;
import DataStructures.Stack;
import DataStructures.TopK;
import Graphs.*;
import Model.FollowPath;
import Model.NetworkDataLoader;
import Model.User;
import Model.friendCount;
import Sorting.MergeSort;

public class SocialNetworkFeatures {
    private final NetworkDataLoader data;

    public SocialNetworkFeatures(NetworkDataLoader data) {
        this.data = data;
    }

    public int friendCount(int id) {
        return Graph.degree(data.getFriendsGraph(), id);
    }

    public int followerCount(int id) {
        return data.getFollowsDigraph().indegree(id);
    }

    public int followingCount(int id) {
        return data.getFollowsDigraph().outdegree(id);
    }

    public List<String> friendsOf(int id) {
        if (id < 0 || id >= data.userCount()) {
            return null;
        }
        List<String> userFriends = new List<>();
        for (int w : data.getFriendsGraph().adj(id)) {
            userFriends.add(data.nameOf(w) + " (ID: " + w + ")");
        }
        return userFriends;
    }

    public List<String> friendsOf(String name) {
        Integer id = data.idOf(name);
        if (id == null) {
            return null;
        }
        return friendsOf(id);
    }

    private friendCount[] userData() {
        int n = data.userCount();
        friendCount[] all = new friendCount[n];
        for (int v = 0; v < n; v++) {
            all[v] = new friendCount(v, data.nameOf(v), this.friendCount(v));
        }
        return all;
    }

    public friendCount[] topKMostConnected(int k) {
        friendCount[] all = userData();
        k = Math.max(0, Math.min(k, all.length));
        friendCount[] top = new friendCount[k];
        if (k == 0) {
            return top;
        }
        return TopK.topK(all, top, k);
    }

    public List<friendCount> sortedByUsername() {
        friendCount[] all = userData();
        User[] users = new User[all.length];
        for (int i = 0; i < all.length; i++) {
            users[i] = new User(data.nameOf(i), i);
        }
        MergeSort<User> merge = new MergeSort<>();
        merge.sort(users);

        List<friendCount> sortedUsers = new List<>();
        for (User u : users) {
            sortedUsers.add(all[u.getId()]);
        }
        return sortedUsers;
    }

    public List<friendCount> sortedByFriendCount() {
        friendCount[] allUsers = userData();
        MergeSort<friendCount> merge = new MergeSort<>();
        merge.sort(allUsers);
        List<friendCount> sortedUsers = new List<>();
        for (int i = allUsers.length - 1; i >= 0; i--) {
            sortedUsers.add(allUsers[i]);
        }
        return sortedUsers;
    }

    public friendCount[] suggestFriends(int id, int k) {
        int n = data.userCount();
        if (id < 0 || id >= n) {
            return null;
        }

        Graph friends = data.getFriendsGraph();
        boolean[] excluded = new boolean[n];
        excluded[id] = true;
        for (int friend : friends.adj(id)) {
            excluded[friend] = true;
        }

        int[] mutual = new int[n];
        int suggestedNum = 0;
        for (int friend : friends.adj(id)) {
            for (int fof : friends.adj(friend)) {
                if (!excluded[fof]) {
                    mutual[fof]++;
                    if (mutual[fof] == 1) {
                        suggestedNum++;
                    }
                }
            }
        }

        friendCount[] suggested = new friendCount[suggestedNum];
        int m = 0;
        for (int w = 0; w < n; w++) {
            if (mutual[w] > 0) {
                suggested[m++] = new friendCount(w, data.nameOf(w), mutual[w]);
            }
        }

        k = Math.max(0, Math.min(k, suggested.length));
        friendCount[] top = new friendCount[k];
        if (k == 0) {
            return top;
        }
        return TopK.topK(suggested, top, k);
    }

    public friendCount[] suggestFriends(String name, int k) {
        Integer id = data.idOf(name);
        if (id == null) {
            return null;
        }
        return suggestFriends(id, k);
    }

    public List<String>[] findCommunities() {
        Graph friends = data.getFriendsGraph();
        CC cc = new CC(friends);
        int count = cc.count();

        List<String>[] communities = (List<String>[]) new List[count];
        for (int i = 0; i < count; i++) {
            communities[i] = new List<>();
        }

        int n = data.userCount();
        for (int v = 0; v < n; v++) {
            int commId = cc.id(v);
            communities[commId].add(data.nameOf(v) + " (ID: " + v + ")");
        }

        return communities;
    }

    private List<Integer> getPath(BFS bfs, int targetId) {
        if (!bfs.hasPathTo(targetId)) {
            return null;
        }
        Stack<Integer> path = bfs.pathTo(targetId);
        List<Integer> outpath = new List<>();
        while (!path.isEmpty()) {
            outpath.add(path.pop());
        }
        return outpath;
    }

    public List<Integer> shortestPathFriend(int sourceId, int targetId) {
        int n = data.userCount();
        if (sourceId < 0 || sourceId >= n || targetId < 0 || targetId >= n) {
            return null;
        }
        BFS bfs = new BFS(data.getFriendsGraph(), sourceId);
        return getPath(bfs, targetId);
    }

    public List<Integer> shortestPathFriend(String source, String target) {
        Integer ids = data.idOf(source);
        Integer idD = data.idOf(target);
        if (ids == null || idD == null) {
            return null;
        }
        return shortestPathFriend(ids, idD);
    }

    public List<Integer> shortestPathFollow(int sourceId, int targetId) {
        int n = data.userCount();
        if (sourceId < 0 || sourceId >= n || targetId < 0 || targetId >= n) {
            return null;
        }
        BFS bfs = new BFS(data.getFollowsDigraph(), sourceId);
        return getPath(bfs, targetId);
    }

    public List<Integer> shortestPathFollow(String source, String target) {
        Integer ids = data.idOf(source);
        Integer idD = data.idOf(target);
        if (ids == null || idD == null) {
            return null;
        }
        return shortestPathFollow(ids, idD);
    }

    public int FriendDegreesOfSeparation(int idA, int idB) {
        List<Integer> path = shortestPathFriend(idA, idB);
        return path == null ? -1 : path.size() - 1;
    }

    public int FriendDegreesOfSeparation(String a, String b) {
        List<Integer> path = shortestPathFriend(a, b);
        return path == null ? -1 : path.size() - 1;
    }

    public int followDegreesOfSeparation(int fromId, int toId) {
        List<Integer> path = shortestPathFollow(fromId, toId);
        return path == null ? -1 : path.size() - 1;
    }

    public int followDegreesOfSeparation(String from, String to) {
        List<Integer> path = shortestPathFollow(from, to);
        return path == null ? -1 : path.size() - 1;
    }

    public List<String>[] userCluster(int numberOfClusters) {
        WeightedGraph g = data.getFriendsWeightedGraph();
        primMst prim = new primMst(g, g.V());
        CC originalCC = new CC(data.getFriendsGraph());
        int initialComponents = originalCC.count();
        if (numberOfClusters < initialComponents ||
                numberOfClusters > data.userCount()) {
            throw new IllegalArgumentException(
                    "Number of clusters must be between " + initialComponents + " and " + data.userCount());
        }

        int edgesRemovedNum = numberOfClusters - initialComponents;
        Edge[] edges = prim.edgesArr();
        MergeSort<Edge> sort = new MergeSort<>();
        sort.sort(edges);

        Graph clusterGraph = new Graph(data.userCount());
        for (int i = 0; i < edges.length - edgesRemovedNum; i++) {
            Edge e = edges[i];
            int v = e.either();
            int w = e.other(v);
            clusterGraph.addEdge(v, w);
        }

        CC cc = new CC(clusterGraph);
        int count = cc.count();
        List<String>[] Clusters = (List<String>[]) new List[count];
        for (int i = 0; i < count; i++) {
            Clusters[i] = new List<>();
        }

        int n = data.userCount();
        for (int u = 0; u < n; u++) {
            int commId = cc.id(u);
            Clusters[commId].add(data.nameOf(u) + " (ID: " + u + ")");
        }

        return Clusters;
    }

    public FollowPath strongestFollowPath(int sourceId, int targetId) {
        int n = data.userCount();
        if (sourceId < 0 || sourceId >= n || targetId < 0 || targetId >= n) {
            return new FollowPath(false, new List<>(), Double.POSITIVE_INFINITY, 0);
        }

        EdgeWeightedDigraph g = data.getFollowWeightedDiGraph();
        Dijkstra dijkstra = new Dijkstra(g, sourceId);
        if (!dijkstra.hasPathTo(targetId)) {
            return new FollowPath(false, new List<>(), Double.POSITIVE_INFINITY, 0);
        } else {
            List<String> userspath = new List<>();
            userspath.add(data.nameOf(sourceId) + " (ID: " + sourceId + ")");
            for (DiEdge e : dijkstra.pathTo(targetId)) {
                int w = e.to();
                userspath.add(data.nameOf(w) + " (ID: " + w + ")");
            }
            int hops = userspath.size() - 1;
            return new FollowPath(true, userspath, dijkstra.distTo(targetId), hops);
        }
    }

    public FollowPath strongestFollowPath(String source, String target) {
        Integer ids = data.idOf(source);
        Integer idD = data.idOf(target);
        if (ids == null || idD == null) {
            return new FollowPath(false, new List<>(), Double.POSITIVE_INFINITY, 0);
        }
        return strongestFollowPath(ids, idD);
    }

    public List<String> reachableUsers(int id) {
        int n = data.userCount();
        if (id < 0 || id >= n) {
            return null;
        }
        Digraph graph = data.getFollowsDigraph();
        BFS bfs = new BFS(graph, id);
        List<String> reachable = new List<>();
        for (int v = 0; v < n; v++) {
            if (v != id && bfs.hasPathTo(v)) {
                reachable.add(data.nameOf(v) + " (ID: " + v + ")");
            }
        }
        return reachable;
    }

    public List<String> reachableUsers(String source) {
        Integer id = data.idOf(source);
        if (id == null) {
            return null;
        }
        return reachableUsers(id);
    }
}