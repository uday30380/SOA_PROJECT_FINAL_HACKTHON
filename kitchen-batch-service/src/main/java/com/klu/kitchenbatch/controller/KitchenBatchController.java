package com.klu.kitchenbatch.controller;

import com.klu.kitchenbatch.dto.BatchApprovalResponse;
import com.klu.kitchenbatch.dto.BatchProcessRequest;
import com.klu.kitchenbatch.dto.KitchenBatchResponse;
import com.klu.kitchenbatch.dto.UpdateBatchStatusRequest;
import com.klu.kitchenbatch.service.KitchenBatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kitchen-batches")
public class KitchenBatchController {

    private final KitchenBatchService batchService;

    public KitchenBatchController(KitchenBatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping("/process-order")
    public ResponseEntity<List<KitchenBatchResponse>> processOrder(@Valid @RequestBody BatchProcessRequest request) {
        return new ResponseEntity<>(batchService.processOrderForBatching(request), HttpStatus.CREATED);
    }

    @GetMapping("/active")
    public ResponseEntity<List<KitchenBatchResponse>> getActiveBatches() {
        return ResponseEntity.ok(batchService.getActiveBatches());
    }

    @GetMapping
    public ResponseEntity<List<KitchenBatchResponse>> getAllBatches() {
        return ResponseEntity.ok(batchService.getAllBatches());
    }

    @GetMapping("/pending-approvals")
    public ResponseEntity<List<BatchApprovalResponse>> getPendingApprovals() {
        return ResponseEntity.ok(batchService.getPendingApprovals());
    }

    @PutMapping("/approvals/{approvalId}/approve")
    public ResponseEntity<KitchenBatchResponse> approveMerge(
            @PathVariable Long approvalId,
            @RequestHeader(value = "X-User-Email", required = false) String adminEmail) {
        return ResponseEntity.ok(batchService.approveBatchMerge(approvalId, adminEmail));
    }

    @PutMapping("/approvals/{approvalId}/reject")
    public ResponseEntity<KitchenBatchResponse> rejectMerge(
            @PathVariable Long approvalId,
            @RequestHeader(value = "X-User-Email", required = false) String adminEmail) {
        return ResponseEntity.ok(batchService.rejectBatchMerge(approvalId, adminEmail));
    }

    @PutMapping("/{batchId}/status")
    public ResponseEntity<KitchenBatchResponse> updateBatchStatus(
            @PathVariable Long batchId,
            @Valid @RequestBody UpdateBatchStatusRequest request) {
        return ResponseEntity.ok(batchService.updateBatchStatus(batchId, request));
    }
}
