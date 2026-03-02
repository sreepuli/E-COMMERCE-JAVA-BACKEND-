package com.sree.SpringEcom.model.DTO;

public record OrderItemRequest(
    int productId,
    int quantity
) {}
