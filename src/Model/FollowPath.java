package Model;

import DataStructures.List;

public class FollowPath {
    private boolean pathFound;
    private List<String> users;
    private double totalCost;
    private int hops;

    public FollowPath(boolean found, List<String> users, double totalCost, int hops) {
        this.hops = hops;
        this.pathFound = found;
        this.totalCost = totalCost;
        this.users = users;
    }

    public boolean isFound() {
        return pathFound;
    }

    public int getHops() {
        if (pathFound) {
            return hops;
        } else {
            return -1;
        }

    }

    public List<String> getUsers() {
        return users;
    }

    public double getTotalCost() {
        return (totalCost);
    }

    public double getInteractions() {
        return 1 / (totalCost);
    }

}
