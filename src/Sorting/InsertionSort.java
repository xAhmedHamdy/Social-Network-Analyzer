package Sorting;

public class InsertionSort {
    public static <T extends Comparable<T>> void sort(T names[]) {
        int N = names.length;
        for (int i = 1; i < N; i++) {
            T key = names[i];
            int j = i - 1;
            while (j >= 0 && names[j].compareTo(key) > 0) {
                names[j + 1] = names[j];
                j = j - 1;
            }
            names[j + 1] = key;
        }
    }
}