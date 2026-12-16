package Model;

public class User implements Comparable<User> {
    private String name;
    private int id;

    public User(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int compareTo(User other) {
        int cmp = this.name.compareToIgnoreCase(other.name);
        if (cmp != 0)
            return cmp;
        return Integer.compare(this.id, other.id);
    }
}