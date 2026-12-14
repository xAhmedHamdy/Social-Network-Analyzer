package DataStructures;

public class Binarytree<Key extends Comparable<Key>, Value> {
    class Node {
        Node left;
        Node right;
        Key key;
        Value value;

        public Node(Key key, Value value) {
            this.key = key;
            this.value = value;
        }
    }

    Node root;

    public void addnode(Key key, Value value) {
        Node newnode = new Node(key, value);
        if (root == null) {
            root = newnode;
            return; // exit function
        }
        Node current = root; // pointer
        while (true) {
            if (key.compareTo(current.key) < 0) {
                if (current.left == null) {
                    current.left = newnode;
                    return;
                }
                current = current.left;
            } else if (key.compareTo(current.key) > 0) {
                if (current.right == null) {
                    current.right = newnode;
                    return;
                }
                current = current.right;
            } else {
                current.value = value;
                return;
            }
        }
    }

    public Value search(Key key) {
        return search(root, key);
    }

    public Value search(Node node, Key key) {
        if (node == null) {
            return null;
        } else if (key.compareTo(node.key) < 0) {
            return search(node.left, key);
        } else if (key.compareTo(node.key) > 0) {
            return search(node.right, key);
        } else {
            return node.value;
        }
    }

    public Key getmin() {
        Node min;
        if (root == null) {
            return null;
        } else {
            min = root;
            while (min.left != null) {
                min = min.left;
            }
            return min.key;
        }
    }

    public Key delnode(Key key) {
        Node pointernode;
        Node parent;
        Node replacement;
        pointernode = root;
        parent = pointernode;
        if (root == null) {
            return null;
        }
        while (pointernode != null) {
            if (key.compareTo(pointernode.key) > 0) {
                parent = pointernode;
                pointernode = pointernode.right;
            } else if (key.compareTo(pointernode.key) < 0) {
                parent = pointernode;
                pointernode = pointernode.left;
            } else {
                break;
            }
        }
        if (pointernode == null) {
            return null;
        }
        if (pointernode.left != null && pointernode.right != null) {
            replacement = pointernode.right;
            while (replacement.left != null) {
                replacement = replacement.left;
            }
            Key newkey = replacement.key;
            Value newvalue = replacement.value;
            delnode(newkey);
            pointernode.key = newkey;
            pointernode.value = newvalue;
            return key;
        }
        if (pointernode.left != null) {
            replacement = pointernode.left;
        } else {
            replacement = pointernode.right;
        }
        if (pointernode == root) {
            root = replacement;
        } else if (parent.left == pointernode) {
            parent.left = replacement;
        } else {
            parent.right = replacement;
        }
        return key;
    }

    public int countminnodes(Key key) {
        int count = 0;
        Node pointer2;
        pointer2 = root;
        if (root == null) {
            return 0;
        }
        while (pointer2 != null) {
            if (key.compareTo(pointer2.key) > 0) {
                count = count + 1 + count(pointer2.left);
                pointer2 = pointer2.right;
            } else if (key.compareTo(pointer2.key) < 0) {
                pointer2 = pointer2.left;
            } else {
                key = pointer2.key;
                return count + count(pointer2.left);
            }
        }
        return count;
    }

    private int count(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + count(node.left) + count(node.right);
    }

    public java.util.List<Key> range(Key key1, Key key2) {
        java.util.List<Key> names = new java.util.ArrayList<>();
        range(root, key1, key2, names);
        return names;
    }

    private void range(Node node, Key key1, Key key2, java.util.List<Key> names) {
        if (node == null) {
            return;
        }
        if (key1.compareTo(node.key) < 0) {
            range(node.left, key1, key2, names);
        }
        if (key1.compareTo(node.key) <= 0 && key2.compareTo(node.key) >= 0) { // taget line that add the name
            names.add(node.key);
        }
        if (key2.compareTo(node.key) > 0) {
            range(node.right, key1, key2, names);
        }
    }
}
