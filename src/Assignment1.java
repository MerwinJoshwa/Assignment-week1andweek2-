import java.util.*;

class PlagiarismDetector {
    private Map<String, Set<String>> ngramDatabase = new HashMap<>();
    private Map<String, Integer> docTotalNgrams = new HashMap<>();
    private final int N = 5;

    public void addDocument(String docId, String content) {
        List<String> ngrams = generateNgrams(content);
        docTotalNgrams.put(docId, ngrams.size());

        for (String ngram : ngrams) {
            ngramDatabase.computeIfAbsent(ngram, k -> new HashSet<>()).add(docId);
        }
    }

    public void analyzeDocument(String newDocId, String content) {
        List<String> ngrams = generateNgrams(content);
        Map<String, Integer> matchCounts = new HashMap<>();

        for (String ngram : ngrams) {
            if (ngramDatabase.containsKey(ngram)) {
                for (String existingDocId : ngramDatabase.get(ngram)) {
                    matchCounts.put(existingDocId, matchCounts.getOrDefault(existingDocId, 0) + 1);
                }
            }
        }

        System.out.println("Analysis for: " + newDocId);
        System.out.println("Extracted " + ngrams.size() + " n-grams");

        for (Map.Entry<String, Integer> entry : matchCounts.entrySet()) {
            String otherDocId = entry.getKey();
            int matches = entry.getValue();
            double similarity = (double) matches / ngrams.size() * 100;

            System.out.printf("-> Found %d matches with %s\n", matches, otherDocId);
            System.out.printf("-> Similarity: %.1f%% %s\n",
                    similarity, (similarity > 50 ? "(PLAGIARISM DETECTED)" : (similarity > 10 ? "(SUSPICIOUS)" : "")));
        }
    }

    private List<String> generateNgrams(String text) {
        List<String> ngrams = new ArrayList<>();
        String[] words = text.toLowerCase().replaceAll("[^a-zA-Z ]", "").split("\\s+");

        for (int i = 0; i <= words.length - N; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < N; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }
        return ngrams;
    }
}

public class Assignment1 {
    public static void main(String[] args) {
        PlagiarismDetector detector = new PlagiarismDetector();

        detector.addDocument("essay_089.txt", "The quick brown fox jumps over the lazy dog in the forest.");
        detector.addDocument("essay_092.txt", "Data structures are fundamental for efficient software development and performance.");

        String studentEssay = "Data structures are fundamental for efficient software building and performance.";
        detector.analyzeDocument("student_submission.txt", studentEssay);
    }
}
