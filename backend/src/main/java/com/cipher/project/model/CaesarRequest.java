package com.cipher.project.model;

import jakarta.validation.constraints.*;

/**
 * Request body for Caesar cipher operations.
 */
public class CaesarRequest {

    @NotBlank(message = "Text must not be blank")
    @Size(max = 10000, message = "Text must not exceed 10000 characters")
    private String text;

    @Min(value = 1, message = "Shift must be between 1 and 25")
    @Max(value = 25, message = "Shift must be between 1 and 25")
    private int shift;

    public CaesarRequest() {}

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getShift() { return shift; }
    public void setShift(int shift) { this.shift = shift; }
}
