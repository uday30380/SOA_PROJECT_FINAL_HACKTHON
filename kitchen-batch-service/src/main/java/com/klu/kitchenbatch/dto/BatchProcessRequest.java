package com.klu.kitchenbatch.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class BatchProcessRequest {

    @NotNull(message = "Order ID is required")
    private Long orderId;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotEmpty(message = "Items list cannot be empty")
    @Valid
    private List<BatchItemInput> items;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public List<BatchItemInput> getItems() { return items; }
    public void setItems(List<BatchItemInput> items) { this.items = items; }
}
