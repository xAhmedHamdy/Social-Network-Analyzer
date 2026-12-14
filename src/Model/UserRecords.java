package Model;

import DataStructures.List;
import DataStructures.RedBlackTree;

public class UserRecords {
    RedBlackTree<String, List<Integer>> names = new RedBlackTree<>();
    User arrynames[] = new User[2];
    int count = 0;

    public int adduser(String name) {
        if (name == null || name.trim().isEmpty()) {
            return -1;
        }
        if (count == arrynames.length) {
            resize();
        }

        String cleanName = name.trim();
        String key = cleanName.toLowerCase();

        arrynames[count] = new User(cleanName, count);

        List<Integer> ids = names.search(key);
        if (ids == null) {
            ids = new List<>();
            ids.add(count);
            names.addnode(key, ids);
        } else {
            ids.add(count);
        }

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
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        List<Integer> ids = names.search(name.trim().toLowerCase());
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return ids.get(0);
    }

    public List<User> getUsersByName(String name) {
        List<User> matched = new List<>();
        if (name == null || name.trim().isEmpty()) {
            return matched;
        }
        List<Integer> ids = names.search(name.trim().toLowerCase());
        if (ids != null) {
            for (int id : ids) {
                matched.add(arrynames[id]);
            }
        }
        return matched;
    }

    public User getUser(int id) {
        if (id < 0 || id >= count) {
            return null;
        }
        return arrynames[id];
    }

    public int size() {
        return count;
    }

    public List<User> autocomplete(String first_char) {
        List<User> result = new List<>();
        if (first_char == null || first_char.trim().isEmpty()) {
            return result;
        }

        String start_part = first_char.trim().toLowerCase();
        String end_part = start_part + "\uffff";

        java.util.List<String> matchedKeys = names.range(start_part, end_part);
        for (String key : matchedKeys) {
            List<Integer> ids = names.search(key);
            if (ids != null) {
                for (int id : ids) {
                    result.add(arrynames[id]);
                }
            }
        }
        return result;
    }
}