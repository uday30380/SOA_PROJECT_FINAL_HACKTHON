package com.klu.kitchenbatch.dto;

import com.klu.kitchenbatch.model.ApprovalStatus;
import com.klu.kitchenbatch.model.BatchOrderLink;
import java.time.LocalDateTime;

public class BatchApprovalResponse {
    private Long approvalId;
    private Long batchId;
    private Long itemId;
    private String itemName;
    private Integer currentBatchQuantity;
    private Long orderId;
    private Long userId;
    private Integer requestedQuantity;
    private ApprovalStatus approvalStatus;
    private LocalDateTime requestedAt;
    private LocalDateTime reviewedAt;
    private String reviewedBy;

    public static BatchApprovalResponse fromEntity(BatchOrderLink link) {
        BatchApprovalResponse res = new BatchApprovalResponse();
        res.approvalId = link.getId();
        res.batchId = link.getBatch().getBatchId();
        res.itemId = link.getBatch().getItemId();
        res.itemName = link.getBatch().getItemName();
        res.currentBatchQuantity = link.getBatch().getTotalQuantity();
        res.orderId = link.getOrderId();
        res.userId = link.getUserId();
        res.requestedQuantity = link.getQuantity();
        res.approvalStatus = link.getApprovalStatus();
        res.requestedAt = link.getRequestedAt();
        res.reviewedAt = link.getReviewedAt();
        res.reviewedBy = link.getReviewedBy();
        return res;
    }

    public Long getApprovalId() { return approvalId; }
    public Long getBatchId() { return batchId; }
    public Long getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public Integer getCurrentBatchQuantity() { return currentBatchQuantity; }
    public Long getOrderId() { return orderId; }
    public Long getUserId() { return userId; }
    public Integer getRequestedQuantity() { return requestedQuantity; }
    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public String getReviewedBy() { return reviewedBy; }
}
