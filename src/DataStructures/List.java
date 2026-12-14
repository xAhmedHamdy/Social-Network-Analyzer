package DataStructures;

import java.util.Iterator;

public class List<T> implements Iterable<T> {

    private T[] items = (T[]) new Object[10];
    private int size = 0;

    public void add(T value) {
        if (size == items.length) {
            resize(items.length * 2);
        }
        items[size++] = value;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return items[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void resize(int newCapacity) {
        T[] copy = (T[]) new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            copy[i] = items[i];
        }
        items = copy;
    }

    @Override
    public String toString() {
        String result = "[";

        for (int i = 0; i < size; i++) {
            result += items[i];

            if (i < size - 1) {
                result += ", ";
            }
        }

        result += "]";
        return result;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int current = 0;

            @Override
            public boolean hasNext() {
                return current < size;
            }

            @Override
            public T next() {
                if (!hasNext())
                    return null;
                return items[current++];
            }
        };
    }
}