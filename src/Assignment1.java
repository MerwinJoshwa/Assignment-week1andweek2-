import java.util.*;

class UsernameManager {
    private HashMap<String, Long> userRegistry = new HashMap<>();
    private HashMap<String, Integer> attempts = new HashMap<>();
    private String mostAttempted = "";
    private int maxCount = 0;

    public UsernameManager() {
        userRegistry.put("merwin", 10001L);
        userRegistry.put("jane_smith",10002L);
    }

    public boolean checkAvailability(String username) {
        int count = attempts.getOrDefault(username, 0) + 1;
        attempts.put(username, count);

        if (count > maxCount) {
            maxCount = count;
            mostAttempted = username;
        }

        return !userRegistry.containsKey(username);
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();
        int suffix = 1;

        while (suggestions.size() < 3) {
            String candidate = username + suffix;
            if (!userRegistry.containsKey(candidate)) {
                suggestions.add(candidate);
            }
            suffix++;
        }
        return suggestions;
    }

    public String getMostAttempted() {
        return mostAttempted + " (" + maxCount + " attempts)";
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        UsernameManager manager = new UsernameManager();

        System.out.println("Is 'john_doe' available? " + manager.checkAvailability("john_doe"));
        System.out.println("Is 'jane_smith' available? " + manager.checkAvailability("jane_smith"));

        System.out.println("Suggestions for 'john_doe': " + manager.suggestAlternatives("john_doe"));

        manager.checkAvailability("john_doe"); // Second attempt for john_doe
        System.out.println("Most attempted: " + manager.getMostAttempted());
    }
}
