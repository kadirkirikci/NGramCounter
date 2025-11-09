import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Locale; // This will now come as a parameter

/**
 * This class contains all the core logic for n-gram frequency analysis of a text file.
 * (File reading, cleaning, counting, and printing).
 * It now operates with a 'Locale' (language info) parameter.
 */
public class NGramCalculator {

    /**
     * This is the main entry method for this class.
     * @param filePath The file path of the novel to be analyzed
     * @param locale The language to use (Locale.ENGLISH or new Locale("tr", "TR"))
     */
    public void analyze(String filePath, Locale locale) { // <- PARAMETER ADDED
        System.out.println("===================================");
        System.out.println("Processing: " + filePath);
        System.out.println("Using Language Setting: " + locale.getDisplayName(Locale.ENGLISH)); // Info (Forced English display)

        long startTime = System.currentTimeMillis();

        try {
            // 1. Read File (Cp1254 for Turkish, does not break English)
            String text = new String(Files.readAllBytes(Paths.get(filePath)), "Cp1254");

            // 2. Clean Text (NOW TAKES a 'locale' PARAMETER)
            String[] words = cleanAndTokenize(text, locale);

            if (words.length == 0 || (words.length == 1 && words[0].isEmpty())) {
                System.out.println("File is empty or no readable words were found.");
                return;
            }

            // 3. Calculate N-Grams
            Map<String, Integer> unigrams = countNGrams(words, 1);
            Map<String, Integer> bigrams = countNGrams(words, 2);
            Map<String, Integer> trigrams = countNGrams(words, 3);

            // ... (The rest, 'printTopN' etc., is the same, no changes there) ...

            // 4. Sort and Print Results
            System.out.println("\n--- Top 10 Unigrams (1-grams) ---");
            printTopN(unigrams, 10);

            System.out.println("\n--- Top 10 Bigrams (2-grams) ---");
            printTopN(bigrams, 10);

            System.out.println("\n--- Top 10 Trigrams (3-grams) ---");
            printTopN(trigrams, 10);

            long endTime = System.currentTimeMillis();
            System.out.println("\n-----------------------------------");
            System.out.println("Analyzed a total of " + words.length + " tokens (words).");
            System.out.println("Total Execution Time: " + (endTime - startTime) + " ms");
            System.out.println("===================================\n");

        } catch (IOException e) {
            System.err.println("ERROR: Could not read file! Are you sure the path is correct?");
            System.err.println("Error Message: " + e.getMessage());
        }
    }

    /**
     * Cleans and tokenizes the text, converting to lowercase (BASED ON GIVEN LOCALE).
     * FINAL VERSION (v2.1 Enhanced - Preserves Digits):
     */
    private String[] cleanAndTokenize(String text, Locale locale) { // <- PARAMETER ADDED
        // Locale turkishLocale = new Locale("tr", "TR"); // THIS LINE WAS DELETED

        String cleanedText = text
                .toLowerCase(locale) // <- NOW USES THE PARAMETER

                // STEP 2: 'king’s' -> 'king's'
                // Normalizes inline curly apostrophes to standard straight apostrophe
                .replaceAll("([a-zğüşıöç])['‘’]([a-zğüşıöç])", "$1'$2")

                // STEP 3 (THE RULE):
                // Whitelist: keep letters (TR/EN), straight apostrophe, digits, and space
                .replaceAll("[^a-zğüşıöç'0-9\\s]", " ")

                // STEP 4: Clean up excess whitespace
                .replaceAll("\\s+", " ")
                .trim();

        return cleanedText.split(" ");
    }

    /**
     * Calculates the frequency of n-grams from the given word array FAST.
     */
    private Map<String, Integer> countNGrams(String[] words, int n) {
        Map<String, Integer> nGrams = new HashMap<>();
        for (int i = 0; i < words.length - n + 1; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]);
                if (j < n - 1) sb.append(" ");
            }
            String nGram = sb.toString();
            if (!nGram.trim().isEmpty()) {
                // Uses getOrDefault for efficient map updating
                nGrams.put(nGram, nGrams.getOrDefault(nGram, 0) + 1);
            }
        }
        return nGrams;
    }

    /**
     * Sorts a given Map by VALUE (frequency) in descending order
     * and prints the top 'topN' entries.
     */
    private void printTopN(Map<String, Integer> map, int topN) {
        Map<String, Integer> sortedMap = map.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));

        if (sortedMap.isEmpty()) {
            System.out.println(" (No data found for this n-gram size)");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : sortedMap.entrySet()) {
                // "adet" (count) removed for cleaner English output
                System.out.println(rank + ". " + entry.getKey() + ": " + entry.getValue());
                rank++;
            }
        }
    }
}