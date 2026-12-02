package com.cipher.project.service;

import org.springframework.stereotype.Service;

/**
 * Vigenère Cipher – encrypt / decrypt.
 *
 * Rules:
 *   • Key must consist of ASCII letters only (case-insensitive).
 *   • Upper-case letters in the plaintext remain upper-case; lower-case remain lower.
 *   • Non-alphabetic characters are passed through unchanged and do NOT advance the
 *     key index (key is applied only to alphabetic characters).
 */
@Service
public class VigenereCipher {

    /**
     * Encrypt {@code plaintext} using the Vigenère cipher with {@code key}.
     *
     * @param plaintext  text to encrypt
     * @param key        the keyword (letters only, any case)
     * @return           encrypted text
     */
    public String encrypt(String plaintext, String key) {
        validate(plaintext, key);
        return transform(plaintext, key.toUpperCase(), false);
    }

    /**
     * Decrypt {@code ciphertext} using the Vigenère cipher with {@code key}.
     *
     * @param ciphertext encrypted text
     * @param key        the keyword used during encryption
     * @return           decrypted text
     */
    public String decrypt(String ciphertext, String key) {
        validate(ciphertext, key);
        return transform(ciphertext, key.toUpperCase(), true);
    }

    // ─── private helpers ─────────────────────────────────────────────────────

    private String transform(String text, String key, boolean decrypt) {
        StringBuilder sb = new StringBuilder(text.length());
        int keyLen = key.length();
        int keyIdx = 0;

        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = key.charAt(keyIdx % keyLen) - 'A';
                if (decrypt) shift = (26 - shift) % 26;

                if (Character.isUpperCase(c)) {
                    sb.append((char) ('A' + (c - 'A' + shift) % 26));
                } else {
                    sb.append((char) ('a' + (c - 'a' + shift) % 26));
                }
                keyIdx++;
            } else {
                sb.append(c);   // non-alpha: pass through, don't advance key index
            }
        }
        return sb.toString();
    }

    private void validate(String text, String key) {
        if (text == null) throw new IllegalArgumentException("Text must not be null");
        if (key == null || key.isBlank()) throw new IllegalArgumentException("Key must not be blank");
        if (!key.matches("[a-zA-Z]+")) throw new IllegalArgumentException("Key must contain only letters");
    }
}
