package com.klu.kitchenbatch.dto;

import com.klu.kitchenbatch.model.BatchStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateBatchStatusRequest {

    @NotNull(message = "Batch status is required")
    private BatchStatus status;

    public BatchStatus getStatus() { return status; }
    public void setStatus(BatchStatus status) { this.status = status; }
}
