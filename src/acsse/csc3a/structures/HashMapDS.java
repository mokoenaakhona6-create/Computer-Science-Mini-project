package acsse.csc3a.structures;

public class HashMapDS<K, V> implements SimpleMap<K, V> {
    private static final int DEFAULT_CAPACITY = 31;
    private static final double LOAD_FACTOR = 0.75;

    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public HashMapDS() {
        buckets = (Entry<K, V>[]) new Entry[DEFAULT_CAPACITY];
        size = 0;
    }

    @Override
    public void put(K key, V value) {
        if ((size + 1.0) / buckets.length > LOAD_FACTOR) {
            resize();
        }

        int bucketIndex = bucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[bucketIndex];

        while (current != null) {
            if (equalsKey(current.key, key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }

        buckets[bucketIndex] = new Entry<>(key, value, buckets[bucketIndex]);
        size++;
    }

    @Override
    public V get(K key) {
        Entry<K, V> current = buckets[bucketIndex(key, buckets.length)];
        while (current != null) {
            if (equalsKey(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    @Override
    public boolean containsKey(K key) {
        return get(key) != null;
    }

    @Override
    public V remove(K key) {
        int bucketIndex = bucketIndex(key, buckets.length);
        Entry<K, V> current = buckets[bucketIndex];
        Entry<K, V> previous = null;

        while (current != null) {
            if (equalsKey(current.key, key)) {
                if (previous == null) {
                    buckets[bucketIndex] = current.next;
                } else {
                    previous.next = current.next;
                }
                size--;
                return current.value;
            }
            previous = current;
            current = current.next;
        }
        return null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public SimpleList<K> keys() {
        SimpleList<K> keys = new ArrayListDS<>();
        for (int bucket = 0; bucket < buckets.length; bucket++) {
            Entry<K, V> current = buckets[bucket];
            while (current != null) {
                keys.add(current.key);
                current = current.next;
            }
        }
        return keys;
    }

    private void resize() {
        Entry<K, V>[] previousBuckets = buckets;
        buckets = createBucketArray((previousBuckets.length * 2) + 1);
        size = 0;

        for (int bucket = 0; bucket < previousBuckets.length; bucket++) {
            Entry<K, V> current = previousBuckets[bucket];
            while (current != null) {
                put(current.key, current.value);
                current = current.next;
            }
        }
    }

    @SuppressWarnings("unchecked")
    private Entry<K, V>[] createBucketArray(int capacity) {
        return (Entry<K, V>[]) new Entry[capacity];
    }

    private int bucketIndex(K key, int capacity) {
        int hash = key == null ? 0 : key.hashCode();
        hash = hash < 0 ? -hash : hash;
        return hash % capacity;
    }

    private boolean equalsKey(K first, K second) {
        if (first == null) {
            return second == null;
        }
        return first.equals(second);
    }

    private static class Entry<K, V> {
        private final K key;
        private V value;
        private Entry<K, V> next;

        private Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }
}
