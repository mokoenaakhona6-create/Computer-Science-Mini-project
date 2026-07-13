package acsse.csc3a.path_finding;

public class MinHeap {
    private PathState[] items = new PathState[16];
    private int size;

    public void offer(PathState state) {
        ensureCapacity(size + 1);
        items[size] = state;
        siftUp(size);
        size++;
    }

    public PathState poll() {
        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty.");
        }

        PathState root = items[0];
        PathState last = items[size - 1];
        items[size - 1] = null;
        size--;
        if (!isEmpty()) {
            items[0] = last;
            siftDown(0);
        }
        return root;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (items[parent].compareTo(items[index]) <= 0) {
                break;
            }
            swap(parent, index);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = (index * 2) + 1;
            int right = left + 1;
            int smallest = index;

            if (left < size && items[left].compareTo(items[smallest]) < 0) {
                smallest = left;
            }
            if (right < size && items[right].compareTo(items[smallest]) < 0) {
                smallest = right;
            }
            if (smallest == index) {
                return;
            }

            swap(index, smallest);
            index = smallest;
        }
    }

    private void swap(int first, int second) {
        PathState temp = items[first];
        items[first] = items[second];
        items[second] = temp;
    }

    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity <= items.length) {
            return;
        }

        PathState[] resized = new PathState[items.length * 2];
        for (int index = 0; index < size; index++) {
            resized[index] = items[index];
        }
        items = resized;
    }
}
