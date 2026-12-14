package Model;

import DataStructures.Binarytree;

public class UserRecords {
    Binarytree<String, Integer> names = new Binarytree<>();
    User arrynames[] = new User[2];
    int count = 0;

    public int adduser(String name) {
        if (names.search(name) != null) {
            return -1;
        }
        if (count == arrynames.length) {
            resize();
        }
        arrynames[count] = new User(name, count); // to get name faster
        names.addnode(name, count); // to get id faster
        count++;
        return count - 1;
    }

    public void resize() {
        User newarray[] = new User[arrynames.length * 2];
        for (int i = 0; i < arrynames.length; i++) {
            newarray[i] = arrynames[i];
        }
        arrynames = newarray;

    }

    public Integer getId(String name) {
        return names.search(name);
    }

    public User getUser(int id) {
        if (id < 0 || id >= count) {
            return null;
        } else {
            return arrynames[id];
        }
    }

    public int size() {
        return count;
    }

    public java.util.List<String> autocomplete(String first_char) {
        String start_part = first_char;
        String end_paString = first_char + "zzzz";
        return names.range(start_part, end_paString);
    }

}