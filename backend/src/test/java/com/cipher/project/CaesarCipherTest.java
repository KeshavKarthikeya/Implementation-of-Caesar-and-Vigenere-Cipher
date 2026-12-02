package com.cipher.project;

import com.cipher.project.service.CaesarCipher;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CaesarCipher}.
 */
class CaesarCipherTest {

    private CaesarCipher cipher;

    @BeforeEach
    void setUp() { cipher = new CaesarCipher(); }

    // ── Encrypt ───────────────────────────────────────────────────────────────

    @Test void encrypt_basicShift3() {
        assertEquals("KHOOR", cipher.encrypt("HELLO", 3));
    }

    @Test void encrypt_preservesLowerCase() {
        assertEquals("khoor", cipher.encrypt("hello", 3));
    }

    @Test void encrypt_preservesMixedCase() {
        assertEquals("Khoor", cipher.encrypt("Hello", 3));
    }

    @Test void encrypt_preservesSpacesAndPunctuation() {
        assertEquals("Khoor, Zruog!", cipher.encrypt("Hello, World!", 3));
    }

    @Test void encrypt_wrapAround() {
        assertEquals("ABC", cipher.encrypt("XYZ", 3));
    }

    @Test void encrypt_shift25() {
        assertEquals("GDKKN", cipher.encrypt("HELLO", 25));
    }

    @Test void encrypt_shift1() {
        assertEquals("IFMMP", cipher.encrypt("HELLO", 1));
    }

    // ── Decrypt ───────────────────────────────────────────────────────────────

    @Test void decrypt_basicShift3() {
        assertEquals("HELLO", cipher.decrypt("KHOOR", 3));
    }

    @Test void decrypt_isInverseOfEncrypt() {
        String original = "The quick brown fox!";
        for (int shift = 1; shift <= 25; shift++) {
            assertEquals(original, cipher.decrypt(cipher.encrypt(original, shift), shift),
                         "Round-trip failed for shift=" + shift);
        }
    }

    @Test void decrypt_preservesNonAlpha() {
        assertEquals("Hello, World!", cipher.decrypt("Khoor, Zruog!", 3));
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test void encrypt_nullTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> cipher.encrypt(null, 3));
    }

    @Test void encrypt_shift0Throws() {
        assertThrows(IllegalArgumentException.class, () -> cipher.encrypt("test", 0));
    }

    @Test void encrypt_shift26Throws() {
        assertThrows(IllegalArgumentException.class, () -> cipher.encrypt("test", 26));
    }
}
