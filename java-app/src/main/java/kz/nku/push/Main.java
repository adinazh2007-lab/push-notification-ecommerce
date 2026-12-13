package kz.nku.push;

import kz.nku.push.config.AppConfig;
import kz.nku.push.model.PushNotification;
import kz.nku.push.repository.PushNotificationRepository;
import kz.nku.push.repository.RepositoryFactory;
import kz.nku.push.service.PushNotificationService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Console client. Start with:  java -jar push-notification-app.jar postgres
 *                          or:  java -jar push-notification-app.jar mongo
 * Without an argument the value of db.type from app.properties is used.
 */
public class Main {

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        AppConfig config = new AppConfig();
        String dbType = args.length > 0 ? args[0] : config.get("db.type", "postgres");

        PushNotificationRepository repository = RepositoryFactory.create(dbType, config);
        PushNotificationService service = new PushNotificationService(repository);

        System.out.println("=== Push Notifications in an E-Commerce System ===");
        System.out.println("Storage: " + service.storageName());

        while (true) {
            System.out.println();
            System.out.println("1. Create notification");
            System.out.println("2. Show all notifications");
            System.out.println("3. Find notification by id");
            System.out.println("4. Update notification");
            System.out.println("5. Mark as sent");
            System.out.println("6. Mark as read");
            System.out.println("7. Delete notification");
            System.out.println("0. Exit");
            String choice = ask("Choose");
            try {
                switch (choice) {
                    case "1" -> create(service);
                    case "2" -> showAll(service);
                    case "3" -> findOne(service);
                    case "4" -> update(service);
                    case "5" -> System.out.println(service.markAsSent(askLong("Id")) ? "Marked as SENT" : "Not found");
                    case "6" -> System.out.println(service.markAsRead(askLong("Id")) ? "Marked as READ" : "Not found");
                    case "7" -> System.out.println(service.delete(askLong("Id")) ? "Deleted" : "Not found");
                    case "0" -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Unknown option");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void create(PushNotificationService service) {
        Long userId = askLong("Customer (user) id");
        String title = ask("Title");
        String message = ask("Message");
        String type = ask("Type " + PushNotificationService.TYPES);
        PushNotification n = service.create(userId, title, message, type);
        System.out.println("Created: " + n);
    }

    private static void showAll(PushNotificationService service) {
        List<PushNotification> all = service.getAll();
        if (all.isEmpty()) System.out.println("No notifications yet");
        all.forEach(System.out::println);
    }

    private static void findOne(PushNotificationService service) {
        Optional<PushNotification> n = service.getById(askLong("Id"));
        System.out.println(n.map(PushNotification::toString).orElse("Not found"));
    }

    private static void update(PushNotificationService service) {
        Optional<PushNotification> found = service.getById(askLong("Id"));
        if (found.isEmpty()) { System.out.println("Not found"); return; }
        PushNotification n = found.get();
        System.out.println("Current: " + n);
        System.out.println("Press Enter to keep the current value.");
        String v;
        if (!(v = ask("Title")).isBlank()) n.setTitle(v);
        if (!(v = ask("Message")).isBlank()) n.setMessage(v);
        if (!(v = ask("Type " + PushNotificationService.TYPES)).isBlank()) n.setType(v);
        if (!(v = ask("Status " + PushNotificationService.STATUSES)).isBlank()) n.setStatus(v);
        System.out.println(service.update(n) ? "Updated" : "Not found");
    }

    private static String ask(String label) {
        System.out.print(label + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static Long askLong(String label) {
        while (true) {
            try {
                return Long.parseLong(ask(label));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }
    }
}
