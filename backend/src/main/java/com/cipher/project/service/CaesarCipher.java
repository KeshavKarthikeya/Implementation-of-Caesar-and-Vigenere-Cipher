package com.cipher.project.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Caesar Cipher – encryption, decryption, and brute-force attack.
 *
 * Implements direct character-level modulo shifts:
 *   Encryption: ch = (char) ((ch - 'A' + key) % 26 + 'A')
 *   Decryption: ch = (char) ((ch - 'A' - key + 26) % 26 + 'A')
 */
@Service
public class CaesarCipher {

    /**
     * Method for Encryption: rotates each uppercase and lowercase character by key.
     * Preserves non-alphabetic characters (spaces, punctuation, digits).
     *
     * @param text plaintext
     * @param key  shift key (1 to 25)
     * @return     encrypted text
     */
    public static String encrypt(String text, int key) {
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }
        if (key < 1 || key > 25) {
            throw new IllegalArgumentException("Shift must be between 1 and 25, got: " + key);
        }
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (Character.isUpperCase(ch)) {
                ch = (char) ((ch - 'A' + key) % 26 + 'A');
            } else if (Character.isLowerCase(ch)) {
                ch = (char) ((ch - 'a' + key) % 26 + 'a');
            }
            result.append(ch);
        }
        return result.toString();
    }

    /**
     * Method for Decryption: shifts each character backwards by key.
     *
     * @param text ciphertext
     * @param key  shift key used for encryption (1 to 25)
     * @return     decrypted plaintext
     */
    public static String decrypt(String text, int key) {
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }
        if (key < 1 || key > 25) {
            throw new IllegalArgumentException("Shift must be between 1 and 25, got: " + key);
        }
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (Character.isUpperCase(ch)) {
                ch = (char) ((ch - 'A' - key + 26) % 26 + 'A');
            } else if (Character.isLowerCase(ch)) {
                ch = (char) ((ch - 'a' - key + 26) % 26 + 'a');
            }
            result.append(ch);
        }
        return result.toString();
    }

    /**
     * Brute Force Attack: tests all 25 possible keys and returns mapped candidates.
     *
     * @param cipherText ciphertext to attack
     * @return           map of key (1..25) to candidate decrypted plaintext
     */
    public static Map<Integer, String> bruteForceAttack(String cipherText) {
        Map<Integer, String> results = new LinkedHashMap<>();
        for (int key = 1; key <= 25; key++) {
            results.put(key, decrypt(cipherText, key));
        }
        return results;
    }

    /**
     * Validates shift parameter to ensure it is in the range [1, 25].
     */
    public void validateShift(int shift) {
        if (shift < 1 || shift > 25) {
            throw new IllegalArgumentException("Shift must be between 1 and 25, got: " + shift);
        }
    }

    /**
     * Interactive console runner matching user specification.
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Plain Text: ");
        String plainText = sc.nextLine();
        System.out.print("Enter Key: ");
        int key = sc.nextInt();

        String encrypted = encrypt(plainText, key);
        System.out.println("Encrypted Text: " + encrypted);

        String decrypted = decrypt(encrypted, key);
        System.out.println("Decrypted Text: " + decrypted);

        System.out.println("\n--- Brute Force Attack (All 25 Keys) ---");
        Map<Integer, String> bf = bruteForceAttack(encrypted);
        for (Map.Entry<Integer, String> entry : bf.entrySet()) {
            System.out.println("Key " + entry.getKey() + ": " + entry.getValue());
        }
        sc.close();
    }
}
