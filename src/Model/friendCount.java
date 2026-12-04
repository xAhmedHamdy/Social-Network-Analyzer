package Model;

public class friendCount implements Comparable<friendCount> {
    private  int id;
    private String name;
    private int Friendcount;

    public friendCount(int id, String name, int count) {
        this.id = id;
        this.name = name;
        this.Friendcount = count;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return Friendcount;
    }
    @Override
    public String toString() {
        return getName() + " (" + getCount() + ")";
    }
    @Override
    public int compareTo(friendCount other) {
            return Integer.compare(this.Friendcount, other.Friendcount);
    }

}