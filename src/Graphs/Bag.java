package Graphs;

import java.util.Iterator;

/*
- Bag is different from Singly linked list
- Bag add() at first which takes O(1)
- Linked-list add() at end which takes O(n) to traverse through all nodes in the list
- Bag is required to implement Graph API
*/

public class Bag<Item> implements Iterable<Item> {
    private Node head;
    private int size = 0;

    private class Node {
        private Item item;
        private Node next;

        public Node(Item item, Node next) {
            this.item = item;
            this.next = next;
        }

    }

    public Bag() {
        head = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void add(Item item) {
        head = new Node(item, head);
        size++;
    }

    public int size() {
        return size;
    }

    public Iterator<Item> iterator() {
        return new ListIterator();
    }

    private class ListIterator implements Iterator<Item> {
        private Node current = head;

        public boolean hasNext() {
            return current != null;
        }

        public Item next() {
            if (!hasNext())
                throw new java.util.NoSuchElementException();
            Item item = current.item;
            current = current.next;
            return item;
        }
    }
}
