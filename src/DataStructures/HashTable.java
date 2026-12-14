package DataStructures;

public class HashTable<Key, Value> {
    public class Node {
        Key key;
        Value value;
        Node next;
    }

    Node[] table;
    int size;
    int count;
    int pointer1;
    Node pointer2;

    public HashTable() {
        size = 5;
        table = (Node[]) new HashTable.Node[size];
    }

    public int hash(Key key) {
        return (key.hashCode() & 0x7fffffff) % size;

    }

    public void put(Key key, Value value) {
        pointer1 = hash(key);
        pointer2 = table[pointer1];
        while (pointer2 != null) {
            if (key.equals(pointer2.key)) {
                pointer2.value = value;
                return;
            }
            pointer2 = pointer2.next;
        }
        Node newnode = new Node();
        newnode.key = key;
        newnode.value = value;
        newnode.next = table[pointer1];
        table[pointer1] = newnode;
        count++;
        if (count >= 2 * size) {
            resize(2 * size);
        }
    }

    public Value get(Key key) {
        pointer1 = hash(key);
        pointer2 = table[pointer1];
        while (pointer2 != null) {
            if (key.equals(pointer2.key)) {
                return pointer2.value;
            }
            pointer2 = pointer2.next;
        }
        return null;
    }

    public void delete(Key key) {
        pointer1 = hash(key);
        pointer2 = table[pointer1];
        Node pointer3 = null;
        while (pointer2 != null) {
            if (key.equals(pointer2.key)) {
                if (pointer3 == null) {
                    table[pointer1] = pointer2.next;
                } else {
                    pointer3.next = pointer2.next;
                }
                count--;
                return;
            }
            pointer3 = pointer2;
            pointer2 = pointer2.next;
        }
    }

    public boolean contains(Key key) {
        pointer1 = hash(key);
        pointer2 = table[pointer1];
        while (pointer2 != null) {
            if (key.equals(pointer2.key)) {
                return true;
            } else {
                pointer2 = pointer2.next;
            }
        }
        return false;
    }

    private void resize(int newsize) {
        Node old_arry[] = table;
        Node new_arry[] = (Node[]) new HashTable.Node[newsize];
        size = newsize;
        for (int i = 0; i < old_arry.length; i++) {
            Node pointer4 = old_arry[i];
            while (pointer4 != null) {
                Node next_node = pointer4.next;
                int new_place = hash(pointer4.key);
                pointer4.next = new_arry[new_place];
                new_arry[new_place] = pointer4;
                pointer4 = next_node;
            }
        }
        table = new_arry;
    }
}