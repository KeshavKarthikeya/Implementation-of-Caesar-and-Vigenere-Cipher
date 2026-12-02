package com.cipher.project.controller;

import com.cipher.project.model.*;
import com.cipher.project.model.ApiResponse.*;
import com.cipher.project.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for all Caesar cipher endpoints.
 *
 * POST /api/caesar/encrypt
 * POST /api/caesar/decrypt
 * POST /api/caesar/bruteforce
 * POST /api/caesar/crack
 */
@RestController
@RequestMapping("/api/caesar")
public class CaesarController {

    private final CaesarCipher  caesar;
    private final CaesarCracker cracker;

    @Autowired
    public CaesarController(CaesarCipher caesar, CaesarCracker cracker) {
        this.caesar  = caesar;
        this.cracker = cracker;
    }

    /** POST /api/caesar/encrypt – encrypt plaintext with a shift */
    @PostMapping("/encrypt")
    public ResponseEntity<ApiResponse<TextResult>> encrypt(@Valid @RequestBody CaesarRequest req) {
        String result = caesar.encrypt(req.getText(), req.getShift());
        return ResponseEntity.ok(ApiResponse.success(new TextResult(result)));
    }

    /** POST /api/caesar/decrypt – decrypt ciphertext with a shift */
    @PostMapping("/decrypt")
    public ResponseEntity<ApiResponse<TextResult>> decrypt(@Valid @RequestBody CaesarRequest req) {
        String result = caesar.decrypt(req.getText(), req.getShift());
        return ResponseEntity.ok(ApiResponse.success(new TextResult(result)));
    }

    /** POST /api/caesar/bruteforce – return all 25 decryption candidates */
    @PostMapping("/bruteforce")
    public ResponseEntity<ApiResponse<BruteForceResult>> bruteForce(
            @RequestBody Map<String, String> body) {

        String text = body.get("text");
        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Field 'text' is required"));
        }
        BruteForceResult result = cracker.bruteForce(text);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /** POST /api/caesar/crack – find best shift via chi-squared analysis */
    @PostMapping("/crack")
    public ResponseEntity<ApiResponse<CaesarCrackResult>> crack(
            @RequestBody Map<String, String> body) {

        String text = body.get("text");
        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Field 'text' is required"));
        }
        CaesarCrackResult result = cracker.crack(text);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    /** Global error handler for this controller */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArg(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage()));
    }
}
