package acsse.csc3a.structures;

public class ArrayListDS<T> implements SimpleList<T> {
    private static final int DEFAULT_CAPACITY = 8;

    private Object[] items;
    private int size;

    public ArrayListDS() {
        items = new Object[DEFAULT_CAPACITY];
        size = 0;
    }

    @Override
    public void add(T item) {
        ensureCapacity(size + 1);
        items[size] = item;
        size++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(int index) {
        validateIndex(index);
        return (T) items[index];
    }

    @Override
    public void set(int index, T item) {
        validateIndex(index);
        items[index] = item;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T removeAt(int index) {
        validateIndex(index);
        T removed = (T) items[index];
        for (int position = index; position < size - 1; position++) {
            items[position] = items[position + 1];
        }
        items[size - 1] = null;
        size--;
        return removed;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int index = 0; index < size; index++) {
            items[index] = null;
        }
        size = 0;
    }

    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity <= items.length) {
            return;
        }

        int nextCapacity = items.length * 2;
        while (nextCapacity < requiredCapacity) {
            nextCapacity *= 2;
        }

        Object[] resized = new Object[nextCapacity];
        for (int index = 0; index < size; index++) {
            resized[index] = items[index];
        }
        items = resized;
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " outside list size " + size + ".");
        }
    }
}
