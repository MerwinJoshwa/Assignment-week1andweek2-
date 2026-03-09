import java.util.*;

class DNSCache {
    class DNSEntry {
        String ip;
        long expiryTime;

        DNSEntry(String ip, int ttlSeconds) {
            this.ip = ip;
            this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000L);
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expiryTime;
        }
    }

    private Map<String, DNSEntry> cache = new HashMap<>();
    private int hits = 0;
    private int misses = 0;

    public String resolve(String domain) {
        DNSEntry entry = cache.get(domain);

        if (entry != null && !entry.isExpired()) {
            hits++;
            System.out.print("Cache HIT -> ");
            return entry.ip;
        }

        misses++;
        if (entry != null) cache.remove(domain); // Clean up expired entry

        System.out.print("Cache MISS -> Querying Upstream -> ");
        String resolvedIp = queryUpstreamDNS(domain);

        cache.put(domain, new DNSEntry(resolvedIp, 5));
        return resolvedIp;
    }

    private String queryUpstreamDNS(String domain) {
        return "172.217.14." + (new Random().nextInt(255));
    }

    public void getCacheStats() {
        double total = hits + misses;
        double hitRate = (total == 0) ? 0 : (hits / total) * 100;
        System.out.println("\n--- Stats ---");
        System.out.println("Hit Rate: " + hitRate + "% | Hits: " + hits + " | Misses: " + misses);
    }
}

public class Assignment1 {
    public static void main(String[] args) throws InterruptedException {
        DNSCache dns = new DNSCache();

        System.out.println(dns.resolve("google.com"));

        System.out.println(dns.resolve("google.com"));

        System.out.println("\n...Waiting for TTL to expire...");
        Thread.sleep(6000);

        System.out.println(dns.resolve("google.com"));

        dns.getCacheStats();
    }
}
