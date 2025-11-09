import java.io.FileInputStream;
import java.io.IOException;
// Removed unused imports for dynamic scanning (DirectoryStream, Path, etc.)
import java.util.ArrayList;
import java.util.Arrays; // Added for List conversion
import java.util.Collections;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * This is the main entry point (main) for the project.
 * FINAL WORKING VERSION:
 * 1. Uses a hard-coded list of the 9 novels (as requested).
 * 2. Automatically detects the language (TR/EN) of each file.
 * 3. Calls NGramCalculator with the correct language setting.
 */
public class Runner {

    private static final String NOVEL_DIRECTORY = "Novel-Samples/";

    // Language constants
    private static final Locale TURKISH_LOCALE = new Locale("tr", "TR");
    private static final Locale ENGLISH_LOCALE = Locale.ENGLISH;

    // Turkish-specific characters (if we see these, the language is Turkish)
    private static final String TURKISH_CHARS = "ğĞıİşŞöÖüÜçÇ";

    // HARD-CODED list of the 9 novels
    private static final String[] NOVEL_FILES_ARRAY = {
            "BİLİM İŞ BAŞINDA.txt",
            "DEĞİŞİM.txt",
            "grimms-fairy-tales_1.txt",
            "grimms-fairy-tales_2.txt",
            "grimms-fairy-tales_3.txt",
            "grimms-fairy-tales_4.txt",
            "grimms-fairy-tales_5.txt",
            "grimms-fairy-tales_6.txt",
            "grimms-fairy-tales_7.txt"
    };

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        NGramCalculator calculator = new NGramCalculator();

        // 1. Convert the hard-coded array to a List
        List<String> novelFiles = new ArrayList<>(Arrays.asList(NOVEL_FILES_ARRAY));
        Collections.sort(novelFiles); // Sort the list alphabetically

        System.out.println(novelFiles.size() + " novels found in list.");

        // 2. Run the menu with this static list
        runMenu(scanner, calculator, novelFiles);

        scanner.close();
        System.out.println("Program terminated.");
    }

    /**
     * Presents an interactive menu to the user.
     */
    private static void runMenu(Scanner scanner, NGramCalculator calculator, List<String> novelFiles) {
        while (true) {
            displayMenu(novelFiles); // Send the list
            int choice = getUserChoice(scanner);
            int novelCount = novelFiles.size();

            if (choice == 0) {
                break; // 0. Exit
            } else if (choice == 99) {
                System.out.println("Analyzing all novels in sequence...");
                runAllNovels(calculator, novelFiles); // Send the list
            } else if (choice > 0 && choice <= novelCount) {
                // Get the selected file and path
                String selectedFile = novelFiles.get(choice - 1); // Get from list
                String filePath = NOVEL_DIRECTORY + selectedFile;

                // LANGUAGE DETECTION (AUTOMATIC)
                Locale localeToUse = detectLocale(filePath);

                // Call the calculator with the CORRECT LOCALE
                calculator.analyze(filePath, localeToUse);
            } else {
                System.out.println("Invalid choice. Please enter a number from the list.");
            }
        }
    }

    /**
     * Runs all novels in sequence to make reporting easier.
     */
    private static void runAllNovels(NGramCalculator calculator, List<String> novelFiles) {
        for (String novelFile : novelFiles) {
            String filePath = NOVEL_DIRECTORY + novelFile;

            // LANGUAGE DETECTION (AUTOMATIC)
            Locale localeToUse = detectLocale(filePath);

            // Call the calculator with the CORRECT LOCALE
            calculator.analyze(filePath, localeToUse);
        }
    }

    /**
     * AUTOMATIC LANGUAGE DETECTION:
     * Looks at the first 4KB of a file.
     * If it finds 'ğ', 'ı', 'ş' etc., it assumes Turkish, otherwise English.
     */
    private static Locale detectLocale(String filePath) {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            // Read the first 4096 bytes (4KB) of the file
            byte[] buffer = new byte[4096];
            int bytesRead = fis.read(buffer);

            if (bytesRead > 0) {
                // Convert the file to a string as Cp1254 (Turkish compatible)
                String chunk = new String(buffer, 0, bytesRead, "Cp1254");

                // Search for a Turkish-specific character inside
                for (char c : TURKISH_CHARS.toCharArray()) {
                    if (chunk.indexOf(c) != -1) {
                        // Found! This file is Turkish.
                        return TURKISH_LOCALE;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file for language detection: " + e.getMessage());
            // If there's an error, use English as default
            return ENGLISH_LOCALE;
        }

        // No Turkish characters were found. This file is English.
        return ENGLISH_LOCALE;
    }

    /*
     * DYNAMIC FILE LOADING METHOD (loadNovelsFromDirectory) WAS REMOVED
     * as requested, to revert to the hard-coded 9-novel list.
     */

    /**
     * Prints the menu to the console based on the list.
     */
    private static void displayMenu(List<String> novelFiles) {
        System.out.println("--- N-Gram Analysis Program ---");
        System.out.println("Please select a novel to analyze:");
        for (int i = 0; i < novelFiles.size(); i++) {
            // (i + 1) -> 1. FileName.txt
            System.out.println((i + 1) + ". " + novelFiles.get(i));
        }
        System.out.println("--------------------------------");
        System.out.println("99. RUN ALL (For Report)");
        System.out.println("0. Exit");
        System.out.print("Your choice (0-" + novelFiles.size() + "): ");
    }

    /**
     * Gets a valid integer from the user.
     */
    private static int getUserChoice(Scanner scanner) {
        try {
            return scanner.nextInt();
        } catch (InputMismatchException e) {
            scanner.nextLine(); // Clear the invalid input (text, etc.)
            return -1; // Mark as an invalid choice
        }
    }
}