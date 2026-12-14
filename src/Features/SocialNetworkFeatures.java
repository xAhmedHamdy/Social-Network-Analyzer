package Features;

import DataStructures.List;
import DataStructures.Stack;
import DataStructures.TopK;
import Graphs.*;
import Model.FollowPath;
import Model.NetworkDataLoader;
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

    public List<String> friendsOf(String name) {
        Integer id = data.idOf(name);
        if (id == null)
            return null;
        List<String> userFriends = new List<>();
        for (int w : data.getFriendsGraph().adj(id)) {
            userFriends.add(data.nameOf(w));
        }
        return userFriends;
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
        if (k == 0)
            return top;
        friendCount[] topconnected = TopK.topK(all, top, k);
        return topconnected;
    }

    public List<friendCount> sortedByUsername() {
        friendCount[] all = userData();
        String[] Usernames = new String[all.length];
        for (int i = 0; i < all.length; i++) {
            Usernames[i] = data.nameOf(i);
        }
        MergeSort<String> merge = new MergeSort<String>();
        merge.sort(Usernames );
        List<friendCount> sortedUsers = new List<>();
        for (String username : Usernames ) {
            int id = data.idOf(username);
            sortedUsers.add(all[id]);
        }
        return sortedUsers;
    }

    public List<friendCount> sortedByFriendCount() {
        friendCount[] allUsers = userData();
        MergeSort<friendCount> merge = new MergeSort<friendCount>();
        merge.sort(allUsers);
        List<friendCount> sortedUsers = new List<>();
        for (int i = allUsers.length - 1; i >= 0; i--) {
            sortedUsers.add(allUsers[i]);
        }
        return sortedUsers;
    }

    public friendCount[] suggestFriends(String name, int k) {
        Integer id = data.idOf(name);
        if (id == null) {
            IO.println("User doesn't exist, so can't suggest any.");
            return null;
        }

        Graph friends = data.getFriendsGraph();
        int n = data.userCount();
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
                suggested[m++] =
                        new friendCount(w, data.nameOf(w), mutual[w]);
            }
        }
        k = Math.max(0, Math.min(k, suggested.length));
        friendCount[] top = new friendCount[k];
        if (k == 0) {
            return top;
        }
        friendCount[] topsuggested = TopK.topK(suggested, top, k);
        return topsuggested ;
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
            communities[commId].add(data.nameOf(v));
        }

        return communities;
    }
    private List<Integer> getPath(BFS bfs ,int targetId){
        if(!bfs.hasPathTo( targetId)){
            IO.println("there's no path between them");
            return null;
        }
        Stack<Integer> path = bfs.pathTo(targetId);
        List<Integer> outpath= new List();
        while(!path.isEmpty()){
            outpath.add(path.pop());
        }
        return outpath;
    }

    public List<Integer> shortestPathFriend(String source, String target){
        Integer ids= data.idOf(source);Integer idD= data.idOf(target);

        if(ids == null || idD == null){
            IO.println("no such user exists");
            return null;
        }
        BFS bfs= new BFS(data.getFriendsGraph() ,ids);
        return getPath(bfs,idD);
    }
    public List<Integer> shortestPathFollow(String source, String target){
        Integer ids= data.idOf(source);
        Integer idD= data.idOf(target);
        if(ids == null || idD == null){
            IO.println("no such user exists");
            return null;
        }
        BFS bfs= new BFS(data.getFollowsDigraph() ,ids);
        return getPath(bfs,idD);
    }

    //friendship steps
    public int FriendDegreesOfSeparation(String a, String b) {
        List<Integer> path = shortestPathFriend(a, b);
        return path == null ? -1 : path.size() - 1;
    }

    public int followDegreesOfSeparation(String from, String to) {
        List<Integer> path = shortestPathFollow(from, to);
        return path == null ? -1 : path.size() - 1;
    }
    public List<String>[]userCluster(int numberOfClusters){

        WeightedGraph g= data.getFriendsWeightedGraph();
        primMst prim=new primMst(g,g.V());
        CC originalCC = new CC(data.getFriendsGraph());
        int initialComponents = originalCC.count();
        if (numberOfClusters < initialComponents ||
                numberOfClusters > data.userCount()) {

            throw new IllegalArgumentException("Number of clusters must be between "+ initialComponents + " and " + data.userCount()
            );
        }

        int edgesRemovedNum= numberOfClusters - initialComponents;
        Edge[] edges = prim.edgesArr();
        MergeSort<Edge> sort =new MergeSort<>();
        sort.sort(edges);

        Graph clusterGraph=new Graph(data.userCount());
        for (int i = 0; i < edges.length - edgesRemovedNum; i++) {
            Edge e = edges[i];
            int v = e.either();
            int w = e.other(v);
            clusterGraph.addEdge(v, w);
        }
        CC cc = new CC(clusterGraph);
        int count = cc.count();
        List<String>[] Clusters=(List<String>[]) new List[count];
        for (int i = 0; i < count; i++) {
            Clusters[i] = new List<>();
        }

        int n = data.userCount();
        for (int u = 0; u < n; u++) {
            int commId = cc.id(u);
            Clusters[commId].add(data.nameOf(u));
        }

        return Clusters;
    }

    public FollowPath strongestFollowPath(String source , String target){
        Integer ids= data.idOf(source);
        Integer idD= data.idOf(target);
        if(ids == null || idD == null){
            IO.println("no such user exists");
            return null;
        }
        EdgeWeightedDigraph g= data.getFollowWeightedDiGraph();
        Dijkstra dijkstra=new Dijkstra(g,ids);
        if(!dijkstra.hasPathTo(idD)){
            IO.println("no path between them");
            return new FollowPath(false,new List<>(), Double.POSITIVE_INFINITY,0);

        }else{
            List<String> userspath=new List<>();
            userspath.add(data.nameOf(ids));
            for(DiEdge e: dijkstra.pathTo(idD)){
                int w=e.to();
                userspath.add(data.nameOf(w));
            }
            int hops=userspath.size()-1;
            return new FollowPath(true,userspath, dijkstra.distTo(idD),hops );

        }
    }
    public List<String> reachableUsers(String source) {
        Integer id = data.idOf(source);
        if (id == null) {
            IO.println("User doesn't exist");
            return null;
        }
        Digraph graph = data.getFollowsDigraph();
        BFS bfs = new BFS(graph, id);
        List<String> reachable = new List<>();
        for (int v = 0; v < data.userCount(); v++) {
            if (v != id && bfs.hasPathTo(v)) {
                reachable.add(data.nameOf(v));
            }
        }
        return reachable;
    }



}