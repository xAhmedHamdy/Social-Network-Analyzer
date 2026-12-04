package Features;

import DataStructures.List;
import DataStructures.TopK;
import Graphs.BFS;
import Graphs.Graph;
import Graphs.CC;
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
            all[v] = new friendCount(v, data.nameOf(v), friendCount(v));
        }
        return all;
    }

    public List<friendCount> topKMostConnected(int k) {
        friendCount[] all = userData();
        k = Math.max(0, Math.min(k, all.length));
        List<friendCount> MostConnectedUsers = new List<>();
        if (k == 0)
            return MostConnectedUsers;
        friendCount[] top = TopK.topK(all, new friendCount[k], k);
        for (friendCount u : top)
            MostConnectedUsers.add(u);
        return MostConnectedUsers;
    }

    public List<friendCount> sortedByName() {
        friendCount[] all = userData();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) {
            names[i] = data.nameOf(i);
        }
        MergeSort<String> merge = new MergeSort<String>();
        merge.sort(names);
        List<friendCount> sortedUsers = new List<>();
        for (String name : names) {
            int id = data.idOf(name);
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

    public List<friendCount> suggestFriends(String name, int k) {
        Integer id = data.idOf(name);
        if (id == null)
            return null;

        Graph friends = data.getFriendsGraph();
        BFS bfs = new BFS(data.getFriendsGraph(), id);
        int n = data.userCount();

        int[] mutual = new int[n];
        for (int Friend : friends.adj(id)) {
            for (int fof : friends.adj(Friend)) {
                if (fof != id && bfs.distTo(fof) == 2) {
                    mutual[fof]++;
                }
            }
        }
        int suggestednum = 0;
        for (int w = 0; w < mutual.length; w++) {
            if (mutual[w] > 0) {
                suggestednum++;
            }
        }
        friendCount[] suggested = new friendCount[suggestednum];
        int m = 0;
        for (int w = 0; w < mutual.length; w++) {
            if (mutual[w] > 0) {
                suggested[m++] = new friendCount(w, data.nameOf(w), mutual[w]);
            }
        }
        k = Math.max(0, Math.min(k, suggested.length));
        List<friendCount> suggestedUsers = new List<>();
        if (k == 0)
            return suggestedUsers;
        friendCount[] top = TopK.topK(suggested, new friendCount[k], k);
        for (friendCount u : top) {
            suggestedUsers.add(u);
        }
        return suggestedUsers;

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

}