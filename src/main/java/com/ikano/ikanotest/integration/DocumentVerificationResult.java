package com.ikano.ikanotest.integration;

public record DocumentVerificationResult(
        boolean valid,
        String reason) {
}
