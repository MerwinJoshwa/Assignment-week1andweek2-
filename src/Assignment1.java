import java.util.*;
import java.util.concurrent.*;

class AutocompleteSystem {
    class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        Map<String, Integer> queryFrequencies = new HashMap<>();
    }

    private final TrieNode root = new TrieNode();
    private final int MAX_SUGGESTIONS = 10;

    public void updateFrequency(String query) {
        TrieNode curr = root;
        for (char c : query.toCharArray()) {
            curr.children.putIfAbsent(c, new TrieNode());
            curr = curr.children.get(c);
            curr.queryFrequencies.put(query, curr.queryFrequencies.getOrDefault(query, 0) + 1);
        }
    }

    public List<String> search(String prefix) {
        TrieNode curr = root;
        for (char c : prefix.toCharArray()) {
            if (!curr.children.containsKey(c)) return Collections.emptyList();
            curr = curr.children.get(c);
        }

        PriorityQueue<Map.Entry<String, Integer>> minHeap = new PriorityQueue<>(
                Comparator.comparingInt(Map.Entry::getValue)
        );

        for (Map.Entry<String, Integer> entry : curr.queryFrequencies.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > MAX_SUGGESTIONS) minHeap.poll();
        }

        List<String> results = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            results.add(0, minHeap.poll().getKey());
        }
        return results;
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        AutocompleteSystem engine = new AutocompleteSystem();

        engine.updateFrequency("java tutorial");
        engine.updateFrequency("javascript");
        engine.updateFrequency("java download");
        for(int i=0; i<5; i++) engine.updateFrequency("java tutorial");

        System.out.println("Suggestions for 'jav':");
        List<String> suggestions = engine.search("jav");
        for (int i = 0; i < suggestions.size(); i++) {
            System.out.println((i + 1) + ". " + suggestions.get(i));
        }
    }
}
