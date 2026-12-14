package DataStructures;

public class RedBlackTree<Key extends Comparable<Key>, Value> {
    class Node {
        Key key;
        Value value;
        Node left;
        Node right;
        boolean color;

        public Node(Key k, Value v, boolean c) {
            this.key = k;
            this.value = v;
            this.color = c;
        }
    }

    boolean red = true;
    boolean black = false;
    Node root;

    public boolean isred(Node n) {
        if (n == null) {
            return false;
        } else {
            return n.color == red;
        }
    }

    public Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        y.color = x.color;
        x.color = red;
        return y;
    }

    public Node rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        y.right = x;
        y.color = x.color;
        x.color = red;
        return y;
    }

    public void flipColors(Node x) {
        x.color = red;
        x.left.color = black;
        x.right.color = black;
    }

    public void addnode(Key key, Value value) {
        root = addnode(root, key, value);
        root.color = black;
    }

    private Node addnode(Node newnode, Key key, Value value) {
        if (newnode == null) {
            return new Node(key, value, red);
        }
        if (key.compareTo(newnode.key) < 0) {
            newnode.left = addnode(newnode.left, key, value);
        } else if (key.compareTo(newnode.key) > 0) {
            newnode.right = addnode(newnode.right, key, value);
        } else {
            newnode.value = value;
        }
        if (isred(newnode.right) && !isred(newnode.left)) {
            newnode = rotateLeft(newnode);
        }
        if (isred(newnode.left) && isred(newnode.left.left)) {
            newnode = rotateRight(newnode);
        }
        if (isred(newnode.left) && isred(newnode.right)) {
            flipColors(newnode);
        }
        return newnode;
    }

    public Value search(Key key) {
        return search(root, key);
    }

    private Value search(Node node, Key key) {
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
        if (root == null) {
            return null;
        }
        Node min = root;
        while (min.left != null) {
            min = min.left;
        }
        return min.key;
    }

    public int countminnodes(Key key) {
        int count = 0;
        Node pointer2 = root;
        while (pointer2 != null) {
            if (key.compareTo(pointer2.key) > 0) {
                count = count + 1 + count(pointer2.left);
                pointer2 = pointer2.right;
            } else if (key.compareTo(pointer2.key) < 0) {
                pointer2 = pointer2.left;
            } else {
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
        if (key1.compareTo(node.key) <= 0 && key2.compareTo(node.key) >= 0) {
            names.add(node.key);
        }
        if (key2.compareTo(node.key) > 0) {
            range(node.right, key1, key2, names);
        }
    }

    public int height() {
        return height(root);
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }
}