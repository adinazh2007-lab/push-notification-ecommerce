package kz.nku.push.service;

import kz.nku.push.model.PushNotification;
import kz.nku.push.repository.PushNotificationRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Business logic. It works with the PushNotificationRepository interface only
 * (polymorphism), so it is the same code for PostgreSQL and MongoDB.
 */
public class PushNotificationService {

    public static final Set<String> TYPES = Set.of("ORDER_UPDATE", "PROMOTION", "CART_REMINDER", "PRICE_DROP");
    public static final Set<String> STATUSES = Set.of("PENDING", "SENT", "READ");

    private final PushNotificationRepository repository;

    public PushNotificationService(PushNotificationRepository repository) {
        this.repository = repository;
    }

    public PushNotification create(Long userId, String title, String message, String type) {
        validate(userId, title, message, type, "PENDING");
        return repository.save(new PushNotification(userId, title, message, type.toUpperCase(), "PENDING"));
    }

    public List<PushNotification> getAll() {
        return repository.findAll();
    }

    public Optional<PushNotification> getById(Long id) {
        return repository.findById(id);
    }

    public boolean update(PushNotification n) {
        n.setType(n.getType().toUpperCase());
        n.setStatus(n.getStatus().toUpperCase());
        validate(n.getUserId(), n.getTitle(), n.getMessage(), n.getType(), n.getStatus());
        return repository.update(n);
    }

    /** Business rule: a notification can only move PENDING -> SENT -> READ. */
    public boolean markAsSent(Long id) {
        return changeStatus(id, "PENDING", "SENT");
    }

    public boolean markAsRead(Long id) {
        return changeStatus(id, "SENT", "READ");
    }

    public boolean delete(Long id) {
        return repository.deleteById(id);
    }

    public String storageName() {
        return repository.getStorageName();
    }

    private boolean changeStatus(Long id, String from, String to) {
        Optional<PushNotification> found = repository.findById(id);
        if (found.isEmpty()) return false;
        PushNotification n = found.get();
        if (!from.equals(n.getStatus())) {
            throw new IllegalStateException("Notification #" + id + " is " + n.getStatus() + ", expected " + from);
        }
        n.setStatus(to);
        return repository.update(n);
    }

    private void validate(Long userId, String title, String message, String type, String status) {
        if (userId == null || userId <= 0) throw new IllegalArgumentException("User id must be positive");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title is required");
        if (title.length() > 100) throw new IllegalArgumentException("Title must be at most 100 characters");
        if (message == null || message.isBlank()) throw new IllegalArgumentException("Message is required");
        if (type == null || !TYPES.contains(type.toUpperCase()))
            throw new IllegalArgumentException("Type must be one of " + TYPES);
        if (status == null || !STATUSES.contains(status.toUpperCase()))
            throw new IllegalArgumentException("Status must be one of " + STATUSES);
    }
}
