package com.klu.kitchenbatch.service.impl;

import com.klu.kitchenbatch.dto.*;
import com.klu.kitchenbatch.exception.ResourceNotFoundException;
import com.klu.kitchenbatch.model.ApprovalStatus;
import com.klu.kitchenbatch.model.BatchOrderLink;
import com.klu.kitchenbatch.model.BatchStatus;
import com.klu.kitchenbatch.model.KitchenBatch;
import com.klu.kitchenbatch.repository.BatchOrderLinkRepository;
import com.klu.kitchenbatch.repository.KitchenBatchRepository;
import com.klu.kitchenbatch.service.KitchenBatchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class KitchenBatchServiceImpl implements KitchenBatchService {

    private static final Logger logger = LoggerFactory.getLogger(KitchenBatchServiceImpl.class);

    private final KitchenBatchRepository batchRepository;
    private final BatchOrderLinkRepository linkRepository;
    private final int batchWindowMinutes;

    public KitchenBatchServiceImpl(
            KitchenBatchRepository batchRepository,
            BatchOrderLinkRepository linkRepository,
            @Value("${batch.window-minutes:2}") int batchWindowMinutes) {
        this.batchRepository = batchRepository;
        this.linkRepository = linkRepository;
        this.batchWindowMinutes = batchWindowMinutes;
    }

    @Override
    public List<KitchenBatchResponse> processOrderForBatching(BatchProcessRequest request) {
        LocalDateTime now = LocalDateTime.now();
        List<BatchStatus> activeStatuses = List.of(BatchStatus.OPEN, BatchStatus.PREPARING);
        List<KitchenBatchResponse> results = new ArrayList<>();

        for (BatchItemInput item : request.getItems()) {
            Optional<KitchenBatch> activeBatchOpt = batchRepository
                    .findFirstByItemIdAndStatusInAndWindowExpiresAtAfterOrderByCreatedAtDesc(
                            item.getItemId(), activeStatuses, now);

            if (activeBatchOpt.isPresent()) {
                // Matching dish arrived within the batching window -> queue for Owner/Admin approval
                KitchenBatch existingBatch = activeBatchOpt.get();
                BatchOrderLink link = new BatchOrderLink();
                link.setOrderId(request.getOrderId());
                link.setUserId(request.getUserId());
                link.setQuantity(item.getQuantity());
                link.setApprovalStatus(ApprovalStatus.PENDING_APPROVAL);
                existingBatch.addLink(link);

                KitchenBatch saved = batchRepository.save(existingBatch);
                logger.info("Batch merge candidate detected for '{}' (Order #{} qty {}). Queued for Admin approval on Batch #{}.",
                        item.getItemName(), request.getOrderId(), item.getQuantity(), saved.getBatchId());
                results.add(KitchenBatchResponse.fromEntity(saved));
            } else {
                // No active batch in window -> start a new KitchenBatch automatically
                KitchenBatch newBatch = createFreshBatch(
                        item.getItemId(), item.getItemName(), item.getQuantity(),
                        request.getOrderId(), request.getUserId(), now);
                results.add(KitchenBatchResponse.fromEntity(newBatch));
            }
        }
        return results;
    }

    private KitchenBatch createFreshBatch(Long itemId, String itemName, Integer quantity,
                                          Long orderId, Long userId, LocalDateTime now) {
        KitchenBatch batch = new KitchenBatch();
        batch.setItemId(itemId);
        batch.setItemName(itemName);
        batch.setTotalQuantity(quantity);
        batch.setStatus(BatchStatus.OPEN);
        batch.setWindowExpiresAt(now.plusMinutes(batchWindowMinutes));

        BatchOrderLink link = new BatchOrderLink();
        link.setOrderId(orderId);
        link.setUserId(userId);
        link.setQuantity(quantity);
        link.setApprovalStatus(ApprovalStatus.AUTO_ADDED);
        batch.addLink(link);

        KitchenBatch saved = batchRepository.save(batch);
        logger.info("Created new Kitchen Batch #{} for '{}' (qty {}, window {} min).",
                saved.getBatchId(), itemName, quantity, batchWindowMinutes);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<KitchenBatchResponse> getActiveBatches() {
        return batchRepository.findByStatusInOrderByCreatedAtAsc(List.of(BatchStatus.OPEN, BatchStatus.PREPARING))
                .stream()
                .map(KitchenBatchResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<KitchenBatchResponse> getAllBatches() {
        return batchRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(KitchenBatchResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BatchApprovalResponse> getPendingApprovals() {
        return linkRepository.findByApprovalStatusOrderByRequestedAtAsc(ApprovalStatus.PENDING_APPROVAL)
                .stream()
                .map(BatchApprovalResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public KitchenBatchResponse approveBatchMerge(Long approvalId, String reviewedBy) {
        BatchOrderLink link = linkRepository.findById(approvalId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch approval request not found with id: " + approvalId));

        if (link.getApprovalStatus() != ApprovalStatus.PENDING_APPROVAL) {
            throw new IllegalArgumentException("Approval request #" + approvalId + " has already been processed (" + link.getApprovalStatus() + ")");
        }

        KitchenBatch batch = link.getBatch();
        if (batch.getStatus() == BatchStatus.COMPLETED) {
            throw new IllegalArgumentException("Cannot merge into Batch #" + batch.getBatchId() + " because it is already COMPLETED");
        }

        link.setApprovalStatus(ApprovalStatus.APPROVED);
        link.setReviewedAt(LocalDateTime.now());
        link.setReviewedBy(reviewedBy != null ? reviewedBy : "ADMIN");

        batch.setTotalQuantity(batch.getTotalQuantity() + link.getQuantity());
        KitchenBatch updated = batchRepository.save(batch);

        logger.info("Admin '{}' APPROVED merge #{} (+{} {}). Batch #{} total quantity is now {}.",
                link.getReviewedBy(), approvalId, link.getQuantity(), batch.getItemName(),
                batch.getBatchId(), updated.getTotalQuantity());

        return KitchenBatchResponse.fromEntity(updated);
    }

    @Override
    public KitchenBatchResponse rejectBatchMerge(Long approvalId, String reviewedBy) {
        BatchOrderLink link = linkRepository.findById(approvalId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch approval request not found with id: " + approvalId));

        if (link.getApprovalStatus() != ApprovalStatus.PENDING_APPROVAL) {
            throw new IllegalArgumentException("Approval request #" + approvalId + " has already been processed (" + link.getApprovalStatus() + ")");
        }

        link.setApprovalStatus(ApprovalStatus.REJECTED);
        link.setReviewedAt(LocalDateTime.now());
        link.setReviewedBy(reviewedBy != null ? reviewedBy : "ADMIN");
        linkRepository.save(link);

        // Spin up a separate batch so the kitchen still prepares the customer's order
        KitchenBatch separateBatch = createFreshBatch(
                link.getBatch().getItemId(),
                link.getBatch().getItemName(),
                link.getQuantity(),
                link.getOrderId(),
                link.getUserId(),
                LocalDateTime.now()
        );

        logger.info("Admin '{}' REJECTED merge #{}. Created separate Kitchen Batch #{} for Order #{}.",
                link.getReviewedBy(), approvalId, separateBatch.getBatchId(), link.getOrderId());

        return KitchenBatchResponse.fromEntity(separateBatch);
    }

    @Override
    public KitchenBatchResponse updateBatchStatus(Long batchId, UpdateBatchStatusRequest request) {
        KitchenBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Kitchen batch not found with id: " + batchId));

        batch.setStatus(request.getStatus());
        KitchenBatch updated = batchRepository.save(batch);
        return KitchenBatchResponse.fromEntity(updated);
    }
}
