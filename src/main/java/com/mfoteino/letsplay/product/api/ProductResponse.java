package com.mfoteino.letsplay.product.api;

public record ProductResponse(String id, String name, String description, Double price, String userId) {
}
