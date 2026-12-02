package com.cipher.project.service;

import com.cipher.project.model.ApiResponse.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Caesar Cipher Cryptanalysis:
 *   1. Brute-force: tests all 25 shifts and returns each candidate.
 *   2. Hybrid Crack: combines Linguistic Word Recognition with Chi-Squared (χ²)
 *      goodness-of-fit to reliably break both short and long ciphertexts.
 */
@Service
public class CaesarCracker {

    /** Standard English letter frequency table (Norvig corpus). */
    private static final double[] ENGLISH_FREQ = {
        0.08200, 0.01500, 0.02800, 0.04300, 0.12700, 0.02200, 0.02000, // A-G
        0.06100, 0.07000, 0.00150, 0.00770, 0.04000, 0.02400, 0.06700, // H-N
        0.07500, 0.01900, 0.00100, 0.06000, 0.06300, 0.09100, 0.02800, // O-U
        0.00980, 0.02400, 0.00150, 0.02000, 0.00074                    // V-Z
    };

    private final CaesarCipher caesar;
    private final Set<String> vocabulary = new HashSet<>();

    @Autowired
    public CaesarCracker(CaesarCipher caesar) {
        this.caesar = caesar;
        loadDictionary();
    }

    private void loadDictionary() {
        // High-frequency core English vocabulary
        List<String> coreWords = List.of(
            "THE", "QUICK", "BROWN", "FOX", "JUMPS", "OVER", "LAZY", "DOG",
            "HELLO", "WORLD", "THIS", "THAT", "WITH", "HAVE", "FROM", "THEY",
            "WILL", "WHAT", "WHEN", "MAKE", "TIME", "MORE", "SOME", "INTO",
            "GOOD", "COULD", "PEOPLE", "OTHER", "THAN", "FIRST", "WORDS", "JUST",
            "WHERE", "MOST", "KNOW", "TAKE", "WORK", "MEET", "TONIGHT", "ATTACK",
            "CIPHER", "CRYPTO", "CRYPTOGRAPHY", "COMPUTER", "SECURITY", "SYSTEM",
            "SECRET", "PROJECT", "ALGORITHM", "KEY", "CAT", "DOG", "DAY", "MAN"
        );
        vocabulary.addAll(coreWords);

        // Extended dictionary from resources
        try (InputStream is = getClass().getResourceAsStream("/vigenere_dictionary.txt")) {
            if (is != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String word = line.trim().toUpperCase();
                        if (!word.isEmpty()) {
                            vocabulary.add(word);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Calculates proportion of text that forms valid English words.
     */
    public double calculateWordCoverage(String text) {
        String[] tokens = text.split("[^a-zA-Z]+");
        int totalTokenChars = 0;
        int matchedChars = 0;

        for (String token : tokens) {
            String upper = token.toUpperCase();
            if (upper.length() >= 2) {
                totalTokenChars += upper.length();
                if (vocabulary.contains(upper)) {
                    matchedChars += upper.length();
                }
            }
        }

        if (totalTokenChars > 0 && ((double) matchedChars / totalTokenChars) >= 0.30) {
            return (double) matchedChars / totalTokenChars;
        }

        // Substring check for unspaced texts (e.g. "FUBSWRJUDSKB")
        String letters = text.replaceAll("[^a-zA-Z]", "").toUpperCase();
        int n = letters.length();
        if (n < 2) return 0.0;
        if (vocabulary.contains(letters)) return 1.0;

        boolean[] matched = new boolean[n];
        for (int len = Math.min(12, n); len >= 3; len--) {
            for (int i = 0; i <= n - len; i++) {
                String sub = letters.substring(i, i + len);
                if (vocabulary.contains(sub)) {
                    for (int j = i; j < i + len; j++) matched[j] = true;
                }
            }
        }
        int count = 0;
        for (boolean m : matched) if (m) count++;
        return (double) count / n;
    }

    /**
     * Build a brute-force table: decrypt with every shift from 1 to 25.
     * Evaluates candidates using both linguistic word coverage and Chi-Squared.
     *
     * @param ciphertext the text to analyse
     * @return           a list of all 25 rows with the true best match flagged
     */
    public BruteForceResult bruteForce(String ciphertext) {
        double bestCompositeScore = -Double.MAX_VALUE;
        int bestShift = 1;

        List<BruteForceRow> rows = new ArrayList<>(25);

        for (int shift = 1; shift <= 25; shift++) {
            String candidate = caesar.decrypt(ciphertext, shift);
            double cov = calculateWordCoverage(candidate);
            double chi = chiSquared(candidate);

            // Composite scoring: word recognition takes priority over raw unigram frequency
            double score = (cov * 1000.0) - chi;
            if (score > bestCompositeScore) {
                bestCompositeScore = score;
                bestShift = shift;
            }
            rows.add(new BruteForceRow(shift, candidate, Math.round(chi * 100.0) / 100.0, false));
        }

        // Mark the best row
        int best = bestShift;
        rows = rows.stream()
                   .map(r -> new BruteForceRow(r.shift(), r.text(), r.chiSquared(),
                                               r.shift() == best))
                   .toList();

        String bestText = caesar.decrypt(ciphertext, bestShift);
        return new BruteForceResult(rows, bestShift, bestText);
    }

    /**
     * Crack the ciphertext: return the best shift and decrypted text.
     *
     * @param ciphertext the text to crack
     * @return           the crack result
     */
    public CaesarCrackResult crack(String ciphertext) {
        BruteForceResult bf = bruteForce(ciphertext);
        BruteForceRow best = bf.rows().stream()
                               .filter(BruteForceRow::bestMatch)
                               .findFirst()
                               .orElseThrow();
        return new CaesarCrackResult(best.shift(), best.text(), best.chiSquared(), bf.rows());
    }

    /**
     * Chi-squared statistic measuring how closely the letter frequency of
     * {@code text} matches standard English. Lower = better.
     */
    public double chiSquared(String text) {
        int[] counts = new int[26];
        int total = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                counts[Character.toUpperCase(c) - 'A']++;
                total++;
            }
        }
        if (total == 0) return Double.MAX_VALUE;
        double chi = 0.0;
        for (int i = 0; i < 26; i++) {
            double expected = ENGLISH_FREQ[i] * total;
            double diff = counts[i] - expected;
            chi += (diff * diff) / expected;
        }
        return chi;
    }

    /** Expose English frequencies for other services. */
    public static double[] englishFrequencies() { return ENGLISH_FREQ.clone(); }
}
