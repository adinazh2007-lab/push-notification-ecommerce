package kz.nku.push.repository;

import kz.nku.push.model.PushNotification;

import java.util.List;
import java.util.Optional;

/**
 * Repository abstraction. Business logic depends only on this interface,
 * so the storage (PostgreSQL or MongoDB) can be switched without changing it.
 */
public interface PushNotificationRepository {

    PushNotification save(PushNotification notification);   // Create

    Optional<PushNotification> findById(Long id);            // Read one

    List<PushNotification> findAll();                        // Read all

    boolean update(PushNotification notification);           // Update

    boolean deleteById(Long id);                             // Delete

    String getStorageName();
}
