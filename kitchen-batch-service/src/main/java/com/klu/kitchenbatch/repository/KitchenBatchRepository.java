package com.klu.kitchenbatch.repository;

import com.klu.kitchenbatch.model.BatchStatus;
import com.klu.kitchenbatch.model.KitchenBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface KitchenBatchRepository extends JpaRepository<KitchenBatch, Long> {
    Optional<KitchenBatch> findFirstByItemIdAndStatusInAndWindowExpiresAtAfterOrderByCreatedAtDesc(
            Long itemId, List<BatchStatus> statuses, LocalDateTime now);

    List<KitchenBatch> findByStatusInOrderByCreatedAtAsc(List<BatchStatus> statuses);
    List<KitchenBatch> findAllByOrderByCreatedAtDesc();
}
