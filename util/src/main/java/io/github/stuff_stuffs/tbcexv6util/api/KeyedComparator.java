package io.github.stuff_stuffs.tbcexv6util.api;

import java.util.List;

public interface KeyedComparator<T0, T1> {
    int compare(T0 obj, T1 key);

    static <T0, T1> int find(T1 key, List<T0> list, KeyedComparator<T0, T1> comparator) {
        int low = 0;
        int high = list.size() - 1;

        while (low <= high) {
            int mid = (low + high) >>> 1;
            T0 midVal = list.get(mid);
            int cmp = comparator.compare(midVal, key);

            if (cmp < 0)
                low = mid + 1;
            else if (cmp > 0)
                high = mid - 1;
            else
                return mid;
        }
        return -(low + 1);
    }
}
