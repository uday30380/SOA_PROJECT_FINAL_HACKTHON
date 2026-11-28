package com.klu.kitchenbatch.service;

import com.klu.kitchenbatch.dto.BatchApprovalResponse;
import com.klu.kitchenbatch.dto.BatchProcessRequest;
import com.klu.kitchenbatch.dto.KitchenBatchResponse;
import com.klu.kitchenbatch.dto.UpdateBatchStatusRequest;

import java.util.List;

public interface KitchenBatchService {
    List<KitchenBatchResponse> processOrderForBatching(BatchProcessRequest request);
    List<KitchenBatchResponse> getActiveBatches();
    List<KitchenBatchResponse> getAllBatches();
    List<BatchApprovalResponse> getPendingApprovals();
    KitchenBatchResponse approveBatchMerge(Long approvalId, String reviewedBy);
    KitchenBatchResponse rejectBatchMerge(Long approvalId, String reviewedBy);
    KitchenBatchResponse updateBatchStatus(Long batchId, UpdateBatchStatusRequest request);
}
