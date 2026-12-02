package com.cipher.project;

import com.cipher.project.model.ApiResponse.*;
import com.cipher.project.service.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CaesarCracker}.
 */
class CaesarCrackerTest {

    private CaesarCracker cracker;
    private CaesarCipher  cipher;

    @BeforeEach
    void setUp() {
        cipher  = new CaesarCipher();
        cracker = new CaesarCracker(cipher);
    }

    @Test void bruteForce_returns25Rows() {
        BruteForceResult result = cracker.bruteForce("KHOOR ZRUOG");
        assertEquals(25, result.rows().size());
    }

    @Test void bruteForce_exactlyOneBestMatch() {
        BruteForceResult result = cracker.bruteForce("KHOOR ZRUOG");
        long bestCount = result.rows().stream().filter(BruteForceRow::bestMatch).count();
        assertEquals(1, bestCount);
    }

    @Test void crack_findsCorrectShift() {
        // Encrypt a known English text with shift 13 and verify cracker finds it
        String plain  = "The quick brown fox jumps over the lazy dog";
        String cipher = this.cipher.encrypt(plain, 13);
        CaesarCrackResult result = cracker.crack(cipher);
        assertEquals(13, result.mostLikelyShift(),
                     "Cracker should identify shift 13 from a pangram");
    }

    @Test void crack_recoveredTextMatchesPlain() {
        String plain  = "The quick brown fox jumps over the lazy dog";
        String ctext  = cipher.encrypt(plain, 7);
        CaesarCrackResult result = cracker.crack(ctext);
        assertEquals(plain, result.decryptedText());
    }

    @Test void crack_blankTextDoesNotCrash() {
        // Blank / whitespace-only text: brute-force still runs (no alpha = high chi for all shifts)
        // Just verify it returns a result without throwing
        BruteForceResult result = cracker.bruteForce("   ");
        assertEquals(25, result.rows().size());
    }

    @Test void chiSquared_perfectEnglishIsLow() {
        // A pangram repeated many times gives a stable frequency distribution.
        // Chi-squared vs English frequencies should be much lower for correct text
        // than for a wrong shift. We use a large sample (500+ letters).
        String english = "the quick brown fox jumps over the lazy dog ".repeat(50);
        double chiCorrect = cracker.chiSquared(english);
        // Shift by 13 (ROT13) – chi-squared should be much higher
        String shifted = cipher.encrypt(english, 13);
        double chiWrong = cracker.chiSquared(shifted);
        assertTrue(chiCorrect < chiWrong,
                "Chi-squared for correct English (" + chiCorrect +
                ") should be less than for shifted text (" + chiWrong + ")");
    }
}
