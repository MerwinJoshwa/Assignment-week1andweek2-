import java.util.*;
import java.util.concurrent.*;

class AnalyticsSystem {
    private ConcurrentHashMap<String, Integer> pageViews = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Set<String>> uniqueVisitors = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Integer> sources = new ConcurrentHashMap<>();
    private int totalEvents = 0;

    public void processEvent(String url, String userId, String source) {
        pageViews.merge(url, 1, Integer::sum);

        uniqueVisitors.computeIfAbsent(url, k -> ConcurrentHashMap.newKeySet()).add(userId);
        sources.merge(source, 1, Integer::sum);
        totalEvents++;
    }

    public void getDashboard() {
        System.out.println("--- REAL-TIME DASHBOARD (Updated every 5s) ---");

        PriorityQueue<Map.Entry<String, Integer>> topPages = new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            topPages.offer(entry);
            if (topPages.size() > 10) topPages.poll();
        }

        List<Map.Entry<String, Integer>> sortedTop = new ArrayList<>(topPages);
        sortedTop.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        System.out.println("Top Pages:");
        for (Map.Entry<String, Integer> entry : sortedTop) {
            int uniques = uniqueVisitors.get(entry.getKey()).size();
            System.out.printf("1. %s - %d views (%d unique)\n", entry.getKey(), entry.getValue(), uniques);
        }

        System.out.println("\nTraffic Sources:");
        for (Map.Entry<String, Integer> entry : sources.entrySet()) {
            double percent = (entry.getValue() * 100.0) / totalEvents;
            System.out.printf("%s: %.1f%%\n", entry.getKey(), percent);
        }
    }
}

public class Assignment1{
    public static void main(String[] args) {
        AnalyticsSystem dashboard = new AnalyticsSystem();

        dashboard.processEvent("/news/breaking", "user1", "google");
        dashboard.processEvent("/news/breaking", "user2", "facebook");
        dashboard.processEvent("/sports/championship", "user3", "google");
        dashboard.processEvent("/news/breaking", "user1", "direct"); // Unique check

        dashboard.getDashboard();
    }
}
