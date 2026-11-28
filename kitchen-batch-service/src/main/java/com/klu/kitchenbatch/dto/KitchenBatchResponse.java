package com.klu.kitchenbatch.dto;

import com.klu.kitchenbatch.model.ApprovalStatus;
import com.klu.kitchenbatch.model.BatchStatus;
import com.klu.kitchenbatch.model.KitchenBatch;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class KitchenBatchResponse {
    private Long batchId;
    private Long itemId;
    private String itemName;
    private Integer totalQuantity;
    private Integer pendingApprovalQuantity;
    private BatchStatus status;
    private LocalDateTime windowExpiresAt;
    private LocalDateTime createdAt;
    private List<BatchApprovalResponse> linkedOrders;

    public static KitchenBatchResponse fromEntity(KitchenBatch batch) {
        KitchenBatchResponse res = new KitchenBatchResponse();
        res.batchId = batch.getBatchId();
        res.itemId = batch.getItemId();
        res.itemName = batch.getItemName();
        res.totalQuantity = batch.getTotalQuantity();
        res.pendingApprovalQuantity = batch.getLinks().stream()
                .filter(l -> l.getApprovalStatus() == ApprovalStatus.PENDING_APPROVAL)
                .mapToInt(l -> l.getQuantity())
                .sum();
        res.status = batch.getStatus();
        res.windowExpiresAt = batch.getWindowExpiresAt();
        res.createdAt = batch.getCreatedAt();
        res.linkedOrders = batch.getLinks().stream()
                .map(BatchApprovalResponse::fromEntity)
                .collect(Collectors.toList());
        return res;
    }

    public Long getBatchId() { return batchId; }
    public Long getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public Integer getPendingApprovalQuantity() { return pendingApprovalQuantity; }
    public BatchStatus getStatus() { return status; }
    public LocalDateTime getWindowExpiresAt() { return windowExpiresAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<BatchApprovalResponse> getLinkedOrders() { return linkedOrders; }
}
