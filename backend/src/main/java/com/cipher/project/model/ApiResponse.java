package com.cipher.project.model;

import java.util.List;
import java.util.Map;

/**
 * Unified API response wrapper for all cipher endpoints.
 */
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    private ApiResponse() {}

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.message = "OK";
        r.data = data;
        return r;
    }

    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.message = message;
        r.data = null;
        return r;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public T getData() { return data; }

    // ───────── Inner payload types ─────────

    /** Simple text result */
    public record TextResult(String result) {}

    /** One row in the brute-force table */
    public record BruteForceRow(int shift, String text, double chiSquared, boolean bestMatch) {}

    /** Full brute-force result */
    public record BruteForceResult(List<BruteForceRow> rows, int bestShift, String bestText) {}

    /** Caesar crack result */
    public record CaesarCrackResult(int mostLikelyShift, String decryptedText,
                                    double chiSquared, List<BruteForceRow> allShifts) {}

    /** Kasiski / IoC entry */
    public record IoCEntry(int keyLength, double indexOfCoincidence) {}

    /** Vigenere crack result */
    public record VigenereCrackResult(
            String recoveredKey,
            String decryptedText,
            int estimatedKeyLength,
            List<IoCEntry> iocTable,
            List<String> kasiskiMatches,
            Map<Character, Double> frequencyMap,
            String explanation
    ) {}
}
