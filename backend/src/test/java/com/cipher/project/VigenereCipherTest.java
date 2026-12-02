package com.cipher.project;

import com.cipher.project.service.VigenereCipher;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link VigenereCipher}.
 */
class VigenereCipherTest {

    private VigenereCipher cipher;

    @BeforeEach
    void setUp() { cipher = new VigenereCipher(); }

    // ── Encrypt ───────────────────────────────────────────────────────────────

    @Test void encrypt_classicExample() {
        // ATTACKATDAWN with key LEMON → LXFOPVEFRNHR
        assertEquals("LXFOPVEFRNHR", cipher.encrypt("ATTACKATDAWN", "LEMON"));
    }

    @Test void encrypt_preservesCase() {
        String lower = cipher.encrypt("hello", "key");
        assertTrue(lower.chars().filter(Character::isLetter).allMatch(Character::isLowerCase));
    }

    @Test void encrypt_preservesSpaces() {
        String result = cipher.encrypt("HELLO WORLD", "KEY");
        assertTrue(result.contains(" "), "Space should be preserved");
    }

    @Test void encrypt_keyIsCaseInsensitive() {
        assertEquals(cipher.encrypt("HELLO", "KEY"), cipher.encrypt("HELLO", "key"));
    }

    @Test void encrypt_nonAlphaDoNotAdvanceKey() {
        // "AB" and "A B" should produce the same ciphertext for alpha chars
        String r1 = cipher.encrypt("AB", "CD").replace(" ", "");
        String r2 = cipher.encrypt("A B", "CD").replaceAll("[^a-zA-Z]", "");
        assertEquals(r1, r2);
    }

    // ── Decrypt ───────────────────────────────────────────────────────────────

    @Test void decrypt_classicExample() {
        assertEquals("ATTACKATDAWN", cipher.decrypt("LXFOPVEFRNHR", "LEMON"));
    }

    @Test void decrypt_isInverseOfEncrypt() {
        String plain = "The Quick Brown Fox! Jumps over the lazy dog.";
        String[] keys = {"SECRET", "CRYPTOGRAPHY", "A", "Z", "KEY"};
        for (String key : keys) {
            assertEquals(plain, cipher.decrypt(cipher.encrypt(plain, key), key),
                         "Round-trip failed for key=" + key);
        }
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test void encrypt_nullTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> cipher.encrypt(null, "key"));
    }

    @Test void encrypt_blankKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> cipher.encrypt("hello", ""));
    }

    @Test void encrypt_numericKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> cipher.encrypt("hello", "key123"));
    }
}
