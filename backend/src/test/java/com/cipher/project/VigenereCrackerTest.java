package com.cipher.project;

import com.cipher.project.model.ApiResponse.*;
import com.cipher.project.service.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link VigenereCracker}.
 *
 * NOTE: The Kasiski / IoC attack requires sufficient ciphertext length.
 *       Tests use at least 200 characters of English text.
 */
class VigenereCrackerTest {

    private VigenereCracker cracker;
    private VigenereCipher  cipher;

    private static final String LONG_PLAIN =
        ("The art of cryptography has been used for centuries to protect secret messages " +
        "from unauthorized access. The Caesar cipher was used by Julius Caesar himself to " +
        "communicate with his generals. The Vigenere cipher improved upon Caesar by using " +
        "a keyword to create multiple Caesar shifts making frequency analysis much harder. " +
        "Statistical methods such as the index of coincidence and chi squared frequency " +
        "analysis allow cryptanalysts to determine the key length and recover the keyword. " +
        "This project implements and demonstrates all of these classical attacks in detail.").repeat(3);

    @BeforeEach
    void setUp() {
        cipher  = new VigenereCipher();
        cracker = new VigenereCracker(cipher, new CaesarCracker(new CaesarCipher()));
    }

    @Test void crack_recoverKeyAndDecrypt() {
        String key     = "CRYPTO";
        String ctext   = cipher.encrypt(LONG_PLAIN, key);
        VigenereCrackResult result = cracker.crack(ctext);

        assertNotNull(result.recoveredKey(), "Recovered key should not be null");
        assertNotNull(result.decryptedText(), "Decrypted text should not be null");
        assertEquals(key, result.recoveredKey(),
                     "Cracker should recover the key 'CRYPTO'");
    }

    @Test void iocTable_has19Entries() {
        String ctext = cipher.encrypt(LONG_PLAIN, "KEY");
        String letters = ctext.replaceAll("[^a-zA-Z]", "").toUpperCase();
        java.util.List<IoCEntry> table = cracker.computeIoCTable(letters);
        assertEquals(19, table.size(), "IoC table should have entries for key lengths 2..20");
    }

    @Test void kasiskiExamination_returnsMatches() {
        String ctext = cipher.encrypt(LONG_PLAIN.repeat(3), "SECRET");
        String letters = ctext.replaceAll("[^a-zA-Z]", "").toUpperCase();
        java.util.List<String> matches = cracker.kasiskiExamination(letters);
        assertFalse(matches.isEmpty(), "Kasiski should find repeated trigrams");
    }

    @Test void crack_shortTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> cracker.crack("SHORT"));
    }

    @Test void recoverKey_correctKeyLength() {
        String key   = "LEMON";
        String ctext = cipher.encrypt(LONG_PLAIN, key);
        String letters = ctext.replaceAll("[^a-zA-Z]", "").toUpperCase();
        String recovered = cracker.recoverKey(letters, key.length());
        assertEquals(key, recovered, "recoverKey with correct key length should find LEMON");
    }

    @Test void crack_shortUserCiphertext_recoversSecret() {
        String ctext = "LLGHYBUODISPFJQONNETU ";
        VigenereCrackResult result = cracker.crack(ctext);
        assertEquals("SECRET", result.recoveredKey(), "Should recover key SECRET for user's ciphertext");
        assertEquals("THEQUICKBROWNFOXJUMPS ", result.decryptedText(), "Should decrypt to THEQUICKBROWNFOXJUMPS");
        assertEquals(6, result.estimatedKeyLength(), "Key length should be 6");
    }
}
