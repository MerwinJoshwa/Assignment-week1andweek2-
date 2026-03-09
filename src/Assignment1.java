import java.util.*;

class MultiLevelCache {
    // Inner class for LRU Cache logic
    class LRUCache<K, V> extends LinkedHashMap<K, V> {
        private final int capacity;
        private int hits = 0;
        private int misses = 0;

        public LRUCache(int capacity) {
            super(capacity, 0.75f, true);
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }

        public V get(Object key) {
            V value = super.get(key);
            if (value != null) hits++; else misses++;
            return value;
        }

        public double getHitRate() {
            int total = hits + misses;
            return total == 0 ? 0 : (double) hits / total * 100;
        }
    }

    private LRUCache<String, String> l1 = new LRUCache<>(10000); // Memory
    private LRUCache<String, String> l2 = new LRUCache<>(100000); // SSD Simulation
    private Map<String, String> l3 = new HashMap<>(); // Database Simulation

    public MultiLevelCache() {
        l3.put("video_123", "Video Data 123");
        l3.put("video_999", "Video Data 999");
    }

    public String getVideo(String videoId) {
        long start = System.nanoTime();

        // Check L1
        String data = l1.get(videoId);
        if (data != null) {
            logResult("L1 HIT", start);
            return data;
        }

        // Check L2
        data = l2.get(videoId);
        if (data != null) {
            l1.put(videoId, data); // Promote to L1
            logResult("L1 MISS -> L2 HIT (Promoted to L1)", start);
            return data;
        }

        // Check L3 (Database)
        data = l3.get(videoId);
        if (data != null) {
            l2.put(videoId, data); // Add to L2
            logResult("L1 MISS -> L2 MISS -> L3 HIT (Added to L2)", start);
            return data;
        }

        return "Not Found";
    }

    private void logResult(String path, long startTime) {
        double durationMs = (System.nanoTime() - startTime) / 1_000_000.0;
        System.out.printf("%s (%.2fms)\n", path, durationMs);
    }

    public void getStatistics() {
        System.out.println("\n--- Cache Statistics ---");
        System.out.printf("L1 Hit Rate: %.1f%%\n", l1.getHitRate());
        System.out.printf("L2 Hit Rate: %.1f%%\n", l2.getHitRate());
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        MultiLevelCache cache = new MultiLevelCache();

        System.out.println("First Access (video_123):");
        cache.getVideo("video_123");

        System.out.println("\nSecond Access (video_123):");
        cache.getVideo("video_123");

        System.out.println("\nAccessing new video (video_999):");
        cache.getVideo("video_999");

        cache.getStatistics();
    }
}
