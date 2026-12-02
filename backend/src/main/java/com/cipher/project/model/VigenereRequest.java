package com.cipher.project.model;

import jakarta.validation.constraints.*;

/**
 * Request body for Vigenere cipher operations.
 */
public class VigenereRequest {

    @NotBlank(message = "Text must not be blank")
    @Size(max = 10000, message = "Text must not exceed 10000 characters")
    private String text;

    @NotBlank(message = "Key must not be blank")
    @Pattern(regexp = "[a-zA-Z]+", message = "Key must contain only letters")
    @Size(min = 1, max = 50, message = "Key length must be between 1 and 50")
    private String key;

    public VigenereRequest() {}

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
}
