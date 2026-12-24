/** Stable merge sort using a reusable temporary array for each sort. */
final class MergeSort {
    interface Order<T> { int compare(T a, T b); }
    static <T> void sort(T[] a, Order<T> order) {
        if (a.length < 2) return;
        sort(a, a.clone(), 0, a.length, order);
    }
    private static <T> void sort(T[] a, T[] temp, int lo, int hi, Order<T> order) {
        if (hi - lo < 2) return;
        int mid = (lo + hi) / 2;
        sort(a, temp, lo, mid, order); sort(a, temp, mid, hi, order);
        if (order.compare(a[mid - 1], a[mid]) <= 0) return;
        int i = lo, j = mid, k = lo;
        while (i < mid && j < hi) temp[k++] = order.compare(a[i], a[j]) <= 0 ? a[i++] : a[j++];
        while (i < mid) temp[k++] = a[i++];
        while (j < hi) temp[k++] = a[j++];
        System.arraycopy(temp, lo, a, lo, hi - lo);
    }
}
