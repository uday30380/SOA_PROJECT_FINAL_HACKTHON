package com.klu.kitchenbatch.repository;

import com.klu.kitchenbatch.model.ApprovalStatus;
import com.klu.kitchenbatch.model.BatchOrderLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BatchOrderLinkRepository extends JpaRepository<BatchOrderLink, Long> {
    List<BatchOrderLink> findByApprovalStatusOrderByRequestedAtAsc(ApprovalStatus approvalStatus);
}
