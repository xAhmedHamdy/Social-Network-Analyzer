package Service;

import DataStructures.List;
import Features.SocialNetworkFeatures;
import Graphs.Digraph;
import Graphs.Edge;
import Graphs.WeightedGraph;
import Model.FollowPath;
import Model.NetworkDataLoader;
import Model.User;
import Model.friendCount;

public class NetworkService {

    public static class Ranked {
        public final int id;
        public final String name;
        public final int count;

        public Ranked(int id, String name, int count) {
            this.id = id;
            this.name = name;
            this.count = count;
        }
    }

    public static class StrongPath {
        public final boolean found;
        public final int[] users;
        public final double totalCost;
        public final int hops;

        public StrongPath(boolean found, int[] users, double totalCost, int hops) {
            this.found = found;
            this.users = users;
            this.totalCost = totalCost;
            this.hops = hops;
        }
    }

    private final NetworkDataLoader data;
    private final SocialNetworkFeatures features;

    public NetworkService(NetworkDataLoader data) {
        this.data = data;
        this.features = new SocialNetworkFeatures(data);
    }

    public String label(int id) {
        return nameOf(id) + " (ID: " + id + ")";
    }

    public static int parseId(String label) {
        if (label == null)
            return -1;
        int a = label.lastIndexOf("(ID:");
        int b = label.lastIndexOf(')');
        if (a < 0 || b < a)
            return -1;
        try {
            return Integer.parseInt(label.substring(a + 4, b).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private int[] idsFromLabels(List<String> labels) {
        if (labels == null)
            return null;
        int[] result = new int[labels.size()];
        int i = 0;
        for (String s : labels) {
            result[i++] = parseId(s);
        }
        return result;
    }

    private int[][] groupsFromLabels(List<String>[] groups) {
        int[][] result = new int[groups.length][];
        for (int g = 0; g < groups.length; g++) {
            result[g] = idsFromLabels(groups[g]);
        }
        return result;
    }

    private int[] toIntArray(List<Integer> list) {
        if (list == null)
            return null;
        int[] result = new int[list.size()];
        int i = 0;
        for (int v : list) {
            result[i++] = v;
        }
        return result;
    }

    private Ranked[] toRanked(List<friendCount> list) {
        Ranked[] result = new Ranked[list.size()];
        int i = 0;
        for (friendCount f : list) {
            result[i++] = new Ranked(f.getId(), f.getName(), f.getCount());
        }
        return result;
    }

    private Ranked[] toRanked(friendCount[] array) {
        if (array == null)
            return null;
        Ranked[] result = new Ranked[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = new Ranked(array[i].getId(), array[i].getName(), array[i].getCount());
        }
        return result;
    }

    public int userCount() {
        return data.userCount();
    }

    public String nameOf(int id) {
        return data.nameOf(id);
    }

    public int friendCount(int id) {
        return features.friendCount(id);
    }

    public int followerCount(int id) {
        return features.followerCount(id);
    }

    public int followingCount(int id) {
        return features.followingCount(id);
    }

    public int[][] friendEdges() {
        WeightedGraph g = data.getFriendsWeightedGraph();
        int count = 0;
        for (int v = 0; v < g.V(); v++) {
            for (Edge e : g.adj(v)) {
                if (e.other(v) > v) {
                    count++;
                }
            }
        }
        int[][] result = new int[count][];
        int i = 0;
        for (int v = 0; v < g.V(); v++) {
            for (Edge e : g.adj(v)) {
                if (e.other(v) > v) {
                    result[i++] = new int[] { v, e.other(v), (int) Math.round(1.0 / e.weight()) };
                }
            }
        }
        return result;
    }

    public int[][] followEdges() {
        Digraph g = data.getFollowsDigraph();
        int[][] result = new int[g.E()][];
        int i = 0;
        for (int v = 0; v < g.V(); v++) {
            for (int w : g.adj(v)) {
                result[i++] = new int[] { v, w };
            }
        }
        return result;
    }

    public int[] friendsOf(int id) {
        return idsFromLabels(features.friendsOf(id));
    }

    public Ranked[] topConnected(int k) {
        return toRanked(features.topKMostConnected(k));
    }

    public Ranked[] sortedByName() {
        return toRanked(features.sortedByUsername());
    }

    public Ranked[] sortedByFriendCount() {
        return toRanked(features.sortedByFriendCount());
    }

    public Ranked[] suggestFriends(int id, int k) {
        return toRanked(features.suggestFriends(id, k));
    }

    public int[][] communities() {
        return groupsFromLabels(features.findCommunities());
    }

    public int[] friendPath(int from, int to) {
        return toIntArray(features.shortestPathFriend(from, to));
    }

    public int[] followPath(int from, int to) {
        return toIntArray(features.shortestPathFollow(from, to));
    }

    public StrongPath strongestFollowPath(int from, int to) {
        FollowPath p = features.strongestFollowPath(from, to);
        if (p == null || !p.isFound()) {
            return new StrongPath(false, new int[0], Double.POSITIVE_INFINITY, 0);
        }
        return new StrongPath(true, idsFromLabels(p.getUsers()), p.getTotalCost(), p.getHops());
    }

    public int[] reachableUsers(int id) {
        return idsFromLabels(features.reachableUsers(id));
    }

    public int[][] userClusters(int k) {
        return groupsFromLabels(features.userCluster(k));
    }

    public int[] autocomplete(String prefix) {
        List<User> found = data.autocomplete(prefix);
        if (found == null)
            return new int[0];
        int[] result = new int[found.size()];
        int i = 0;
        for (User u : found) {
            result[i++] = u.getId();
        }
        return result;
    }
}
