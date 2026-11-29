package com.klu.springmvc.client;

import com.klu.springmvc.dto.BatchNotifyRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "kitchen-batch-service", url = "${KITCHEN_BATCH_SERVICE_URL:}")
public interface KitchenBatchClient {

    @PostMapping("/api/kitchen-batches/process-order")
    Object processOrder(@RequestBody BatchNotifyRequest request);
}
