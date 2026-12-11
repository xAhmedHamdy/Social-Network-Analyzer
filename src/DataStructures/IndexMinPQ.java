package DataStructures;

public class IndexMinPQ<Key extends Comparable<Key>> {

    private int n;
    private int[] pq;
    private int[] qp;
    private Key[] keys;

    public IndexMinPQ(int capacity) {

        n = 0;
        pq = new int[capacity + 1];
        qp = new int[capacity + 1];
        keys = (Key[]) new Comparable[capacity];
        for (int i = 0; i < capacity; i++) {
            qp[i] = -1;
        }
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public boolean contains(int i) {
        return qp[i] != -1;
    }

    public void insert(int i, Key key) {

        n++;
        pq[n] = i;
        qp[i] = n;
        keys[i] = key;

        swim(n);
    }

    public int delMin() {

        int min = pq[1];

        exch(1, n);
        n--;

        sink(1);
        qp[min] = -1;
        keys[min] = null;

        return min;
    }

    public void decreaseKey(int i, Key key) {

        keys[i] = key;
        swim(qp[i]);
    }

    private boolean greater(int i, int j) {
        return keys[pq[i]].compareTo(keys[pq[j]]) > 0;
    }

    private void exch(int i, int j) {

        int temp = pq[i];
        pq[i] = pq[j];
        pq[j] = temp;

        qp[pq[i]] = i;
        qp[pq[j]] = j;
    }

    private void swim(int k) {

        while (k > 1 && greater(k / 2, k)) {

            exch(k, k / 2);

            k = k / 2;
        }
    }

    private void sink(int k) {

        while (2 * k <= n) {

            int j = 2 * k;

            if (j < n && greater(j, j + 1))
                j++;

            if (!greater(k, j))
                break;

            exch(k, j);

            k = j;
        }
    }
}
