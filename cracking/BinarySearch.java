void main() {
    assert rank(3, new int[]{0, 1, 2, 3, 4, 5, 6}) == 3;           // middle
    assert rank(0, new int[]{0, 1, 2, 3}) == 0;                    // first
    assert rank(3, new int[]{0, 1, 2, 3}) == 3;                    // last
    assert rank(5, new int[]{5}) == 0;                             // single element
    assert rank(-2, new int[]{0, 1, 2}) == -1;                     // below range
    assert rank(9, new int[]{0, 1, 2}) == -1;                      // above range
    assert rank(3, new int[]{0, 2, 4}) == -1;                      // gap in middle
    assert rank(1, new int[]{}) == -1;                             // empty
    assert rank(-4, new int[]{-10, -8, -6, -5, -4, -3}) == 4;      // negatives
    assert rank(-4, new int[]{-10, -8, -6, -5, -4, -3, 2, 5, 10}) == 4;
    assert rank(5, new int[]{-10, -8, -6, -5, -4, -3, 2, 5, 10}) == 7;

    IO.println("ok");
}

int rank(int key, int[] sortedArray) {
    return rankHelper(key, sortedArray, 0, sortedArray.length - 1);
}

int rankHelper(int key, int[] sortedArray, int lo, int hi) {
    int mid = lo + (hi - lo) / 2;

    if (lo > hi) {
        return -1;
    }

    if (sortedArray[mid] == key) {
        return mid;
    }

    if (sortedArray[mid] > key) {
        return rankHelper(key, sortedArray, lo, mid - 1);
    }

    if (sortedArray[mid] < key) {
        return rankHelper(key, sortedArray, mid + 1, hi);
    }

    // unreachable
    return -1;
}
