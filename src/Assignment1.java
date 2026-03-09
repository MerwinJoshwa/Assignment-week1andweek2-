import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    long timestamp; // in minutes for simplicity
    String account;

    Transaction(int id, int amount, String merchant, long timestamp, String account) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.timestamp = timestamp;
        this.account = account;
    }
}

class FraudDetector {
    private List<Transaction> history = new ArrayList<>();

    public void addTransaction(Transaction t) {
        history.add(t);
    }

    public List<String> findTwoSum(int target) {
        Map<Integer, Integer> complements = new HashMap<>();
        List<String> pairs = new ArrayList<>();

        for (Transaction t : history) {
            int complement = target - t.amount;
            if (complements.containsKey(complement)) {
                pairs.add("(id:" + complements.get(complement) + ", id:" + t.id + ")");
            }
            complements.put(t.amount, t.id);
        }
        return pairs;
    }

    public List<String> detectDuplicates() {
        Map<String, List<String>> merchantAmountMap = new HashMap<>();
        List<String> duplicates = new ArrayList<>();

        for (Transaction t : history) {
            String key = t.merchant + "_" + t.amount;
            merchantAmountMap.computeIfAbsent(key, k -> new ArrayList<>()).add(t.account);
        }

        for (Map.Entry<String, List<String>> entry : merchantAmountMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                duplicates.add("Merchant/Amount: " + entry.getKey() + " Accounts: " + entry.getValue());
            }
        }
        return duplicates;
    }

    public List<List<Integer>> findKSum(int k, int target) {
        history.sort(Comparator.comparingInt(t -> t.amount));
        return kSumHelper(0, k, target);
    }

    private List<List<Integer>> kSumHelper(int start, int k, int target) {
        List<List<Integer>> res = new ArrayList<>();
        if (start == history.size()) return res;

        if (k == 2) {
            int left = start, right = history.size() - 1;
            while (left < right) {
                int sum = history.get(left).amount + history.get(right).amount;
                if (sum == target) {
                    res.add(new ArrayList<>(Arrays.asList(history.get(left).id, history.get(right).id)));
                    while (left < right && history.get(left).amount == history.get(left + 1).amount) left++;
                    while (left < right && history.get(right).amount == history.get(right - 1).amount) right--;
                    left++; right--;
                } else if (sum < target) left++;
                else right--;
            }
        } else {
            for (int i = start; i < history.size() - k + 1; i++) {
                List<List<Integer>> temp = kSumHelper(i + 1, k - 1, target - history.get(i).amount);
                for (List<Integer> t : temp) {
                    t.add(0, history.get(i).id);
                    res.add(t);
                }
                while (i < history.size() - 1 && history.get(i).amount == history.get(i + 1).amount) i++;
            }
        }
        return res;
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        FraudDetector detector = new FraudDetector();
        detector.addTransaction(new Transaction(1, 500, "Store A", 600, "acc1"));
        detector.addTransaction(new Transaction(2, 300, "Store B", 615, "acc2"));
        detector.addTransaction(new Transaction(3, 200, "Store C", 630, "acc3"));
        detector.addTransaction(new Transaction(4, 500, "Store A", 645, "acc4"));

        System.out.println("Two Sum (500): " + detector.findTwoSum(500));
        System.out.println("Duplicates: " + detector.detectDuplicates());
        System.out.println("3-Sum (1000): " + detector.findKSum(3, 1000));
    }
}
