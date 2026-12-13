package kz.nku.push.repository;

import kz.nku.push.config.AppConfig;

/**
 * Creates the repository chosen in the configuration.
 * This is the only place that knows about the concrete classes.
 */
public class RepositoryFactory {

    public static PushNotificationRepository create(String dbType, AppConfig config) {
        switch (dbType.toLowerCase()) {
            case "postgres":
            case "postgresql":
                return new PostgresPushNotificationRepository(
                        config.get("postgres.url", "jdbc:postgresql://localhost:5434/ecommerce"),
                        config.get("postgres.user", "postgres"),
                        config.get("postgres.password", "postgres"));
            case "mongo":
            case "mongodb":
                return new MongoPushNotificationRepository(
                        config.get("mongo.uri", "mongodb://localhost:27017"),
                        config.get("mongo.database", "ecommerce"));
            default:
                throw new IllegalArgumentException("Unknown database type: " + dbType + " (use postgres or mongo)");
        }
    }
}
