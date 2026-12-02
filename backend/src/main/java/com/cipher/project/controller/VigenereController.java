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
 * REST controller for all Vigenère cipher endpoints.
 *
 * POST /api/vigenere/encrypt
 * POST /api/vigenere/decrypt
 * POST /api/vigenere/crack
 */
@RestController
@RequestMapping("/api/vigenere")
public class VigenereController {

    private final VigenereCipher  vigenere;
    private final VigenereCracker cracker;

    @Autowired
    public VigenereController(VigenereCipher vigenere, VigenereCracker cracker) {
        this.vigenere = vigenere;
        this.cracker  = cracker;
    }

    /** POST /api/vigenere/encrypt */
    @PostMapping("/encrypt")
    public ResponseEntity<ApiResponse<TextResult>> encrypt(@Valid @RequestBody VigenereRequest req) {
        String result = vigenere.encrypt(req.getText(), req.getKey());
        return ResponseEntity.ok(ApiResponse.success(new TextResult(result)));
    }

    /** POST /api/vigenere/decrypt */
    @PostMapping("/decrypt")
    public ResponseEntity<ApiResponse<TextResult>> decrypt(@Valid @RequestBody VigenereRequest req) {
        String result = vigenere.decrypt(req.getText(), req.getKey());
        return ResponseEntity.ok(ApiResponse.success(new TextResult(result)));
    }

    /** POST /api/vigenere/crack */
    @PostMapping("/crack")
    public ResponseEntity<ApiResponse<VigenereCrackResult>> crack(
            @RequestBody Map<String, String> body) {

        String text = body.get("text");
        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Field 'text' is required"));
        }
        VigenereCrackResult result = cracker.crack(text);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @ExceptionHandler({IllegalArgumentException.class})
    public ResponseEntity<ApiResponse<Void>> handleIllegalArg(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ApiResponse.error(ex.getMessage()));
    }
}
