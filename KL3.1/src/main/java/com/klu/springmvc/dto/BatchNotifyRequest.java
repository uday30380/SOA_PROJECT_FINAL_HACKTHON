package com.klu.springmvc.dto;

import java.util.List;

public class BatchNotifyRequest {
    private Long orderId;
    private Long userId;
    private List<BatchNotifyItem> items;

    public BatchNotifyRequest() {}

    public BatchNotifyRequest(Long orderId, Long userId, List<BatchNotifyItem> items) {
        this.orderId = orderId;
        this.userId = userId;
        this.items = items;
    }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public List<BatchNotifyItem> getItems() { return items; }
    public void setItems(List<BatchNotifyItem> items) { this.items = items; }

    public static class BatchNotifyItem {
        private Long itemId;
        private String itemName;
        private Integer quantity;

        public BatchNotifyItem() {}

        public BatchNotifyItem(Long itemId, String itemName, Integer quantity) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.quantity = quantity;
        }

        public Long getItemId() { return itemId; }
        public void setItemId(Long itemId) { this.itemId = itemId; }
        public String getItemName() { return it
        emName; }
        public void setItemName(String itemName) { this.itemName = itemName; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}
