package Model;

public class User {
    private String name;
    private int id;

    public User(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public int getid() {
        return id;
    }

    public String getname() {
        return name;
    }
}