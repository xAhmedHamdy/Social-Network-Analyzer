package Test;

import DataStructures.List;

import Features.SocialNetworkFeatures;


import Model.FollowPath;
import Model.NetworkDataLoader;
import Model.friendCount;

public class SocialNetworkFeaturesTest {

    public static void main(String[] args) {
        try {
            NetworkDataLoader data = NetworkDataLoader.load("Data");
            SocialNetworkFeatures features = new SocialNetworkFeatures(data);

            printFriends(features, data, 3);
            printTopK(features, 3);
            printSortedByFriendCount(features);
            printSortedByName(features);
            printFriendSuggestions(features, 2, 3);
            printShortestPath(features, 0, 2);
            printMstClusters(features);
            printFollowPath(features);
            printReachable(features, 3);
            System.out.println("\nALL  TESTS PASSED");

        } catch (Exception e) {

            System.err.println(" FAILED");
            e.printStackTrace(System.out);

        }
    }

    private static void printFriends(SocialNetworkFeatures features, NetworkDataLoader data, int id) {
        System.out.println("=== Friends (" + data.nameOf(id) + ") ===");
        if (id < 0 || id >= data.userCount()) {
            System.out.println("User not found.");
            return;
        }
        //testing graph degree
        System.out.println("No. of Friends : " + features.friendCount(id));
        System.out.println("No. of Followers: " + features.followerCount(id));
        System.out.println("No. of Following : " + features.followingCount(id));

        List<String> friends = features.friendsOf(id);
        System.out.print("Friends list: "+ friends.toString());

    }

    private static void printTopK(SocialNetworkFeatures features, int k) {
        System.out.println();
        System.out.println("===== Top " + k + " Connected ======");
        for(friendCount u:features.topKMostConnected(k)) {
            System.out.println(u.getName()+"("+u.getCount()+")");
        }
    }

    private static void printSortedByFriendCount(SocialNetworkFeatures features) {
        System.out.println(" ");
        System.out.println("===== Sort By Friend Count  ======");
        System.out.println(features.sortedByFriendCount().toString());
    }

    private static void printSortedByName(SocialNetworkFeatures features) {
        System.out.println(" ");
        System.out.println("==== Sort By userName =====");
        System.out.println(features.sortedByUsername().toString());
    }

    private static void printFriendSuggestions(
            SocialNetworkFeatures features, int id, int k) {

        System.out.println();
        System.out.println("==== Friend Suggestions for " + id + " (k=" + k + ") ====");
               

        friendCount[] suggestions = features.suggestFriends(1, k);

        if (suggestions == null) {
            System.out.println("User not found.");
            return;
        }
        for(friendCount u:suggestions ) {
            System.out.println(u.getName()+"("+u.getCount()+")");
        }


    }

    private static void printShortestPath(SocialNetworkFeatures features, int x, int y) {
        System.out.println(" ");
        System.out.println("==== ShortestPaths ====");
        if(features.shortestPathFriend(x,y) !=null) {
            System.out.println(features.shortestPathFriend(x, y).toString());
        }
        if(features.shortestPathFollow(x,y) !=null){
            System.out.println(features.shortestPathFollow(x, y).toString());
        }
    }
    private static void printMstClusters(SocialNetworkFeatures features){
        System.out.println(" ");
        System.out.println("==== user Clusters ====");
        List<String>[] Clusters= features.userCluster(6);

        for (int i = 0; i < Clusters.length; i++) {
            System.out.println("Cluster " + (i + 1) + ":");

            for (int j = 0; j < Clusters[i].size(); j++) {
                System.out.println("  " + Clusters[i].get(j));
            }
        }
    }
    private static void printFollowPath(SocialNetworkFeatures features){
        System.out.println(" ");
        System.out.println("==== Follow  Path====");
        FollowPath path= features.strongestFollowPath(3, 5);
        if (!path.isFound()) {
            System.out.println("No path exists!");
            return;
        }

        System.out.println("path found  " );
        System.out.println("number of hops: " +path.getHops());
        System.out.println("total Cost: " +path.getTotalCost());
        String users = "";

        for(int i=0;i<path.getUsers().size();i++){
            users += path.getUsers().get(i);

            if (i < path.getUsers().size() - 1) {
                users += " -> ";
            }
        }
        System.out.println("users path: " +users);
    }
    private static void printReachable(SocialNetworkFeatures features, int x) {
        System.out.println(" ");
        System.out.println("==== follow : reachable users ====");
        if(features.reachableUsers(x) !=null) {
            System.out.println(features.reachableUsers(x).toString());
        }

    }



}