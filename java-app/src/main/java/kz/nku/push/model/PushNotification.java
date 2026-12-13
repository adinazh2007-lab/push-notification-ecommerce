package kz.nku.push.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entity: a push notification sent by an e-commerce system to a customer's device
 * (for example "Your order has been shipped" or "Price drop on an item in your cart").
 */
public class PushNotification {

    private Long id;
    private Long userId;          // customer who receives the notification
    private String title;         // short headline shown on the device
    private String message;       // notification body text
    private String type;          // ORDER_UPDATE, PROMOTION, CART_REMINDER, PRICE_DROP
    private String status;        // PENDING, SENT, READ
    private LocalDateTime createdAt;

    public PushNotification() {
    }

    public PushNotification(Long userId, String title, String message, String type, String status) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.status = status;
        this.createdAt = LocalDateTime.now().withNano(0);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        String date = createdAt == null ? "-" : createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        return String.format("#%d | user %d | %-13s | %-7s | %s | %s: %s",
                id, userId, type, status, date, title, message);
    }
}
